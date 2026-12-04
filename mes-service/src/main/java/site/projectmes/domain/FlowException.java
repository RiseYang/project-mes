package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("mes_flow_exception")
public class FlowException {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String exNo;
    private String exType;
    private Long customerOrderId;
    private Long productionOrderId;
    private Long serialId;
    private String materialCode;
    private String dutyRole;
    private String description;
    private String actionText;
    private String status;
    private String imageUrl;
    private Long openedBy;
    private Long handledBy;
    private java.time.LocalDateTime handledAt;
    private java.time.LocalDateTime createdAt;
}
