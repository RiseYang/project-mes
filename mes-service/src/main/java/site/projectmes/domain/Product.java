package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;

@Data
@TableName("mes_product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 产品编号 Pcode。B单裤 C单西服 P套装 W单马甲 J大衣，编号逐年增加 */
    private String productCode;

    /** 产品名称。大货：一个产品名称对应多个订单，一个订单只有一个产品名称 */
    private String productName;

    /** 关联版型表。一个产品只能关联一个主版型 */
    private Long patternId;

    /** 由产品编号首字母生成 */
    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private String productCategory;

    /** 产品尺码范围说明，具体尺寸在尺码表 */
    private String sizeRangeNote;

    /** 备注 */
    private String remark;

    private Integer isActive;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
