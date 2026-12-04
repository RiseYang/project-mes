package site.projectmes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import site.projectmes.common.BizException;
import site.projectmes.common.EmpHolder;
import site.projectmes.domain.Accessory;
import site.projectmes.domain.BomItem;
import site.projectmes.domain.BomSubstituteLog;
import site.projectmes.domain.Fabric;
import site.projectmes.domain.FabricHandbook;
import site.projectmes.domain.FabricHandbookLine;
import site.projectmes.domain.HandbookExport;
import site.projectmes.domain.Inventory;
import site.projectmes.domain.ProductionOrder;
import site.projectmes.domain.PurchaseLine;
import site.projectmes.domain.PurchaseOrder;
import site.projectmes.domain.StockIn;
import site.projectmes.domain.StockInLine;
import site.projectmes.domain.StockOut;
import site.projectmes.domain.StockOutLine;
import site.projectmes.domain.Warehouse;
import site.projectmes.dto.Forms;
import site.projectmes.mapper.AccessoryMapper;
import site.projectmes.mapper.BomItemMapper;
import site.projectmes.mapper.BomSubstituteLogMapper;
import site.projectmes.mapper.FabricHandbookLineMapper;
import site.projectmes.mapper.FabricHandbookMapper;
import site.projectmes.mapper.FabricMapper;
import site.projectmes.mapper.HandbookExportMapper;
import site.projectmes.mapper.InventoryMapper;
import site.projectmes.mapper.ProductionOrderMapper;
import site.projectmes.mapper.PurchaseLineMapper;
import site.projectmes.mapper.PurchaseOrderMapper;
import site.projectmes.mapper.StockInLineMapper;
import site.projectmes.mapper.StockInMapper;
import site.projectmes.mapper.StockOutLineMapper;
import site.projectmes.mapper.StockOutMapper;
import site.projectmes.mapper.ViewMapper;
import site.projectmes.mapper.WarehouseMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
public class WarehouseService {
    private final FabricHandbookMapper handbookMapper;
    private final FabricHandbookLineMapper handbookLineMapper;
    private final HandbookExportMapper exportMapper;
    private final FabricMapper fabricMapper;
    private final AccessoryMapper accessoryMapper;
    private final WarehouseMapper warehouseMapper;
    private final InventoryMapper inventoryMapper;
    private final StockInMapper stockInMapper;
    private final StockInLineMapper stockInLineMapper;
    private final StockOutMapper stockOutMapper;
    private final StockOutLineMapper stockOutLineMapper;
    private final ProductionOrderMapper productionOrderMapper;
    private final BomItemMapper bomItemMapper;
    private final BomSubstituteLogMapper substituteLogMapper;
    private final PurchaseOrderMapper purchaseOrderMapper;
    private final PurchaseLineMapper purchaseLineMapper;
    private final ViewMapper viewMapper;
    private final MesEvents events;
    private final AtomicInteger sequence = new AtomicInteger();

    public List<Map<String, Object>> balance() {
        return viewMapper.handbookBalance();
    }

    public List<Inventory> inventory() {
        return inventoryMapper.selectList(new LambdaQueryWrapper<Inventory>().orderByDesc(Inventory::getId));
    }

