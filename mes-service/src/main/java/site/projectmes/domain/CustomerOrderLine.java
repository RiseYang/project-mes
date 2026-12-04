package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.math.BigDecimal;

@Data
@TableName("mes_customer_order_line")
public class CustomerOrderLine {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 客人订单编号 */
    private Long orderId;

    /** 产品名称 */
    private Long productId;

    /** 面料号 */
    private Long fabricId;

    /** 面料厂家 */
    private String fabricMill;

    /** 面料色系 */
    private String fabricColorGroup;

    /** 面料颜色 */
    private String fabricColor;

    /** 面料成分 */
    private String fabricComposition;

    /** 成品生产国，如 CN */
    private String originCountry;

    /** 纽扣 */
    private String buttonSpec;

    /** 领挂 Hangerloop */
    private String hangerLoop;

    /** 裤里 */
    private String trouserLining;

    /** 面料图案 */
    private String fabricDesign;

    /** 尺码 */
    private String sizeCode;

    /** 颜色 */
    private String colorName;

    /** 导入的 Description */
    private String description;

    private String ean;

    private BigDecimal unitPrice;

    /** CCY */
    private String currency;

    /** 数量 Ordered */
    private BigDecimal qty;
}
