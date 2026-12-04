package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("mes_rfid_bind")
public class RfidBind {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String tagCode;
    private Long serialId;
    private Long customerOrderId;
    private Long productionOrderId;
    private Long productId;
    private String sizeCode;
    private String dropLabel;
    private Long boundBy;
    private java.time.LocalDateTime boundAt;
}
