package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("mes_shipment")
public class Shipment {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String shipNo;
    private Long customerOrderId;
    private Long productionOrderId;
    private java.math.BigDecimal qty;
    private java.time.LocalDate shipDate;
    private Long operatorId;
    private java.time.LocalDateTime createdAt;
}
