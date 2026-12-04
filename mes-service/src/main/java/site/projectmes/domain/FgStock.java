package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("mes_fg_stock")
public class FgStock {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String stockNo;
    private Long productionOrderId;
    private Long customerOrderId;
    private Long productId;
    private String sizeCode;
    private Long warehouseId;
    private String location;
    private java.math.BigDecimal qty;
    private Long operatorId;
    private java.time.LocalDateTime stockedAt;
}
