package site.projectmes.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import site.projectmes.common.R;
import site.projectmes.dto.Forms;
import site.projectmes.service.BoardService;
import site.projectmes.service.BomService;
import site.projectmes.service.OrderService;
import site.projectmes.service.ProductService;
import site.projectmes.service.ProductionService;
import site.projectmes.service.QcService;
import site.projectmes.service.RewardService;
import site.projectmes.service.ScanService;
import site.projectmes.service.SizeService;
import site.projectmes.service.TechPackService;
import site.projectmes.service.WarehouseService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BizController {
    private final ProductService productService;
    private final SizeService sizeService;
    private final TechPackService techPackService;
    private final BomService bomService;
    private final OrderService orderService;
    private final ProductionService productionService;
    private final ScanService scanService;
    private final WarehouseService warehouseService;
    private final QcService qcService;
    private final BoardService boardService;
    private final RewardService rewardService;

    @GetMapping("/health")
    public R<String> health() {
        return R.ok("chuanghui-mes");
    }

    @GetMapping("/board")
    public R<Map<String, Object>> board() {
        return R.ok(boardService.summary());
    }

    @GetMapping("/products")
    public R<Map<String, Object>> products(@RequestParam(required = false) String keyword,
                                           @RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "20") long size) {
        return R.ok(productService.page(keyword, page, size));
    }

    @GetMapping("/products/{id}")
    public R<Map<String, Object>> product(@PathVariable Long id) {
        return R.ok(productService.detail(id));
    }

    @PostMapping("/products")
    public R<?> createProduct(@RequestBody Forms.ProductForm form) {
        return R.ok(productService.create(form));
    }

    @PutMapping("/products/{id}")
    public R<?> updateProduct(@PathVariable Long id, @RequestBody Forms.ProductForm form) {
        return R.ok(productService.update(id, form));
    }

    @PutMapping("/products/{id}/wash-label")
    public R<?> washLabel(@PathVariable Long id, @RequestBody Forms.WashLabelForm form) {
        return R.ok(productService.saveWashLabel(id, form));
    }

    @GetMapping("/products/{id}/tech-pack")
    public R<Map<String, Object>> techPack(@PathVariable Long id) {
        return R.ok(techPackService.byProduct(id));
    }

    @PutMapping("/products/{id}/tech-pack")
    public R<Map<String, Object>> saveTechPack(@PathVariable Long id, @RequestBody Forms.TechPackForm form) {
        return R.ok(techPackService.save(id, form));
    }

    @GetMapping("/size-charts")
    public R<Map<String, Object>> chart(@RequestParam Long patternId) {
        return R.ok(sizeService.chart(patternId));
    }

    @PostMapping("/size-charts")
    public R<Map<String, Object>> saveChart(@RequestBody Forms.SizeChartForm form) {
        return R.ok(sizeService.save(form));
    }

    @PostMapping(value = "/size-charts/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<Map<String, Object>> importChart(@RequestParam Long patternId,
                                              @RequestParam(required = false) String chartName,
                                              @RequestPart MultipartFile file) throws Exception {
        return R.ok(sizeService.importExcel(patternId, chartName, file));
    }

    @GetMapping("/size-charts/template")
    public ResponseEntity<byte[]> template() throws Exception {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=size-template.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(sizeService.template());
    }

    @GetMapping("/size/lookup")
    public R<List<Map<String, Object>>> lookup(@RequestParam(required = false) String patternCode,
                                               @RequestParam(required = false) String sizeCode,
                                               @RequestParam(required = false) String dropLabel,
                                               @RequestParam(required = false) String serialCode) {
        return R.ok(sizeService.lookup(patternCode, sizeCode, dropLabel, serialCode));
    }

    @GetMapping("/boms")
    public R<?> boms(@RequestParam(required = false) String kind) {
        return R.ok(bomService.list(kind));
    }

    @GetMapping("/boms/interchange")
    public R<?> interchange(@RequestParam(required = false) String bomCode) {
        return R.ok(bomService.interchange(bomCode));
    }

    @GetMapping("/boms/{id}")
    public R<Map<String, Object>> bom(@PathVariable Long id) {
        return R.ok(bomService.detail(id));
    }

    @PostMapping("/boms")
    public R<?> createBom(@RequestBody Forms.BomForm form) {
        return R.ok(bomService.create(form));
    }

    @PostMapping("/boms/{id}/items")
    public R<?> addBomItem(@PathVariable Long id, @RequestBody Forms.BomItemForm form) {
        return R.ok(bomService.addItem(id, form));
    }

    @PostMapping("/boms/items/{itemId}/delete")
    public R<Void> deleteBomItem(@PathVariable Long itemId) {
        bomService.deleteItem(itemId);
        return R.ok(null);
    }

    @PostMapping("/boms/substitute")
    public R<?> substitute(@RequestBody Forms.SubstituteForm form) {
        return R.ok(bomService.substitute(form));
    }

    @GetMapping("/customer-orders")
    public R<Map<String, Object>> orders(@RequestParam(required = false) String keyword,
                                         @RequestParam(defaultValue = "1") long page,
                                         @RequestParam(defaultValue = "20") long size) {
        return R.ok(orderService.page(keyword, page, size));
    }

    @GetMapping("/customer-orders/{id}")
    public R<Map<String, Object>> order(@PathVariable Long id) {
        return R.ok(orderService.detail(id));
    }

    @PostMapping("/customer-orders")
    public R<?> createOrder(@RequestBody Forms.CustomerOrderForm form) {
        return R.ok(orderService.create(form));
    }

    @PutMapping("/customer-orders/{id}/lines")
    public R<Map<String, Object>> replaceLines(@PathVariable Long id, @RequestBody Forms.CustomerOrderForm form) {
        return R.ok(orderService.replaceChildren(id, form));
    }

    @GetMapping("/production-orders")
    public R<Map<String, Object>> productions(@RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) String status,
                                              @RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "20") long size) {
        return R.ok(productionService.page(keyword, status, page, size));
    }

    @GetMapping("/production-orders/{id}")
    public R<Map<String, Object>> production(@PathVariable Long id) {
        return R.ok(productionService.detail(id));
    }

    @PostMapping("/production-orders")
    public R<?> createProduction(@RequestBody Forms.ProductionForm form) {
        return R.ok(productionService.create(form));
    }

    @PostMapping("/production-orders/{id}/split")
    public R<?> split(@PathVariable Long id, @RequestBody Forms.SplitForm form) {
        return R.ok(productionService.split(id, form));
    }

    @PostMapping("/production-orders/{id}/cut-reduce")
    public R<?> cutReduce(@PathVariable Long id, @RequestBody Forms.CutReduceForm form) {
        return R.ok(productionService.cutReduce(id, form));
    }

    @PutMapping("/production-orders/{id}/size-lines")
    public R<Map<String, Object>> sizes(@PathVariable Long id, @RequestBody List<Forms.SizeLineForm> lines) {
        return R.ok(productionService.saveSizes(id, lines));
    }

    @PutMapping("/production-orders/{id}/spec-items")
    public R<Map<String, Object>> specs(@PathVariable Long id, @RequestBody List<Forms.SpecItemForm> items) {
        return R.ok(productionService.saveSpecs(id, items));
    }

    @PostMapping("/production-orders/{id}/release")
    public R<Map<String, Object>> release(@PathVariable Long id) {
        return R.ok(productionService.release(id));
    }

    @PostMapping("/production-orders/{id}/ranges")
    public R<?> range(@PathVariable Long id, @RequestBody Forms.RangeForm form) {
        return R.ok(productionService.fillRange(id, form));
    }

    @PostMapping("/serial-ranges/{id}/release")
    public R<?> releaseRange(@PathVariable Long id) {
        return R.ok(productionService.releaseRange(id));
    }

    @PostMapping("/production-orders/{id}/adjust")
    public R<?> adjust(@PathVariable Long id, @RequestBody Forms.AdjustForm form) {
        return R.ok(productionService.adjust(id, form));
    }

    @PostMapping("/scans")
    public R<Map<String, Object>> scan(@RequestBody Forms.ScanForm form) {
        return R.ok(scanService.scan(form));
    }

    @GetMapping("/serials/trace")
    public R<Map<String, Object>> trace(@RequestParam String serialCode) {
        return R.ok(scanService.trace(serialCode));
    }

    @GetMapping("/handbooks/balance")
    public R<?> handbookBalance() {
        return R.ok(warehouseService.balance());
    }

    @PostMapping("/handbooks")
    public R<?> handbook(@RequestBody Forms.HandbookForm form) {
        return R.ok(warehouseService.receiveHandbook(form));
    }

    @PostMapping("/handbooks/export")
    public R<?> export(@RequestBody Forms.ExportForm form) {
        return R.ok(warehouseService.export(form));
    }

    @GetMapping("/inventory")
    public R<?> inventory() {
        return R.ok(warehouseService.inventory());
    }

    @PostMapping("/stock-in")
    public R<?> stockIn(@RequestBody Forms.StockInForm form) {
        return R.ok(warehouseService.stockIn(form));
    }

    @PostMapping("/stock-out")
    public R<?> stockOut(@RequestBody Forms.StockOutForm form) {
        return R.ok(warehouseService.stockOut(form));
    }

    @PostMapping("/stock-out/from-bom")
    public R<?> fromBom(@RequestBody Forms.BomIssueForm form) {
        return R.ok(warehouseService.issueBom(form));
    }

    @PostMapping("/purchases")
    public R<?> purchase(@RequestBody Map<String, Object> body) {
        Long supplierId = body.get("supplierId") == null ? null : Long.valueOf(body.get("supplierId").toString());
        Long customerOrderId = body.get("customerOrderId") == null ? null : Long.valueOf(body.get("customerOrderId").toString());
        String remark = body.get("remark") == null ? null : body.get("remark").toString();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> raw = (List<Map<String, Object>>) body.get("lines");
        List<Forms.StockLineForm> lines = raw == null ? List.of() : raw.stream().map(line -> new Forms.StockLineForm(
                line.get("accessoryId") == null ? null : Long.valueOf(line.get("accessoryId").toString()),
                line.get("fabricId") == null ? null : Long.valueOf(line.get("fabricId").toString()),
                line.get("qty") == null ? null : new java.math.BigDecimal(line.get("qty").toString()),
                line.get("location") == null ? null : line.get("location").toString(),
                line.get("remark") == null ? null : line.get("remark").toString()
        )).toList();
        return R.ok(warehouseService.purchase(supplierId, customerOrderId, remark, lines));
    }

    @GetMapping("/qc")
    public R<?> qc() {
        return R.ok(qcService.inspections());
    }

    @PostMapping("/qc")
    public R<Map<String, Object>> inspect(@RequestBody Forms.QcForm form) {
        return R.ok(qcService.inspect(form));
    }

    @GetMapping("/reworks")
    public R<?> reworks() {
        return R.ok(qcService.reworks());
    }

    @GetMapping("/reworks/{id}")
    public R<Map<String, Object>> rework(@PathVariable Long id) {
        return R.ok(qcService.reworkDetail(id));
    }

    @PostMapping("/reworks/{id}/logs")
    public R<?> reworkLog(@PathVariable Long id, @RequestBody Forms.ReworkLogForm form) {
        return R.ok(qcService.log(id, form));
    }

    @PostMapping("/rewards/preview")
    public R<Map<String, Object>> preview(@RequestBody Forms.RewardPreviewForm form) {
        return R.ok(rewardService.preview(form));
    }

    @GetMapping("/rewards/piece")
    public R<Map<String, Object>> piece(@RequestParam Long empId, @RequestParam(required = false) String month) {
        return R.ok(rewardService.piece(empId, month));
    }
}
