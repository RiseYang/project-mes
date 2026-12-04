package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("mes_wash_print")
public class WashPrint {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String printNo;
    private Long productionOrderId;
    private Long productId;
    private String printVersion;
    private java.math.BigDecimal qty;
    private Long printedBy;
    private java.time.LocalDateTime printedAt;
    private Integer sentLine;
}
