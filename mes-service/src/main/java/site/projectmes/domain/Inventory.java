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
@TableName("mes_inventory")
public class Inventory {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 库存编号 */
    private String stockCode;

    /** 仓库信息 */
    private Long warehouseId;

    /** 摆放位置，空串表示未指定 */
    private String location;

    /** 辅料 */
    private Long accessoryId;

    /** 面料 */
    private Long fabricId;

    /** 物料名称 */
    private String materialName;

    /** 规格型号 */
    private String spec;

    private String unit;

    /** 库存数量 */
    private BigDecimal qty;

    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
