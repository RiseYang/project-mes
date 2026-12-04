package site.projectmes.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface ViewMapper {

    @Select("""
            SELECT pattern_code AS patternCode, pattern_name AS patternName, chart_name AS chartName,
                   size_code AS sizeCode, size_name AS sizeName, body_group AS bodyGroup, drop_cm AS dropCm,
                   drop_label AS dropLabel, part_code AS partCode, part_name_cn AS partNameCn,
                   part_name_en AS partNameEn, tolerance AS tolerance, measure_cm AS measureCm
            FROM v_size_lookup
            WHERE pattern_code = #{patternCode}
              AND (#{sizeCode} IS NULL OR size_code = #{sizeCode})
              AND (#{dropLabel} IS NULL OR drop_label = #{dropLabel})
            ORDER BY size_code, drop_label, part_code
            """)
    List<Map<String, Object>> sizeLookup(@Param("patternCode") String patternCode,
                                         @Param("sizeCode") String sizeCode,
                                         @Param("dropLabel") String dropLabel);

    @Select("""
            SELECT production_no AS productionNo, customer_order_no AS customerOrderNo, customer_name AS customerName,
                   product_code AS productCode, product_name AS productName, delivery_date AS deliveryDate,
                   status AS status, piece_qty AS pieceQty, owner_name AS ownerName, overdue_days AS overdueDays
            FROM v_production_overdue
            ORDER BY overdue_days DESC, production_no
            """)
    List<Map<String, Object>> overdue();

    @Select("""
            SELECT handbook_no AS handbookNo, fabric_code AS fabricCode, fabric_name AS fabricName,
                   qty_in AS qtyIn, qty_exported AS qtyExported, qty_left AS qtyLeft, unit AS unit
            FROM v_handbook_balance
            ORDER BY handbook_no, fabric_code
            """)
    List<Map<String, Object>> handbookBalance();

    @Select("""
            SELECT bom_code AS bomCode, bom_name AS bomName, product_code AS productCode,
                   substitute_group AS substituteGroup, material_code AS materialCode, material_name AS materialName,
                   usage_qty AS usageQty, unit AS unit, is_preferred AS preferred
            FROM v_bom_interchange
            WHERE #{bomCode} IS NULL OR bom_code = #{bomCode}
            ORDER BY bom_code, substitute_group, preferred DESC, material_code
            """)
    List<Map<String, Object>> interchange(@Param("bomCode") String bomCode);

    @Select("""
            SELECT a.accessory_code AS accessoryCode, a.accessory_name AS accessoryName, a.unit AS unit,
                   a.alert_qty AS alertQty, IFNULL(SUM(i.qty), 0) AS qty, a.is_blank_wash_label AS blankWashLabel
            FROM mes_accessory a
            LEFT JOIN mes_inventory i ON i.accessory_id = a.id
            WHERE a.alert_qty > 0
            GROUP BY a.id, a.accessory_code, a.accessory_name, a.unit, a.alert_qty, a.is_blank_wash_label
            HAVING qty < a.alert_qty
            ORDER BY a.accessory_code
            """)
    List<Map<String, Object>> lowStock();

    @Select("""
            SELECT s.serial_code AS serialCode, p.process_name AS processName, e.emp_name AS empName,
                   sc.scan_result AS scanResult, sc.scanned_at AS scannedAt, po.production_no AS productionNo
            FROM mes_serial_scan sc
            JOIN mes_serial s ON s.id = sc.serial_id
            JOIN mes_process p ON p.id = sc.process_id
            JOIN mes_production_order po ON po.id = s.production_order_id
            LEFT JOIN mes_employee e ON e.id = sc.emp_id
            ORDER BY sc.id DESC
            LIMIT 12
            """)
    List<Map<String, Object>> recentScans();

    @Select("""
            SELECT p.id AS id, p.product_code AS productCode, p.product_name AS productName,
                   p.product_category AS productCategory, p.pattern_id AS patternId,
                   t.pattern_code AS patternCode, t.pattern_name AS patternName, p.is_active AS isActive, p.remark AS remark
            FROM mes_product p
            JOIN mes_pattern t ON t.id = p.pattern_id
            WHERE (#{keyword} IS NULL OR p.product_code LIKE #{keyword} OR p.product_name LIKE #{keyword} OR t.pattern_code LIKE #{keyword})
            ORDER BY p.id DESC
            LIMIT #{offset}, #{size}
            """)
    List<Map<String, Object>> products(@Param("keyword") String keyword, @Param("offset") long offset, @Param("size") long size);

    @Select("""
            SELECT COUNT(*) FROM mes_product p JOIN mes_pattern t ON t.id = p.pattern_id
            WHERE (#{keyword} IS NULL OR p.product_code LIKE #{keyword} OR p.product_name LIKE #{keyword} OR t.pattern_code LIKE #{keyword})
            """)
    long countProducts(@Param("keyword") String keyword);

    @Select("""
            SELECT o.id AS id, o.order_no AS orderNo, c.customer_name AS customerName, p.product_code AS productCode,
                   p.product_name AS productName, p.product_category AS productCategory, o.order_date AS orderDate,
                   o.request_ex_factory AS requestExFactory, o.transport_mode AS transportMode, o.selling_region AS sellingRegion,
                   o.product_id AS productId, o.customer_id AS customerId
            FROM mes_customer_order o
            JOIN mes_customer c ON c.id = o.customer_id
            JOIN mes_product p ON p.id = o.product_id
            WHERE (#{keyword} IS NULL OR o.order_no LIKE #{keyword} OR p.product_code LIKE #{keyword}
                OR p.product_name LIKE #{keyword} OR c.customer_name LIKE #{keyword})
            ORDER BY o.id DESC
            LIMIT #{offset}, #{size}
            """)
    List<Map<String, Object>> customerOrders(@Param("keyword") String keyword, @Param("offset") long offset, @Param("size") long size);

    @Select("""
            SELECT COUNT(*) FROM mes_customer_order o
            JOIN mes_customer c ON c.id = o.customer_id
            JOIN mes_product p ON p.id = o.product_id
            WHERE (#{keyword} IS NULL OR o.order_no LIKE #{keyword} OR p.product_code LIKE #{keyword}
                OR p.product_name LIKE #{keyword} OR c.customer_name LIKE #{keyword})
            """)
    long countCustomerOrders(@Param("keyword") String keyword);

    @Select("""
            SELECT po.id AS id, po.production_no AS productionNo, co.order_no AS orderNo, pr.product_code AS productCode,
                   pr.product_name AS productName, po.bom_name AS bomName, po.fabric_color AS fabricColor,
                   po.piece_qty AS pieceQty, po.delivery_date AS deliveryDate, po.status AS status, po.split_type AS splitType,
                   po.customer_order_id AS customerOrderId
            FROM mes_production_order po
            JOIN mes_customer_order co ON co.id = po.customer_order_id
            JOIN mes_product pr ON pr.id = po.product_id
            WHERE (#{keyword} IS NULL OR po.production_no LIKE #{keyword} OR co.order_no LIKE #{keyword} OR pr.product_code LIKE #{keyword})
              AND (#{status} IS NULL OR po.status = #{status})
            ORDER BY po.id DESC
            LIMIT #{offset}, #{size}
            """)
    List<Map<String, Object>> productions(@Param("keyword") String keyword, @Param("status") String status,
                                          @Param("offset") long offset, @Param("size") long size);

    @Select("""
            SELECT COUNT(*) FROM mes_production_order po
            JOIN mes_customer_order co ON co.id = po.customer_order_id
            JOIN mes_product pr ON pr.id = po.product_id
            WHERE (#{keyword} IS NULL OR po.production_no LIKE #{keyword} OR co.order_no LIKE #{keyword} OR pr.product_code LIKE #{keyword})
              AND (#{status} IS NULL OR po.status = #{status})
            """)
    long countProductions(@Param("keyword") String keyword, @Param("status") String status);

    @Select("""
            SELECT p.process_name AS processName, p.process_code AS processCode, p.unit_price AS unitPrice,
                   COUNT(DISTINCT sc.serial_id) AS qty
            FROM mes_serial_scan sc
            JOIN mes_process p ON p.id = sc.process_id
            WHERE sc.emp_id = #{empId} AND sc.scan_result = 'OK'
              AND sc.scanned_at >= #{from} AND sc.scanned_at < #{to}
            GROUP BY p.id, p.process_name, p.process_code, p.unit_price
            ORDER BY p.sort_no
            """)
    List<Map<String, Object>> pieceWage(@Param("empId") long empId, @Param("from") String from, @Param("to") String to);
}