    @Transactional
    public FabricHandbook receiveHandbook(Forms.HandbookForm form) {
        if (form.handbookNo() == null || form.lines() == null || form.lines().isEmpty()) {
            throw new BizException("请填写手册号和入库米数");
        }
        FabricHandbook handbook = handbookMapper.selectOne(new LambdaQueryWrapper<FabricHandbook>().eq(FabricHandbook::getHandbookNo, form.handbookNo().trim()));
        if (handbook == null) {
            handbook = new FabricHandbook();
            handbook.setHandbookNo(form.handbookNo().trim());
            handbook.setCustomerId(form.customerId());
            handbook.setReceivedDate(form.receivedDate() == null ? LocalDate.now() : form.receivedDate());
            handbook.setRemark(form.remark());
            handbookMapper.insert(handbook);
        }
        Warehouse warehouse = fabricWarehouse();
        StockIn stockIn = new StockIn();
        stockIn.setStockInNo(doc("IN"));
        stockIn.setWarehouseId(warehouse.getId());
        stockIn.setHandbookId(handbook.getId());
        stockIn.setInDate(form.receivedDate() == null ? LocalDate.now() : form.receivedDate());
        stockIn.setOperatorId(EmpHolder.get());
        stockIn.setRemark(form.remark());
        stockInMapper.insert(stockIn);
        for (Forms.HandbookLineForm lineForm : form.lines()) {
            if (lineForm.qty() == null || lineForm.qty().signum() <= 0) {
                throw new BizException("入库米数要大于 0");
            }
            Fabric fabric = resolveFabric(lineForm.fabricId(), lineForm.fabricCode());
            FabricHandbookLine line = handbookLineMapper.selectOne(new LambdaQueryWrapper<FabricHandbookLine>()
                    .eq(FabricHandbookLine::getHandbookId, handbook.getId())
                    .eq(FabricHandbookLine::getFabricId, fabric.getId()));
            if (line == null) {
                line = new FabricHandbookLine();
                line.setHandbookId(handbook.getId());
                line.setFabricId(fabric.getId());
                line.setQty(lineForm.qty());
                line.setUnit("米");
                line.setRemark(lineForm.remark());
                handbookLineMapper.insert(line);
            } else {
                line.setQty(line.getQty().add(lineForm.qty()));
                handbookLineMapper.updateById(line);
            }
            BigDecimal balance = addStock(warehouse.getId(), null, fabric, lineForm.qty(), "", fabric.getFabricName(), null, fabric.getUnit());
            StockInLine inLine = new StockInLine();
            inLine.setStockInId(stockIn.getId());
            inLine.setFabricId(fabric.getId());
            inLine.setMaterialCode(fabric.getFabricCode());
            inLine.setMaterialName(fabric.getFabricName());
            inLine.setUnit(fabric.getUnit());
            inLine.setQty(lineForm.qty());
            inLine.setBalanceQty(balance);
            inLine.setLocation("");
            stockInLineMapper.insert(inLine);
        }
        return handbook;
    }

    @Transactional
    public HandbookExport export(Forms.ExportForm form) {
        if (form.qty() == null || form.qty().signum() <= 0) {
            throw new BizException("报关扣减米数要大于 0");
        }
        FabricHandbook handbook = handbookMapper.selectOne(new LambdaQueryWrapper<FabricHandbook>().eq(FabricHandbook::getHandbookNo, form.handbookNo()));
        Fabric fabric = fabricMapper.selectOne(new LambdaQueryWrapper<Fabric>().eq(Fabric::getFabricCode, form.fabricCode()));
        if (handbook == null || fabric == null) {
            throw new BizException("手册或面料不存在");
        }
        FabricHandbookLine line = handbookLineMapper.selectOne(new LambdaQueryWrapper<FabricHandbookLine>()
                .eq(FabricHandbookLine::getHandbookId, handbook.getId())
                .eq(FabricHandbookLine::getFabricId, fabric.getId()));
        if (line == null) {
            throw new BizException("这本手册里没有这个面料号");
        }
        BigDecimal used = exportMapper.selectList(new LambdaQueryWrapper<HandbookExport>().eq(HandbookExport::getHandbookLineId, line.getId()))
                .stream().map(HandbookExport::getQty).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (line.getQty().subtract(used).compareTo(form.qty()) < 0) {
            throw new BizException("手册结余不够，当前还剩 " + line.getQty().subtract(used).stripTrailingZeros().toPlainString() + " 米");
        }
        HandbookExport row = new HandbookExport();
        row.setHandbookLineId(line.getId());
        row.setCustomerOrderId(form.customerOrderId());
        row.setProductionOrderId(form.productionOrderId());
        row.setQty(form.qty());
        row.setExportDate(form.exportDate() == null ? LocalDate.now() : form.exportDate());
        row.setRemark(form.remark());
        exportMapper.insert(row);
        return row;
    }

