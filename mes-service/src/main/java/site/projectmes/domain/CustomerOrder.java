package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("mes_customer_order")
public class CustomerOrder {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 客人订单编号，如 207722、214095 */
    private String orderNo;

    /** 客户编号 */
    private Long customerId;

    /** 一个客人订单只有一个产品名称 */
    private Long productId;

    /** 产品类型，如 Trousers、Jackets */
    private String productType;

    /** 版型 */
    private Long patternId;

    /** 销售区域，如 USA、Netherlands */
    private String sellingRegion;

    /** 导入：Portal order state */
    private String portalState;

    /** 下单日期 */
    private LocalDate orderDate;

    /** 希望出厂日期 */
    private LocalDate requestExFactory;

    /** 工厂确认出厂日期 */
    private LocalDate supplierExFactory;

    /** 实际出厂日期 */
    private LocalDate actualExFactory;

    /** 运输方式 MOT：Sea、Air */
    private String transportMode;

    /** 包装要求 */
    private String packingInstruction;

    private String disclaimer;

    private Long planId;

    /** 备注，含加裁/拆单说明 */
    private String remark;

    private String flowStatus;

    private java.math.BigDecimal shippedQty;

    private Integer requireThirdQc;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
