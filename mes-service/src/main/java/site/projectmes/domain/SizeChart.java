package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;

@Data
@TableName("mes_size_chart")
public class SizeChart {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 一个版型对应一张尺码表。表头代码即版型编号 */
    private Long patternId;

    /** 如 J1B001 荷兰-规格单(上衣)、T2A047 Vigo */
    private String chartName;

    /** 尺码表上传文件（Excel/图片） */
    private String sourceFile;

    /** 版师 */
    private Long maintainedBy;

    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
