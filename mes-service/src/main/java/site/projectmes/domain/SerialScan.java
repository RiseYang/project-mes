package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;

@Data
@TableName("mes_serial_scan")
public class SerialScan {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long serialId;

    private Long processId;

    /** 扫描时的操作人/责任人 */
    private Long empId;

    /** 扫码枪或平板 */
    private Long equipId;

    private String scanResult;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime scannedAt;

    private String remark;
}
