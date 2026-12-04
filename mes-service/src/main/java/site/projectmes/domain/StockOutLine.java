package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.math.BigDecimal;

@Data
@TableName("mes_stock_out_line")
public class StockOutLine {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long stockOutId;

    private Long accessoryId;

    private Long fabricId;

    private String materialCode;

    private String materialName;

    private String spec;

    private String unit;

    /** 出库数量 */
    private BigDecimal qty;

    /** 出库后库存数量 */
    private BigDecimal balanceQty;

    private String remark;
}
