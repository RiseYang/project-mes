package site.projectmes.flow;

import site.projectmes.common.BizException;
import site.projectmes.domain.Employee;

public final class RoleGate {
    private RoleGate() {
    }

    public static void allow(Employee employee, String... roles) {
        if (employee == null || employee.getIsActive() != null && employee.getIsActive() == 0) {
            throw new BizException("请先选择在职员工");
        }
        if ("管理员".equals(employee.getRoleName())) {
            return;
        }
        for (String role : roles) {
            if (role.equals(employee.getRoleName())) {
                return;
            }
        }
        throw new BizException("当前岗位「" + employee.getRoleName() + "」不能做这个操作");
    }
}
