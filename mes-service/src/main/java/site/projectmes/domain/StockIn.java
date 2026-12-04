package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("mes_stock_in")
public class StockIn {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 入库单编号 */
    private String stockInNo;

    /** 采购订单编号 */
    private Long purchaseId;

    /** 仓库信息 */
    private Long warehouseId;

    /** 面料入库时的手册号 */
    private Long handbookId;

    /** 入库日期 */
    private LocalDate inDate;

    private Long operatorId;

    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;
}
