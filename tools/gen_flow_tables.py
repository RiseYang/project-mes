from pathlib import Path

root = Path(r"E:\projects\project-mes\mes-service\src\main\java\site\projectmes")
items = {
    "FlowException": ("mes_flow_exception", """
    private String exNo;
    private String exType;
    private Long customerOrderId;
    private Long productionOrderId;
    private Long serialId;
    private String materialCode;
    private String dutyRole;
    private String description;
    private String actionText;
    private String status;
    private String imageUrl;
    private Long openedBy;
    private Long handledBy;
    private java.time.LocalDateTime handledAt;
    private java.time.LocalDateTime createdAt;
"""),
    "ProductionConfirm": ("mes_production_confirm", """
    private Long productionOrderId;
    private String confirmRole;
    private Long empId;
    private String comment;
    private java.time.LocalDateTime confirmedAt;
"""),
    "CutTask": ("mes_cut_task", """
    private String taskNo;
    private Long productionOrderId;
    private String markerName;
    private String sizeCode;
    private java.math.BigDecimal orderQty;
    private java.math.BigDecimal actualQty;
    private java.math.BigDecimal toleranceRate;
    private String rackCode;
    private String status;
    private java.time.LocalDateTime startedAt;
    private java.time.LocalDateTime finishedAt;
    private Long createdBy;
"""),
    "WashPrint": ("mes_wash_print", """
    private String printNo;
    private Long productionOrderId;
    private Long productId;
    private String printVersion;
    private java.math.BigDecimal qty;
    private Long printedBy;
    private java.time.LocalDateTime printedAt;
    private Integer sentLine;
"""),
    "RfidBind": ("mes_rfid_bind", """
    private String tagCode;
    private Long serialId;
    private Long customerOrderId;
    private Long productionOrderId;
    private Long productId;
    private String sizeCode;
    private String dropLabel;
    private Long boundBy;
    private java.time.LocalDateTime boundAt;
"""),
    "SerialOp": ("mes_serial_op", """
    private Long serialId;
    private Long processId;
    private String action;
    private Long empId;
    private Long equipId;
    private String remark;
    private java.time.LocalDateTime operatedAt;
"""),
    "FgStock": ("mes_fg_stock", """
    private String stockNo;
    private Long productionOrderId;
    private Long customerOrderId;
    private Long productId;
    private String sizeCode;
    private Long warehouseId;
    private String location;
    private java.math.BigDecimal qty;
    private Long operatorId;
    private java.time.LocalDateTime stockedAt;
"""),
    "Shipment": ("mes_shipment", """
    private String shipNo;
    private Long customerOrderId;
    private Long productionOrderId;
    private java.math.BigDecimal qty;
    private java.time.LocalDate shipDate;
    private Long operatorId;
    private java.time.LocalDateTime createdAt;
"""),
    "Capacity": ("mes_capacity", """
    private java.time.LocalDate workDate;
    private java.math.BigDecimal dailyQty;
"""),
}
for name, (table, fields) in items.items():
    (root / "domain" / f"{name}.java").write_text(f"""package site.projectmes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("{table}")
public class {name} {{
    @TableId(type = IdType.AUTO)
    private Long id;
{fields}}}
""", encoding="utf-8")
    (root / "mapper" / f"{name}Mapper.java").write_text(f"""package site.projectmes.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import site.projectmes.domain.{name};

public interface {name}Mapper extends BaseMapper<{name}> {{
}}
""", encoding="utf-8")
print("ok", len(items))
