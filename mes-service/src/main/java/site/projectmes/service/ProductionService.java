package site.projectmes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import site.projectmes.common.BizException;
import site.projectmes.common.EmpHolder;
import site.projectmes.domain.Bom;
import site.projectmes.domain.CustomerOrder;
import site.projectmes.domain.Process;
import site.projectmes.domain.ProcessAdjust;
import site.projectmes.domain.Product;
import site.projectmes.domain.ProductionOrder;
import site.projectmes.domain.ProductionProcess;
import site.projectmes.domain.ProductionSizeLine;
import site.projectmes.domain.ProductionSpecItem;
import site.projectmes.domain.ProductionTask;
import site.projectmes.domain.Serial;
import site.projectmes.domain.SerialRange;
import site.projectmes.domain.TechPack;
import site.projectmes.domain.TechPackItem;
import site.projectmes.dto.Forms;
import site.projectmes.mapper.BomMapper;
import site.projectmes.mapper.CustomerOrderMapper;
import site.projectmes.mapper.ProcessAdjustMapper;
import site.projectmes.mapper.ProcessMapper;
import site.projectmes.mapper.ProductMapper;
import site.projectmes.mapper.ProductionOrderMapper;
import site.projectmes.mapper.ProductionProcessMapper;
import site.projectmes.mapper.ProductionSizeLineMapper;
import site.projectmes.mapper.ProductionSpecItemMapper;
import site.projectmes.mapper.ProductionTaskMapper;
import site.projectmes.mapper.SerialMapper;
import site.projectmes.mapper.SerialRangeMapper;
import site.projectmes.mapper.TechPackItemMapper;
import site.projectmes.mapper.TechPackMapper;
import site.projectmes.mapper.ViewMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductionService {
    private final ProductionOrderMapper orderMapper;
    private final ProductionSizeLineMapper sizeLineMapper;
    private final ProductionSpecItemMapper specItemMapper;
    private final ProductionProcessMapper productionProcessMapper;
    private final ProductionTaskMapper taskMapper;
    private final SerialMapper serialMapper;
    private final SerialRangeMapper rangeMapper;
    private final CustomerOrderMapper customerOrderMapper;
    private final ProductMapper productMapper;
    private final BomMapper bomMapper;
    private final TechPackMapper techPackMapper;
    private final TechPackItemMapper techPackItemMapper;
    private final ProcessMapper processMapper;
    private final ProcessAdjustMapper adjustMapper;
    private final ViewMapper viewMapper;
    private final JsonCache cache;
    private final site.projectmes.flow.FlowRules flowRules;

    public Map<String, Object> page(String keyword, String status, long page, long size) {
        String like = ProductService.like(keyword);
        String state = status == null || status.isBlank() ? null : status;
        long current = Math.max(page, 1);
        long limit = Math.min(Math.max(size, 1), 200);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", viewMapper.countProductions(like, state));
        data.put("page", current);
        data.put("size", limit);
        data.put("records", viewMapper.productions(like, state, (current - 1) * limit, limit));
        return data;
    }

    public Map<String, Object> detail(Long id) {
        ProductionOrder order = must(id);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("order", order);
        data.put("customerOrder", customerOrderMapper.selectById(order.getCustomerOrderId()));
        data.put("product", productMapper.selectById(order.getProductId()));
        data.put("sizeLines", sizeLineMapper.selectList(new LambdaQueryWrapper<ProductionSizeLine>().eq(ProductionSizeLine::getProductionOrderId, id).orderByAsc(ProductionSizeLine::getSortNo)));
        data.put("specItems", specItemMapper.selectList(new LambdaQueryWrapper<ProductionSpecItem>().eq(ProductionSpecItem::getProductionOrderId, id).orderByAsc(ProductionSpecItem::getSortNo)));
        data.put("processes", productionProcessMapper.selectList(new LambdaQueryWrapper<ProductionProcess>().eq(ProductionProcess::getProductionOrderId, id)));
        data.put("ranges", rangeMapper.selectList(new LambdaQueryWrapper<SerialRange>().eq(SerialRange::getProductionOrderId, id)));
        data.put("tasks", taskMapper.selectList(new LambdaQueryWrapper<ProductionTask>().eq(ProductionTask::getProductionOrderId, id)));
        data.put("serialCount", serialMapper.selectCount(new LambdaQueryWrapper<Serial>().eq(Serial::getProductionOrderId, id)));
        return data;
    }

    @Transactional
    public ProductionOrder create(Forms.ProductionForm form) {
        CustomerOrder customerOrder = customerOrderMapper.selectById(form.customerOrderId());
        if (customerOrder == null) {
            throw new BizException("客人订单不存在");
        }
        flowRules.assertCanCreateProduction(customerOrder.getId());
        Product product = productMapper.selectById(customerOrder.getProductId());
        Bom bom = form.bomId() == null
                ? bomMapper.selectOne(new LambdaQueryWrapper<Bom>().eq(Bom::getProductId, product.getId()))
                : bomMapper.selectById(form.bomId());
        ProductionOrder order = baseOrder(customerOrder, product, bom, form.productionNo());
        order.setConsumption(form.consumption());
        order.setFabricId(form.fabricId());
        order.setFabricColor(form.fabricColor());
        order.setHandbookId(form.handbookId());
        order.setStyleName(form.styleName());
        order.setOrderDate(form.orderDate() == null ? customerOrder.getOrderDate() : form.orderDate());
        order.setProductionDate(form.productionDate());
        order.setDeliveryDate(form.deliveryDate() == null ? customerOrder.getRequestExFactory() : form.deliveryDate());
        order.setOwnerEmpId(form.ownerEmpId() == null ? EmpHolder.get() : form.ownerEmpId());
        order.setTechnician(form.technician());
        order.setWorkshopName(form.workshopName());
        order.setBuyerName(form.buyerName());
        order.setProductionManager(form.productionManager());
        order.setRemark(form.remark());
        order.setSplitType("NORMAL");
        orderMapper.insert(order);
        copyProcesses(order.getId());
        copyTechPack(order.getId(), product.getId());
        if (form.specItems() != null) {
            replaceSpecs(order.getId(), form.specItems());
        }
        if (form.sizeLines() != null && !form.sizeLines().isEmpty()) {
            replaceSizes(order, form.sizeLines());
        }
        cache.evict("mes:board:overdue");
        return orderMapper.selectById(order.getId());
    }

    @Transactional
    public ProductionOrder split(Long id, Forms.SplitForm form) {
        ProductionOrder parent = must(id);
        if ("CANCELLED".equals(parent.getStatus()) || "CLOSED".equals(parent.getStatus())) {
            throw new BizException("已关闭的生产单不能再拆");
        }
        String type = form.splitType();
        if (!"AIR_SPLIT".equals(type) && !"EXTRA_CUT".equals(type)) {
            throw new BizException("拆单类型只能是空运拆单 AIR_SPLIT 或布料加裁 EXTRA_CUT");
        }
        if (form.sizeLines() == null || form.sizeLines().isEmpty()) {
            throw new BizException("请填写新生产单的型号、落差、流水号区间和件数");
        }
        CustomerOrder customerOrder = customerOrderMapper.selectById(parent.getCustomerOrderId());
        Product product = productMapper.selectById(parent.getProductId());
        Bom bom = parent.getBomId() == null ? null : bomMapper.selectById(parent.getBomId());
        ProductionOrder child = baseOrder(customerOrder, product, bom, form.productionNo());
        child.setConsumption(parent.getConsumption());
        child.setFabricId(parent.getFabricId());
        child.setFabricColor(parent.getFabricColor());
        child.setHandbookId(parent.getHandbookId());
        child.setStyleName(parent.getStyleName());
        child.setOrderDate(parent.getOrderDate());
        child.setDeliveryDate(form.deliveryDate() == null ? parent.getDeliveryDate() : form.deliveryDate());
        child.setOwnerEmpId(parent.getOwnerEmpId());
        child.setSplitType(type);
        child.setParentProductionId(parent.getId());
        child.setRemark(form.remark());
        child.setSellingRegion(parent.getSellingRegion());
        child.setTransportMode("AIR_SPLIT".equals(type) ? "Air" : parent.getTransportMode());
        orderMapper.insert(child);
        copyProcesses(child.getId());
        List<ProductionSpecItem> specs = specItemMapper.selectList(new LambdaQueryWrapper<ProductionSpecItem>().eq(ProductionSpecItem::getProductionOrderId, parent.getId()));
        for (ProductionSpecItem spec : specs) {
            spec.setId(null);
            spec.setProductionOrderId(child.getId());
            specItemMapper.insert(spec);
        }
        replaceSizes(child, form.sizeLines());
        cache.evict("mes:board:overdue");
        return orderMapper.selectById(child.getId());
    }

    @Transactional
    public ProductionOrder cutReduce(Long id, Forms.CutReduceForm form) {
        ProductionOrder order = must(id);
        if ("DONE".equals(order.getStatus()) || "CLOSED".equals(order.getStatus()) || "CANCELLED".equals(order.getStatus())) {
            throw new BizException("这张生产单已经结束，不能再做减裁确认");
        }
        if (form.note() == null || form.note().isBlank()) {
            throw new BizException("请填写减裁说明");
        }
        order.setCutReduceNote(form.note().trim());
        order.setCutReduceConfirmedBy(EmpHolder.get());
        order.setCutReduceConfirmedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return order;
    }

    @Transactional
    public Map<String, Object> saveSizes(Long id, List<Forms.SizeLineForm> lines) {
        ProductionOrder order = must(id);
        if (!"DRAFT".equals(order.getStatus())) {
            throw new BizException("已经放过号，不能再改型号和流水号区间");
        }
        replaceSizes(order, lines);
        return detail(id);
    }

    @Transactional
    public Map<String, Object> saveSpecs(Long id, List<Forms.SpecItemForm> items) {
        must(id);
        replaceSpecs(id, items);
        return detail(id);
    }

    @Transactional
    public Map<String, Object> release(Long id) {
        ProductionOrder order = must(id);
        flowRules.assertCanRelease(id);
        Long existing = serialMapper.selectCount(new LambdaQueryWrapper<Serial>().eq(Serial::getProductionOrderId, id));
        if (existing != null && existing > 0) {
            throw new BizException("这张单已经生成过流水号");
        }
        List<ProductionSizeLine> lines = sizeLineMapper.selectList(new LambdaQueryWrapper<ProductionSizeLine>().eq(ProductionSizeLine::getProductionOrderId, id));
        if (lines.isEmpty()) {
            throw new BizException("请先填写型号、落差和流水号区间");
        }
        Map<Integer, String> owners = new HashMap<>();
        for (ProductionSizeLine line : lines) {
            if (line.getSerialFrom() == null || line.getSerialTo() == null) {
                throw new BizException("放号前每一行都要有流水号起止");
            }
            int count = line.getSerialTo() - line.getSerialFrom() + 1;
            if (line.getQty().intValue() != count) {
                throw new BizException(line.getSpecLabel() + " 的件数要等于流水号个数");
            }
            for (int seq = line.getSerialFrom(); seq <= line.getSerialTo(); seq++) {
                String mark = line.getSizeCode() + " " + line.getDropLabel();
                String previous = owners.putIfAbsent(seq, mark);
                if (previous != null && !previous.equals(mark)) {
                    throw new BizException("流水号 " + seq + " 同时落到了 " + previous + " 和 " + mark);
                }
            }
        }
        for (Map.Entry<Integer, String> entry : owners.entrySet()) {
            String[] mark = entry.getValue().split(" ");
            Serial serial = new Serial();
            serial.setProductionOrderId(order.getId());
            serial.setProductionNo(order.getProductionNo());
            serial.setSerialSeq(entry.getKey());
            serial.setCustomerOrderId(order.getCustomerOrderId());
            serial.setProductId(order.getProductId());
            serial.setSizeCode(mark[0]);
            serial.setDropLabel(mark[1]);
            serial.setStatus("CREATED");
            serialMapper.insert(serial);
        }
        order.setPieceQty(BigDecimal.valueOf(owners.size()));
        order.setStatus("RELEASED");
        order.setFlowStatus("RELEASED");
        orderMapper.updateById(order);
        cache.evict("mes:board:overdue");
        return detail(id);
    }

    @Transactional
    public SerialRange fillRange(Long id, Forms.RangeForm form) {
        ProductionOrder order = must(id);
        if ("DRAFT".equals(order.getStatus()) || "CANCELLED".equals(order.getStatus())) {
            throw new BizException("请先放号，再由工序负责人填写区间");
        }
        Process process = processMapper.selectById(form.processId());
        if (process == null) {
            throw new BizException("工序不存在");
        }
        if (form.serialFrom() == null || form.serialTo() == null || form.serialFrom() > form.serialTo()) {
            throw new BizException("流水号区间不正确");
        }
        boolean covered = sizeLineMapper.selectList(new LambdaQueryWrapper<ProductionSizeLine>().eq(ProductionSizeLine::getProductionOrderId, id))
                .stream().anyMatch(line -> line.getSerialFrom() != null && form.serialFrom() >= line.getSerialFrom() && form.serialTo() <= line.getSerialTo());
        if (!covered) {
            throw new BizException("这个区间不在生产单右侧的流水号范围内");
        }
        List<SerialRange> ranges = rangeMapper.selectList(new LambdaQueryWrapper<SerialRange>()
                .eq(SerialRange::getProductionOrderId, id)
                .eq(SerialRange::getProcessId, process.getId()));
        for (SerialRange range : ranges) {
            boolean overlap = form.serialFrom() <= range.getSerialTo() && form.serialTo() >= range.getSerialFrom();
            if (overlap) {
                throw new BizException("和本工序已有区间重叠");
            }
        }
        SerialRange range = new SerialRange();
        range.setProductionOrderId(id);
        range.setProcessId(process.getId());
        range.setSerialFrom(form.serialFrom());
        range.setSerialTo(form.serialTo());
        range.setFilledBy(EmpHolder.get());
        range.setFilledAt(LocalDateTime.now());
        range.setReleased(0);
        range.setRemark(form.remark());
        rangeMapper.insert(range);
        ProductionTask task = new ProductionTask();
        task.setTaskNo("TK" + DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now()));
        task.setPlanDesc(process.getProcessName());
        task.setProcessId(process.getId());
        task.setControlStatus(order.getStatus());
        task.setCustomerOrderId(order.getCustomerOrderId());
        task.setProductionOrderId(id);
        task.setSerialFrom(form.serialFrom());
        task.setSerialTo(form.serialTo());
        task.setTaskContent(process.getProcessName() + " " + form.serialFrom() + "-" + form.serialTo());
        task.setProgressStatus("PENDING");
        task.setRemark(form.remark());
        taskMapper.insert(task);
        return range;
    }

    @Transactional
    public SerialRange releaseRange(Long rangeId) {
        SerialRange range = rangeMapper.selectById(rangeId);
        if (range == null) {
            throw new BizException("区间不存在");
        }
        range.setReleased(1);
        rangeMapper.updateById(range);
        return range;
    }

    @Transactional
    public ProcessAdjust adjust(Long id, Forms.AdjustForm form) {
        must(id);
        Process process = processMapper.selectById(form.processId());
        if (process == null || form.toEmpId() == null || form.assignedQty() == null) {
            throw new BizException("请选择工序、调整后的员工和件数");
        }
        ProcessAdjust row = new ProcessAdjust();
        row.setAdjustNo("ADJ" + DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now()));
        row.setProductionOrderId(id);
        row.setProcessId(process.getId());
        row.setSerialFrom(form.serialFrom());
        row.setSerialTo(form.serialTo());
        row.setFromEmpId(form.fromEmpId());
        row.setToEmpId(form.toEmpId());
        row.setAssignedQty(form.assignedQty());
        row.setReason(form.reason());
        row.setAdjustedBy(EmpHolder.get());
        row.setRemark(form.remark());
        adjustMapper.insert(row);
        return row;
    }

    private ProductionOrder baseOrder(CustomerOrder customerOrder, Product product, Bom bom, String productionNo) {
        ProductionOrder order = new ProductionOrder();
        order.setProductionNo(productionNo == null || productionNo.isBlank() ? nextNo() : productionNo.trim());
        order.setCustomerOrderId(customerOrder.getId());
        order.setProductId(product.getId());
        order.setPatternId(product.getPatternId());
        order.setSellingRegion(customerOrder.getSellingRegion());
        order.setTransportMode(customerOrder.getTransportMode());
        order.setPieceQty(BigDecimal.ZERO);
        order.setStatus("DRAFT");
        order.setConsumptionUnit("米");
        if (bom != null) {
            order.setBomId(bom.getId());
            order.setBomName(bom.getBomName());
        }
        return order;
    }

    private void copyProcesses(Long productionOrderId) {
        List<Process> processes = processMapper.selectList(new LambdaQueryWrapper<Process>().eq(Process::getIsActive, 1).orderByAsc(Process::getSortNo));
        for (Process process : processes) {
            ProductionProcess row = new ProductionProcess();
            row.setProductionOrderId(productionOrderId);
            row.setProcessId(process.getId());
            row.setIsControlPoint(process.getIsControlPoint());
            row.setStatus("PENDING");
            productionProcessMapper.insert(row);
        }
    }

    private void copyTechPack(Long productionOrderId, Long productId) {
        TechPack pack = techPackMapper.selectOne(new LambdaQueryWrapper<TechPack>().eq(TechPack::getProductId, productId));
        if (pack == null) {
            return;
        }
        List<TechPackItem> items = techPackItemMapper.selectList(new LambdaQueryWrapper<TechPackItem>().eq(TechPackItem::getPackId, pack.getId()));
        for (TechPackItem item : items) {
            ProductionSpecItem spec = new ProductionSpecItem();
            spec.setProductionOrderId(productionOrderId);
            spec.setSection(item.getSection());
            spec.setItemCode(item.getItemCode());
            spec.setItemName(item.getItemName());
            spec.setItemValue(item.getItemValue());
            spec.setSortNo(item.getSortNo());
            specItemMapper.insert(spec);
        }
    }

    private void replaceSizes(ProductionOrder order, List<Forms.SizeLineForm> lines) {
        sizeLineMapper.delete(new LambdaQueryWrapper<ProductionSizeLine>().eq(ProductionSizeLine::getProductionOrderId, order.getId()));
        BigDecimal total = BigDecimal.ZERO;
        int sort = 0;
        for (Forms.SizeLineForm lineForm : lines) {
            if (lineForm.sizeCode() == null || lineForm.dropLabel() == null || lineForm.qty() == null) {
                throw new BizException("型号、落差和件数都要填");
            }
            if (lineForm.serialFrom() != null && lineForm.serialTo() != null) {
                int count = lineForm.serialTo() - lineForm.serialFrom() + 1;
                if (lineForm.qty().intValue() != count) {
                    throw new BizException(lineForm.sizeCode() + " " + lineForm.dropLabel() + " 的件数要等于流水号个数");
                }
            }
            ProductionSizeLine line = new ProductionSizeLine();
            line.setProductionOrderId(order.getId());
            line.setSectionName(lineForm.sectionName());
            line.setSizeCode(lineForm.sizeCode().trim());
            line.setDropLabel(lineForm.dropLabel().trim());
            line.setSpecLabel(line.getSizeCode() + " " + line.getDropLabel());
            line.setSerialFrom(lineForm.serialFrom());
            line.setSerialTo(lineForm.serialTo());
            line.setQty(lineForm.qty());
            line.setSortNo(lineForm.sortNo() == null ? sort : lineForm.sortNo());
            sizeLineMapper.insert(line);
            total = total.add(lineForm.qty());
            sort++;
        }
        order.setPieceQty(total);
        orderMapper.updateById(order);
    }

    private void replaceSpecs(Long productionOrderId, List<Forms.SpecItemForm> items) {
        specItemMapper.delete(new LambdaQueryWrapper<ProductionSpecItem>().eq(ProductionSpecItem::getProductionOrderId, productionOrderId));
        int sort = 0;
        if (items == null) {
            return;
        }
        for (Forms.SpecItemForm itemForm : items) {
            ProductionSpecItem spec = new ProductionSpecItem();
            spec.setProductionOrderId(productionOrderId);
            spec.setSection(itemForm.section() == null ? "COMMON" : itemForm.section());
            spec.setItemCode(itemForm.itemCode());
            spec.setItemName(itemForm.itemName());
            spec.setItemValue(itemForm.itemValue());
            spec.setSortNo(itemForm.sortNo() == null ? sort : itemForm.sortNo());
            specItemMapper.insert(spec);
            sort++;
        }
    }

    private String nextNo() {
        List<ProductionOrder> rows = orderMapper.selectList(new LambdaQueryWrapper<ProductionOrder>().likeRight(ProductionOrder::getProductionNo, "NO."));
        int max = 0;
        for (ProductionOrder row : rows) {
            try {
                max = Math.max(max, Integer.parseInt(row.getProductionNo().substring(3)));
            } catch (NumberFormatException ignored) {
                // 手工编号跳过
            }
        }
        return "NO." + (max + 1);
    }

    private ProductionOrder must(Long id) {
        ProductionOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BizException("生产单不存在");
        }
        return order;
    }
}
