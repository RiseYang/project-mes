package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("mes_production_confirm")
public class ProductionConfirm {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long productionOrderId;
    private String confirmRole;
    private Long empId;
    private String comment;
    private java.time.LocalDateTime confirmedAt;
}
