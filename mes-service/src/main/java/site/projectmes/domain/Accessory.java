package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("mes_accessory")
public class Accessory {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 辅料编号 */
    private String accessoryCode;

    /** 所在仓库 */
    private Long warehouseId;

    /** 辅料类型 */
    private Long categoryId;

    /** 辅料名称 */
    private String accessoryName;

    /** 规格 */
    private String spec;

    /** 图片 */
    private String imageUrl;

    /** 单位 */
    private String unit;

    /** 布料类（领底呢、里布，先裁再由裁剪房发料）/ 其他（拉链、线、纽扣，按BOM从辅料仓领） */
    private String accessoryClass;

    /** 供应商 */
    private Long supplierId;

    /** 进价 */
    private BigDecimal purchasePrice;

    /** 库存预警。空白水洗唛在此预警 */
    private BigDecimal alertQty;

    /** 1=未打印空白水洗唛，只预警，不进成品BOM */
    private Integer isBlankWashLabel;

    /** 1=半成品，可挂自己的BOM */
    private Integer isSemi;

    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
