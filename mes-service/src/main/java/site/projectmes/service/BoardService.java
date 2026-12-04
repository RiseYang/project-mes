package site.projectmes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import site.projectmes.domain.ProductionOrder;
import site.projectmes.mapper.ProductionOrderMapper;
import site.projectmes.mapper.ViewMapper;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BoardService {
    private static final TypeReference<List<Map<String, Object>>> LIST = new TypeReference<>() {
    };

    private final ViewMapper viewMapper;
    private final ProductionOrderMapper orderMapper;
    private final JsonCache cache;

    public Map<String, Object> summary() {
        List<Map<String, Object>> overdue = cache.get("mes:board:overdue", LIST);
        if (overdue == null) {
            overdue = viewMapper.overdue();
            cache.set("mes:board:overdue", overdue, Duration.ofSeconds(60));
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("overdue", overdue);
        data.put("overdueCount", overdue.size());
        data.put("openOrders", orderMapper.selectCount(new LambdaQueryWrapper<ProductionOrder>().notIn(ProductionOrder::getStatus, "DONE", "CLOSED", "CANCELLED")));
        data.put("lowStock", viewMapper.lowStock());
        data.put("recentScans", viewMapper.recentScans());
        data.put("handbook", viewMapper.handbookBalance());
        return data;
    }
}
