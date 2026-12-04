package site.projectmes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import site.projectmes.common.BizException;
import site.projectmes.domain.Customer;
import site.projectmes.domain.CustomerOrder;
import site.projectmes.domain.CustomerOrderLine;
import site.projectmes.domain.CustomerOrderProp;
import site.projectmes.domain.Product;
import site.projectmes.domain.ProductionOrder;
import site.projectmes.dto.Forms;
import site.projectmes.mapper.CustomerMapper;
import site.projectmes.mapper.CustomerOrderLineMapper;
import site.projectmes.mapper.CustomerOrderMapper;
import site.projectmes.mapper.CustomerOrderPropMapper;
import site.projectmes.mapper.ProductMapper;
import site.projectmes.mapper.ProductionOrderMapper;
import site.projectmes.mapper.ViewMapper;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final CustomerOrderMapper orderMapper;
    private final CustomerOrderLineMapper lineMapper;
    private final CustomerOrderPropMapper propMapper;
    private final CustomerMapper customerMapper;
    private final ProductMapper productMapper;
    private final ProductionOrderMapper productionOrderMapper;
    private final ViewMapper viewMapper;

    public Map<String, Object> page(String keyword, long page, long size) {
        String like = ProductService.like(keyword);
        long current = Math.max(page, 1);
        long limit = Math.min(Math.max(size, 1), 200);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", viewMapper.countCustomerOrders(like));
        data.put("page", current);
        data.put("size", limit);
        data.put("records", viewMapper.customerOrders(like, (current - 1) * limit, limit));
        return data;
    }

    public Map<String, Object> detail(Long id) {
        CustomerOrder order = must(id);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("order", order);
        data.put("customer", customerMapper.selectById(order.getCustomerId()));
        data.put("product", productMapper.selectById(order.getProductId()));
        data.put("lines", lineMapper.selectList(new LambdaQueryWrapper<CustomerOrderLine>().eq(CustomerOrderLine::getOrderId, id)));
        data.put("props", propMapper.selectList(new LambdaQueryWrapper<CustomerOrderProp>().eq(CustomerOrderProp::getOrderId, id)));
        data.put("productions", productionOrderMapper.selectList(new LambdaQueryWrapper<ProductionOrder>().eq(ProductionOrder::getCustomerOrderId, id).orderByAsc(ProductionOrder::getId)));
        return data;
    }

    @Transactional
    public CustomerOrder create(Forms.CustomerOrderForm form) {
        if (form.orderNo() == null || form.orderNo().isBlank()) {
            throw new BizException("请填写客人订单编号");
        }
        Customer customer = customerMapper.selectById(form.customerId());
        Product product = productMapper.selectById(form.productId());
        if (customer == null || product == null) {
            throw new BizException("客户或产品不存在");
        }
        CustomerOrder order = new CustomerOrder();
        order.setOrderNo(form.orderNo().trim());
        order.setCustomerId(customer.getId());
        order.setProductId(product.getId());
        order.setProductType(form.productType());
        order.setPatternId(form.patternId() == null ? product.getPatternId() : form.patternId());
        order.setSellingRegion(form.sellingRegion());
        order.setOrderDate(form.orderDate());
        order.setRequestExFactory(form.requestExFactory());
        order.setSupplierExFactory(form.supplierExFactory());
        order.setTransportMode(form.transportMode());
        order.setPackingInstruction(form.packingInstruction());
        order.setRemark(form.remark());
        orderMapper.insert(order);
        saveChildren(order.getId(), product.getId(), form);
        return order;
    }

    @Transactional
    public Map<String, Object> replaceChildren(Long id, Forms.CustomerOrderForm form) {
        CustomerOrder order = must(id);
        Long count = productionOrderMapper.selectCount(new LambdaQueryWrapper<ProductionOrder>().eq(ProductionOrder::getCustomerOrderId, id));
        if (count != null && count > 0) {
            throw new BizException("已经拆出生产单，不能再覆盖客人订单明细");
        }
        lineMapper.delete(new LambdaQueryWrapper<CustomerOrderLine>().eq(CustomerOrderLine::getOrderId, id));
        propMapper.delete(new LambdaQueryWrapper<CustomerOrderProp>().eq(CustomerOrderProp::getOrderId, id));
        saveChildren(id, order.getProductId(), form);
        return detail(id);
    }

    private void saveChildren(Long orderId, Long productId, Forms.CustomerOrderForm form) {
        if (form.lines() != null) {
            for (Forms.OrderLineForm lineForm : form.lines()) {
                if (lineForm.sizeCode() == null || lineForm.qty() == null) {
                    throw new BizException("订单明细要有尺码和数量");
                }
                CustomerOrderLine line = new CustomerOrderLine();
                line.setOrderId(orderId);
                line.setProductId(productId);
                line.setFabricId(lineForm.fabricId());
                line.setFabricMill(lineForm.fabricMill());
                line.setFabricColorGroup(lineForm.fabricColorGroup());
                line.setFabricColor(lineForm.fabricColor());
                line.setFabricComposition(lineForm.fabricComposition());
                line.setOriginCountry(lineForm.originCountry());
                line.setButtonSpec(lineForm.buttonSpec());
                line.setHangerLoop(lineForm.hangerLoop());
                line.setTrouserLining(lineForm.trouserLining());
                line.setFabricDesign(lineForm.fabricDesign());
                line.setSizeCode(lineForm.sizeCode().trim());
                line.setColorName(lineForm.colorName());
                line.setDescription(lineForm.description());
                line.setEan(lineForm.ean());
                line.setUnitPrice(lineForm.unitPrice());
                line.setCurrency(lineForm.currency());
                line.setQty(lineForm.qty());
                lineMapper.insert(line);
            }
        }
        if (form.props() != null) {
            for (Forms.OrderPropForm propForm : form.props()) {
                if (propForm.propName() == null || propForm.propName().isBlank()) {
                    continue;
                }
                CustomerOrderProp prop = new CustomerOrderProp();
                prop.setOrderId(orderId);
                prop.setPropName(propForm.propName().trim());
                prop.setPropValue(propForm.propValue());
                propMapper.insert(prop);
            }
        }
    }

    private CustomerOrder must(Long id) {
        CustomerOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BizException("客人订单不存在");
        }
        return order;
    }
}
