package site.projectmes.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import site.projectmes.common.BizException;
import site.projectmes.common.RewardCalculator;
import site.projectmes.domain.Employee;
import site.projectmes.domain.RewardRule;
import site.projectmes.dto.Forms;
import site.projectmes.mapper.EmployeeMapper;
import site.projectmes.mapper.RewardRuleMapper;
import site.projectmes.mapper.ViewMapper;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RewardService {
    private final RewardRuleMapper ruleMapper;
    private final EmployeeMapper employeeMapper;
    private final ViewMapper viewMapper;
    private final ObjectMapper objectMapper;

    public Map<String, Object> preview(Forms.RewardPreviewForm form) {
        BigDecimal leave = form.leaveDays() == null ? BigDecimal.ZERO : form.leaveDays();
        BigDecimal qty = form.monthlyQty() == null ? BigDecimal.ZERO : form.monthlyQty();
        boolean absence = Boolean.TRUE.equals(form.absence());
        boolean mistake = Boolean.TRUE.equals(form.mistake());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("manage", RewardCalculator.manage(rule("MANAGE"), leave, absence, mistake));
        data.put("output", RewardCalculator.output(rule("OUTPUT"), qty, leave));
        return data;
    }

    public Map<String, Object> piece(Long empId, String month) {
        Employee employee = employeeMapper.selectById(empId);
        if (employee == null) {
            throw new BizException("员工不存在");
        }
        YearMonth yearMonth = month == null || month.isBlank() ? YearMonth.now() : YearMonth.parse(month);
        List<Map<String, Object>> rows = viewMapper.pieceWage(empId, yearMonth.atDay(1).toString(), yearMonth.plusMonths(1).atDay(1).toString());
        BigDecimal wage = BigDecimal.ZERO;
        for (Map<String, Object> row : rows) {
            BigDecimal price = new BigDecimal(String.valueOf(row.get("unitPrice")));
            BigDecimal count = new BigDecimal(String.valueOf(row.get("qty")));
            BigDecimal amount = price.multiply(count);
            row.put("amount", amount);
            wage = wage.add(amount);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("employee", employee);
        data.put("month", yearMonth.toString());
        data.put("rows", rows);
        data.put("wage", wage);
        return data;
    }

    private JsonNode rule(String code) {
        RewardRule rule = ruleMapper.selectOne(new LambdaQueryWrapper<RewardRule>().eq(RewardRule::getRuleCode, code));
        if (rule == null || rule.getParamJson() == null) {
            return null;
        }
        try {
            return objectMapper.readTree(rule.getParamJson());
        } catch (Exception ex) {
            return null;
        }
    }
}
