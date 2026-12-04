package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;

@Data
@TableName("mes_equipment")
public class Equipment {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 设备编号 */
    private String equipCode;

    /** 设备名称 */
    private String equipName;

    /** 工业平板、条码扫描枪、打印机 */
    private String equipType;

    /** 设备型号 */
    private String modelNo;

    /** 所在工序站点 */
    private String station;

    /** 备注 */
    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
