package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;

@Data
@TableName("mes_pattern")
public class Pattern {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 版型编号，如 J1B001、T2A047 Vigo。版型图在第三方工具，裁床按此编号取图 */
    private String patternCode;

    /** 版型名称 */
    private String patternName;

    /** 上衣/裤子/马甲/大衣/套装 */
    private String garmentType;

    /** 备注 */
    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
