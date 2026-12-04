package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

@Data
@TableName("mes_production_spec_item")
public class ProductionSpecItem {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long productionOrderId;

    private String section;

    private String itemCode;

    /** 纽扣、拉链、里布等 */
    private String itemName;

    /** 本单实际使用的种类。车间要看，这里不记用量 */
    private String itemValue;

    private Integer sortNo;
}
