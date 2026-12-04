package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;

@Data
@TableName("mes_tech_pack")
public class TechPack {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 一个产品对应一个技术资料包 */
    private Long productId;

    /** 技术资料包编号 */
    private String packCode;

    /** 款式说明，如 Havana Jetted 2 Button / Milano SA */
    private String styleText;

    /** 洗唛 MODEL，如 Tailored Fit Havana Suit */
    private String modelText;

    /** 上衣版型，套装可与主版型不同 */
    private Long jacketPatternId;

    /** 裤子版型 */
    private Long trouserPatternId;

    /** 马甲版型 */
    private Long vestPatternId;

    /** 成分 */
    private String composition;

    /** 主标 */
    private String mainLabel;

    /** 面料标 */
    private String fabricLabel;

    /** 成分标 */
    private String compositionLabel;

    /** 领标 */
    private String collarLabel;

    /** 纽扣种类 */
    private String buttonSpec;

    /** 拉链种类 */
    private String zipperSpec;

    /** 里布种类 */
    private String liningSpec;

    /** 袖里 */
    private String sleeveLiningSpec;

    /** 裤里 / 膝里 */
    private String trouserLiningSpec;

    /** 洗护，如 Dry Clean Only */
    private String careText;

    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
