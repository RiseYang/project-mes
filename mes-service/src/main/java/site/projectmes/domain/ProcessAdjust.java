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
@TableName("mes_process_adjust")
public class ProcessAdjust {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 调整后的编号 */
    private String adjustNo;

    /** 生产单号 */
    private Long productionOrderId;

    /** 工序编号 */
    private Long processId;

    /** 流水号起 */
    private Integer serialFrom;

    /** 流水号止 */
    private Integer serialTo;

    /** 原工序员工 */
    private Long fromEmpId;

    /** 调整后工序员工 */
    private Long toEmpId;

    /** 调整后分配件数，如 YG008:200 */
    private BigDecimal assignedQty;

    /** 调整原因 */
    private String reason;

    /** 调整时间 */
    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime adjustedAt;

    private Long adjustedBy;

    private String remark;
}
