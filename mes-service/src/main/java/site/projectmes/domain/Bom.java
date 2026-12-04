package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;

@Data
@TableName("mes_bom")
public class Bom {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** BOM编号 */
    private String bomCode;

    /** BOM名称 */
    private String bomName;

    /** 成品BOM与产品一一对应。半成品BOM可空 */
    private Long productId;

    /** 半成品辅料自己的物料单 */
    private Long accessoryId;

    private String bomKind;

    /** 半成品BOM挂到哪个成品BOM之下 */
    private Long parentBomId;

    private Integer isActive;

    private String remark;

    /** 技术部维护人 */
    private Long updatedBy;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
