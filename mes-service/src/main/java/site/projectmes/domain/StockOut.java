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
@TableName("mes_stock_out")
public class StockOut {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 出库单编号 */
    private String stockOutNo;

    private Long warehouseId;

    /** 生产订单编号 */
    private Long productionOrderId;

    /** 面料出库手册号 */
    private Long handbookId;

    /** 出库日期 */
    private LocalDate outDate;

    /** 领用人 */
    private Long pickerId;

    /** 辅料仓领料 / 裁剪房发料 / 面料出库 */
    private String issueRoute;

    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;
}
