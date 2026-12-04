package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

@Data
@TableName("mes_tech_pack_item")
public class TechPackItem {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long packId;

    /** 西服/西裤/马甲/通用 */
    private String section;

    /** 规格项编码，如 CHEST_POCKET、BUTTON */
    private String itemCode;

    /** 规格项名称，如 手巾袋、驳头、门襟钮扣 */
    private String itemName;

    /** 种类或做法，不记录用量 */
    private String itemValue;

    private Integer sortNo;
}
