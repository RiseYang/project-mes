package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("mes_capacity")
public class Capacity {
    @TableId(type = IdType.AUTO)
    private Long id;

    private java.time.LocalDate workDate;
    private java.math.BigDecimal dailyQty;
}
