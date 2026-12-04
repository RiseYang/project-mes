package site.projectmes.web;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import site.projectmes.common.R;
import site.projectmes.service.FlowService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/flow")
@RequiredArgsConstructor
public class FlowController {
    private final FlowService flowService;

    @GetMapping("/orders/{id}/readiness")
    public R<?> readiness(@PathVariable Long id) {
        return R.ok(flowService.readiness(id));
    }

    @PostMapping("/production/{id}/fabric-check")
    public R<?> fabric(@PathVariable Long id) {
        return R.ok(flowService.fabricCheck(id));
    }

    @PostMapping("/orders/{id}/delivery")
    public R<?> delivery(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return R.ok(flowService.adjustDelivery(id, LocalDate.parse(body.get("date"))));
    }

    @PostMapping("/production/{id}/confirm")
    public R<?> confirm(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return R.ok(flowService.confirm(id, body.get("role"), body.get("comment")));
    }

    @GetMapping("/production/{id}/purchase-need")
    public R<?> purchase(@PathVariable Long id) {
        return R.ok(flowService.purchaseNeed(id));
    }

    @PostMapping("/production/{id}/schedule")
    public R<?> schedule(@PathVariable Long id) {
        return R.ok(flowService.schedule(id));
    }

    @PostMapping("/cut/start")
    public R<?> startCut(@RequestBody Map<String, Object> body) {
        return R.ok(flowService.startCut(longOf(body.get("productionOrderId")), String.valueOf(body.get("sizeCode")), decimal(body.get("orderQty"))));
    }

    @PostMapping("/cut/{id}/finish")
    public R<?> finishCut(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return R.ok(flowService.finishCut(id, decimal(body.get("actualQty")), String.valueOf(body.get("rackCode"))));
    }

    @PostMapping("/wash-print")
    public R<?> print(@RequestBody Map<String, Object> body) {
        return R.ok(flowService.printLabel(longOf(body.get("productionOrderId")), String.valueOf(body.get("version"))));
    }

    @PostMapping("/rfid")
    public R<?> rfid(@RequestBody Map<String, String> body) {
        return R.ok(flowService.bindRfid(body.get("tagCode"), body.get("serialCode")));
    }

    @PostMapping("/serial-ops")
    public R<?> op(@RequestBody Map<String, Object> body) {
        Boolean press = body.get("needPress") == null ? null : Boolean.valueOf(body.get("needPress").toString());
        return R.ok(flowService.operate(String.valueOf(body.get("serialCode")), String.valueOf(body.get("processCode")),
                String.valueOf(body.get("action")), press, body.get("remark") == null ? null : body.get("remark").toString()));
    }

    @PostMapping("/fg-in")
    public R<?> inbound(@RequestBody Map<String, Object> body) {
        return R.ok(flowService.inbound(longOf(body.get("productionOrderId")), longOf(body.get("warehouseId")),
                String.valueOf(body.get("location")), decimal(body.get("qty"))));
    }

    @PostMapping("/ship")
    public R<?> ship(@RequestBody Map<String, Object> body) {
        return R.ok(flowService.ship(longOf(body.get("productionOrderId")), decimal(body.get("qty"))));
    }

    @PostMapping("/orders/{id}/close")
    public R<?> close(@PathVariable Long id) {
        return R.ok(flowService.close(id));
    }

    @GetMapping("/trace")
    public R<?> trace(@RequestParam(required = false) String serialCode, @RequestParam(required = false) String productionNo) {
        return R.ok(flowService.trace(serialCode, productionNo));
    }

    @GetMapping("/exceptions")
    public R<?> exceptions() {
        return R.ok(flowService.exceptions());
    }

    private static Long longOf(Object value) {
        return Long.valueOf(value.toString());
    }

    private static BigDecimal decimal(Object value) {
        return new BigDecimal(value.toString());
    }
}
