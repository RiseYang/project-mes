package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("mes_fabric_handbook")
public class FabricHandbook {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 面料手册号，如 B402224A0001。同一批面料一本手册 */
    private String handbookNo;

    /** 面料与客户关联，面料由客户提供 */
    private Long customerId;

    private LocalDate receivedDate;

    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
