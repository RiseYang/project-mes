package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.math.BigDecimal;

@Data
@TableName("mes_fabric_handbook_line")
public class FabricHandbookLine {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long handbookId;

    /** 关联面料表。一本手册可含多个面料号 */
    private Long fabricId;

    /** 入库米数 */
    private BigDecimal qty;

    private String unit;

    private String remark;
}
