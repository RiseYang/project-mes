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
@TableName("mes_handbook_export")
public class HandbookExport {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long handbookLineId;

    /** 出口报关对应的客人订单，多个订单分摊同一手册 */
    private Long customerOrderId;

    private Long productionOrderId;

    /** 本单扣减米数 */
    private BigDecimal qty;

    private LocalDate exportDate;

    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;
}
