package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.math.BigDecimal;

@Data
@TableName("mes_size_item")
public class SizeItem {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long chartId;

    /** 尺码编号，如 42、44、94，或规格单左侧 20、22 */
    private String sizeCode;

    /** 尺码名称，展示用，默认同尺码编号 */
    private String sizeName;

    /** L瘦长 S矮胖 R正常 */
    private String bodyGroup;

    /** 落差厘米。6 表示胸围比腰围大 6cm。裤子可空 */
    private BigDecimal dropCm;

    /** 落差标签：6R、7L、6S。与尺码编号合成唯一识别 */
    private String dropLabel;

    /** 关联产品表，可空（尺码归版型，不强制到某一个 Pcode） */
    private Long productId;

    /** 关联批次表 */
    private Long batchId;

    private String remark;
}
