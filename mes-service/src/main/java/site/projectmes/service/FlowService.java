package site.projectmes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import site.projectmes.common.BizException;
import site.projectmes.common.Codes;
import site.projectmes.common.EmpHolder;
import site.projectmes.domain.Bom;
import site.projectmes.domain.BomItem;
import site.projectmes.domain.Capacity;
import site.projectmes.domain.CustomerOrder;
import site.projectmes.domain.CustomerOrderLine;
import site.projectmes.domain.CutTask;
import site.projectmes.domain.Employee;
import site.projectmes.domain.FabricHandbookLine;
import site.projectmes.domain.FgStock;
import site.projectmes.domain.FlowException;
import site.projectmes.domain.Inventory;
import site.projectmes.domain.Process;
import site.projectmes.domain.Product;
import site.projectmes.domain.ProductionConfirm;
import site.projectmes.domain.ProductionOrder;
import site.projectmes.domain.QcInspection;
import site.projectmes.domain.Rework;
import site.projectmes.domain.RfidBind;
import site.projectmes.domain.Serial;
import site.projectmes.domain.SerialOp;
import site.projectmes.domain.SerialRange;
import site.projectmes.domain.Shipment;
import site.projectmes.domain.TechPack;
import site.projectmes.domain.WashPrint;
import site.projectmes.flow.FlowGuard;
import site.projectmes.flow.FlowRules;
import site.projectmes.flow.RoleGate;
import site.projectmes.mapper.BomItemMapper;
import site.projectmes.mapper.BomMapper;
import site.projectmes.mapper.CapacityMapper;
import site.projectmes.mapper.CustomerOrderLineMapper;
import site.projectmes.mapper.CustomerOrderMapper;
import site.projectmes.mapper.CutTaskMapper;
import site.projectmes.mapper.EmployeeMapper;
import site.projectmes.mapper.FabricHandbookLineMapper;
import site.projectmes.mapper.FgStockMapper;
import site.projectmes.mapper.FlowExceptionMapper;
import site.projectmes.mapper.HandbookExportMapper;
import site.projectmes.mapper.InventoryMapper;
import site.projectmes.mapper.ProcessMapper;
import site.projectmes.mapper.ProductMapper;
import site.projectmes.mapper.ProductionConfirmMapper;
import site.projectmes.mapper.ProductionOrderMapper;
import site.projectmes.mapper.QcInspectionMapper;
import site.projectmes.mapper.ReworkMapper;
import site.projectmes.mapper.RfidBindMapper;
import site.projectmes.mapper.SerialMapper;
import site.projectmes.mapper.SerialOpMapper;
import site.projectmes.mapper.SerialRangeMapper;
import site.projectmes.mapper.ShipmentMapper;
import site.projectmes.mapper.TechPackMapper;
import site.projectmes.mapper.WashPrintMapper;
import site.projectmes.domain.HandbookExport;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
public class FlowService {
    private static final AtomicInteger SEQ = new AtomicInteger();
    private static final BigDecimal DEFAULT_DAILY = new BigDecimal("400");

    private final FlowRules rules;
    private final EmployeeMapper employeeMapper;
    private final CustomerOrderMapper orderMapper;
    private final CustomerOrderLineMapper lineMapper;
    private final ProductionOrderMapper productionMapper;
    private final ProductionConfirmMapper confirmMapper;
    private final ProductMapper productMapper;
    private final TechPackMapper techPackMapper;
    private final BomMapper bomMapper;
    private final BomItemMapper bomItemMapper;
    private final InventoryMapper inventoryMapper;
    private final FabricHandbookLineMapper handbookLineMapper;
    private final HandbookExportMapper exportMapper;
    private final CutTaskMapper cutTaskMapper;
    private final WashPrintMapper washPrintMapper;
    private final RfidBindMapper rfidMapper;
    private final SerialMapper serialMapper;
    private final SerialOpMapper serialOpMapper;
    private final SerialRangeMapper rangeMapper;
    private final ProcessMapper processMapper;
    private final QcInspectionMapper qcMapper;
    private final ReworkMapper reworkMapper;
    private final FgStockMapper fgStockMapper;
    private final ShipmentMapper shipmentMapper;
    private final FlowExceptionMapper exceptionMapper;
    private final CapacityMapper capacityMapper;

