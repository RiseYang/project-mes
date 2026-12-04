package site.projectmes.flow;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import site.projectmes.common.EmpHolder;
import site.projectmes.domain.FlowException;
import site.projectmes.mapper.FlowExceptionMapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
@RequiredArgsConstructor
public class ExceptionLog {
    private final FlowExceptionMapper exceptionMapper;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void open(Long customerOrderId, Long productionOrderId, String type, String duty, String description) {
        FlowException row = new FlowException();
        row.setExNo("EX" + DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now()));
        row.setExType(type);
        row.setCustomerOrderId(customerOrderId);
        row.setProductionOrderId(productionOrderId);
        row.setDutyRole(duty);
        row.setDescription(description);
        row.setStatus("OPEN");
        row.setOpenedBy(EmpHolder.get());
        exceptionMapper.insert(row);
    }
}
