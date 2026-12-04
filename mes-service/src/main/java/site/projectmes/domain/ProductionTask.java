package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;

@Data
@TableName("mes_production_task")
public class ProductionTask {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 任务编号 */
    private String taskNo;

    /** 工序计划 */
    private String planDesc;

    /** 工序编号 */
    private Long processId;

    /** 控制点、订单状态 */
    private String controlStatus;

    /** 客户订单编号 */
    private Long customerOrderId;

    /** 生产编号 */
    private Long productionOrderId;

    /** 负责团队：一组、二组、三组 */
    private String teamName;

    /** 流水号起 */
    private Integer serialFrom;

    /** 流水号止 */
    private Integer serialTo;

    /** 任务内容：裁剪、缝纫某一部分等 */
    private String taskContent;

    private String progressStatus;

    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
