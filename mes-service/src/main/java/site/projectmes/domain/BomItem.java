package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.math.BigDecimal;

@Data
@TableName("mes_bom_item")
public class BomItem {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long bomId;

    private Integer lineNo;

    /** 物料类型 */
    private Long categoryId;

    private Long accessoryId;

    private Long fabricId;

    /** 物料编号快照 */
    private String materialCode;

    /** 物料名称快照 */
    private String materialName;

    private String spec;

    /** 单位 */
    private String unit;

    /** 单件用量，如 1.8 米面料、6 个纽扣 */
    private BigDecimal usageQty;

    /** 1=打印好的成品水洗唛，属于BOM物件 */
    private Integer isPrintedWashLabel;

    /** 互换组。同BOM同组可互相替代，空=不可互换 */
    private String substituteGroup;

    /** 1=主料 0=备选。交期不达标时采购改选备选 */
    private Integer isPreferred;

    private String remark;
}
