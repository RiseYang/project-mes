package site.projectmes.flow;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import site.projectmes.common.BizException;
import site.projectmes.common.EmpHolder;
import site.projectmes.domain.Bom;
import site.projectmes.domain.CustomerOrder;
import site.projectmes.domain.CustomerOrderLine;
import site.projectmes.domain.CustomerPlan;
import site.projectmes.domain.FlowException;
import site.projectmes.domain.Product;
import site.projectmes.domain.ProductionConfirm;
import site.projectmes.domain.ProductionOrder;
import site.projectmes.domain.TechPack;
import site.projectmes.domain.TechPackItem;
import site.projectmes.mapper.BomMapper;
import site.projectmes.mapper.CustomerOrderLineMapper;
import site.projectmes.mapper.CustomerOrderMapper;
import site.projectmes.mapper.CustomerPlanMapper;
import site.projectmes.mapper.FlowExceptionMapper;
import site.projectmes.mapper.ProductMapper;
import site.projectmes.mapper.ProductionConfirmMapper;
import site.projectmes.mapper.ProductionOrderMapper;
import site.projectmes.mapper.TechPackItemMapper;
import site.projectmes.mapper.TechPackMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class FlowRules {
    private final CustomerOrderMapper orderMapper;
    private final CustomerOrderLineMapper lineMapper;
    private final CustomerPlanMapper planMapper;
    private final ProductMapper productMapper;
    private final BomMapper bomMapper;
    private final TechPackMapper techPackMapper;
    private final TechPackItemMapper techPackItemMapper;
    private final ProductionOrderMapper productionOrderMapper;
    private final ProductionConfirmMapper confirmMapper;
    private final ExceptionLog exceptionLog;

    public void assertCanCreateProduction(Long customerOrderId) {
        CustomerOrder order = mustOrder(customerOrderId);
        Product product = productMapper.selectById(order.getProductId());
        BigDecimal orderQty = qtyOf(customerOrderId);
        List<CustomerPlan> plans = planMapper.selectList(new LambdaQueryWrapper<CustomerPlan>().eq(CustomerPlan::getProductCode, product.getProductCode()));
        BigDecimal planQty = plans.stream().map(plan -> plan.getPlanQty() == null ? BigDecimal.ZERO : plan.getPlanQty()).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (plans.isEmpty() || planQty.compareTo(orderQty) != 0) {
            exceptionLog.open(order.getId(), null, "PLAN_MISMATCH", "跟单员", "订单数量 " + orderQty + " 与生产计划 " + planQty + " 不一致，退回订单部");
            throw new BizException("订单数量与生产计划不匹配，已退回订单部");
        }
        order.setFlowStatus("PLANNING");
        orderMapper.updateById(order);
    }

    public void assertCanRelease(Long productionOrderId) {
        ProductionOrder order = productionOrderMapper.selectById(productionOrderId);
        if (order == null) {
            throw new BizException("生产单不存在");
        }
        boolean tech = techReady(order.getProductId());
        boolean fabric = order.getFabricReady() != null && order.getFabricReady() == 1;
        Set<String> roles = confirmMapper.selectList(new LambdaQueryWrapper<ProductionConfirm>().eq(ProductionConfirm::getProductionOrderId, productionOrderId))
                .stream().map(ProductionConfirm::getConfirmRole).collect(Collectors.toSet());
        try {
            FlowGuard.publish(tech, fabric, roles);
        } catch (IllegalStateException ex) {
            throw new BizException(ex.getMessage());
        }
    }

    public boolean techReady(Long productId) {
        TechPack pack = techPackMapper.selectOne(new LambdaQueryWrapper<TechPack>().eq(TechPack::getProductId, productId));
        if (pack == null) {
            return false;
        }
        Long items = techPackItemMapper.selectCount(new LambdaQueryWrapper<TechPackItem>().eq(TechPackItem::getPackId, pack.getId()));
        return (pack.getStyleText() != null && !pack.getStyleText().isBlank()) || (items != null && items > 0);
    }

    public boolean bomReady(Long productId) {
        Long count = bomMapper.selectCount(new LambdaQueryWrapper<Bom>().eq(Bom::getProductId, productId));
        return count != null && count > 0;
    }

    public BigDecimal qtyOf(Long customerOrderId) {
        return lineMapper.selectList(new LambdaQueryWrapper<CustomerOrderLine>().eq(CustomerOrderLine::getOrderId, customerOrderId))
                .stream().map(CustomerOrderLine::getQty).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void open(Long customerOrderId, Long productionOrderId, String type, String duty, String description) {
        exceptionLog.open(customerOrderId, productionOrderId, type, duty, description);
    }

    public CustomerOrder mustOrder(Long id) {
        CustomerOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BizException("客人订单不存在");
        }
        return order;
    }
}
