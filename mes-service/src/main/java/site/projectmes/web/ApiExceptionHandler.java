package site.projectmes.web;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import site.projectmes.common.BizException;
import site.projectmes.common.R;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(BizException.class)
    public R<Void> biz(BizException ex) {
        return R.fail(ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public R<Void> integrity(DataIntegrityViolationException ex) {
        String message = ex.getMostSpecificCause().getMessage();
        log.warn("constraint {}", message);
        if (message != null && message.contains("Duplicate")) {
            return R.fail("编号或唯一项已存在");
        }
        if (message != null && message.toLowerCase().contains("foreign key")) {
            return R.fail("关联记录不存在，或仍被其他单据引用");
        }
        if (message != null && message.toLowerCase().contains("check")) {
            return R.fail("不满足表上的业务约束");
        }
        return R.fail("保存失败，请检查编号、外键和必填项");
    }

    @ExceptionHandler(Exception.class)
    public R<Void> other(Exception ex) {
        log.error("request failed", ex);
        return R.fail("系统处理失败");
    }
}
