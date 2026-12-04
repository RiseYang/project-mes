package site.projectmes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import site.projectmes.common.BizException;
import site.projectmes.common.Codes;
import site.projectmes.common.EmpHolder;
import site.projectmes.domain.DefectOption;
import site.projectmes.domain.ProductionOrder;
import site.projectmes.domain.QcInspection;
import site.projectmes.domain.Rework;
import site.projectmes.domain.ReworkLog;
import site.projectmes.domain.Serial;
import site.projectmes.dto.Forms;
import site.projectmes.mapper.DefectOptionMapper;
import site.projectmes.mapper.ProductionOrderMapper;
import site.projectmes.mapper.QcInspectionMapper;
import site.projectmes.mapper.ReworkLogMapper;
import site.projectmes.mapper.ReworkMapper;
import site.projectmes.mapper.SerialMapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class QcService {
    private final QcInspectionMapper qcMapper;
    private final ReworkMapper reworkMapper;
    private final ReworkLogMapper reworkLogMapper;
    private final ProductionOrderMapper orderMapper;
    private final SerialMapper serialMapper;
    private final DefectOptionMapper defectOptionMapper;
    private final SizeService sizeService;
    private final JsonCache cache;

    public List<QcInspection> inspections() {
        return qcMapper.selectList(new LambdaQueryWrapper<QcInspection>().orderByDesc(QcInspection::getId));
    }

    public List<Rework> reworks() {
        return reworkMapper.selectList(new LambdaQueryWrapper<Rework>().orderByDesc(Rework::getId));
    }

    public Map<String, Object> reworkDetail(Long id) {
        Rework rework = reworkMapper.selectById(id);
        if (rework == null) {
            throw new BizException("返工单不存在");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("rework", rework);
        data.put("logs", reworkLogMapper.selectList(new LambdaQueryWrapper<ReworkLog>().eq(ReworkLog::getReworkId, id).orderByAsc(ReworkLog::getId)));
        return data;
    }

    @Transactional
    public Map<String, Object> inspect(Forms.QcForm form) {
        ProductionOrder order = orderMapper.selectById(form.productionOrderId());
        if (order == null || form.qcType() == null || form.qty() == null || form.qcResult() == null) {
            throw new BizException("请填写质检类型、生产单、数量和结果");
        }
        Serial serial = null;
        if (form.serialCode() != null && !form.serialCode().isBlank()) {
            serial = serialMapper.selectOne(new LambdaQueryWrapper<Serial>().eq(Serial::getSerialCode, Codes.normalizeSerial(form.serialCode())));
            if (serial == null) {
                throw new BizException("扫描的流水号不存在");
            }
        }
        QcInspection qc = new QcInspection();
        qc.setQcNo(doc("QC"));
        qc.setQcType(form.qcType());
        qc.setProductionOrderId(order.getId());
        qc.setQty(form.qty());
        qc.setQcResult(form.qcResult());
        qc.setInspectorId(EmpHolder.get());
        qc.setRemark(form.remark());
        qc.setImageUrl(form.imageUrl());
        if (serial != null) {
            qc.setSizeCode(serial.getSizeCode());
            qc.setDropLabel(serial.getDropLabel());
        }
        qcMapper.insert(qc);
        if ("FG_FINAL".equals(form.qcType()) && "PASS".equals(form.qcResult())
                && order.getPieceQty() != null && form.qty().compareTo(order.getPieceQty()) >= 0) {
            order.setStatus("DONE");
            orderMapper.updateById(order);
            cache.evict("mes:board:overdue");
        }
        Rework rework = null;
        if (Boolean.TRUE.equals(form.openRework()) || "FAIL".equals(form.qcResult())) {
            rework = openRework(order, serial, qc.getId(), form.defectOptionId(), form.problemDesc(), form.problemTeam(), form.problemProcessId());
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("qc", qc);
        data.put("rework", rework);
        if (serial != null) {
            try {
                data.put("measures", sizeService.lookup(null, null, null, serial.getSerialCode()));
            } catch (BizException ex) {
                data.put("measures", List.of());
            }
        }
        return data;
    }

    @Transactional
    public ReworkLog log(Long reworkId, Forms.ReworkLogForm form) {
        Rework rework = reworkMapper.selectById(reworkId);
        if (rework == null) {
            throw new BizException("返工单不存在");
        }
        if (form.progressStatus() == null || form.progressStatus().isBlank()) {
            throw new BizException("请填写返工进度");
        }
        ReworkLog log = new ReworkLog();
        log.setLogNo(doc("RL"));
        log.setReworkId(reworkId);
        log.setProgressStatus(form.progressStatus().trim());
        log.setEmpId(EmpHolder.get());
        log.setNextProcessId(form.nextProcessId());
        log.setNextOwnerId(form.nextOwnerId());
        log.setRemark(form.remark());
        reworkLogMapper.insert(log);
        if (form.reworkStatus() != null && !form.reworkStatus().isBlank()) {
            rework.setStatus(form.reworkStatus());
            reworkMapper.updateById(rework);
        }
        return log;
    }

    private Rework openRework(ProductionOrder order, Serial serial, Long qcId, Long defectOptionId, String problem, String team, Long problemProcessId) {
        if (defectOptionId != null && defectOptionMapper.selectById(defectOptionId) == null) {
            throw new BizException("问题选项不存在");
        }
        DefectOption option = defectOptionId == null ? null : defectOptionMapper.selectById(defectOptionId);
        Rework rework = new Rework();
        rework.setReworkNo(doc("RW"));
        rework.setCustomerOrderId(order.getCustomerOrderId());
        rework.setProductionOrderId(order.getId());
        rework.setProductId(order.getProductId());
        rework.setSerialId(serial == null ? null : serial.getId());
        rework.setDefectOptionId(defectOptionId);
        rework.setProblemDesc(problem == null || problem.isBlank() ? (option == null ? "质检不合格" : option.getOptionText()) : problem.trim());
        rework.setProblemTeam(team);
        rework.setProblemProcessId(problemProcessId);
        rework.setQcId(qcId);
        rework.setStatus("OPEN");
        reworkMapper.insert(rework);
        if (serial != null) {
            serial.setStatus("REWORK");
            serialMapper.updateById(serial);
        }
        return rework;
    }

    private static String doc(String prefix) {
        return prefix + DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now());
    }
}
