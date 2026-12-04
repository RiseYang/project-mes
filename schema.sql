*************************** 1. row ***************************
       Table: mes_accessory
Create Table: CREATE TABLE `mes_accessory` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `accessory_code` varchar(32) NOT NULL COMMENT '辅料编号',
  `warehouse_id` bigint unsigned DEFAULT NULL COMMENT '所在仓库',
  `category_id` bigint unsigned DEFAULT NULL COMMENT '辅料类型',
  `accessory_name` varchar(128) NOT NULL COMMENT '辅料名称',
  `spec` varchar(128) DEFAULT NULL COMMENT '规格',
  `image_url` varchar(500) DEFAULT NULL COMMENT '图片',
  `unit` varchar(16) NOT NULL DEFAULT '个' COMMENT '单位',
  `accessory_class` enum('FABRIC_LIKE','OTHER') NOT NULL DEFAULT 'OTHER' COMMENT '布料类（领底呢、里布，先裁再由裁剪房发料）/ 其他（拉链、线、纽扣，按BOM从辅料仓领）',
  `supplier_id` bigint unsigned DEFAULT NULL COMMENT '供应商',
  `purchase_price` decimal(12,4) DEFAULT NULL COMMENT '进价',
  `alert_qty` decimal(14,3) NOT NULL DEFAULT '0.000' COMMENT '库存预警。空白水洗唛在此预警',
  `is_blank_wash_label` tinyint NOT NULL DEFAULT '0' COMMENT '1=未打印空白水洗唛，只预警，不进成品BOM',
  `is_semi` tinyint NOT NULL DEFAULT '0' COMMENT '1=半成品，可挂自己的BOM',
  `remark` varchar(500) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_accessory_code` (`accessory_code`),
  KEY `idx_acc_supplier` (`supplier_id`),
  KEY `idx_acc_wh` (`warehouse_id`),
  KEY `fk_acc_cat` (`category_id`),
  CONSTRAINT `fk_acc_cat` FOREIGN KEY (`category_id`) REFERENCES `mes_material_category` (`id`),
  CONSTRAINT `fk_acc_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `mes_supplier` (`id`),
  CONSTRAINT `fk_acc_wh` FOREIGN KEY (`warehouse_id`) REFERENCES `mes_warehouse` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='4.2 辅料表。公司向供应商采购'

*************************** 1. row ***************************
       Table: mes_bom
