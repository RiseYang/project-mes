package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("mes_serial_op")
public class SerialOp {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long serialId;
    private Long processId;
    private String action;
    private Long empId;
    private Long equipId;
    private String remark;
    private java.time.LocalDateTime operatedAt;
}
