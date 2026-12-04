package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.math.BigDecimal;

@Data
@TableName("mes_size_part")
public class SizePart {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long chartId;

    /** 部位代号，如 A、B 或 1/2 Chest */
    private String partCode;

    /** 半胸围、后中长、腰围、内裤长等 */
    private String partNameCn;

    private String partNameEn;

    /** 公差，如 1.00 表示 ±1.00 */
    private BigDecimal tolerance;

    private String toleranceUnit;

    private Integer sortNo;
}
