package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("mes_production_order")
public class ProductionOrder {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 生产单号，如 NO.455，流水号后缀用此号 */
    private String productionNo;

    /** 关联客人订单 */
    private Long customerOrderId;

    /** 关联产品，从而引用技术资料包 */
    private Long productId;

    /** BOM编号 */
    private Long bomId;

    /** BOM名称快照 */
    private String bomName;

    /** 耗量，如 2.78（生产单头上的米耗） */
    private BigDecimal consumption;

    private String consumptionUnit;

    /** 面料号 */
    private Long fabricId;

    /** 面料色，如 Mid Blue */
    private String fabricColor;

    /** 手册号。用了面料要和手册记账 */
    private Long handbookId;

    /** 款式 */
    private String styleName;

    /** 版型 */
    private Long patternId;

    /** 洗唛MODEL */
    private String fitModel;

    /** 商标 */
    private String brandName;

    private String sellingRegion;

    private String transportMode;

    /** 件数合计 */
    private BigDecimal pieceQty;

    /** 下单日期 */
    private LocalDate orderDate;

    /** 生产日期 */
    private LocalDate productionDate;

    /** 交货日期。超过此日期提醒负责人 */
    private LocalDate deliveryDate;

    /** 提醒对象，跟单/负责人 */
    private Long ownerEmpId;

    /** 订单状态 */
    private String status;

    private String flowStatus;

    private Integer fabricReady;

    private Integer needPress;

    /** 正常 / 客人拆成空运单 / 布料多了加裁另开单 */
    private String splitType;

    /** 拆单或加裁时的来源生产单 */
    private Long parentProductionId;

    /** 布料少了减裁：只给裁剪部门确认的说明，不新开生产单 */
    private String cutReduceNote;

    private Long cutReduceConfirmedBy;

    private LocalDateTime cutReduceConfirmedAt;

    /** 技术部 */
    private String technician;

    /** 工车间 */
    private String workshopName;

    /** 采购部 */
    private String buyerName;

    /** 生产经理 */
    private String productionManager;

    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
