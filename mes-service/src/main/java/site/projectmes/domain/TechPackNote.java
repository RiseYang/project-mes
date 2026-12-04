package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

@Data
@TableName("mes_tech_pack_note")
public class TechPackNote {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long packId;

    /** 班组/版型/一组/二组/三组/四组/整烫/仓库 */
    private String teamName;

    private Integer sortNo;

    /** 该组完成框说明 */
    private String noteText;
}
