package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;

@Data
@TableName("mes_employee")
public class Employee {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 员工编号，如 YG008 */
    private String empCode;

    /** 姓名 */
    private String empName;

    /** 角色：跟单员、质检、组长、车间主任、仓库管理员、贴RFID标操作人、版师、技术部 */
    private String roleName;

    /** 关联部门表 */
    private Long deptId;

    /** 联系方式 */
    private String phone;

    /** 1在职 0停用 */
    private Integer isActive;

    /** 备注 */
    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
