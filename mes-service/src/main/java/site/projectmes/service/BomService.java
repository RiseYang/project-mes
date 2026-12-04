package site.projectmes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import site.projectmes.common.BizException;
import site.projectmes.common.EmpHolder;
import site.projectmes.domain.Accessory;
import site.projectmes.domain.Bom;
import site.projectmes.domain.BomItem;
import site.projectmes.domain.BomSubstituteLog;
import site.projectmes.domain.Fabric;
import site.projectmes.domain.Inventory;
import site.projectmes.domain.Product;
import site.projectmes.domain.ProductionOrder;
import site.projectmes.domain.ProductionSpecItem;
import site.projectmes.dto.Forms;
import site.projectmes.mapper.AccessoryMapper;
import site.projectmes.mapper.BomItemMapper;
import site.projectmes.mapper.BomMapper;
import site.projectmes.mapper.BomSubstituteLogMapper;
import site.projectmes.mapper.FabricMapper;
import site.projectmes.mapper.InventoryMapper;
import site.projectmes.mapper.ProductMapper;
import site.projectmes.mapper.ProductionOrderMapper;
import site.projectmes.mapper.ProductionSpecItemMapper;
import site.projectmes.mapper.ViewMapper;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BomService {
    private final BomMapper bomMapper;
    private final BomItemMapper itemMapper;
    private final BomSubstituteLogMapper logMapper;
    private final ProductMapper productMapper;
    private final AccessoryMapper accessoryMapper;
    private final FabricMapper fabricMapper;
    private final InventoryMapper inventoryMapper;
    private final ProductionOrderMapper productionOrderMapper;
    private final ProductionSpecItemMapper specItemMapper;
    private final ViewMapper viewMapper;

    public List<Bom> list(String kind) {
        LambdaQueryWrapper<Bom> query = new LambdaQueryWrapper<Bom>().orderByDesc(Bom::getId);
        if (kind != null && !kind.isBlank()) {
            query.eq(Bom::getBomKind, kind);
        }
        return bomMapper.selectList(query);
    }

    public Map<String, Object> detail(Long id) {
        Bom bom = must(id);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("bom", bom);
        data.put("items", itemMapper.selectList(new LambdaQueryWrapper<BomItem>().eq(BomItem::getBomId, id).orderByAsc(BomItem::getLineNo)));
        data.put("logs", logMapper.selectList(new LambdaQueryWrapper<BomSubstituteLog>().orderByDesc(BomSubstituteLog::getId)));
        data.put("interchange", viewMapper.interchange(bom.getBomCode()));
        return data;
    }

    @Transactional
    public Bom create(Forms.BomForm form) {
        String kind = form.bomKind() == null ? "PRODUCT" : form.bomKind();
        Bom bom = new Bom();
        bom.setBomKind(kind);
        bom.setBomName(form.bomName());
        bom.setRemark(form.remark());
        bom.setParentBomId(form.parentBomId());
        bom.setIsActive(1);
        bom.setUpdatedBy(EmpHolder.get());
        if ("SEMI".equals(kind)) {
            Accessory accessory = accessoryMapper.selectById(form.accessoryId());
            if (accessory == null || accessory.getIsSemi() == null || accessory.getIsSemi() != 1) {
                throw new BizException("半成品 BOM 要挂在标记为半成品的辅料上，例如印好的水洗唛");
            }
            bom.setAccessoryId(accessory.getId());
            bom.setBomCode(code(form.bomCode(), "BOM-SEMI-" + accessory.getAccessoryCode()));
        } else {
            Product product = productMapper.selectById(form.productId());
            if (product == null) {
                throw new BizException("成品 BOM 必须对应一个产品");
            }
            Long exists = bomMapper.selectCount(new LambdaQueryWrapper<Bom>().eq(Bom::getProductId, product.getId()));
            if (exists != null && exists > 0) {
                throw new BizException("这个产品已经有 BOM");
            }
            bom.setProductId(product.getId());
            bom.setBomCode(code(form.bomCode(), "BOM-" + product.getProductCode()));
            if (form.bomName() == null || form.bomName().isBlank()) {
                bom.setBomName(product.getProductName() + " BOM");
            }
        }
        bomMapper.insert(bom);
        return bom;
    }

    @Transactional
    public BomItem addItem(Long bomId, Forms.BomItemForm form) {
        must(bomId);
        if (form.usageQty() == null) {
            throw new BizException("请填写单件用量");
        }
        BomItem item = new BomItem();
        item.setBomId(bomId);
        item.setLineNo(nextLine(bomId));
        item.setCategoryId(form.categoryId());
        item.setUsageQty(form.usageQty());
        item.setIsPrintedWashLabel(form.printedWashLabel() == null ? 0 : form.printedWashLabel());
        item.setSubstituteGroup(blankToNull(form.substituteGroup()));
        item.setIsPreferred(form.preferred() == null ? 1 : form.preferred());
        item.setRemark(form.remark());
        if (form.accessoryId() != null) {
            Accessory accessory = accessoryMapper.selectById(form.accessoryId());
            if (accessory == null) {
                throw new BizException("辅料不存在");
            }
            if (accessory.getIsBlankWashLabel() != null && accessory.getIsBlankWashLabel() == 1) {
                throw new BizException("空白水洗唛只在辅料上做库存预警，不进入 BOM");
            }
            if (item.getIsPrintedWashLabel() == 1 && (accessory.getIsSemi() == null || accessory.getIsSemi() != 1)) {
                throw new BizException("BOM 里的水洗唛必须是印好的半成品");
            }
            item.setAccessoryId(accessory.getId());
            item.setMaterialCode(accessory.getAccessoryCode());
            item.setMaterialName(accessory.getAccessoryName());
            item.setSpec(accessory.getSpec());
            item.setUnit(accessory.getUnit());
        } else if (form.fabricId() != null) {
            Fabric fabric = fabricMapper.selectById(form.fabricId());
            if (fabric == null) {
                throw new BizException("面料不存在");
            }
            item.setFabricId(fabric.getId());
            item.setMaterialCode(fabric.getFabricCode());
            item.setMaterialName(fabric.getFabricName());
            item.setUnit(fabric.getUnit());
        } else {
            throw new BizException("用量行要指定辅料或面料");
        }
        itemMapper.insert(item);
        return item;
    }

    @Transactional
    public void deleteItem(Long itemId) {
        Long logs = logMapper.selectCount(new LambdaQueryWrapper<BomSubstituteLog>()
                .eq(BomSubstituteLog::getBomItemId, itemId)
                .or()
                .eq(BomSubstituteLog::getAltItemId, itemId));
        if (logs != null && logs > 0) {
            throw new BizException("这行已经有采购选用记录，不能删除");
        }
        itemMapper.deleteById(itemId);
    }

    @Transactional
    public BomSubstituteLog substitute(Forms.SubstituteForm form) {
        BomItem main = itemMapper.selectById(form.bomItemId());
        BomItem alt = itemMapper.selectById(form.altItemId());
        if (main == null || alt == null) {
            throw new BizException("主料或备选行不存在");
        }
        if (!main.getBomId().equals(alt.getBomId())) {
            throw new BizException("互换行必须在同一张 BOM");
        }
        if (main.getSubstituteGroup() == null || !main.getSubstituteGroup().equals(alt.getSubstituteGroup())) {
            throw new BizException("只有同一 substitute_group 的物料可以互换");
        }
        BigDecimal stock = stockOf(alt);
        if (stock.signum() <= 0) {
            throw new BizException("备选物料当前没有可用库存");
        }
        if (form.productionOrderId() != null && productionOrderMapper.selectById(form.productionOrderId()) == null) {
            throw new BizException("生产单不存在");
        }
        BomSubstituteLog log = new BomSubstituteLog();
        log.setBomItemId(main.getId());
        log.setAltItemId(alt.getId());
        log.setProductionOrderId(form.productionOrderId());
        log.setStockQtyAtPick(stock);
        log.setPickedBy(EmpHolder.get());
        log.setPickReason(form.reason() == null || form.reason().isBlank() ? "主料交期不达标" : form.reason().trim());
        logMapper.insert(log);
        if (form.productionOrderId() != null) {
            String code = "SUB-" + alt.getSubstituteGroup();
            ProductionSpecItem spec = specItemMapper.selectOne(new LambdaQueryWrapper<ProductionSpecItem>()
                    .eq(ProductionSpecItem::getProductionOrderId, form.productionOrderId())
                    .eq(ProductionSpecItem::getSection, "COMMON")
                    .eq(ProductionSpecItem::getItemCode, code));
            String value = "由 " + main.getMaterialName() + " 改用。当时库存 " + stock.stripTrailingZeros().toPlainString();
            if (spec == null) {
                spec = new ProductionSpecItem();
                spec.setProductionOrderId(form.productionOrderId());
                spec.setSection("COMMON");
                spec.setItemCode(code);
                spec.setItemName(alt.getMaterialName());
                spec.setItemValue(value);
                spec.setSortNo(900);
                specItemMapper.insert(spec);
            } else {
                spec.setItemName(alt.getMaterialName());
                spec.setItemValue(value);
                specItemMapper.updateById(spec);
            }
        }
        return log;
    }

    public List<Map<String, Object>> interchange(String bomCode) {
        return viewMapper.interchange(blankToNull(bomCode));
    }

    private BigDecimal stockOf(BomItem item) {
        LambdaQueryWrapper<Inventory> query = new LambdaQueryWrapper<>();
        if (item.getAccessoryId() != null) {
            query.eq(Inventory::getAccessoryId, item.getAccessoryId());
        } else {
            query.eq(Inventory::getFabricId, item.getFabricId());
        }
        return inventoryMapper.selectList(query).stream()
                .map(Inventory::getQty)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private int nextLine(Long bomId) {
        List<BomItem> items = itemMapper.selectList(new LambdaQueryWrapper<BomItem>().eq(BomItem::getBomId, bomId));
        return items.stream().map(BomItem::getLineNo).max(Integer::compareTo).orElse(0) + 1;
    }

    private Bom must(Long id) {
        Bom bom = bomMapper.selectById(id);
        if (bom == null) {
            throw new BizException("BOM 不存在");
        }
        return bom;
    }

    private static String code(String requested, String fallback) {
        return requested == null || requested.isBlank() ? fallback : requested.trim();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
