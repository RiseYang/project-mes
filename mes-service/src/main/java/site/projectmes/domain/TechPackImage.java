package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

@Data
@TableName("mes_tech_pack_image")
public class TechPackImage {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long packId;

    /** 表面主图、里部组合图、分图、商标/面料标图 */
    private String imageType;

    private String title;

    /** 图片 URL 或附件地址 */
    private String fileUrl;

    private Integer sortNo;
}
