package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.math.BigDecimal;

@Data
@TableName("mes_production_process")
public class ProductionProcess {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 生产单号 */
    private Long productionOrderId;

    /** 工序编号 */
    private Long processId;

    /** 负责团队：一组、二组、三组 */
    private String teamName;

    /** 工序员工 */
    private Long empId;

    private Integer isControlPoint;

    /** 本工序计划件数 */
    private BigDecimal planQty;

    /** 控制点、订单状态 */
    private String status;

    private String remark;
}
