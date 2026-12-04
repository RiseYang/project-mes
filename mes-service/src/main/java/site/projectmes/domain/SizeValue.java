package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.math.BigDecimal;

@Data
@TableName("mes_size_value")
public class SizeValue {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sizeItemId;

    private Long partId;

    /** 该部位尺寸，单位厘米 */
    private BigDecimal measureCm;
}
