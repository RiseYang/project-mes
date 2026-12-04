package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;

@Data
@TableName("mes_rework_log")
public class ReworkLog {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 返工记录编号 */
    private String logNo;

    /** 返工编号 */
    private Long reworkId;

    /** 返工进度 */
    private String progressStatus;

    /** 返工人员 */
    private Long empId;

    /** 下一步控制点 */
    private Long nextProcessId;

    /** 控制点负责人 */
    private Long nextOwnerId;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime loggedAt;

    private String remark;
}