    @Transactional
    public StockIn stockIn(Forms.StockInForm form) {
        if (form.warehouseId() == null || form.lines() == null || form.lines().isEmpty()) {
            throw new BizException("请选择仓库和入库明细");
        }
        StockIn stockIn = new StockIn();
        stockIn.setStockInNo(doc("IN"));
        stockIn.setPurchaseId(form.purchaseId());
        stockIn.setWarehouseId(form.warehouseId());
        stockIn.setHandbookId(form.handbookId());
        stockIn.setInDate(form.inDate() == null ? LocalDate.now() : form.inDate());
        stockIn.setOperatorId(EmpHolder.get());
        stockIn.setRemark(form.remark());
        stockInMapper.insert(stockIn);
        for (Forms.StockLineForm lineForm : form.lines()) {
            Material material = material(lineForm.accessoryId(), lineForm.fabricId());
            String location = location(lineForm.location());
            BigDecimal balance = addStock(form.warehouseId(), material.accessory, material.fabric, lineForm.qty(), location, material.name, material.spec, material.unit);
            StockInLine line = new StockInLine();
            line.setStockInId(stockIn.getId());
            line.setAccessoryId(lineForm.accessoryId());
            line.setFabricId(lineForm.fabricId());
            line.setMaterialCode(material.code);
            line.setMaterialName(material.name);
            line.setSpec(material.spec);
            line.setUnit(material.unit);
            line.setQty(lineForm.qty());
            line.setBalanceQty(balance);
            line.setLocation(location);
            line.setRemark(lineForm.remark());
            stockInLineMapper.insert(line);
            alert(material.accessory);
        }
        return stockIn;
    }

    @Transactional
    public StockOut stockOut(Forms.StockOutForm form) {
        if (form.warehouseId() == null || form.issueRoute() == null || form.lines() == null || form.lines().isEmpty()) {
            throw new BizException("请选择仓库、发料方式和明细");
        }
        StockOut stockOut = openOut(form.warehouseId(), form.productionOrderId(), form.handbookId(), form.outDate(), form.issueRoute(), form.remark());
        for (Forms.StockLineForm lineForm : form.lines()) {
            writeOutLine(stockOut, form.issueRoute(), lineForm.accessoryId(), lineForm.fabricId(), lineForm.qty(), lineForm.location(), lineForm.remark());
        }
        return stockOut;
    }

    @Transactional
    public StockOut issueBom(Forms.BomIssueForm form) {
        ProductionOrder order = productionOrderMapper.selectById(form.productionOrderId());
        if (order == null || order.getBomId() == null) {
            throw new BizException("生产单还没有 BOM");
        }
        if (order.getPieceQty() == null || order.getPieceQty().signum() <= 0) {
            throw new BizException("生产单件数还是 0，不能按 BOM 发料");
        }
        List<BomItem> items = bomItemMapper.selectList(new LambdaQueryWrapper<BomItem>().eq(BomItem::getBomId, order.getBomId()).eq(BomItem::getIsPreferred, 1));
        Map<Long, BomItem> chosen = new HashMap<>();
        for (BomItem item : items) {
            chosen.put(item.getId(), item);
        }
        List<BomSubstituteLog> logs = substituteLogMapper.selectList(new LambdaQueryWrapper<BomSubstituteLog>().eq(BomSubstituteLog::getProductionOrderId, order.getId()));
        for (BomSubstituteLog log : logs) {
            chosen.remove(log.getBomItemId());
            chosen.put(log.getAltItemId(), bomItemMapper.selectById(log.getAltItemId()));
        }
        StockOut stockOut = openOut(form.warehouseId(), order.getId(), order.getHandbookId(), LocalDate.now(), form.issueRoute(), "按 BOM 发料");
        boolean any = false;
        for (BomItem item : chosen.values()) {
            if (item == null || !matchRoute(item, form.issueRoute())) {
                continue;
            }
            writeOutLine(stockOut, form.issueRoute(), item.getAccessoryId(), item.getFabricId(), item.getUsageQty().multiply(order.getPieceQty()), "", null);
            any = true;
        }
        if (!any) {
            throw new BizException("这张 BOM 里没有符合该发料方式的物料");
        }
        return stockOut;
    }

