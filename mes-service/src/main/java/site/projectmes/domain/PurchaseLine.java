package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@TableName("mes_purchase_line")
public class PurchaseLine {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long purchaseId;

    private Long accessoryId;

    private Long fabricId;

    /** 物料编号 */
    private String materialCode;

    /** 物料名称 */
    private String materialName;

    /** 规格型号 */
    private String spec;

    private String unit;

    /** 采购数量 */
    private BigDecimal qty;

    /** 交货日期 */
    private LocalDate deliveryDate;

    private String remark;
}
