package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;

@Data
@TableName("mes_rework")
public class Rework {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 返工编号 */
    private String reworkNo;

    /** 关联客户订单 */
    private Long customerOrderId;

    private Long productionOrderId;

    /** 产品编号 */
    private Long productId;

    /** 关联流水号，定位到具体一件 */
    private Long serialId;

    private Long defectOptionId;

    /** 问题描述 */
    private String problemDesc;

    /** 问题团队 */
    private String problemTeam;

    private Long problemProcessId;

    /** 图片 */
    private String imageUrl;

    private Long qcId;

    private String status;

    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;
}
