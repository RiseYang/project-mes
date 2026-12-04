package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

@Data
@TableName("mes_defect_option")
public class DefectOption {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String optionCode;

    /** 问题描述选项，员工点选，管理员可追加 */
    private String optionText;

    private Integer isActive;

    private Integer sortNo;
}
