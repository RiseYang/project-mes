package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.math.BigDecimal;

@Data
@TableName("mes_production_size_line")
public class ProductionSizeLine {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long productionOrderId;

    /** 款式分组，如 二粒扣半里平驳头、身双开叉 */
    private String sectionName;

    /** 型号，如 42、94 */
    private String sizeCode;

    /** 落差，如 6R、7L */
    private String dropLabel;

    /** 规格显示，如 42 6R */
    private String specLabel;

    /** 该尺码流水号起，含 */
    private Integer serialFrom;

    /** 该尺码流水号止，含 */
    private Integer serialTo;

    /** 件数 */
    private BigDecimal qty;

    private Integer sortNo;
}
