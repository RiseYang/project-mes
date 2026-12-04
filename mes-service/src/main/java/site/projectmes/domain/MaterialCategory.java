package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

@Data
@TableName("mes_material_category")
public class MaterialCategory {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String categoryCode;

    /** 纸箱、织带、胸衬、线类、纽扣、面料、水洗唛等 */
    private String categoryName;

    private String materialKind;

    private Integer sortNo;
}