    public Map<String, Object> readiness(Long orderId) {
        CustomerOrder order = rules.mustOrder(orderId);
        Product product = productMapper.selectById(order.getProductId());
        List<String> missing = new ArrayList<>();
        if (product == null) {
            missing.add("产品");
        }
        List<CustomerOrderLine> lines = lineMapper.selectList(new LambdaQueryWrapper<CustomerOrderLine>().eq(CustomerOrderLine::getOrderId, orderId));
        if (lines.isEmpty() || lines.stream().anyMatch(line -> line.getQty() == null || line.getQty().signum() <= 0 || line.getSizeCode() == null)) {
            missing.add("数量或尺码");
        }
        if (order.getRequestExFactory() == null) {
            missing.add("交期");
        }
        if (lines.stream().allMatch(line -> line.getFabricId() == null)) {
            missing.add("面料");
        }
        if (product != null && !rules.bomReady(product.getId())) {
            missing.add("BOM");
        }
        if (product != null && !rules.techReady(product.getId())) {
            missing.add("技术资料包");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("orderNo", order.getOrderNo());
        data.put("flowStatus", order.getFlowStatus());
        data.put("missing", missing);
        data.put("ready", missing.isEmpty());
        return data;
    }

    @Transactional
    public Map<String, Object> fabricCheck(Long productionOrderId) {
        employee("跟单员");
        ProductionOrder order = mustProduction(productionOrderId);
        if (order.getFabricId() == null || order.getConsumption() == null || order.getPieceQty() == null || order.getPieceQty().signum() <= 0) {
            rules.open(order.getCustomerOrderId(), order.getId(), "FABRIC_SHORT", "跟单员", "面料或单耗还没维护，不能按交期开工");
            order.setFabricReady(0);
            productionMapper.updateById(order);
            return Map.of("ready", false, "need", BigDecimal.ZERO, "have", BigDecimal.ZERO);
        }
        BigDecimal need = meters(order);
        BigDecimal have = fabricOnHand(order);
        boolean ok = have.compareTo(need) >= 0;
        if (!ok) {
            rules.open(order.getCustomerOrderId(), order.getId(), "FABRIC_SHORT", "跟单员",
                    "面料需要 " + need + " 米，现有 " + have + " 米，不满足交期");
        }
        order.setFabricReady(ok ? 1 : 0);
        productionMapper.updateById(order);
        if (!ok) {
            return Map.of("ready", false, "need", need, "have", have);
        }
        CustomerOrder customerOrder = orderMapper.selectById(order.getCustomerOrderId());
        if ("DRAFT".equals(customerOrder.getFlowStatus())) {
            customerOrder.setFlowStatus("CONFIRMED");
            orderMapper.updateById(customerOrder);
        }
        return Map.of("ready", true, "need", need, "have", have);
    }

    @Transactional
    public CustomerOrder adjustDelivery(Long orderId, LocalDate date) {
        employee("跟单员");
        CustomerOrder order = rules.mustOrder(orderId);
        FlowException open = exceptionMapper.selectOne(new LambdaQueryWrapper<FlowException>()
                .eq(FlowException::getCustomerOrderId, orderId)
                .eq(FlowException::getExType, "FABRIC_SHORT")
                .eq(FlowException::getStatus, "OPEN")
                .last("LIMIT 1"));
        if (open == null) {
            throw new BizException("没有未关闭的面料交期异常，不能改交期");
        }
        order.setRequestExFactory(date);
        orderMapper.updateById(order);
        open.setStatus("CLOSED");
        open.setActionText("交期调整为 " + date);
        open.setHandledBy(EmpHolder.get());
        open.setHandledAt(LocalDateTime.now());
        exceptionMapper.updateById(open);
        return order;
    }

    @Transactional
    public ProductionConfirm confirm(Long productionOrderId, String role, String comment) {
        String actor = switch (role) {
            case "PURCHASE" -> "采购";
            case "PROCESS" -> "技术部";
            case "PRODUCTION" -> "组长";
            default -> throw new BizException("确认角色只能是采购、工艺或生产");
        };
        if ("PROCESS".equals(role)) {
            Employee employee = current();
            if (!"管理员".equals(employee.getRoleName()) && !"技术部".equals(employee.getRoleName()) && !"版师".equals(employee.getRoleName())) {
                throw new BizException("工艺确认需要技术部或版师");
            }
        } else {
            employee(actor);
        }
        mustProduction(productionOrderId);
        ProductionConfirm row = new ProductionConfirm();
        row.setProductionOrderId(productionOrderId);
        row.setConfirmRole(role);
        row.setEmpId(EmpHolder.get());
        row.setComment(comment);
        row.setConfirmedAt(LocalDateTime.now());
        confirmMapper.insert(row);
        return row;
    }

    public List<Map<String, Object>> purchaseNeed(Long productionOrderId) {
        employee("采购");
        ProductionOrder order = mustProduction(productionOrderId);
        if (!rules.bomReady(order.getProductId())) {
            try {
                FlowGuard.purchase(false);
            } catch (IllegalStateException ex) {
                throw new BizException(ex.getMessage());
            }
        }
        Bom bom = bomMapper.selectOne(new LambdaQueryWrapper<Bom>().eq(Bom::getProductId, order.getProductId()));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (BomItem item : bomItemMapper.selectList(new LambdaQueryWrapper<BomItem>().eq(BomItem::getBomId, bom.getId()).eq(BomItem::getIsPreferred, 1))) {
            if (item.getAccessoryId() == null) {
                continue;
            }
            BigDecimal stock = inventoryMapper.selectList(new LambdaQueryWrapper<Inventory>().eq(Inventory::getAccessoryId, item.getAccessoryId()))
                    .stream().map(Inventory::getQty).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal buy = FlowGuard.buyQty(item.getUsageQty(), order.getPieceQty(), stock);
            if (buy.signum() > 0) {
                rows.add(Map.of("materialCode", item.getMaterialCode(), "materialName", item.getMaterialName(), "buyQty", buy, "stock", stock, "accessoryId", item.getAccessoryId()));
            }
        }
        return rows;
    }

    public Map<String, Object> schedule(Long productionOrderId) {
        employee("组长");
        ProductionOrder order = mustProduction(productionOrderId);
        BigDecimal left = order.getPieceQty() == null ? BigDecimal.ZERO : order.getPieceQty();
        LocalDate cursor = LocalDate.now();
        LocalDate start = null;
        LocalDate end = null;
        while (left.signum() > 0 && cursor.isBefore(LocalDate.now().plusDays(120))) {
            if (cursor.getDayOfWeek() != DayOfWeek.SATURDAY && cursor.getDayOfWeek() != DayOfWeek.SUNDAY) {
                Capacity capacity = capacityMapper.selectOne(new LambdaQueryWrapper<Capacity>().eq(Capacity::getWorkDate, cursor));
                BigDecimal daily = capacity == null ? DEFAULT_DAILY : capacity.getDailyQty();
                if (start == null) {
                    start = cursor;
                }
                end = cursor;
                left = left.subtract(daily);
            }
            cursor = cursor.plusDays(1);
        }
        order.setProductionDate(start);
        order.setFlowStatus("PLANNING".equals(order.getFlowStatus()) || order.getFlowStatus() == null ? "PLANNING" : order.getFlowStatus());
        productionMapper.updateById(order);
        return Map.of("productionDate", String.valueOf(start), "planEnd", String.valueOf(end));
    }

    @Transactional
    public CutTask startCut(Long productionOrderId, String sizeCode, BigDecimal orderQty) {
        employee("组长");
        ProductionOrder order = mustProduction(productionOrderId);
        try {
            FlowGuard.startProduction(order.getFabricReady() != null && order.getFabricReady() == 1);
        } catch (IllegalStateException ex) {
            throw new BizException(ex.getMessage());
        }
        String marker = order.getProductionNo() + "-" + sizeCode;
        CutTask task = new CutTask();
        task.setTaskNo(no("CUT"));
        task.setProductionOrderId(order.getId());
        task.setMarkerName(marker);
        task.setSizeCode(sizeCode);
        task.setOrderQty(orderQty);
        task.setToleranceRate(FlowGuard.CUT_TOLERANCE);
        task.setStatus("DOING");
        task.setStartedAt(LocalDateTime.now());
        task.setCreatedBy(EmpHolder.get());
        cutTaskMapper.insert(task);
        return task;
    }

    @Transactional
    public Map<String, Object> finishCut(Long taskId, BigDecimal actualQty, String rackCode) {
        employee("组长");
        CutTask task = cutTaskMapper.selectById(taskId);
        if (task == null || !"DOING".equals(task.getStatus())) {
            throw new BizException("裁剪任务还没开始");
        }
        if (rackCode == null || rackCode.isBlank()) {
            throw new BizException("请填写裁片架");
        }
        ProductionOrder order = mustProduction(task.getProductionOrderId());
        boolean ok = FlowGuard.cutWithinTolerance(task.getOrderQty(), actualQty, task.getToleranceRate());
        if (!ok) {
            rules.open(order.getCustomerOrderId(), order.getId(), "CUT_VARIANCE", "跟单员",
                    "裁剪数量 " + actualQty + " 与订单 " + task.getOrderQty() + " 超出 3% 允许范围，需确认增裁或减裁");
        }
        task.setActualQty(actualQty);
        task.setRackCode(rackCode.trim());
        task.setFinishedAt(LocalDateTime.now());
        task.setStatus(ok ? "DONE" : "HOLD");
        cutTaskMapper.updateById(task);
        if (!ok) {
            return Map.of("accepted", false, "task", task);
        }
        order.setPieceQty(actualQty);
        order.setStatus("CUTTING");
        order.setFlowStatus("IN_PRODUCTION");
        productionMapper.updateById(order);
        if (order.getConsumption() != null && order.getHandbookId() != null && order.getFabricId() != null) {
            FabricHandbookLine line = handbookLineMapper.selectOne(new LambdaQueryWrapper<FabricHandbookLine>()
                    .eq(FabricHandbookLine::getHandbookId, order.getHandbookId())
                    .eq(FabricHandbookLine::getFabricId, order.getFabricId()));
            if (line != null) {
                BigDecimal delta = order.getConsumption().multiply(actualQty.subtract(task.getOrderQty()));
                line.setQty(line.getQty().add(delta));
                handbookLineMapper.updateById(line);
            }
        }
        return Map.of("accepted", true, "task", task, "marker", task.getMarkerName());
    }

    @Transactional
    public WashPrint printLabel(Long productionOrderId, String version) {
        employee("组长");
        ProductionOrder order = mustProduction(productionOrderId);
        BigDecimal qty = cutTaskMapper.selectList(new LambdaQueryWrapper<CutTask>().eq(CutTask::getProductionOrderId, productionOrderId).eq(CutTask::getStatus, "DONE"))
                .stream().map(CutTask::getActualQty).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (qty.signum() <= 0) {
            throw new BizException("还没有实际裁剪数量，不能打印水洗唛");
        }
        WashPrint row = new WashPrint();
        row.setPrintNo(no("WP"));
        row.setProductionOrderId(order.getId());
        row.setProductId(order.getProductId());
        row.setPrintVersion(version);
        row.setQty(qty);
        row.setPrintedBy(EmpHolder.get());
        row.setPrintedAt(LocalDateTime.now());
        row.setSentLine(1);
        washPrintMapper.insert(row);
        return row;
    }

    @Transactional
    public RfidBind bindRfid(String tagCode, String serialCode) {
        Employee employee = current();
        if (!"管理员".equals(employee.getRoleName()) && !"仓库管理员".equals(employee.getRoleName()) && !"组长".equals(employee.getRoleName())) {
            throw new BizException("绑定 RFID 需要仓库或缝制/裁剪组长");
        }
        Serial serial = serialMapper.selectOne(new LambdaQueryWrapper<Serial>().eq(Serial::getSerialCode, Codes.normalizeSerial(serialCode)));
        if (serial == null) {
            throw new BizException("流水号不存在");
        }
        boolean tagUsed = rfidMapper.selectCount(new LambdaQueryWrapper<RfidBind>().eq(RfidBind::getTagCode, tagCode)) > 0;
        boolean serialUsed = rfidMapper.selectCount(new LambdaQueryWrapper<RfidBind>().eq(RfidBind::getSerialId, serial.getId())) > 0;
        try {
            FlowGuard.bindRfid(tagUsed, serialUsed);
        } catch (IllegalStateException ex) {
            throw new BizException(ex.getMessage());
        }
        RfidBind row = new RfidBind();
        row.setTagCode(tagCode.trim());
        row.setSerialId(serial.getId());
        row.setCustomerOrderId(serial.getCustomerOrderId());
        row.setProductionOrderId(serial.getProductionOrderId());
        row.setProductId(serial.getProductId());
        row.setSizeCode(serial.getSizeCode());
        row.setDropLabel(serial.getDropLabel());
        row.setBoundBy(employee.getId());
        row.setBoundAt(LocalDateTime.now());
        rfidMapper.insert(row);
        return row;
    }

    @Transactional
    public SerialOp operate(String serialCode, String processCode, String action, Boolean needPress, String remark) {
        employee("组长");
        Serial serial = serialMapper.selectOne(new LambdaQueryWrapper<Serial>().eq(Serial::getSerialCode, Codes.normalizeSerial(serialCode)));
        Process process = processMapper.selectOne(new LambdaQueryWrapper<Process>().eq(Process::getProcessCode, processCode));
        if (serial == null || process == null) {
            throw new BizException("流水号或工序不存在");
        }
        if ("EXCEPTION".equals(action)) {
            rules.open(serial.getCustomerOrderId(), serial.getProductionOrderId(), "PROCESS", "组长",
                    serial.getSerialCode() + " 在 " + process.getProcessName() + " 异常");
        }
        if ("START".equals(action)) {
            try {
                FlowGuard.nextControl(previousFinished(serial, process));
            } catch (IllegalStateException ex) {
                throw new BizException(ex.getMessage());
            }
            if ("IRON".equals(processCode)) {
                if (needPress == null) {
                    throw new BizException("请选择是否需要压机");
                }
                ProductionOrder order = mustProduction(serial.getProductionOrderId());
                order.setNeedPress(needPress ? 1 : 0);
                productionMapper.updateById(order);
                remark = (needPress ? "需要压机" : "跳过压机") + (remark == null ? "" : " " + remark);
            }
        }
        SerialOp op = new SerialOp();
        op.setSerialId(serial.getId());
        op.setProcessId(process.getId());
        op.setAction(action);
        op.setEmpId(EmpHolder.get());
        op.setRemark(remark);
        op.setOperatedAt(LocalDateTime.now());
        serialOpMapper.insert(op);
        serial.setFlowStatus(switch (action) {
            case "PAUSE" -> "PAUSED";
            case "EXCEPTION" -> "EXCEPTION";
            case "REWORK" -> "REWORK";
            case "FINISH" -> "IN_PROCESS";
            default -> "IN_PROCESS";
        });
        serial.setCurrentProcessId(process.getId());
        serialMapper.updateById(serial);
        return op;
    }

    @Transactional
    public FgStock inbound(Long productionOrderId, Long warehouseId, String location, BigDecimal qty) {
        employee("仓库管理员");
        ProductionOrder order = mustProduction(productionOrderId);
        CustomerOrder customerOrder = orderMapper.selectById(order.getCustomerOrderId());
        boolean passed = passedQty(order.getId(), "FG_FINAL").compareTo(order.getPieceQty()) >= 0;
        long serials = serialMapper.selectCount(new LambdaQueryWrapper<Serial>().eq(Serial::getProductionOrderId, order.getId()));
        long tags = rfidMapper.selectCount(new LambdaQueryWrapper<RfidBind>().eq(RfidBind::getProductionOrderId, order.getId()));
        boolean identity = qty.compareTo(order.getPieceQty()) == 0 && tags == serials && serials > 0;
        boolean third = customerOrder.getRequireThirdQc() == null || customerOrder.getRequireThirdQc() == 0
                || passedQty(order.getId(), "THIRD_PARTY").compareTo(order.getPieceQty()) >= 0;
        try {
            FlowGuard.inbound(passed, identity, third);
        } catch (IllegalStateException ex) {
            throw new BizException(ex.getMessage());
        }
        FgStock stock = new FgStock();
        stock.setStockNo(no("FG"));
        stock.setProductionOrderId(order.getId());
        stock.setCustomerOrderId(order.getCustomerOrderId());
        stock.setProductId(order.getProductId());
        stock.setSizeCode(order.getFabricColor() == null ? "-" : order.getFabricColor());
        List<Serial> first = serialMapper.selectList(new LambdaQueryWrapper<Serial>().eq(Serial::getProductionOrderId, order.getId()).last("LIMIT 1"));
        if (!first.isEmpty()) {
            stock.setSizeCode(first.get(0).getSizeCode());
        }
        stock.setWarehouseId(warehouseId);
        stock.setLocation(location);
        stock.setQty(qty);
        stock.setOperatorId(EmpHolder.get());
        stock.setStockedAt(LocalDateTime.now());
        fgStockMapper.insert(stock);
        order.setFlowStatus("STOCKED");
        order.setStatus("DONE");
        productionMapper.updateById(order);
        customerOrder.setFlowStatus("STOCKED");
        orderMapper.updateById(customerOrder);
        return stock;
    }

    @Transactional
    public Shipment ship(Long productionOrderId, BigDecimal qty) {
        employee("仓库管理员");
        ProductionOrder order = mustProduction(productionOrderId);
        CustomerOrder customerOrder = orderMapper.selectById(order.getCustomerOrderId());
        if (customerOrder.getRequestExFactory() != null && LocalDate.now().isBefore(customerOrder.getRequestExFactory())) {
            throw new BizException("还没到客户要求的发货日期");
        }
        BigDecimal stocked = fgStockMapper.selectList(new LambdaQueryWrapper<FgStock>().eq(FgStock::getProductionOrderId, order.getId()))
                .stream().map(FgStock::getQty).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal shipped = shipmentMapper.selectList(new LambdaQueryWrapper<Shipment>().eq(Shipment::getProductionOrderId, order.getId()))
                .stream().map(Shipment::getQty).reduce(BigDecimal.ZERO, BigDecimal::add);
        try {
            FlowGuard.ship(qty, stocked, shipped);
        } catch (IllegalStateException ex) {
            throw new BizException(ex.getMessage());
        }
        Shipment row = new Shipment();
        row.setShipNo(no("SH"));
        row.setCustomerOrderId(customerOrder.getId());
        row.setProductionOrderId(order.getId());
        row.setQty(qty);
        row.setShipDate(LocalDate.now());
        row.setOperatorId(EmpHolder.get());
        shipmentMapper.insert(row);
        customerOrder.setShippedQty(shipped.add(qty));
        customerOrder.setActualExFactory(LocalDate.now());
        customerOrder.setFlowStatus(customerOrder.getShippedQty().compareTo(stocked) >= 0 ? "SHIPPED" : "WAIT_SHIP");
        orderMapper.updateById(customerOrder);
        order.setFlowStatus(customerOrder.getFlowStatus());
        productionMapper.updateById(order);
        return row;
    }

    @Transactional
    public CustomerOrder close(Long orderId) {
        employee("跟单员");
        CustomerOrder order = rules.mustOrder(orderId);
        Long open = reworkMapper.selectCount(new LambdaQueryWrapper<Rework>().eq(Rework::getCustomerOrderId, orderId).in(Rework::getStatus, "OPEN", "DOING"));
        try {
            FlowGuard.closeOrder(open != null && open > 0);
        } catch (IllegalStateException ex) {
            throw new BizException(ex.getMessage());
        }
        order.setFlowStatus("CLOSED");
        orderMapper.updateById(order);
        return order;
    }

    public Map<String, Object> trace(String serialCode, String productionNo) {
        Serial serial = serialCode == null ? null : serialMapper.selectOne(new LambdaQueryWrapper<Serial>().eq(Serial::getSerialCode, Codes.normalizeSerial(serialCode)));
        ProductionOrder order = serial != null
                ? productionMapper.selectById(serial.getProductionOrderId())
                : productionMapper.selectOne(new LambdaQueryWrapper<ProductionOrder>().eq(ProductionOrder::getProductionNo, productionNo));
        if (order == null) {
            throw new BizException("找不到可追溯的生产单");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("customerOrder", orderMapper.selectById(order.getCustomerOrderId()));
        data.put("production", order);
        data.put("product", productMapper.selectById(order.getProductId()));
        data.put("techPack", techPackMapper.selectOne(new LambdaQueryWrapper<TechPack>().eq(TechPack::getProductId, order.getProductId())));
        data.put("serials", serialMapper.selectList(new LambdaQueryWrapper<Serial>().eq(Serial::getProductionOrderId, order.getId())));
        data.put("rfid", rfidMapper.selectList(new LambdaQueryWrapper<RfidBind>().eq(RfidBind::getProductionOrderId, order.getId())));
        data.put("qc", qcMapper.selectList(new LambdaQueryWrapper<QcInspection>().eq(QcInspection::getProductionOrderId, order.getId())));
        data.put("rework", reworkMapper.selectList(new LambdaQueryWrapper<Rework>().eq(Rework::getProductionOrderId, order.getId())));
        data.put("exceptions", exceptionMapper.selectList(new LambdaQueryWrapper<FlowException>().eq(FlowException::getProductionOrderId, order.getId())));
        if (serial != null) {
            data.put("operations", serialOpMapper.selectList(new LambdaQueryWrapper<SerialOp>().eq(SerialOp::getSerialId, serial.getId())));
        }
        return data;
    }

    public List<FlowException> exceptions() {
        return exceptionMapper.selectList(new LambdaQueryWrapper<FlowException>().orderByDesc(FlowException::getId));
    }

    private boolean previousFinished(Serial serial, Process process) {
        List<Process> gates = processMapper.selectList(new LambdaQueryWrapper<Process>().eq(Process::getIsControlPoint, 1).eq(Process::getIsActive, 1).orderByAsc(Process::getSortNo));
        Process previous = null;
        for (Process gate : gates) {
            if (gate.getId().equals(process.getId())) {
                break;
            }
            previous = gate;
        }
        if (previous == null) {
            return true;
        }
        Long finished = serialOpMapper.selectCount(new LambdaQueryWrapper<SerialOp>()
                .eq(SerialOp::getSerialId, serial.getId()).eq(SerialOp::getProcessId, previous.getId()).eq(SerialOp::getAction, "FINISH"));
        if (finished != null && finished > 0) {
            return true;
        }
        Process prev = previous;
        return rangeMapper.selectList(new LambdaQueryWrapper<SerialRange>().eq(SerialRange::getProductionOrderId, serial.getProductionOrderId()).eq(SerialRange::getProcessId, prev.getId()))
                .stream().anyMatch(range -> range.getReleased() != null && range.getReleased() == 1
                        && serial.getSerialSeq() >= range.getSerialFrom() && serial.getSerialSeq() <= range.getSerialTo());
    }

    private BigDecimal passedQty(Long productionOrderId, String type) {
        return qcMapper.selectList(new LambdaQueryWrapper<QcInspection>()
                        .eq(QcInspection::getProductionOrderId, productionOrderId)
                        .eq(QcInspection::getQcType, type)
                        .eq(QcInspection::getQcResult, "PASS"))
                .stream().map(QcInspection::getQty).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal meters(ProductionOrder order) {
        if (order.getConsumption() == null || order.getPieceQty() == null) {
            return BigDecimal.ZERO;
        }
        return order.getConsumption().multiply(order.getPieceQty());
    }

    private BigDecimal fabricOnHand(ProductionOrder order) {
        if (order.getFabricId() == null) {
            return BigDecimal.ZERO;
        }
        if (order.getHandbookId() != null) {
            return handbookLineMapper.selectList(new LambdaQueryWrapper<FabricHandbookLine>()
                            .eq(FabricHandbookLine::getHandbookId, order.getHandbookId())
                            .eq(FabricHandbookLine::getFabricId, order.getFabricId()))
                    .stream().map(line -> {
                        BigDecimal used = exportMapper.selectList(new LambdaQueryWrapper<HandbookExport>().eq(HandbookExport::getHandbookLineId, line.getId()))
                                .stream().map(HandbookExport::getQty).reduce(BigDecimal.ZERO, BigDecimal::add);
                        return line.getQty().subtract(used);
                    }).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        return inventoryMapper.selectList(new LambdaQueryWrapper<Inventory>().eq(Inventory::getFabricId, order.getFabricId()))
                .stream().map(Inventory::getQty).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private ProductionOrder mustProduction(Long id) {
        ProductionOrder order = productionMapper.selectById(id);
        if (order == null) {
            throw new BizException("生产单不存在");
        }
        return order;
    }

    private Employee current() {
        Employee employee = EmpHolder.get() == null ? null : employeeMapper.selectById(EmpHolder.get());
        if (employee == null) {
            throw new BizException("请先选择员工");
        }
        return employee;
    }

    private void employee(String role) {
        RoleGate.allow(current(), role);
    }

    private static String no(String prefix) {
        return prefix + DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now()) + SEQ.incrementAndGet();
    }
}
