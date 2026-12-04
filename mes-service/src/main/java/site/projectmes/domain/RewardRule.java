package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

@Data
@TableName("mes_reward_rule")
public class RewardRule {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String ruleCode;

    private String ruleName;

    /** 文字规则，便于管理员改 */
    private String ruleText;

    /** 可计算参数 */
    private String paramJson;

    private Integer isActive;
}
