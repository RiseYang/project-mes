package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;

@Data
@TableName("mes_serial")
public class Serial {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 生产订单 */
    private Long productionOrderId;

    /** 生产单号冗余，用于生成流水号 */
    private String productionNo;

    /** 0-9999 */
    private Integer serialSeq;

    /** 流水号 = 序号 + 生产单号，识别是哪一件产品 */
    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private String serialCode;

    /** 关联客人订单 */
    private Long customerOrderId;

    /** 关联产品 */
    private Long productId;

    /** 当前工序 */
    private Long currentProcessId;

    private String sizeCode;

    private String dropLabel;

    private String status;

    private String flowStatus;

    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
