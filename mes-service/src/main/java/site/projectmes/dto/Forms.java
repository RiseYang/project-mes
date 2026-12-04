package site.projectmes.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class Forms {
    private Forms() {
    }

    public record ProductForm(String productCode, String productName, Long patternId, String sizeRangeNote, String remark) {
    }

    public record WashLabelForm(String excelUrl, String contentNote, String remark) {
    }

    public record SizePartForm(String partCode, String partNameCn, String partNameEn, BigDecimal tolerance) {
    }

    public record SizeItemForm(String sizeCode, String sizeName, String bodyGroup, BigDecimal dropCm, String dropLabel,
                               String remark, Map<String, BigDecimal> measures) {
    }

    public record SizeChartForm(Long patternId, String chartName, String remark, List<SizePartForm> parts, List<SizeItemForm> items) {
    }

    public record TechImageForm(String imageType, String title, String fileUrl, Integer sortNo) {
    }

    public record TechItemForm(String section, String itemCode, String itemName, String itemValue, Integer sortNo) {
    }

    public record TechNoteForm(String teamName, Integer sortNo, String noteText) {
    }

    public record TechPackForm(String styleText, String modelText, Long jacketPatternId, Long trouserPatternId, Long vestPatternId,
                               String composition, String mainLabel, String fabricLabel, String compositionLabel, String collarLabel,
                               String buttonSpec, String zipperSpec, String liningSpec, String sleeveLiningSpec, String trouserLiningSpec,
                               String careText, String remark, List<TechItemForm> items, List<TechNoteForm> notes, List<TechImageForm> images) {
    }

    public record BomForm(String bomCode, String bomName, String bomKind, Long productId, Long accessoryId, Long parentBomId, String remark) {
    }

    public record BomItemForm(Long categoryId, Long accessoryId, Long fabricId, BigDecimal usageQty, Integer printedWashLabel,
                              String substituteGroup, Integer preferred, String remark) {
    }

    public record SubstituteForm(Long bomItemId, Long altItemId, Long productionOrderId, String reason) {
    }

    public record OrderLineForm(Long fabricId, String fabricMill, String fabricColorGroup, String fabricColor, String fabricComposition,
                                String originCountry, String buttonSpec, String hangerLoop, String trouserLining, String fabricDesign,
                                String sizeCode, String colorName, String description, String ean, BigDecimal unitPrice, String currency,
                                BigDecimal qty) {
    }

    public record OrderPropForm(String propName, String propValue) {
    }

    public record CustomerOrderForm(String orderNo, Long customerId, Long productId, String productType, Long patternId,
                                    String sellingRegion, LocalDate orderDate, LocalDate requestExFactory, LocalDate supplierExFactory,
                                    String transportMode, String packingInstruction, String remark, List<OrderLineForm> lines,
                                    List<OrderPropForm> props) {
    }

    public record SizeLineForm(String sectionName, String sizeCode, String dropLabel, Integer serialFrom, Integer serialTo,
                               BigDecimal qty, Integer sortNo) {
    }

    public record SpecItemForm(String section, String itemCode, String itemName, String itemValue, Integer sortNo) {
    }

    public record ProductionForm(String productionNo, Long customerOrderId, Long bomId, BigDecimal consumption, Long fabricId,
                                 String fabricColor, Long handbookId, String styleName, LocalDate orderDate, LocalDate productionDate,
                                 LocalDate deliveryDate, Long ownerEmpId, String technician, String workshopName, String buyerName,
                                 String productionManager, String remark, List<SizeLineForm> sizeLines, List<SpecItemForm> specItems) {
    }

    public record SplitForm(String productionNo, String splitType, LocalDate deliveryDate, String remark, List<SizeLineForm> sizeLines) {
    }

    public record CutReduceForm(String note) {
    }

    public record RangeForm(Long processId, Integer serialFrom, Integer serialTo, String remark) {
    }

    public record AdjustForm(Long processId, Integer serialFrom, Integer serialTo, Long fromEmpId, Long toEmpId,
                             BigDecimal assignedQty, String reason, String remark) {
    }

    public record ScanForm(String serialCode, String processCode, Long equipId, String result, String remark) {
    }

    public record HandbookLineForm(Long fabricId, String fabricCode, BigDecimal qty, String remark) {
    }

    public record HandbookForm(String handbookNo, Long customerId, LocalDate receivedDate, String remark, List<HandbookLineForm> lines) {
    }

    public record ExportForm(String handbookNo, String fabricCode, Long customerOrderId, Long productionOrderId, BigDecimal qty, LocalDate exportDate, String remark) {
    }

    public record StockLineForm(Long accessoryId, Long fabricId, BigDecimal qty, String location, String remark) {
    }

    public record StockInForm(Long purchaseId, Long warehouseId, Long handbookId, LocalDate inDate, String remark, List<StockLineForm> lines) {
    }

    public record StockOutForm(Long warehouseId, Long productionOrderId, Long handbookId, LocalDate outDate, String issueRoute, String remark, List<StockLineForm> lines) {
    }

    public record BomIssueForm(Long productionOrderId, Long warehouseId, String issueRoute) {
    }

    public record QcForm(String qcType, Long productionOrderId, BigDecimal qty, String qcResult, String serialCode,
                         Long defectOptionId, String problemDesc, String problemTeam, Boolean openRework, String remark,
                         String imageUrl, Long problemProcessId) {
    }

    public record ReworkLogForm(String progressStatus, Long nextProcessId, Long nextOwnerId, String reworkStatus, String remark) {
    }

    public record RewardPreviewForm(BigDecimal monthlyQty, BigDecimal leaveDays, Boolean absence, Boolean mistake) {
    }
}
