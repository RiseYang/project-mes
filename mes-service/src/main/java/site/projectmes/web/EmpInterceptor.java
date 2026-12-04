package site.projectmes.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;
import site.projectmes.common.EmpHolder;

public class EmpInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String raw = request.getHeader("X-Emp-Id");
        if (raw != null && !raw.isBlank()) {
            try {
                EmpHolder.set(Long.valueOf(raw.trim()));
            } catch (NumberFormatException ignored) {
                EmpHolder.clear();
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        EmpHolder.clear();
    }
}
