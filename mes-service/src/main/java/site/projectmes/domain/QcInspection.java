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
@TableName("mes_qc_inspection")
public class QcInspection {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 质检编号 */
    private String qcNo;

    /** 产线中检(2组结束)、产线尾检(裤子或上衣4组结束)、成品初检、成品尾检(整烫结束)、成品总检 */
    private String qcType;

    /** 关联生产订单 */
    private Long productionOrderId;

    /** 质检数量 */
    private BigDecimal qty;

    /** 质检结果 */
    private String qcResult;

    /** 成品初检扫描后带出的尺码 */
    private String sizeCode;

    private String dropLabel;

    private Long inspectorId;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime inspectedAt;

    private String remark;

    private String imageUrl;
}
