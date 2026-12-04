package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("mes_customer_plan")
public class CustomerPlan {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 计划批次，如 SS25、F25-1 */
    private String planBatch;

    /** Sample Code */
    private String sampleCode;

    /** P-code，对应产品编号 */
    private String productCode;

    private String fabricCode;

    private String composition;

    private String colorName;

    private String designName;

    /** 计划件数，用于推算辅料采购 */
    private BigDecimal planQty;

    /** 希望出厂 */
    private LocalDate requestDate;

    /** 如 SS25 production plan */
    private String sourceFile;

    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;
}
