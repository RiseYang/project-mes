package site.projectmes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import site.projectmes.common.BizException;
import site.projectmes.common.Codes;
import site.projectmes.common.EmpHolder;
import site.projectmes.domain.Employee;
import site.projectmes.domain.Process;
import site.projectmes.domain.ProductionOrder;
import site.projectmes.domain.Serial;
import site.projectmes.domain.SerialRange;
import site.projectmes.domain.SerialScan;
import site.projectmes.dto.Forms;
import site.projectmes.mapper.EmployeeMapper;
import site.projectmes.mapper.ProcessMapper;
import site.projectmes.mapper.ProductionOrderMapper;
import site.projectmes.mapper.SerialMapper;
import site.projectmes.mapper.SerialRangeMapper;
import site.projectmes.mapper.SerialScanMapper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ScanService {
    private final SerialMapper serialMapper;
    private final SerialScanMapper scanMapper;
    private final SerialRangeMapper rangeMapper;
    private final ProcessMapper processMapper;
    private final ProductionOrderMapper orderMapper;
    private final EmployeeMapper employeeMapper;
    private final SizeService sizeService;
    private final MesEvents events;
    private final JsonCache cache;

    @Transactional
    public Map<String, Object> scan(Forms.ScanForm form) {
        if (EmpHolder.get() == null) {
            throw new BizException("请先在右上角选择当前员工");
        }
        Employee employee = employeeMapper.selectById(EmpHolder.get());
        if (employee == null) {
            throw new BizException("员工不存在");
        }
        String code = Codes.normalizeSerial(form.serialCode());
        Serial serial = serialMapper.selectOne(new LambdaQueryWrapper<Serial>().eq(Serial::getSerialCode, code));
        if (serial == null) {
            throw new BizException("找不到流水号 " + code);
        }
        Process process = processMapper.selectOne(new LambdaQueryWrapper<Process>().eq(Process::getProcessCode, form.processCode()));
        if (process == null) {
            throw new BizException("工序不存在");
        }
        if (process.getIsScanProcess() == null || process.getIsScanProcess() != 1) {
            throw new BizException(process.getProcessName() + " 不是扫码工序。客户检验请在质检单登记");
        }
        List<Process> gates = processMapper.selectList(new LambdaQueryWrapper<Process>()
                .eq(Process::getIsScanProcess, 1)
                .eq(Process::getIsActive, 1)
                .orderByAsc(Process::getSortNo));
        int index = -1;
        for (int i = 0; i < gates.size(); i++) {
            if (gates.get(i).getId().equals(process.getId())) {
                index = i;
                break;
            }
        }
        List<SerialRange> ranges = rangeMapper.selectList(new LambdaQueryWrapper<SerialRange>().eq(SerialRange::getProductionOrderId, serial.getProductionOrderId()));
        if (index > 0) {
            Process previous = gates.get(index - 1);
            boolean released = ranges.stream().anyMatch(range -> previous.getId().equals(range.getProcessId())
                    && range.getReleased() != null && range.getReleased() == 1
                    && serial.getSerialSeq() >= range.getSerialFrom()
                    && serial.getSerialSeq() <= range.getSerialTo());
            if (!released) {
                throw new BizException("上一工序「" + previous.getProcessName() + "」还没放行这个流水号");
            }
        }
        boolean owned = ranges.stream().anyMatch(range -> process.getId().equals(range.getProcessId())
                && serial.getSerialSeq() >= range.getSerialFrom()
                && serial.getSerialSeq() <= range.getSerialTo());
        if (!owned) {
            throw new BizException("工序负责人还没填写这个流水号的区间");
        }
        String result = "NG".equalsIgnoreCase(form.result()) ? "NG" : "OK";
        SerialScan scan = new SerialScan();
        scan.setSerialId(serial.getId());
        scan.setProcessId(process.getId());
        scan.setEmpId(employee.getId());
        scan.setEquipId(form.equipId());
        scan.setScanResult(result);
        scan.setRemark(form.remark());
        scanMapper.insert(scan);
        serial.setCurrentProcessId(process.getId());
        if ("OK".equals(result)) {
            serial.setStatus("QC_FINAL".equals(process.getProcessCode()) ? "QC" : "IN_PROCESS");
            advance(serial.getProductionOrderId(), process.getProcessCode());
        }
        serialMapper.updateById(serial);
        events.publish("serial.scan", Map.of(
                "serialCode", code,
                "process", process.getProcessCode(),
                "emp", employee.getEmpName(),
                "result", result
        ));
        return trace(code);
    }

    public Map<String, Object> trace(String serialCode) {
        String code = Codes.normalizeSerial(serialCode);
        Serial serial = serialMapper.selectOne(new LambdaQueryWrapper<Serial>().eq(Serial::getSerialCode, code));
        if (serial == null) {
            throw new BizException("找不到流水号 " + code);
        }
        ProductionOrder order = orderMapper.selectById(serial.getProductionOrderId());
        List<SerialScan> scans = scanMapper.selectList(new LambdaQueryWrapper<SerialScan>().eq(SerialScan::getSerialId, serial.getId()).orderByAsc(SerialScan::getId));
        List<Map<String, Object>> rows = scans.stream().map(scan -> {
            Map<String, Object> row = new LinkedHashMap<>();
            Process process = processMapper.selectById(scan.getProcessId());
            Employee employee = scan.getEmpId() == null ? null : employeeMapper.selectById(scan.getEmpId());
            row.put("scan", scan);
            row.put("processName", process == null ? "" : process.getProcessName());
            row.put("empName", employee == null ? "" : employee.getEmpName());
            return row;
        }).toList();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("serial", serialMapper.selectById(serial.getId()));
        data.put("order", order);
        data.put("scans", rows);
        try {
            data.put("measures", sizeService.lookup(null, null, null, code));
        } catch (BizException ex) {
            data.put("measures", List.of());
        }
        return data;
    }

    private void advance(Long productionOrderId, String processCode) {
        String next = switch (processCode) {
            case "CUT", "ISSUE" -> "CUTTING";
            case "SEW" -> "SEWING";
            case "IRON" -> "IRONING";
            case "QC_FINAL" -> "QC";
            default -> null;
        };
        if (next == null) {
            return;
        }
        ProductionOrder order = orderMapper.selectById(productionOrderId);
        if (rank(next) > rank(order.getStatus())) {
            order.setStatus(next);
            order.setFlowStatus("QC".equals(next) ? "QC" : "IN_PRODUCTION");
            orderMapper.updateById(order);
            cache.evict("mes:board:overdue");
        }
    }

    private static int rank(String status) {
        return switch (status) {
            case "DRAFT" -> 0;
            case "RELEASED" -> 1;
            case "CUTTING" -> 2;
            case "SEWING" -> 3;
            case "IRONING" -> 4;
            case "QC" -> 5;
            case "DONE" -> 6;
            default -> 0;
        };
    }
}