    @Transactional
    public PurchaseOrder purchase(Long supplierId, Long customerOrderId, String remark, List<Forms.StockLineForm> lines) {
        if (supplierId == null || lines == null || lines.isEmpty()) {
            throw new BizException("请选择供应商和采购明细");
        }
        PurchaseOrder order = new PurchaseOrder();
        order.setPurchaseNo(doc("PO"));
        order.setSupplierId(supplierId);
        order.setCustomerOrderId(customerOrderId);
        order.setOrderDate(LocalDate.now());
        order.setStatus("ORDERED");
        order.setBuyerId(EmpHolder.get());
        order.setRemark(remark);
        purchaseOrderMapper.insert(order);
        for (Forms.StockLineForm lineForm : lines) {
            Material material = material(lineForm.accessoryId(), lineForm.fabricId());
            PurchaseLine line = new PurchaseLine();
            line.setPurchaseId(order.getId());
            line.setAccessoryId(lineForm.accessoryId());
            line.setFabricId(lineForm.fabricId());
            line.setMaterialCode(material.code);
            line.setMaterialName(material.name);
            line.setSpec(material.spec);
            line.setUnit(material.unit);
            line.setQty(lineForm.qty());
            line.setRemark(lineForm.remark());
            purchaseLineMapper.insert(line);
        }
        return order;
    }

    private boolean matchRoute(BomItem item, String route) {
        if ("FABRIC".equals(route)) {
            return item.getFabricId() != null;
        }
        if (item.getAccessoryId() == null) {
            return false;
        }
        Accessory accessory = accessoryMapper.selectById(item.getAccessoryId());
        if ("CUTTING_ROOM".equals(route)) {
            return "FABRIC_LIKE".equals(accessory.getAccessoryClass());
        }
        if ("ACCESSORY_WH".equals(route)) {
            return "OTHER".equals(accessory.getAccessoryClass());
        }
        return false;
    }

    private void writeOutLine(StockOut stockOut, String route, Long accessoryId, Long fabricId, BigDecimal qty, String location, String remark) {
        Material material = material(accessoryId, fabricId);
        checkRoute(material, route);
        String loc = location(location);
        BigDecimal balance = addStock(stockOut.getWarehouseId(), material.accessory, material.fabric, qty.negate(), loc, material.name, material.spec, material.unit);
        StockOutLine line = new StockOutLine();
        line.setStockOutId(stockOut.getId());
        line.setAccessoryId(accessoryId);
        line.setFabricId(fabricId);
        line.setMaterialCode(material.code);
        line.setMaterialName(material.name);
        line.setSpec(material.spec);
        line.setUnit(material.unit);
        line.setQty(qty);
        line.setBalanceQty(balance);
        line.setRemark(remark);
        stockOutLineMapper.insert(line);
        alert(material.accessory);
    }

    private void checkRoute(Material material, String route) {
        if (material.fabric != null && !"FABRIC".equals(route)) {
            throw new BizException("面料出库要走面料发料");
        }
        if (material.accessory != null && "FABRIC_LIKE".equals(material.accessory.getAccessoryClass()) && !"CUTTING_ROOM".equals(route)) {
            throw new BizException(material.name + " 是布料类辅料，要由裁剪房发料");
        }
        if (material.accessory != null && "OTHER".equals(material.accessory.getAccessoryClass()) && !"ACCESSORY_WH".equals(route)) {
            throw new BizException(material.name + " 按 BOM 从辅料仓领");
        }
    }

    private StockOut openOut(Long warehouseId, Long productionOrderId, Long handbookId, LocalDate date, String route, String remark) {
        StockOut stockOut = new StockOut();
        stockOut.setStockOutNo(doc("OUT"));
        stockOut.setWarehouseId(warehouseId);
        stockOut.setProductionOrderId(productionOrderId);
        stockOut.setHandbookId(handbookId);
        stockOut.setOutDate(date == null ? LocalDate.now() : date);
        stockOut.setPickerId(EmpHolder.get());
        stockOut.setIssueRoute(route);
        stockOut.setRemark(remark);
        stockOutMapper.insert(stockOut);
        return stockOut;
    }

