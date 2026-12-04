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
@TableName("mes_process")
public class Process {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 工序编号 */
    private String processCode;

    /** 工序名 */
    private String processName;

    /** 所属工段：裁剪、发料、缝制、整烫、终检、客户检验 */
    private String sectionName;

    /** 1=控制点。流程以控制点为主 */
    private Integer isControlPoint;

    /** 是否扫码工序 */
    private Integer isScanProcess;

    /** 同一组的 2～3 道工序合计一个工价，单价记在组内代表工序 */
    private String priceGroup;

    /** 工序单价 */
    private BigDecimal unitPrice;

    /** 管理奖励基准分，默认 0.02 */
    private BigDecimal manageReward;

    /** 产量奖励基准分，月产量达到门槛 0.02 */
    private BigDecimal outputReward;

    /** 工序工时（分钟） */
    private BigDecimal standardMinutes;

    private Integer sortNo;

    private Integer isActive;

    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
