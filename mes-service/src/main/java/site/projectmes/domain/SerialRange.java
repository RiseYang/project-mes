package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;

@Data
@TableName("mes_serial_range")
public class SerialRange {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long productionOrderId;

    /** 本组工序的开头 */
    private Long processId;

    private Integer serialFrom;

    private Integer serialTo;

    /** 工序负责人按区间填写 */
    private Long filledBy;

    private LocalDateTime filledAt;

    /** 1=区间已完成，允许进入下一工序 */
    private Integer released;

    private String remark;
}
