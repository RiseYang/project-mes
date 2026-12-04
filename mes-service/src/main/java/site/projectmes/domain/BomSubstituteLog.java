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
@TableName("mes_bom_substitute_log")
public class BomSubstituteLog {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 被替换的主料行 */
    private Long bomItemId;

    /** 选用的备选行，须同一 substitute_group */
    private Long altItemId;

    /** 用在哪张生产单，建单后回填 */
    private Long productionOrderId;

    /** 选用时备选物料库存数 */
    private BigDecimal stockQtyAtPick;

    /** 采购人工选择 */
    private Long pickedBy;

    /** 如主料交期不达标 */
    private String pickReason;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime pickedAt;
}