    private BigDecimal addStock(Long warehouseId, Accessory accessory, Fabric fabric, BigDecimal delta, String location, String name, String spec, String unit) {
        LambdaQueryWrapper<Inventory> query = new LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getWarehouseId, warehouseId)
                .eq(Inventory::getLocation, location)
                .last("FOR UPDATE");
        if (accessory != null) {
            query.eq(Inventory::getAccessoryId, accessory.getId());
        } else {
            query.eq(Inventory::getFabricId, fabric.getId());
        }
        Inventory inventory = inventoryMapper.selectOne(query);
        if (inventory == null) {
            if (delta.signum() < 0) {
                throw new BizException(name + " 没有库存");
            }
            inventory = new Inventory();
            inventory.setStockCode(doc("STK"));
            inventory.setWarehouseId(warehouseId);
            inventory.setLocation(location);
            inventory.setAccessoryId(accessory == null ? null : accessory.getId());
            inventory.setFabricId(fabric == null ? null : fabric.getId());
            inventory.setMaterialName(name);
            inventory.setSpec(spec);
            inventory.setUnit(unit);
            inventory.setQty(delta);
            inventoryMapper.insert(inventory);
            return delta;
        }
        BigDecimal next = inventory.getQty().add(delta);
        if (next.signum() < 0) {
            throw new BizException(name + " 库存不足，当前 " + inventory.getQty().stripTrailingZeros().toPlainString());
        }
        inventory.setQty(next);
        inventoryMapper.updateById(inventory);
        return next;
    }

    private void alert(Accessory accessory) {
        if (accessory == null || accessory.getAlertQty() == null || accessory.getAlertQty().signum() <= 0) {
            return;
        }
        BigDecimal qty = inventoryMapper.selectList(new LambdaQueryWrapper<Inventory>().eq(Inventory::getAccessoryId, accessory.getId()))
                .stream().map(Inventory::getQty).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (qty.compareTo(accessory.getAlertQty()) < 0) {
            events.publish("stock.alert", Map.of(
                    "accessoryCode", accessory.getAccessoryCode(),
                    "accessoryName", accessory.getAccessoryName(),
                    "qty", qty,
                    "alertQty", accessory.getAlertQty(),
                    "blankWashLabel", accessory.getIsBlankWashLabel()
            ));
        }
    }

    private Material material(Long accessoryId, Long fabricId) {
        if (accessoryId != null) {
            Accessory accessory = accessoryMapper.selectById(accessoryId);
            if (accessory == null) {
                throw new BizException("辅料不存在");
            }
            return new Material(accessory, null, accessory.getAccessoryCode(), accessory.getAccessoryName(), accessory.getSpec(), accessory.getUnit());
        }
        if (fabricId != null) {
            Fabric fabric = fabricMapper.selectById(fabricId);
            if (fabric == null) {
                throw new BizException("面料不存在");
            }
            return new Material(null, fabric, fabric.getFabricCode(), fabric.getFabricName(), null, fabric.getUnit());
        }
        throw new BizException("请指定辅料或面料");
    }

    private Fabric resolveFabric(Long id, String code) {
        Fabric fabric = id != null ? fabricMapper.selectById(id) : fabricMapper.selectOne(new LambdaQueryWrapper<Fabric>().eq(Fabric::getFabricCode, code));
        if (fabric == null) {
            throw new BizException("面料不存在");
        }
        return fabric;
    }

    private Warehouse fabricWarehouse() {
        Warehouse warehouse = warehouseMapper.selectOne(new LambdaQueryWrapper<Warehouse>().eq(Warehouse::getWhType, "FABRIC").last("LIMIT 1"));
        if (warehouse == null) {
            throw new BizException("还没有面料仓库");
        }
        return warehouse;
    }

    private static String location(String location) {
        return location == null ? "" : location.trim();
    }

    private String doc(String prefix) {
        return prefix + DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now()) + sequence.incrementAndGet();
    }

    private record Material(Accessory accessory, Fabric fabric, String code, String name, String spec, String unit) {
    }
}
