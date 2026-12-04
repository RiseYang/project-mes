package site.projectmes.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import site.projectmes.domain.Department;
import site.projectmes.domain.Employee;
import site.projectmes.mapper.DepartmentMapper;
import site.projectmes.mapper.EmployeeMapper;

@Component
@RequiredArgsConstructor
public class DataInit implements CommandLineRunner {
    private final DepartmentMapper departmentMapper;
    private final EmployeeMapper employeeMapper;

    @Override
    public void run(String... args) {
        if (employeeMapper.selectCount(null) > 0) {
            return;
        }
        long follow = dept("GD", "跟单");
        long tech = dept("JS", "技术部");
        long cut = dept("CJ", "裁剪");
        long sew = dept("FZ", "缝制");
        long wh = dept("CK", "仓库");
        long qc = dept("ZJ", "质检");
        emp("YG001", "管理员", "管理员", tech);
        emp("YG008", "裁剪组长", "组长", cut);
        emp("YG009", "缝制组长", "组长", sew);
        emp("YG010", "仓库管理员", "仓库管理员", wh);
        emp("YG011", "质检", "质检", qc);
        emp("YG012", "版师", "版师", tech);
        emp("YG013", "跟单员", "跟单员", follow);
        emp("YG014", "技术员", "技术部", tech);
        emp("YG015", "采购", "采购", wh);
    }

    private long dept(String code, String name) {
        Department row = new Department();
        row.setDeptCode(code);
        row.setDeptName(name);
        departmentMapper.insert(row);
        return row.getId();
    }

    private void emp(String code, String name, String role, long deptId) {
        Employee row = new Employee();
        row.setEmpCode(code);
        row.setEmpName(name);
        row.setRoleName(role);
        row.setDeptId(deptId);
        row.setIsActive(1);
        employeeMapper.insert(row);
    }
}
