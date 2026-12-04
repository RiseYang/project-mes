package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;

@Data
@TableName("mes_fabric")
public class Fabric {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 面料编号，如 711302/5、1548.20/18。约40-50个面料号 */
    private String fabricCode;

    /** 面料名称 */
    private String fabricName;

    /** 面料颜色 */
    private String colorName;

    /** 面料色系 */
    private String colorGroup;

    /** 面料成分，如 100%羊毛、亚麻、丝 */
    private String composition;

    /** 面料图案，如 Plain、Check */
    private String designName;

    /** 面料厂家 */
    private String millName;

    /** 单位 */
    private String unit;

    private String imageUrl;

    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
