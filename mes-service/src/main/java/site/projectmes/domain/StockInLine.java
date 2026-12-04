package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.math.BigDecimal;

@Data
@TableName("mes_stock_in_line")
public class StockInLine {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long stockInId;

    private Long accessoryId;

    private Long fabricId;

    /** 物料编号 */
    private String materialCode;

    private String materialName;

    /** 规格型号 */
    private String spec;

    private String unit;

    /** 入库数量 */
    private BigDecimal qty;

    /** 入库后库存数量 */
    private BigDecimal balanceQty;

    private String location;

    private String remark;
}
