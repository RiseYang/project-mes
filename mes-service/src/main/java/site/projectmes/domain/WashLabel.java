package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;

@Data
@TableName("mes_wash_label")
public class WashLabel {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 与产品一一对应 */
    private Long productId;

    /** 水洗唛编号 */
    private String labelCode;

    /** 固定版式 Excel。MES 只记录，第三方软件读入后打印 */
    private String excelUrl;

    /** 水洗唛内容摘要 */
    private String contentNote;

    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
