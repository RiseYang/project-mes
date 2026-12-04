package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("mes_cut_task")
public class CutTask {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String taskNo;
    private Long productionOrderId;
    private String markerName;
    private String sizeCode;
    private java.math.BigDecimal orderQty;
    private java.math.BigDecimal actualQty;
    private java.math.BigDecimal toleranceRate;
    private String rackCode;
    private String status;
    private java.time.LocalDateTime startedAt;
    private java.time.LocalDateTime finishedAt;
    private Long createdBy;
}