Create Table: CREATE TABLE `mes_bom` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `bom_code` varchar(32) NOT NULL COMMENT 'BOM编号',
  `bom_name` varchar(128) NOT NULL COMMENT 'BOM名称',
  `product_id` bigint unsigned DEFAULT NULL COMMENT '成品BOM与产品一一对应。半成品BOM可空',
  `accessory_id` bigint unsigned DEFAULT NULL COMMENT '半成品辅料自己的物料单',
  `bom_kind` enum('PRODUCT','SEMI') NOT NULL DEFAULT 'PRODUCT',
  `parent_bom_id` bigint unsigned DEFAULT NULL COMMENT '半成品BOM挂到哪个成品BOM之下',
  `is_active` tinyint NOT NULL DEFAULT '1',
  `remark` varchar(500) DEFAULT NULL,
  `updated_by` bigint unsigned DEFAULT NULL COMMENT '技术部维护人',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_bom_code` (`bom_code`),
  UNIQUE KEY `uk_bom_product` (`product_id`),
  KEY `idx_bom_accessory` (`accessory_id`),
  KEY `fk_bom_parent` (`parent_bom_id`),
  KEY `fk_bom_editor` (`updated_by`),
  CONSTRAINT `fk_bom_accessory` FOREIGN KEY (`accessory_id`) REFERENCES `mes_accessory` (`id`),
  CONSTRAINT `fk_bom_editor` FOREIGN KEY (`updated_by`) REFERENCES `mes_employee` (`id`),
  CONSTRAINT `fk_bom_parent` FOREIGN KEY (`parent_bom_id`) REFERENCES `mes_bom` (`id`),
  CONSTRAINT `fk_bom_product` FOREIGN KEY (`product_id`) REFERENCES `mes_product` (`id`),
  CONSTRAINT `chk_bom_owner` CHECK ((((`bom_kind` = _utf8mb4'PRODUCT') and (`product_id` is not null)) or ((`bom_kind` = _utf8mb4'SEMI') and (`accessory_id` is not null))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='4.1 BOM表。一个产品一个BOM'

*************************** 1. row ***************************
       Table: mes_bom_item
Create Table: CREATE TABLE `mes_bom_item` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `bom_id` bigint unsigned NOT NULL,
  `line_no` int NOT NULL DEFAULT '1',
  `category_id` bigint unsigned DEFAULT NULL COMMENT '物料类型',
  `accessory_id` bigint unsigned DEFAULT NULL,
  `fabric_id` bigint unsigned DEFAULT NULL,
  `material_code` varchar(64) NOT NULL COMMENT '物料编号快照',
  `material_name` varchar(128) NOT NULL COMMENT '物料名称快照',
  `spec` varchar(128) DEFAULT NULL,
  `unit` varchar(16) NOT NULL COMMENT '单位',
  `usage_qty` decimal(14,4) NOT NULL COMMENT '单件用量，如 1.8 米面料、6 个纽扣',
  `is_printed_wash_label` tinyint NOT NULL DEFAULT '0' COMMENT '1=打印好的成品水洗唛，属于BOM物件',
  `substitute_group` varchar(32) DEFAULT NULL COMMENT '互换组。同BOM同组可互相替代，空=不可互换',
  `is_preferred` tinyint NOT NULL DEFAULT '1' COMMENT '1=主料 0=备选。交期不达标时采购改选备选',
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_bom_line` (`bom_id`,`line_no`),
  KEY `idx_bom_item_group` (`bom_id`,`substitute_group`),
  KEY `idx_bom_item_acc` (`accessory_id`),
  KEY `idx_bom_item_fab` (`fabric_id`),
  KEY `fk_bom_item_cat` (`category_id`),
  CONSTRAINT `fk_bom_item_acc` FOREIGN KEY (`accessory_id`) REFERENCES `mes_accessory` (`id`),
  CONSTRAINT `fk_bom_item_bom` FOREIGN KEY (`bom_id`) REFERENCES `mes_bom` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_bom_item_cat` FOREIGN KEY (`category_id`) REFERENCES `mes_material_category` (`id`),
  CONSTRAINT `fk_bom_item_fab` FOREIGN KEY (`fabric_id`) REFERENCES `mes_fabric` (`id`),
  CONSTRAINT `chk_bom_item_material` CHECK (((`accessory_id` is not null) or (`fabric_id` is not null)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='BOM明细。记录用量；互换物料共用 substitute_group'

*************************** 1. row ***************************
       Table: mes_bom_substitute_log
Create Table: CREATE TABLE `mes_bom_substitute_log` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `bom_item_id` bigint unsigned NOT NULL COMMENT '被替换的主料行',
  `alt_item_id` bigint unsigned NOT NULL COMMENT '选用的备选行，须同一 substitute_group',
  `production_order_id` bigint unsigned DEFAULT NULL COMMENT '用在哪张生产单，建单后回填',
  `stock_qty_at_pick` decimal(14,3) DEFAULT NULL COMMENT '选用时备选物料库存数',
  `picked_by` bigint unsigned DEFAULT NULL COMMENT '采购人工选择',
  `pick_reason` varchar(255) DEFAULT NULL COMMENT '如主料交期不达标',
  `picked_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_sub_log_item` (`bom_item_id`),
  KEY `fk_sub_alt` (`alt_item_id`),
  KEY `fk_sub_emp` (`picked_by`),
  KEY `fk_sub_po` (`production_order_id`),
  CONSTRAINT `fk_sub_alt` FOREIGN KEY (`alt_item_id`) REFERENCES `mes_bom_item` (`id`),
  CONSTRAINT `fk_sub_emp` FOREIGN KEY (`picked_by`) REFERENCES `mes_employee` (`id`),
  CONSTRAINT `fk_sub_main` FOREIGN KEY (`bom_item_id`) REFERENCES `mes_bom_item` (`id`),
  CONSTRAINT `fk_sub_po` FOREIGN KEY (`production_order_id`) REFERENCES `mes_production_order` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='BOM互换选用日志。人工选、记录当时库存'

*************************** 1. row ***************************
       Table: mes_customer
Create Table: CREATE TABLE `mes_customer` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `customer_code` varchar(32) NOT NULL COMMENT '客户编号',
  `customer_name` varchar(128) NOT NULL COMMENT '客户名称',
  `phone` varchar(64) DEFAULT NULL COMMENT '联系方式',
  `address` varchar(255) DEFAULT NULL COMMENT '地址',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_customer_code` (`customer_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='9.3 客户表'

*************************** 1. row ***************************
       Table: mes_customer_order
Create Table: CREATE TABLE `mes_customer_order` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `order_no` varchar(32) NOT NULL COMMENT '客人订单编号，如 207722、214095',
  `customer_id` bigint unsigned NOT NULL COMMENT '客户编号',
  `product_id` bigint unsigned NOT NULL COMMENT '一个客人订单只有一个产品名称',
  `product_type` varchar(32) DEFAULT NULL COMMENT '产品类型，如 Trousers、Jackets',
  `pattern_id` bigint unsigned DEFAULT NULL COMMENT '版型',
  `selling_region` varchar(64) DEFAULT NULL COMMENT '销售区域，如 USA、Netherlands',
  `portal_state` varchar(64) DEFAULT NULL COMMENT '导入：Portal order state',
  `order_date` date DEFAULT NULL COMMENT '下单日期',
  `request_ex_factory` date DEFAULT NULL COMMENT '希望出厂日期',
  `supplier_ex_factory` date DEFAULT NULL COMMENT '工厂确认出厂日期',
  `actual_ex_factory` date DEFAULT NULL COMMENT '实际出厂日期',
  `transport_mode` varchar(32) DEFAULT NULL COMMENT '运输方式 MOT：Sea、Air',
  `packing_instruction` varchar(500) DEFAULT NULL COMMENT '包装要求',
  `disclaimer` varchar(500) DEFAULT NULL,
  `plan_id` bigint unsigned DEFAULT NULL,
  `remark` varchar(1000) DEFAULT NULL COMMENT '备注，含加裁/拆单说明',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_cust_order_no` (`order_no`),
  KEY `idx_co_customer` (`customer_id`),
  KEY `idx_co_product` (`product_id`),
  KEY `idx_co_exfactory` (`request_ex_factory`),
  KEY `fk_co_pattern` (`pattern_id`),
  KEY `fk_co_plan` (`plan_id`),
  CONSTRAINT `fk_co_customer` FOREIGN KEY (`customer_id`) REFERENCES `mes_customer` (`id`),
  CONSTRAINT `fk_co_pattern` FOREIGN KEY (`pattern_id`) REFERENCES `mes_pattern` (`id`),
  CONSTRAINT `fk_co_plan` FOREIGN KEY (`plan_id`) REFERENCES `mes_customer_plan` (`id`),
  CONSTRAINT `fk_co_product` FOREIGN KEY (`product_id`) REFERENCES `mes_product` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='5.1 客人订单表。一个客人订单可对应多个生产订单'

*************************** 1. row ***************************
       Table: mes_customer_order_line
Create Table: CREATE TABLE `mes_customer_order_line` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `order_id` bigint unsigned NOT NULL COMMENT '客人订单编号',
  `product_id` bigint unsigned NOT NULL COMMENT '产品名称',
  `fabric_id` bigint unsigned DEFAULT NULL COMMENT '面料号',
  `fabric_mill` varchar(128) DEFAULT NULL COMMENT '面料厂家',
  `fabric_color_group` varchar(64) DEFAULT NULL COMMENT '面料色系',
  `fabric_color` varchar(64) DEFAULT NULL COMMENT '面料颜色',
  `fabric_composition` varchar(255) DEFAULT NULL COMMENT '面料成分',
  `origin_country` varchar(8) DEFAULT NULL COMMENT '成品生产国，如 CN',
  `button_spec` varchar(64) DEFAULT NULL COMMENT '纽扣',
  `hanger_loop` varchar(64) DEFAULT NULL COMMENT '领挂 Hangerloop',
  `trouser_lining` varchar(64) DEFAULT NULL COMMENT '裤里',
  `fabric_design` varchar(64) DEFAULT NULL COMMENT '面料图案',
  `size_code` varchar(16) NOT NULL COMMENT '尺码',
  `color_name` varchar(64) DEFAULT NULL COMMENT '颜色',
  `description` varchar(255) DEFAULT NULL COMMENT '导入的 Description',
  `ean` varchar(32) DEFAULT NULL,
  `unit_price` decimal(12,4) DEFAULT NULL,
  `currency` char(3) DEFAULT NULL COMMENT 'CCY',
  `qty` decimal(12,2) NOT NULL COMMENT '数量 Ordered',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_size` (`order_id`,`size_code`),
  KEY `idx_col_fabric` (`fabric_id`),
  KEY `fk_col_product` (`product_id`),
  CONSTRAINT `fk_col_fabric` FOREIGN KEY (`fabric_id`) REFERENCES `mes_fabric` (`id`),
  CONSTRAINT `fk_col_order` FOREIGN KEY (`order_id`) REFERENCES `mes_customer_order` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_col_product` FOREIGN KEY (`product_id`) REFERENCES `mes_product` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='5.2 客人订单明细。导入订单的尺码数量带到这里'

*************************** 1. row ***************************
       Table: mes_customer_order_prop
Create Table: CREATE TABLE `mes_customer_order_prop` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `order_id` bigint unsigned NOT NULL,
  `prop_name` varchar(64) NOT NULL COMMENT '导入的 Property name，如 Button、Fit、Composition',
  `prop_value` varchar(500) DEFAULT NULL COMMENT 'Property value',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_prop` (`order_id`,`prop_name`),
  CONSTRAINT `fk_order_prop` FOREIGN KEY (`order_id`) REFERENCES `mes_customer_order` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='客人订单导入的 Item properties，原样保留'

*************************** 1. row ***************************
       Table: mes_customer_plan
Create Table: CREATE TABLE `mes_customer_plan` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `plan_batch` varchar(32) NOT NULL COMMENT '计划批次，如 SS25、F25-1',
  `sample_code` varchar(32) DEFAULT NULL COMMENT 'Sample Code',
  `product_code` varchar(32) NOT NULL COMMENT 'P-code，对应产品编号',
  `fabric_code` varchar(64) DEFAULT NULL,
  `composition` varchar(255) DEFAULT NULL,
  `color_name` varchar(64) DEFAULT NULL,
  `design_name` varchar(64) DEFAULT NULL,
  `plan_qty` decimal(12,2) DEFAULT NULL COMMENT '计划件数，用于推算辅料采购',
  `request_date` date DEFAULT NULL COMMENT '希望出厂',
  `source_file` varchar(255) DEFAULT NULL COMMENT '如 SS25 production plan',
  `remark` varchar(500) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_plan_product` (`plan_batch`,`product_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='客人生产计划。按计划采购辅料，不替代正式客人订单'

*************************** 1. row ***************************
       Table: mes_defect_option
Create Table: CREATE TABLE `mes_defect_option` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `option_code` varchar(32) NOT NULL,
  `option_text` varchar(128) NOT NULL COMMENT '问题描述选项，员工点选，管理员可追加',
  `is_active` tinyint NOT NULL DEFAULT '1',
  `sort_no` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_defect_code` (`option_code`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='返工问题描述选项'

*************************** 1. row ***************************
       Table: mes_department
Create Table: CREATE TABLE `mes_department` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `dept_code` varchar(32) NOT NULL COMMENT '部门编号',
  `dept_name` varchar(64) NOT NULL COMMENT '部门',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dept_code` (`dept_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='9.2 部门表'

*************************** 1. row ***************************
       Table: mes_employee
Create Table: CREATE TABLE `mes_employee` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `emp_code` varchar(32) NOT NULL COMMENT '员工编号，如 YG008',
  `emp_name` varchar(64) NOT NULL COMMENT '姓名',
  `role_name` varchar(64) NOT NULL COMMENT '角色：跟单员、质检、组长、车间主任、仓库管理员、贴RFID标操作人、版师、技术部',
  `dept_id` bigint unsigned DEFAULT NULL COMMENT '关联部门表',
  `phone` varchar(32) DEFAULT NULL COMMENT '联系方式',
  `is_active` tinyint NOT NULL DEFAULT '1' COMMENT '1在职 0停用',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_emp_code` (`emp_code`),
  KEY `idx_emp_dept` (`dept_id`),
  KEY `idx_emp_role` (`role_name`),
  CONSTRAINT `fk_emp_dept` FOREIGN KEY (`dept_id`) REFERENCES `mes_department` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='9.1 员工表'

*************************** 1. row ***************************
       Table: mes_equipment
Create Table: CREATE TABLE `mes_equipment` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `equip_code` varchar(32) NOT NULL COMMENT '设备编号',
  `equip_name` varchar(64) NOT NULL COMMENT '设备名称',
  `equip_type` enum('PAD','SCANNER','PRINTER') NOT NULL COMMENT '工业平板、条码扫描枪、打印机',
  `model_no` varchar(64) DEFAULT NULL COMMENT '设备型号',
  `station` varchar(64) DEFAULT NULL COMMENT '所在工序站点',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_equip_code` (`equip_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='9.4 设备表'

*************************** 1. row ***************************
       Table: mes_fabric
Create Table: CREATE TABLE `mes_fabric` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `fabric_code` varchar(64) NOT NULL COMMENT '面料编号，如 711302/5、1548.20/18。约40-50个面料号',
  `fabric_name` varchar(128) NOT NULL COMMENT '面料名称',
  `color_name` varchar(64) DEFAULT NULL COMMENT '面料颜色',
  `color_group` varchar(64) DEFAULT NULL COMMENT '面料色系',
  `composition` varchar(255) DEFAULT NULL COMMENT '面料成分，如 100%羊毛、亚麻、丝',
  `design_name` varchar(64) DEFAULT NULL COMMENT '面料图案，如 Plain、Check',
  `mill_name` varchar(128) DEFAULT NULL COMMENT '面料厂家',
  `unit` varchar(16) NOT NULL DEFAULT '米' COMMENT '单位',
  `image_url` varchar(500) DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_fabric_code` (`fabric_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='4.3 面料表。客人采购后入库。一个面料号可对应多个产品名称'

*************************** 1. row ***************************
       Table: mes_fabric_handbook
Create Table: CREATE TABLE `mes_fabric_handbook` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `handbook_no` varchar(32) NOT NULL COMMENT '面料手册号，如 B402224A0001。同一批面料一本手册',
  `customer_id` bigint unsigned DEFAULT NULL COMMENT '面料与客户关联，面料由客户提供',
  `received_date` date DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_handbook_no` (`handbook_no`),
  KEY `fk_handbook_customer` (`customer_id`),
  CONSTRAINT `fk_handbook_customer` FOREIGN KEY (`customer_id`) REFERENCES `mes_customer` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='4.4 面料手册'

*************************** 1. row ***************************
       Table: mes_fabric_handbook_line
Create Table: CREATE TABLE `mes_fabric_handbook_line` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `handbook_id` bigint unsigned NOT NULL,
  `fabric_id` bigint unsigned NOT NULL COMMENT '关联面料表。一本手册可含多个面料号',
  `qty` decimal(14,3) NOT NULL COMMENT '入库米数',
  `unit` varchar(16) NOT NULL DEFAULT '米',
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_handbook_fabric` (`handbook_id`,`fabric_id`),
  KEY `fk_hb_line_fabric` (`fabric_id`),
  CONSTRAINT `fk_hb_line_book` FOREIGN KEY (`handbook_id`) REFERENCES `mes_fabric_handbook` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_hb_line_fabric` FOREIGN KEY (`fabric_id`) REFERENCES `mes_fabric` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='面料手册明细'

*************************** 1. row ***************************
       Table: mes_handbook_export
Create Table: CREATE TABLE `mes_handbook_export` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `handbook_line_id` bigint unsigned NOT NULL,
  `customer_order_id` bigint unsigned DEFAULT NULL COMMENT '出口报关对应的客人订单，多个订单分摊同一手册',
  `production_order_id` bigint unsigned DEFAULT NULL,
  `qty` decimal(14,3) NOT NULL COMMENT '本单扣减米数',
  `export_date` date DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_hb_export_line` (`handbook_line_id`),
  KEY `idx_hb_export_order` (`customer_order_id`),
  KEY `fk_hbe_po` (`production_order_id`),
  CONSTRAINT `fk_hbe_co` FOREIGN KEY (`customer_order_id`) REFERENCES `mes_customer_order` (`id`),
  CONSTRAINT `fk_hbe_line` FOREIGN KEY (`handbook_line_id`) REFERENCES `mes_fabric_handbook_line` (`id`),
  CONSTRAINT `fk_hbe_po` FOREIGN KEY (`production_order_id`) REFERENCES `mes_production_order` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='面料手册出口扣数。多个订单对应同一手册时按单减少数量'

*************************** 1. row ***************************
       Table: mes_inventory
Create Table: CREATE TABLE `mes_inventory` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `stock_code` varchar(32) NOT NULL COMMENT '库存编号',
  `warehouse_id` bigint unsigned NOT NULL COMMENT '仓库信息',
  `location` varchar(64) NOT NULL DEFAULT '' COMMENT '摆放位置，空串表示未指定',
  `accessory_id` bigint unsigned DEFAULT NULL COMMENT '辅料',
  `fabric_id` bigint unsigned DEFAULT NULL COMMENT '面料',
  `material_name` varchar(128) NOT NULL COMMENT '物料名称',
  `spec` varchar(128) DEFAULT NULL COMMENT '规格型号',
  `unit` varchar(16) NOT NULL,
  `qty` decimal(14,3) NOT NULL DEFAULT '0.000' COMMENT '库存数量',
  `remark` varchar(500) DEFAULT NULL,
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stock_code` (`stock_code`),
  UNIQUE KEY `uk_stock_acc` (`warehouse_id`,`accessory_id`,`location`),
  UNIQUE KEY `uk_stock_fab` (`warehouse_id`,`fabric_id`,`location`),
  KEY `fk_inv_acc` (`accessory_id`),
  KEY `fk_inv_fab` (`fabric_id`),
  CONSTRAINT `fk_inv_acc` FOREIGN KEY (`accessory_id`) REFERENCES `mes_accessory` (`id`),
  CONSTRAINT `fk_inv_fab` FOREIGN KEY (`fabric_id`) REFERENCES `mes_fabric` (`id`),
  CONSTRAINT `fk_inv_wh` FOREIGN KEY (`warehouse_id`) REFERENCES `mes_warehouse` (`id`),
  CONSTRAINT `chk_inv_material` CHECK ((((`accessory_id` is not null) and (`fabric_id` is null)) or ((`accessory_id` is null) and (`fabric_id` is not null))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='8.1 物料库存表。面料或辅料，按仓库+库位'

*************************** 1. row ***************************
       Table: mes_material_category
Create Table: CREATE TABLE `mes_material_category` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `category_code` varchar(32) NOT NULL,
  `category_name` varchar(32) NOT NULL COMMENT '纸箱、织带、胸衬、线类、纽扣、面料、水洗唛等',
  `material_kind` enum('ACCESSORY','FABRIC','SEMI','PACKING') NOT NULL DEFAULT 'ACCESSORY',
  `sort_no` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_mat_cat` (`category_code`)
) ENGINE=InnoDB AUTO_INCREMENT=23 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='物料类型字典（BOM 物料类型）'

*************************** 1. row ***************************
       Table: mes_pattern
Create Table: CREATE TABLE `mes_pattern` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `pattern_code` varchar(32) NOT NULL COMMENT '版型编号，如 J1B001、T2A047 Vigo。版型图在第三方工具，裁床按此编号取图',
  `pattern_name` varchar(128) NOT NULL COMMENT '版型名称',
  `garment_type` enum('JACKET','TROUSER','VEST','COAT','SUIT','OTHER') NOT NULL DEFAULT 'OTHER' COMMENT '上衣/裤子/马甲/大衣/套装',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pattern_code` (`pattern_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='3.2 版型表。一个版型关联多个产品'

*************************** 1. row ***************************
       Table: mes_process
Create Table: CREATE TABLE `mes_process` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `process_code` varchar(32) NOT NULL COMMENT '工序编号',
  `process_name` varchar(64) NOT NULL COMMENT '工序名',
  `section_name` varchar(32) NOT NULL COMMENT '所属工段：裁剪、发料、缝制、整烫、终检、客户检验',
  `is_control_point` tinyint NOT NULL DEFAULT '0' COMMENT '1=控制点。流程以控制点为主',
  `is_scan_process` tinyint NOT NULL DEFAULT '0' COMMENT '是否扫码工序',
  `price_group` varchar(32) DEFAULT NULL COMMENT '同一组的 2～3 道工序合计一个工价，单价记在组内代表工序',
  `unit_price` decimal(10,4) NOT NULL DEFAULT '0.0000' COMMENT '工序单价',
  `manage_reward` decimal(8,4) NOT NULL DEFAULT '0.0000' COMMENT '管理奖励基准分，默认 0.02',
  `output_reward` decimal(8,4) NOT NULL DEFAULT '0.0000' COMMENT '产量奖励基准分，月产量达到门槛 0.02',
  `standard_minutes` decimal(8,2) DEFAULT NULL COMMENT '工序工时（分钟）',
  `sort_no` int NOT NULL DEFAULT '0',
  `is_active` tinyint NOT NULL DEFAULT '1',
  `remark` varchar(500) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_process_code` (`process_code`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='6.4 工序主数据。管理员维护工序及计价'

*************************** 1. row ***************************
       Table: mes_process_adjust
Create Table: CREATE TABLE `mes_process_adjust` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `adjust_no` varchar(32) NOT NULL COMMENT '调整后的编号',
  `production_order_id` bigint unsigned NOT NULL COMMENT '生产单号',
  `process_id` bigint unsigned NOT NULL COMMENT '工序编号',
  `serial_from` smallint DEFAULT NULL COMMENT '流水号起',
  `serial_to` smallint DEFAULT NULL COMMENT '流水号止',
  `from_emp_id` bigint unsigned DEFAULT NULL COMMENT '原工序员工',
  `to_emp_id` bigint unsigned NOT NULL COMMENT '调整后工序员工',
  `assigned_qty` decimal(10,2) NOT NULL COMMENT '调整后分配件数，如 YG008:200',
  `reason` varchar(255) DEFAULT NULL COMMENT '调整原因',
  `adjusted_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '调整时间',
  `adjusted_by` bigint unsigned DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_adjust_no` (`adjust_no`),
  KEY `idx_adjust_po` (`production_order_id`),
  KEY `fk_adj_process` (`process_id`),
  KEY `fk_adj_from` (`from_emp_id`),
  KEY `fk_adj_to` (`to_emp_id`),
  KEY `fk_adj_by` (`adjusted_by`),
  CONSTRAINT `fk_adj_by` FOREIGN KEY (`adjusted_by`) REFERENCES `mes_employee` (`id`),
  CONSTRAINT `fk_adj_from` FOREIGN KEY (`from_emp_id`) REFERENCES `mes_employee` (`id`),
  CONSTRAINT `fk_adj_po` FOREIGN KEY (`production_order_id`) REFERENCES `mes_production_order` (`id`),
  CONSTRAINT `fk_adj_process` FOREIGN KEY (`process_id`) REFERENCES `mes_process` (`id`),
  CONSTRAINT `fk_adj_to` FOREIGN KEY (`to_emp_id`) REFERENCES `mes_employee` (`id`),
  CONSTRAINT `chk_adj_serial` CHECK ((((`serial_from` is null) and (`serial_to` is null)) or ((`serial_from` between 0 and 9999) and (`serial_to` between 0 and 9999) and (`serial_from` <= `serial_to`))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='6.5 工序调整表。管理员维护'

*************************** 1. row ***************************
       Table: mes_product
Create Table: CREATE TABLE `mes_product` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `product_code` varchar(32) NOT NULL COMMENT '产品编号 Pcode。B单裤 C单西服 P套装 W单马甲 J大衣，编号逐年增加',
  `product_name` varchar(128) NOT NULL COMMENT '产品名称。大货：一个产品名称对应多个订单，一个订单只有一个产品名称',
  `pattern_id` bigint unsigned NOT NULL COMMENT '关联版型表。一个产品只能关联一个主版型',
  `product_category` varchar(16) GENERATED ALWAYS AS ((case left(`product_code`,1) when _utf8mb4'B' then _utf8mb4'单裤' when _utf8mb4'C' then _utf8mb4'单西服' when _utf8mb4'P' then _utf8mb4'套装' when _utf8mb4'W' then _utf8mb4'单马甲' when _utf8mb4'J' then _utf8mb4'大衣' else _utf8mb4'其他' end)) STORED COMMENT '由产品编号首字母生成',
  `size_range_note` varchar(255) DEFAULT NULL COMMENT '产品尺码范围说明，具体尺寸在尺码表',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `is_active` tinyint NOT NULL DEFAULT '1',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_product_code` (`product_code`),
  KEY `idx_product_pattern` (`pattern_id`),
  KEY `idx_product_category` (`product_category`),
  CONSTRAINT `fk_product_pattern` FOREIGN KEY (`pattern_id`) REFERENCES `mes_pattern` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='3.1 产品表'

*************************** 1. row ***************************
       Table: mes_product_batch
Create Table: CREATE TABLE `mes_product_batch` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `batch_code` varchar(32) NOT NULL COMMENT '产品批次，尺码表关联用，如 S25-3、F25-1',
  `batch_name` varchar(64) DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_batch_code` (`batch_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='产品批次表（尺码表「关联批次表」）'

*************************** 1. row ***************************
       Table: mes_production_order
Create Table: CREATE TABLE `mes_production_order` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `production_no` varchar(32) NOT NULL COMMENT '生产单号，如 NO.455，流水号后缀用此号',
  `customer_order_id` bigint unsigned NOT NULL COMMENT '关联客人订单',
  `product_id` bigint unsigned NOT NULL COMMENT '关联产品，从而引用技术资料包',
  `bom_id` bigint unsigned DEFAULT NULL COMMENT 'BOM编号',
  `bom_name` varchar(128) DEFAULT NULL COMMENT 'BOM名称快照',
  `consumption` decimal(10,3) DEFAULT NULL COMMENT '耗量，如 2.78（生产单头上的米耗）',
  `consumption_unit` varchar(16) DEFAULT '米',
  `fabric_id` bigint unsigned DEFAULT NULL COMMENT '面料号',
  `fabric_color` varchar(64) DEFAULT NULL COMMENT '面料色，如 Mid Blue',
  `handbook_id` bigint unsigned DEFAULT NULL COMMENT '手册号。用了面料要和手册记账',
  `style_name` varchar(128) DEFAULT NULL COMMENT '款式',
  `pattern_id` bigint unsigned DEFAULT NULL COMMENT '版型',
  `fit_model` varchar(255) DEFAULT NULL COMMENT '洗唛MODEL',
  `brand_name` varchar(64) DEFAULT NULL COMMENT '商标',
  `selling_region` varchar(64) DEFAULT NULL,
  `transport_mode` varchar(32) DEFAULT NULL,
  `piece_qty` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '件数合计',
  `order_date` date DEFAULT NULL COMMENT '下单日期',
  `production_date` date DEFAULT NULL COMMENT '生产日期',
  `delivery_date` date DEFAULT NULL COMMENT '交货日期。超过此日期提醒负责人',
  `owner_emp_id` bigint unsigned DEFAULT NULL COMMENT '提醒对象，跟单/负责人',
  `status` enum('DRAFT','RELEASED','CUTTING','SEWING','IRONING','QC','DONE','CLOSED','CANCELLED') NOT NULL DEFAULT 'DRAFT' COMMENT '订单状态',
  `split_type` enum('NORMAL','AIR_SPLIT','EXTRA_CUT') NOT NULL DEFAULT 'NORMAL' COMMENT '正常 / 客人拆成空运单 / 布料多了加裁另开单',
  `parent_production_id` bigint unsigned DEFAULT NULL COMMENT '拆单或加裁时的来源生产单',
  `cut_reduce_note` varchar(500) DEFAULT NULL COMMENT '布料少了减裁：只给裁剪部门确认的说明，不新开生产单',
  `cut_reduce_confirmed_by` bigint unsigned DEFAULT NULL,
  `cut_reduce_confirmed_at` datetime(3) DEFAULT NULL,
  `technician` varchar(64) DEFAULT NULL COMMENT '技术部',
  `workshop_name` varchar(64) DEFAULT NULL COMMENT '工车间',
  `buyer_name` varchar(64) DEFAULT NULL COMMENT '采购部',
  `production_manager` varchar(64) DEFAULT NULL COMMENT '生产经理',
  `remark` varchar(1000) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_production_no` (`production_no`),
  KEY `idx_po_order` (`customer_order_id`),
  KEY `idx_po_product` (`product_id`),
  KEY `idx_po_delivery` (`delivery_date`,`status`),
  KEY `idx_po_handbook` (`handbook_id`),
  KEY `fk_po_bom` (`bom_id`),
  KEY `fk_po_fabric` (`fabric_id`),
  KEY `fk_po_pattern` (`pattern_id`),
  KEY `fk_po_owner` (`owner_emp_id`),
  KEY `fk_po_parent` (`parent_production_id`),
  KEY `fk_po_cut_emp` (`cut_reduce_confirmed_by`),
  CONSTRAINT `fk_po_bom` FOREIGN KEY (`bom_id`) REFERENCES `mes_bom` (`id`),
  CONSTRAINT `fk_po_co` FOREIGN KEY (`customer_order_id`) REFERENCES `mes_customer_order` (`id`),
  CONSTRAINT `fk_po_cut_emp` FOREIGN KEY (`cut_reduce_confirmed_by`) REFERENCES `mes_employee` (`id`),
  CONSTRAINT `fk_po_fabric` FOREIGN KEY (`fabric_id`) REFERENCES `mes_fabric` (`id`),
  CONSTRAINT `fk_po_handbook` FOREIGN KEY (`handbook_id`) REFERENCES `mes_fabric_handbook` (`id`),
  CONSTRAINT `fk_po_owner` FOREIGN KEY (`owner_emp_id`) REFERENCES `mes_employee` (`id`),
  CONSTRAINT `fk_po_parent` FOREIGN KEY (`parent_production_id`) REFERENCES `mes_production_order` (`id`),
  CONSTRAINT `fk_po_pattern` FOREIGN KEY (`pattern_id`) REFERENCES `mes_pattern` (`id`),
  CONSTRAINT `fk_po_product` FOREIGN KEY (`product_id`) REFERENCES `mes_product` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='6.1 生产订单表。跟踪下单到交付。流水号是区间，不放在本表字段里'

*************************** 1. row ***************************
       Table: mes_production_process
Create Table: CREATE TABLE `mes_production_process` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `production_order_id` bigint unsigned NOT NULL COMMENT '生产单号',
  `process_id` bigint unsigned NOT NULL COMMENT '工序编号',
  `team_name` varchar(32) DEFAULT NULL COMMENT '负责团队：一组、二组、三组',
  `emp_id` bigint unsigned DEFAULT NULL COMMENT '工序员工',
  `is_control_point` tinyint NOT NULL DEFAULT '0',
  `plan_qty` decimal(12,2) DEFAULT NULL COMMENT '本工序计划件数',
  `status` varchar(32) DEFAULT NULL COMMENT '控制点、订单状态',
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_po_process` (`production_order_id`,`process_id`,`team_name`),
  KEY `idx_pp_emp` (`emp_id`),
  KEY `fk_pp_process` (`process_id`),
  CONSTRAINT `fk_pp_emp` FOREIGN KEY (`emp_id`) REFERENCES `mes_employee` (`id`),
  CONSTRAINT `fk_pp_po` FOREIGN KEY (`production_order_id`) REFERENCES `mes_production_order` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_pp_process` FOREIGN KEY (`process_id`) REFERENCES `mes_process` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='生产单工序派工。工序定义在主数据，人员与团队按单分配'

*************************** 1. row ***************************
       Table: mes_production_size_line
Create Table: CREATE TABLE `mes_production_size_line` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `production_order_id` bigint unsigned NOT NULL,
  `section_name` varchar(64) DEFAULT NULL COMMENT '款式分组，如 二粒扣半里平驳头、身双开叉',
  `size_code` varchar(16) NOT NULL COMMENT '型号，如 42、94',
  `drop_label` varchar(8) NOT NULL COMMENT '落差，如 6R、7L',
  `spec_label` varchar(16) DEFAULT NULL COMMENT '规格显示，如 42 6R',
  `serial_from` smallint DEFAULT NULL COMMENT '该尺码流水号起，含',
  `serial_to` smallint DEFAULT NULL COMMENT '该尺码流水号止，含',
  `qty` decimal(10,2) NOT NULL COMMENT '件数',
  `sort_no` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_pos_order` (`production_order_id`,`sort_no`),
  CONSTRAINT `fk_pos_order` FOREIGN KEY (`production_order_id`) REFERENCES `mes_production_order` (`id`) ON DELETE CASCADE,
  CONSTRAINT `chk_serial_bounds` CHECK ((((`serial_from` is null) and (`serial_to` is null)) or ((`serial_from` between 0 and 9999) and (`serial_to` between 0 and 9999) and (`serial_from` <= `serial_to`))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='生产单尺码明细。右侧型号/落差/规格/流水号区间/件数'

*************************** 1. row ***************************
       Table: mes_production_spec_item
Create Table: CREATE TABLE `mes_production_spec_item` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `production_order_id` bigint unsigned NOT NULL,
  `section` enum('JACKET','TROUSER','VEST','COMMON') NOT NULL DEFAULT 'COMMON',
  `item_code` varchar(64) NOT NULL,
  `item_name` varchar(64) NOT NULL COMMENT '纽扣、拉链、里布等',
  `item_value` varchar(500) DEFAULT NULL COMMENT '本单实际使用的种类。车间要看，这里不记用量',
  `sort_no` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_po_spec` (`production_order_id`,`section`,`item_code`),
  CONSTRAINT `fk_po_spec` FOREIGN KEY (`production_order_id`) REFERENCES `mes_production_order` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='生产单材料种类快照。从技术资料包带出，可按本单改种类；用量仍以BOM为准'

*************************** 1. row ***************************
       Table: mes_production_task
Create Table: CREATE TABLE `mes_production_task` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `task_no` varchar(32) NOT NULL COMMENT '任务编号',
  `plan_desc` varchar(128) DEFAULT NULL COMMENT '工序计划',
  `process_id` bigint unsigned DEFAULT NULL COMMENT '工序编号',
  `control_status` varchar(64) DEFAULT NULL COMMENT '控制点、订单状态',
  `customer_order_id` bigint unsigned NOT NULL COMMENT '客户订单编号',
  `production_order_id` bigint unsigned NOT NULL COMMENT '生产编号',
  `team_name` varchar(32) DEFAULT NULL COMMENT '负责团队：一组、二组、三组',
  `serial_from` smallint DEFAULT NULL COMMENT '流水号起',
  `serial_to` smallint DEFAULT NULL COMMENT '流水号止',
  `task_content` varchar(255) DEFAULT NULL COMMENT '任务内容：裁剪、缝纫某一部分等',
  `progress_status` enum('PENDING','DOING','DONE') NOT NULL DEFAULT 'PENDING',
  `remark` varchar(500) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_no` (`task_no`),
  KEY `idx_task_po` (`production_order_id`),
  KEY `idx_task_co` (`customer_order_id`),
  KEY `fk_task_process` (`process_id`),
  CONSTRAINT `fk_task_co` FOREIGN KEY (`customer_order_id`) REFERENCES `mes_customer_order` (`id`),
  CONSTRAINT `fk_task_po` FOREIGN KEY (`production_order_id`) REFERENCES `mes_production_order` (`id`),
  CONSTRAINT `fk_task_process` FOREIGN KEY (`process_id`) REFERENCES `mes_process` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='6.2 生产任务分配表'

*************************** 1. row ***************************
       Table: mes_purchase_line
Create Table: CREATE TABLE `mes_purchase_line` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `purchase_id` bigint unsigned NOT NULL,
  `accessory_id` bigint unsigned DEFAULT NULL,
  `fabric_id` bigint unsigned DEFAULT NULL,
  `material_code` varchar(64) NOT NULL COMMENT '物料编号',
  `material_name` varchar(128) NOT NULL COMMENT '物料名称',
  `spec` varchar(128) DEFAULT NULL COMMENT '规格型号',
  `unit` varchar(16) NOT NULL,
  `qty` decimal(14,3) NOT NULL COMMENT '采购数量',
  `delivery_date` date DEFAULT NULL COMMENT '交货日期',
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_pur_line` (`purchase_id`),
  KEY `fk_purl_acc` (`accessory_id`),
  KEY `fk_purl_fab` (`fabric_id`),
  CONSTRAINT `fk_purl_acc` FOREIGN KEY (`accessory_id`) REFERENCES `mes_accessory` (`id`),
  CONSTRAINT `fk_purl_fab` FOREIGN KEY (`fabric_id`) REFERENCES `mes_fabric` (`id`),
  CONSTRAINT `fk_purl_po` FOREIGN KEY (`purchase_id`) REFERENCES `mes_purchase_order` (`id`) ON DELETE CASCADE,
  CONSTRAINT `chk_pur_material` CHECK (((`accessory_id` is not null) or (`fabric_id` is not null)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='采购订单明细'

*************************** 1. row ***************************
       Table: mes_purchase_order
Create Table: CREATE TABLE `mes_purchase_order` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `purchase_no` varchar(32) NOT NULL COMMENT '采购订单号',
  `supplier_id` bigint unsigned NOT NULL COMMENT '供应商编号',
  `customer_order_id` bigint unsigned DEFAULT NULL COMMENT '关联客户订单。辅料按客人计划/订单采购',
  `order_date` date NOT NULL COMMENT '下单日期',
  `status` enum('DRAFT','ORDERED','PARTIAL','RECEIVED','CANCELLED') NOT NULL DEFAULT 'DRAFT' COMMENT '采购状态',
  `buyer_id` bigint unsigned DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_purchase_no` (`purchase_no`),
  KEY `idx_po_supplier` (`supplier_id`),
  KEY `fk_pur_co` (`customer_order_id`),
  KEY `fk_pur_buyer` (`buyer_id`),
  CONSTRAINT `fk_pur_buyer` FOREIGN KEY (`buyer_id`) REFERENCES `mes_employee` (`id`),
  CONSTRAINT `fk_pur_co` FOREIGN KEY (`customer_order_id`) REFERENCES `mes_customer_order` (`id`),
  CONSTRAINT `fk_pur_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `mes_supplier` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='8.2 物料采购订单'

*************************** 1. row ***************************
       Table: mes_qc_inspection
Create Table: CREATE TABLE `mes_qc_inspection` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `qc_no` varchar(32) NOT NULL COMMENT '质检编号',
  `qc_type` enum('INLINE_MID','INLINE_END','FG_FIRST','FG_END','FG_FINAL') NOT NULL COMMENT '产线中检(2组结束)、产线尾检(裤子或上衣4组结束)、成品初检、成品尾检(整烫结束)、成品总检',
  `production_order_id` bigint unsigned NOT NULL COMMENT '关联生产订单',
  `qty` decimal(12,2) NOT NULL COMMENT '质检数量',
  `qc_result` enum('PASS','FAIL','PARTIAL') NOT NULL COMMENT '质检结果',
  `size_code` varchar(16) DEFAULT NULL COMMENT '成品初检扫描后带出的尺码',
  `drop_label` varchar(8) DEFAULT NULL,
  `inspector_id` bigint unsigned DEFAULT NULL,
  `inspected_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_qc_no` (`qc_no`),
  KEY `idx_qc_po` (`production_order_id`),
  KEY `fk_qc_emp` (`inspector_id`),
  CONSTRAINT `fk_qc_emp` FOREIGN KEY (`inspector_id`) REFERENCES `mes_employee` (`id`),
  CONSTRAINT `fk_qc_po` FOREIGN KEY (`production_order_id`) REFERENCES `mes_production_order` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='7.1 质检表'

*************************** 1. row ***************************
       Table: mes_reward_rule
Create Table: CREATE TABLE `mes_reward_rule` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `rule_code` varchar(32) NOT NULL,
  `rule_name` varchar(64) NOT NULL,
  `rule_text` varchar(500) NOT NULL COMMENT '文字规则，便于管理员改',
  `param_json` json NOT NULL COMMENT '可计算参数',
  `is_active` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_reward_rule` (`rule_code`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='计件管理奖励、产量奖励规则'

*************************** 1. row ***************************
       Table: mes_rework
Create Table: CREATE TABLE `mes_rework` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `rework_no` varchar(32) NOT NULL COMMENT '返工编号',
  `customer_order_id` bigint unsigned DEFAULT NULL COMMENT '关联客户订单',
  `production_order_id` bigint unsigned DEFAULT NULL,
  `product_id` bigint unsigned DEFAULT NULL COMMENT '产品编号',
  `serial_id` bigint unsigned DEFAULT NULL COMMENT '关联流水号，定位到具体一件',
  `defect_option_id` bigint unsigned DEFAULT NULL,
  `problem_desc` varchar(500) NOT NULL COMMENT '问题描述',
  `problem_team` varchar(32) DEFAULT NULL COMMENT '问题团队',
  `image_url` varchar(500) DEFAULT NULL COMMENT '图片',
  `qc_id` bigint unsigned DEFAULT NULL,
  `status` enum('OPEN','DOING','DONE','CLOSED') NOT NULL DEFAULT 'OPEN',
  `remark` varchar(500) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_rework_no` (`rework_no`),
  KEY `idx_rework_serial` (`serial_id`),
  KEY `idx_rework_po` (`production_order_id`),
  KEY `fk_rw_co` (`customer_order_id`),
  KEY `fk_rw_product` (`product_id`),
  KEY `fk_rw_defect` (`defect_option_id`),
  KEY `fk_rw_qc` (`qc_id`),
  CONSTRAINT `fk_rw_co` FOREIGN KEY (`customer_order_id`) REFERENCES `mes_customer_order` (`id`),
  CONSTRAINT `fk_rw_defect` FOREIGN KEY (`defect_option_id`) REFERENCES `mes_defect_option` (`id`),
  CONSTRAINT `fk_rw_po` FOREIGN KEY (`production_order_id`) REFERENCES `mes_production_order` (`id`),
  CONSTRAINT `fk_rw_product` FOREIGN KEY (`product_id`) REFERENCES `mes_product` (`id`),
  CONSTRAINT `fk_rw_qc` FOREIGN KEY (`qc_id`) REFERENCES `mes_qc_inspection` (`id`),
  CONSTRAINT `fk_rw_serial` FOREIGN KEY (`serial_id`) REFERENCES `mes_serial` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='7.2 质检不合格返工表'

*************************** 1. row ***************************
       Table: mes_rework_log
Create Table: CREATE TABLE `mes_rework_log` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `log_no` varchar(32) NOT NULL COMMENT '返工记录编号',
  `rework_id` bigint unsigned NOT NULL COMMENT '返工编号',
  `progress_status` varchar(64) NOT NULL COMMENT '返工进度',
  `emp_id` bigint unsigned DEFAULT NULL COMMENT '返工人员',
  `next_process_id` bigint unsigned DEFAULT NULL COMMENT '下一步控制点',
  `next_owner_id` bigint unsigned DEFAULT NULL COMMENT '控制点负责人',
  `logged_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_rework_log` (`log_no`),
  KEY `idx_rwlog` (`rework_id`,`logged_at`),
  KEY `fk_rwlog_emp` (`emp_id`),
  KEY `fk_rwlog_process` (`next_process_id`),
  KEY `fk_rwlog_owner` (`next_owner_id`),
  CONSTRAINT `fk_rwlog_emp` FOREIGN KEY (`emp_id`) REFERENCES `mes_employee` (`id`),
  CONSTRAINT `fk_rwlog_owner` FOREIGN KEY (`next_owner_id`) REFERENCES `mes_employee` (`id`),
  CONSTRAINT `fk_rwlog_process` FOREIGN KEY (`next_process_id`) REFERENCES `mes_process` (`id`),
  CONSTRAINT `fk_rwlog_rw` FOREIGN KEY (`rework_id`) REFERENCES `mes_rework` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='7.3 返工记录表。记录进度、返工人、下一控制点及负责人'

*************************** 1. row ***************************
       Table: mes_serial
Create Table: CREATE TABLE `mes_serial` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `production_order_id` bigint unsigned NOT NULL COMMENT '生产订单',
  `production_no` varchar(32) NOT NULL COMMENT '生产单号冗余，用于生成流水号',
  `serial_seq` smallint NOT NULL COMMENT '0-9999',
  `serial_code` varchar(48) GENERATED ALWAYS AS (concat(lpad(`serial_seq`,4,_utf8mb4'0'),`production_no`)) STORED COMMENT '流水号 = 序号 + 生产单号，识别是哪一件产品',
  `customer_order_id` bigint unsigned NOT NULL COMMENT '关联客人订单',
  `product_id` bigint unsigned NOT NULL COMMENT '关联产品',
  `current_process_id` bigint unsigned DEFAULT NULL COMMENT '当前工序',
  `size_code` varchar(16) DEFAULT NULL,
  `drop_label` varchar(8) DEFAULT NULL,
  `status` enum('CREATED','IN_PROCESS','QC','REWORK','DONE') NOT NULL DEFAULT 'CREATED',
  `remark` varchar(500) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_serial_seq` (`production_order_id`,`serial_seq`),
  UNIQUE KEY `uk_serial_code` (`serial_code`),
  KEY `idx_serial_co` (`customer_order_id`),
  KEY `idx_serial_process` (`current_process_id`),
  KEY `fk_serial_product` (`product_id`),
  CONSTRAINT `fk_serial_co` FOREIGN KEY (`customer_order_id`) REFERENCES `mes_customer_order` (`id`),
  CONSTRAINT `fk_serial_po` FOREIGN KEY (`production_order_id`) REFERENCES `mes_production_order` (`id`),
  CONSTRAINT `fk_serial_process` FOREIGN KEY (`current_process_id`) REFERENCES `mes_process` (`id`),
  CONSTRAINT `fk_serial_product` FOREIGN KEY (`product_id`) REFERENCES `mes_product` (`id`),
  CONSTRAINT `chk_serial_seq` CHECK ((`serial_seq` between 0 and 9999))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='6.3 生产流水号表。一个生产订单多件流水号'

*************************** 1. row ***************************
       Table: mes_serial_range
Create Table: CREATE TABLE `mes_serial_range` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `production_order_id` bigint unsigned NOT NULL,
  `process_id` bigint unsigned NOT NULL COMMENT '本组工序的开头',
  `serial_from` smallint NOT NULL,
  `serial_to` smallint NOT NULL,
  `filled_by` bigint unsigned DEFAULT NULL COMMENT '工序负责人按区间填写',
  `filled_at` datetime(3) DEFAULT NULL,
  `released` tinyint NOT NULL DEFAULT '0' COMMENT '1=区间已完成，允许进入下一工序',
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_range_po` (`production_order_id`,`process_id`),
  KEY `fk_range_process` (`process_id`),
  KEY `fk_range_emp` (`filled_by`),
  CONSTRAINT `fk_range_emp` FOREIGN KEY (`filled_by`) REFERENCES `mes_employee` (`id`),
  CONSTRAINT `fk_range_po` FOREIGN KEY (`production_order_id`) REFERENCES `mes_production_order` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_range_process` FOREIGN KEY (`process_id`) REFERENCES `mes_process` (`id`),
  CONSTRAINT `chk_range` CHECK (((`serial_from` between 0 and 9999) and (`serial_to` between 0 and 9999) and (`serial_from` <= `serial_to`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='工序流水号区间。填完本段才能到下一步'

*************************** 1. row ***************************
       Table: mes_serial_scan
Create Table: CREATE TABLE `mes_serial_scan` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `serial_id` bigint unsigned NOT NULL,
  `process_id` bigint unsigned NOT NULL,
  `emp_id` bigint unsigned DEFAULT NULL COMMENT '扫描时的操作人/责任人',
  `equip_id` bigint unsigned DEFAULT NULL COMMENT '扫码枪或平板',
  `scan_result` enum('OK','NG') NOT NULL DEFAULT 'OK',
  `scanned_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_scan_serial` (`serial_id`,`scanned_at`),
  KEY `idx_scan_process` (`process_id`,`scanned_at`),
  KEY `fk_scan_emp` (`emp_id`),
  KEY `fk_scan_equip` (`equip_id`),
  CONSTRAINT `fk_scan_emp` FOREIGN KEY (`emp_id`) REFERENCES `mes_employee` (`id`),
  CONSTRAINT `fk_scan_equip` FOREIGN KEY (`equip_id`) REFERENCES `mes_equipment` (`id`),
  CONSTRAINT `fk_scan_process` FOREIGN KEY (`process_id`) REFERENCES `mes_process` (`id`),
  CONSTRAINT `fk_scan_serial` FOREIGN KEY (`serial_id`) REFERENCES `mes_serial` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='工位扫码记录。按流水号回溯订单、工序进度、责任人'

*************************** 1. row ***************************
       Table: mes_size_chart
Create Table: CREATE TABLE `mes_size_chart` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `pattern_id` bigint unsigned NOT NULL COMMENT '一个版型对应一张尺码表。表头代码即版型编号',
  `chart_name` varchar(128) NOT NULL COMMENT '如 J1B001 荷兰-规格单(上衣)、T2A047 Vigo',
  `source_file` varchar(500) DEFAULT NULL COMMENT '尺码表上传文件（Excel/图片）',
  `maintained_by` bigint unsigned DEFAULT NULL COMMENT '版师',
  `remark` varchar(500) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_chart_pattern` (`pattern_id`),
  KEY `fk_chart_maintainer` (`maintained_by`),
  CONSTRAINT `fk_chart_maintainer` FOREIGN KEY (`maintained_by`) REFERENCES `mes_employee` (`id`),
  CONSTRAINT `fk_chart_pattern` FOREIGN KEY (`pattern_id`) REFERENCES `mes_pattern` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='3.3 尺码表头。大货专用，支持上传、按版型维护'

*************************** 1. row ***************************
       Table: mes_size_item
Create Table: CREATE TABLE `mes_size_item` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `chart_id` bigint unsigned NOT NULL,
  `size_code` varchar(16) NOT NULL COMMENT '尺码编号，如 42、44、94，或规格单左侧 20、22',
  `size_name` varchar(32) NOT NULL COMMENT '尺码名称，展示用，默认同尺码编号',
  `body_group` enum('L','S','R') NOT NULL COMMENT 'L瘦长 S矮胖 R正常',
  `drop_cm` decimal(4,1) DEFAULT NULL COMMENT '落差厘米。6 表示胸围比腰围大 6cm。裤子可空',
  `drop_label` varchar(8) NOT NULL COMMENT '落差标签：6R、7L、6S。与尺码编号合成唯一识别',
  `product_id` bigint unsigned DEFAULT NULL COMMENT '关联产品表，可空（尺码归版型，不强制到某一个 Pcode）',
  `batch_id` bigint unsigned DEFAULT NULL COMMENT '关联批次表',
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_size_identity` (`chart_id`,`size_code`,`drop_label`),
  KEY `idx_size_label` (`drop_label`),
  KEY `idx_size_code` (`size_code`,`body_group`),
  KEY `idx_size_product` (`product_id`),
  KEY `fk_size_item_batch` (`batch_id`),
  CONSTRAINT `fk_size_item_batch` FOREIGN KEY (`batch_id`) REFERENCES `mes_product_batch` (`id`),
  CONSTRAINT `fk_size_item_chart` FOREIGN KEY (`chart_id`) REFERENCES `mes_size_chart` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_size_item_product` FOREIGN KEY (`product_id`) REFERENCES `mes_product` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='尺码行。扫码或输入尺码+落差可定位这一行，再取各部位尺寸'

*************************** 1. row ***************************
       Table: mes_size_part
Create Table: CREATE TABLE `mes_size_part` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `chart_id` bigint unsigned NOT NULL,
  `part_code` varchar(16) NOT NULL COMMENT '部位代号，如 A、B 或 1/2 Chest',
  `part_name_cn` varchar(64) NOT NULL COMMENT '半胸围、后中长、腰围、内裤长等',
  `part_name_en` varchar(64) DEFAULT NULL,
  `tolerance` decimal(6,2) DEFAULT NULL COMMENT '公差，如 1.00 表示 ±1.00',
  `tolerance_unit` varchar(8) NOT NULL DEFAULT 'CM',
  `sort_no` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_size_part` (`chart_id`,`part_code`),
  CONSTRAINT `fk_size_part_chart` FOREIGN KEY (`chart_id`) REFERENCES `mes_size_chart` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='尺码部位。上衣与裤子部位不同，按表维护'

*************************** 1. row ***************************
       Table: mes_size_value
Create Table: CREATE TABLE `mes_size_value` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `size_item_id` bigint unsigned NOT NULL,
  `part_id` bigint unsigned NOT NULL,
  `measure_cm` decimal(7,2) NOT NULL COMMENT '该部位尺寸，单位厘米',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_size_value` (`size_item_id`,`part_id`),
  KEY `fk_size_value_part` (`part_id`),
  CONSTRAINT `fk_size_value_item` FOREIGN KEY (`size_item_id`) REFERENCES `mes_size_item` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_size_value_part` FOREIGN KEY (`part_id`) REFERENCES `mes_size_part` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='尺码部位取值'

*************************** 1. row ***************************
       Table: mes_stock_in
Create Table: CREATE TABLE `mes_stock_in` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `stock_in_no` varchar(32) NOT NULL COMMENT '入库单编号',
  `purchase_id` bigint unsigned DEFAULT NULL COMMENT '采购订单编号',
  `warehouse_id` bigint unsigned NOT NULL COMMENT '仓库信息',
  `handbook_id` bigint unsigned DEFAULT NULL COMMENT '面料入库时的手册号',
  `in_date` date NOT NULL COMMENT '入库日期',
  `operator_id` bigint unsigned DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stock_in_no` (`stock_in_no`),
  KEY `fk_sin_pur` (`purchase_id`),
  KEY `fk_sin_wh` (`warehouse_id`),
  KEY `fk_sin_hb` (`handbook_id`),
  KEY `fk_sin_emp` (`operator_id`),
  CONSTRAINT `fk_sin_emp` FOREIGN KEY (`operator_id`) REFERENCES `mes_employee` (`id`),
  CONSTRAINT `fk_sin_hb` FOREIGN KEY (`handbook_id`) REFERENCES `mes_fabric_handbook` (`id`),
  CONSTRAINT `fk_sin_pur` FOREIGN KEY (`purchase_id`) REFERENCES `mes_purchase_order` (`id`),
  CONSTRAINT `fk_sin_wh` FOREIGN KEY (`warehouse_id`) REFERENCES `mes_warehouse` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='8.3 物料入库单'

*************************** 1. row ***************************
       Table: mes_stock_in_line
Create Table: CREATE TABLE `mes_stock_in_line` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `stock_in_id` bigint unsigned NOT NULL,
  `accessory_id` bigint unsigned DEFAULT NULL,
  `fabric_id` bigint unsigned DEFAULT NULL,
  `material_code` varchar(64) NOT NULL COMMENT '物料编号',
  `material_name` varchar(128) NOT NULL,
  `spec` varchar(128) DEFAULT NULL COMMENT '规格型号',
  `unit` varchar(16) NOT NULL,
  `qty` decimal(14,3) NOT NULL COMMENT '入库数量',
  `balance_qty` decimal(14,3) DEFAULT NULL COMMENT '入库后库存数量',
  `location` varchar(64) DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_sin_line` (`stock_in_id`),
  KEY `fk_sinl_acc` (`accessory_id`),
  KEY `fk_sinl_fab` (`fabric_id`),
  CONSTRAINT `fk_sinl_acc` FOREIGN KEY (`accessory_id`) REFERENCES `mes_accessory` (`id`),
  CONSTRAINT `fk_sinl_doc` FOREIGN KEY (`stock_in_id`) REFERENCES `mes_stock_in` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_sinl_fab` FOREIGN KEY (`fabric_id`) REFERENCES `mes_fabric` (`id`),
  CONSTRAINT `chk_sin_material` CHECK (((`accessory_id` is not null) or (`fabric_id` is not null)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='入库明细'

*************************** 1. row ***************************
       Table: mes_stock_out
Create Table: CREATE TABLE `mes_stock_out` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `stock_out_no` varchar(32) NOT NULL COMMENT '出库单编号',
  `warehouse_id` bigint unsigned NOT NULL,
  `production_order_id` bigint unsigned DEFAULT NULL COMMENT '生产订单编号',
  `handbook_id` bigint unsigned DEFAULT NULL COMMENT '面料出库手册号',
  `out_date` date NOT NULL COMMENT '出库日期',
  `picker_id` bigint unsigned DEFAULT NULL COMMENT '领用人',
  `issue_route` enum('ACCESSORY_WH','CUTTING_ROOM','FABRIC') NOT NULL DEFAULT 'ACCESSORY_WH' COMMENT '辅料仓领料 / 裁剪房发料 / 面料出库',
  `remark` varchar(500) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stock_out_no` (`stock_out_no`),
  KEY `idx_sout_po` (`production_order_id`),
  KEY `fk_sout_wh` (`warehouse_id`),
  KEY `fk_sout_hb` (`handbook_id`),
  KEY `fk_sout_emp` (`picker_id`),
  CONSTRAINT `fk_sout_emp` FOREIGN KEY (`picker_id`) REFERENCES `mes_employee` (`id`),
  CONSTRAINT `fk_sout_hb` FOREIGN KEY (`handbook_id`) REFERENCES `mes_fabric_handbook` (`id`),
  CONSTRAINT `fk_sout_po` FOREIGN KEY (`production_order_id`) REFERENCES `mes_production_order` (`id`),
  CONSTRAINT `fk_sout_wh` FOREIGN KEY (`warehouse_id`) REFERENCES `mes_warehouse` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='8.4 物料出库单'

*************************** 1. row ***************************
       Table: mes_stock_out_line
Create Table: CREATE TABLE `mes_stock_out_line` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `stock_out_id` bigint unsigned NOT NULL,
  `accessory_id` bigint unsigned DEFAULT NULL,
  `fabric_id` bigint unsigned DEFAULT NULL,
  `material_code` varchar(64) NOT NULL,
  `material_name` varchar(128) NOT NULL,
  `spec` varchar(128) DEFAULT NULL,
  `unit` varchar(16) NOT NULL,
  `qty` decimal(14,3) NOT NULL COMMENT '出库数量',
  `balance_qty` decimal(14,3) DEFAULT NULL COMMENT '出库后库存数量',
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_sout_line` (`stock_out_id`),
  KEY `fk_soutl_acc` (`accessory_id`),
  KEY `fk_soutl_fab` (`fabric_id`),
  CONSTRAINT `fk_soutl_acc` FOREIGN KEY (`accessory_id`) REFERENCES `mes_accessory` (`id`),
  CONSTRAINT `fk_soutl_doc` FOREIGN KEY (`stock_out_id`) REFERENCES `mes_stock_out` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_soutl_fab` FOREIGN KEY (`fabric_id`) REFERENCES `mes_fabric` (`id`),
  CONSTRAINT `chk_sout_material` CHECK (((`accessory_id` is not null) or (`fabric_id` is not null)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='出库明细'

*************************** 1. row ***************************
       Table: mes_supplier
Create Table: CREATE TABLE `mes_supplier` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `supplier_code` varchar(32) NOT NULL COMMENT '供应商编号',
  `supplier_name` varchar(128) NOT NULL COMMENT '供应商名称',
  `phone` varchar(64) DEFAULT NULL COMMENT '联系方式',
  `supply_category` varchar(128) DEFAULT NULL COMMENT '供应的种类',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_supplier_code` (`supplier_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='9.5 供应商表'

*************************** 1. row ***************************
       Table: mes_tech_pack
Create Table: CREATE TABLE `mes_tech_pack` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `product_id` bigint unsigned NOT NULL COMMENT '一个产品对应一个技术资料包',
  `pack_code` varchar(32) NOT NULL COMMENT '技术资料包编号',
  `style_text` varchar(255) DEFAULT NULL COMMENT '款式说明，如 Havana Jetted 2 Button / Milano SA',
  `model_text` varchar(255) DEFAULT NULL COMMENT '洗唛 MODEL，如 Tailored Fit Havana Suit',
  `jacket_pattern_id` bigint unsigned DEFAULT NULL COMMENT '上衣版型，套装可与主版型不同',
  `trouser_pattern_id` bigint unsigned DEFAULT NULL COMMENT '裤子版型',
  `vest_pattern_id` bigint unsigned DEFAULT NULL COMMENT '马甲版型',
  `composition` varchar(255) DEFAULT NULL COMMENT '成分',
  `main_label` varchar(128) DEFAULT NULL COMMENT '主标',
  `fabric_label` varchar(128) DEFAULT NULL COMMENT '面料标',
  `composition_label` varchar(128) DEFAULT NULL COMMENT '成分标',
  `collar_label` varchar(128) DEFAULT NULL COMMENT '领标',
  `button_spec` varchar(128) DEFAULT NULL COMMENT '纽扣种类',
  `zipper_spec` varchar(128) DEFAULT NULL COMMENT '拉链种类',
  `lining_spec` varchar(128) DEFAULT NULL COMMENT '里布种类',
  `sleeve_lining_spec` varchar(128) DEFAULT NULL COMMENT '袖里',
  `trouser_lining_spec` varchar(128) DEFAULT NULL COMMENT '裤里 / 膝里',
  `care_text` varchar(255) DEFAULT NULL COMMENT '洗护，如 Dry Clean Only',
  `remark` varchar(1000) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pack_product` (`product_id`),
  UNIQUE KEY `uk_pack_code` (`pack_code`),
  KEY `fk_pack_jacket_pattern` (`jacket_pattern_id`),
  KEY `fk_pack_trouser_pattern` (`trouser_pattern_id`),
  KEY `fk_pack_vest_pattern` (`vest_pattern_id`),
  CONSTRAINT `fk_pack_jacket_pattern` FOREIGN KEY (`jacket_pattern_id`) REFERENCES `mes_pattern` (`id`),
  CONSTRAINT `fk_pack_product` FOREIGN KEY (`product_id`) REFERENCES `mes_product` (`id`),
  CONSTRAINT `fk_pack_trouser_pattern` FOREIGN KEY (`trouser_pattern_id`) REFERENCES `mes_pattern` (`id`),
  CONSTRAINT `fk_pack_vest_pattern` FOREIGN KEY (`vest_pattern_id`) REFERENCES `mes_pattern` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='技术资料包/工艺书。字段对齐生产单与开发样已确认的规格项；单件尺寸不放这里，大货用尺码表'

*************************** 1. row ***************************
       Table: mes_tech_pack_image
Create Table: CREATE TABLE `mes_tech_pack_image` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `pack_id` bigint unsigned NOT NULL,
  `image_type` enum('SURFACE','INNER','DETAIL','LABEL','OTHER') NOT NULL COMMENT '表面主图、里部组合图、分图、商标/面料标图',
  `title` varchar(128) DEFAULT NULL,
  `file_url` varchar(500) NOT NULL COMMENT '图片 URL 或附件地址',
  `sort_no` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_pack_image` (`pack_id`,`image_type`),
  CONSTRAINT `fk_pack_image` FOREIGN KEY (`pack_id`) REFERENCES `mes_tech_pack` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='工艺书图片'

*************************** 1. row ***************************
       Table: mes_tech_pack_item
Create Table: CREATE TABLE `mes_tech_pack_item` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `pack_id` bigint unsigned NOT NULL,
  `section` enum('JACKET','TROUSER','VEST','COMMON') NOT NULL DEFAULT 'COMMON' COMMENT '西服/西裤/马甲/通用',
  `item_code` varchar(64) NOT NULL COMMENT '规格项编码，如 CHEST_POCKET、BUTTON',
  `item_name` varchar(64) NOT NULL COMMENT '规格项名称，如 手巾袋、驳头、门襟钮扣',
  `item_value` varchar(500) DEFAULT NULL COMMENT '种类或做法，不记录用量',
  `sort_no` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pack_item` (`pack_id`,`section`,`item_code`),
  CONSTRAINT `fk_pack_item` FOREIGN KEY (`pack_id`) REFERENCES `mes_tech_pack` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='技术资料包规格明细。管理层自行增删维护，选择产品时整包引用'

*************************** 1. row ***************************
       Table: mes_tech_pack_note
Create Table: CREATE TABLE `mes_tech_pack_note` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `pack_id` bigint unsigned NOT NULL,
  `team_name` varchar(32) NOT NULL COMMENT '班组/版型/一组/二组/三组/四组/整烫/仓库',
  `sort_no` int NOT NULL DEFAULT '0',
  `note_text` varchar(2000) NOT NULL COMMENT '该组完成框说明',
  PRIMARY KEY (`id`),
  KEY `idx_pack_note` (`pack_id`,`sort_no`),
  CONSTRAINT `fk_pack_note` FOREIGN KEY (`pack_id`) REFERENCES `mes_tech_pack` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='工艺书各组文字说明（生产单左侧完成框）'

*************************** 1. row ***************************
       Table: mes_warehouse
Create Table: CREATE TABLE `mes_warehouse` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `wh_code` varchar(32) NOT NULL COMMENT '仓库编码',
  `wh_name` varchar(64) NOT NULL COMMENT '面料仓库、辅料仓库、成品仓库、杂货仓库、高定辅料仓库',
  `wh_type` enum('FABRIC','ACCESSORY','FINISHED','SUNDRY','MTM_ACCESSORY') NOT NULL COMMENT '仓库类型',
  `remark` varchar(500) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wh_code` (`wh_code`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='仓库（8.1 仓库信息）'

*************************** 1. row ***************************
       Table: mes_wash_label
Create Table: CREATE TABLE `mes_wash_label` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `product_id` bigint unsigned NOT NULL COMMENT '与产品一一对应',
  `label_code` varchar(32) NOT NULL COMMENT '水洗唛编号',
  `excel_url` varchar(500) DEFAULT NULL COMMENT '固定版式 Excel。MES 只记录，第三方软件读入后打印',
  `content_note` varchar(1000) DEFAULT NULL COMMENT '水洗唛内容摘要',
  `remark` varchar(500) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wash_product` (`product_id`),
  UNIQUE KEY `uk_wash_code` (`label_code`),
  CONSTRAINT `fk_wash_product` FOREIGN KEY (`product_id`) REFERENCES `mes_product` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='4.5 水洗唛表'

*************************** 1. row ***************************
                View: v_bom_interchange
         Create View: CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `chuanghui_mes`.`v_bom_interchange` AS select `b`.`bom_code` AS `bom_code`,`b`.`bom_name` AS `bom_name`,`pr`.`product_code` AS `product_code`,`i`.`substitute_group` AS `substitute_group`,`i`.`material_code` AS `material_code`,`i`.`material_name` AS `material_name`,`i`.`usage_qty` AS `usage_qty`,`i`.`unit` AS `unit`,`i`.`is_preferred` AS `is_preferred` from ((`chuanghui_mes`.`mes_bom_item` `i` join `chuanghui_mes`.`mes_bom` `b` on((`b`.`id` = `i`.`bom_id`))) left join `chuanghui_mes`.`mes_product` `pr` on((`pr`.`id` = `b`.`product_id`))) where (`i`.`substitute_group` is not null)
character_set_client: utf8mb4
collation_connection: utf8mb4_0900_ai_ci

*************************** 1. row ***************************
                View: v_handbook_balance
         Create View: CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `chuanghui_mes`.`v_handbook_balance` AS select `h`.`handbook_no` AS `handbook_no`,`f`.`fabric_code` AS `fabric_code`,`f`.`fabric_name` AS `fabric_name`,`l`.`qty` AS `qty_in`,ifnull(sum(`e`.`qty`),0) AS `qty_exported`,(`l`.`qty` - ifnull(sum(`e`.`qty`),0)) AS `qty_left`,`l`.`unit` AS `unit` from (((`chuanghui_mes`.`mes_fabric_handbook_line` `l` join `chuanghui_mes`.`mes_fabric_handbook` `h` on((`h`.`id` = `l`.`handbook_id`))) join `chuanghui_mes`.`mes_fabric` `f` on((`f`.`id` = `l`.`fabric_id`))) left join `chuanghui_mes`.`mes_handbook_export` `e` on((`e`.`handbook_line_id` = `l`.`id`))) group by `l`.`id`,`h`.`handbook_no`,`f`.`fabric_code`,`f`.`fabric_name`,`l`.`qty`,`l`.`unit`
character_set_client: utf8mb4
collation_connection: utf8mb4_0900_ai_ci

*************************** 1. row ***************************
                View: v_production_overdue
         Create View: CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `chuanghui_mes`.`v_production_overdue` AS select `po`.`production_no` AS `production_no`,`co`.`order_no` AS `customer_order_no`,`cu`.`customer_name` AS `customer_name`,`pr`.`product_code` AS `product_code`,`pr`.`product_name` AS `product_name`,`po`.`delivery_date` AS `delivery_date`,`po`.`status` AS `status`,`po`.`piece_qty` AS `piece_qty`,`e`.`emp_name` AS `owner_name`,(to_days(curdate()) - to_days(`po`.`delivery_date`)) AS `overdue_days` from ((((`chuanghui_mes`.`mes_production_order` `po` join `chuanghui_mes`.`mes_customer_order` `co` on((`co`.`id` = `po`.`customer_order_id`))) join `chuanghui_mes`.`mes_customer` `cu` on((`cu`.`id` = `co`.`customer_id`))) join `chuanghui_mes`.`mes_product` `pr` on((`pr`.`id` = `po`.`product_id`))) left join `chuanghui_mes`.`mes_employee` `e` on((`e`.`id` = `po`.`owner_emp_id`))) where ((`po`.`delivery_date` is not null) and (`po`.`delivery_date` < curdate()) and (`po`.`status` not in ('DONE','CLOSED','CANCELLED')))
character_set_client: utf8mb4
collation_connection: utf8mb4_0900_ai_ci

*************************** 1. row ***************************
                View: v_size_lookup
         Create View: CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `chuanghui_mes`.`v_size_lookup` AS select `c`.`id` AS `chart_id`,`p`.`pattern_code` AS `pattern_code`,`p`.`pattern_name` AS `pattern_name`,`c`.`chart_name` AS `chart_name`,`i`.`size_code` AS `size_code`,`i`.`size_name` AS `size_name`,`i`.`body_group` AS `body_group`,`i`.`drop_cm` AS `drop_cm`,`i`.`drop_label` AS `drop_label`,`i`.`remark` AS `size_remark`,`part`.`part_code` AS `part_code`,`part`.`part_name_cn` AS `part_name_cn`,`part`.`part_name_en` AS `part_name_en`,`part`.`tolerance` AS `tolerance`,`v`.`measure_cm` AS `measure_cm` from ((((`chuanghui_mes`.`mes_size_item` `i` join `chuanghui_mes`.`mes_size_chart` `c` on((`c`.`id` = `i`.`chart_id`))) join `chuanghui_mes`.`mes_pattern` `p` on((`p`.`id` = `c`.`pattern_id`))) join `chuanghui_mes`.`mes_size_value` `v` on((`v`.`size_item_id` = `i`.`id`))) join `chuanghui_mes`.`mes_size_part` `part` on((`part`.`id` = `v`.`part_id`)))
character_set_client: utf8mb4
collation_connection: utf8mb4_0900_ai_ci
