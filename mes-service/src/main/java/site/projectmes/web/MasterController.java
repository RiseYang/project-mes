package site.projectmes.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import site.projectmes.common.BizException;
import site.projectmes.common.R;
import site.projectmes.domain.Accessory;
import site.projectmes.domain.Customer;
import site.projectmes.domain.CustomerPlan;
import site.projectmes.domain.DefectOption;
import site.projectmes.domain.Department;
import site.projectmes.domain.Employee;
import site.projectmes.domain.Equipment;
import site.projectmes.domain.Fabric;
import site.projectmes.domain.MaterialCategory;
import site.projectmes.domain.Pattern;
import site.projectmes.domain.Process;
import site.projectmes.domain.ProductBatch;
import site.projectmes.domain.RewardRule;
import site.projectmes.domain.Supplier;
import site.projectmes.domain.Warehouse;
import site.projectmes.mapper.AccessoryMapper;
import site.projectmes.mapper.CustomerMapper;
import site.projectmes.mapper.CustomerPlanMapper;
import site.projectmes.mapper.DefectOptionMapper;
import site.projectmes.mapper.DepartmentMapper;
import site.projectmes.mapper.EmployeeMapper;
import site.projectmes.mapper.EquipmentMapper;
import site.projectmes.mapper.FabricMapper;
import site.projectmes.mapper.MaterialCategoryMapper;
import site.projectmes.mapper.PatternMapper;
import site.projectmes.mapper.ProcessMapper;
import site.projectmes.mapper.ProductBatchMapper;
import site.projectmes.mapper.RewardRuleMapper;
import site.projectmes.mapper.SupplierMapper;
import site.projectmes.mapper.WarehouseMapper;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/master")
public class MasterController {
    private final ObjectMapper objectMapper;
    private final Map<String, MasterDef<?>> defs;

    public MasterController(ObjectMapper objectMapper, DepartmentMapper departments, EmployeeMapper employees, CustomerMapper customers,
                            SupplierMapper suppliers, WarehouseMapper warehouses, EquipmentMapper equipments, ProcessMapper processes,
                            DefectOptionMapper defects, RewardRuleMapper rewards, MaterialCategoryMapper categories, PatternMapper patterns,
                            FabricMapper fabrics, AccessoryMapper accessories, ProductBatchMapper batches, CustomerPlanMapper plans) {
        this.objectMapper = objectMapper;
        Map<String, MasterDef<?>> map = new LinkedHashMap<>();
        map.put("departments", def(departments, Department.class, "dept_code", "dept_name"));
        map.put("employees", def(employees, Employee.class, "emp_code", "emp_name", "role_name"));
        map.put("customers", def(customers, Customer.class, "customer_code", "customer_name"));
        map.put("suppliers", def(suppliers, Supplier.class, "supplier_code", "supplier_name"));
        map.put("warehouses", def(warehouses, Warehouse.class, "wh_code", "wh_name"));
        map.put("equipments", def(equipments, Equipment.class, "equip_code", "equip_name"));
        map.put("processes", def(processes, Process.class, "process_code", "process_name", "section_name"));
        map.put("defects", def(defects, DefectOption.class, "option_code", "option_text"));
        map.put("rewards", def(rewards, RewardRule.class, "rule_code", "rule_name"));
        map.put("categories", def(categories, MaterialCategory.class, "category_code", "category_name"));
        map.put("patterns", def(patterns, Pattern.class, "pattern_code", "pattern_name"));
        map.put("fabrics", def(fabrics, Fabric.class, "fabric_code", "fabric_name", "mill_name"));
        map.put("accessories", def(accessories, Accessory.class, "accessory_code", "accessory_name"));
        map.put("batches", def(batches, ProductBatch.class, "batch_code", "batch_name"));
        map.put("plans", def(plans, CustomerPlan.class, "plan_batch", "product_code", "fabric_code"));
        this.defs = map;
    }

    @GetMapping("/{resource}")
    public R<IPage<?>> page(@PathVariable String resource,
                           @RequestParam(defaultValue = "1") long page,
                           @RequestParam(defaultValue = "20") long size,
                           @RequestParam(required = false) String keyword) {
        MasterDef<?> def = require(resource);
        QueryWrapper<Object> query = new QueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            query.and(wrapper -> {
                for (int i = 0; i < def.search.size(); i++) {
                    if (i == 0) {
                        wrapper.like(def.search.get(i), keyword.trim());
                    } else {
                        wrapper.or().like(def.search.get(i), keyword.trim());
                    }
                }
            });
        }
        query.orderByDesc("id");
        return R.ok(select(def, page, size, query));
    }

    @GetMapping("/{resource}/{id}")
    public R<Object> get(@PathVariable String resource, @PathVariable Long id) {
        Object row = require(resource).mapper.selectById(id);
        if (row == null) {
            throw new BizException("记录不存在");
        }
        return R.ok(row);
    }

    @PostMapping("/{resource}")
    public R<Object> create(@PathVariable String resource, @RequestBody JsonNode body) throws Exception {
        MasterDef<?> def = require(resource);
        Object entity = objectMapper.treeToValue(body, def.type);
        setId(entity, null);
        insert(def, entity);
        return R.ok(def.mapper.selectById(idOf(entity)));
    }

    @PutMapping("/{resource}/{id}")
    public R<Object> update(@PathVariable String resource, @PathVariable Long id, @RequestBody JsonNode body) throws Exception {
        MasterDef<?> def = require(resource);
        if (def.mapper.selectById(id) == null) {
            throw new BizException("记录不存在");
        }
        Object entity = objectMapper.treeToValue(body, def.type);
        setId(entity, id);
        update(def, entity);
        return R.ok(def.mapper.selectById(id));
    }

    @DeleteMapping("/{resource}/{id}")
    public R<Void> delete(@PathVariable String resource, @PathVariable Long id) {
        require(resource).mapper.deleteById(id);
        return R.ok(null);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private IPage<?> select(MasterDef<?> def, long page, long size, QueryWrapper<Object> query) {
        return ((BaseMapper) def.mapper).selectPage(new Page<>(page, Math.min(size, 200)), query);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void insert(MasterDef<?> def, Object entity) {
        ((BaseMapper) def.mapper).insert(entity);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void update(MasterDef<?> def, Object entity) {
        ((BaseMapper) def.mapper).updateById(entity);
    }

    private MasterDef<?> require(String resource) {
        MasterDef<?> def = defs.get(resource);
        if (def == null) {
            throw new BizException("没有这个基础资料");
        }
        return def;
    }

    private static <T> MasterDef<T> def(BaseMapper<T> mapper, Class<T> type, String... search) {
        return new MasterDef<>(mapper, type, List.of(search));
    }

    private static void setId(Object entity, Long id) throws Exception {
        Field field = entity.getClass().getDeclaredField("id");
        field.setAccessible(true);
        field.set(entity, id);
    }

    private static Long idOf(Object entity) throws Exception {
        Field field = entity.getClass().getDeclaredField("id");
        field.setAccessible(true);
        return (Long) field.get(entity);
    }

    private record MasterDef<T>(BaseMapper<T> mapper, Class<T> type, List<String> search) {
    }
}
