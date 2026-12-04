-- 业务流程扩展。原有 53 张表保留，这里只加状态和追溯表。

ALTER TABLE mes_customer_order
  ADD COLUMN flow_status varchar(32) NOT NULL DEFAULT 'DRAFT' COMMENT '草稿到已关闭' AFTER remark,
  ADD COLUMN shipped_qty decimal(12,2) NOT NULL DEFAULT 0 COMMENT '实际出货数量' AFTER flow_status,
  ADD COLUMN require_third_qc tinyint NOT NULL DEFAULT 0 COMMENT '1=总检后必须第三方检验合格才能入库' AFTER shipped_qty;

ALTER TABLE mes_production_order
  ADD COLUMN flow_status varchar(32) NOT NULL DEFAULT 'DRAFT' COMMENT '业务状态' AFTER status,
  ADD COLUMN fabric_ready tinyint NOT NULL DEFAULT 0 COMMENT '1=面料已确认满足交期' AFTER flow_status,
  ADD COLUMN need_press tinyint NULL COMMENT '整烫是否压机，空=尚未选择' AFTER fabric_ready;

ALTER TABLE mes_serial
  ADD COLUMN flow_status varchar(32) NOT NULL DEFAULT 'CREATED' COMMENT 'CREATED/IN_PROCESS/PAUSED/EXCEPTION/QC/REWORK/DONE' AFTER status;

ALTER TABLE mes_qc_inspection
  MODIFY qc_type enum('INLINE_MID','INLINE_END','FG_FIRST','FG_END','FG_FINAL','THIRD_PARTY') NOT NULL,
  ADD COLUMN image_url varchar(500) NULL COMMENT '检验图片' AFTER remark;

ALTER TABLE mes_rework
  ADD COLUMN problem_process_id bigint unsigned NULL COMMENT '问题工序' AFTER problem_team,
  ADD CONSTRAINT fk_rework_process FOREIGN KEY (problem_process_id) REFERENCES mes_process (id);

UPDATE mes_production_order
SET flow_status = CASE status
  WHEN 'RELEASED' THEN 'RELEASED'
  WHEN 'CUTTING' THEN 'IN_PRODUCTION'
  WHEN 'SEWING' THEN 'IN_PRODUCTION'
  WHEN 'IRONING' THEN 'IN_PRODUCTION'
  WHEN 'QC' THEN 'QC'
  WHEN 'DONE' THEN 'WAIT_IN'
  WHEN 'CLOSED' THEN 'CLOSED'
  WHEN 'CANCELLED' THEN 'CANCELLED'
  ELSE 'DRAFT' END;

UPDATE mes_customer_order o
SET flow_status = 'IN_PRODUCTION'
WHERE EXISTS (SELECT 1 FROM mes_production_order p WHERE p.customer_order_id = o.id);

CREATE TABLE mes_flow_exception (
  id bigint unsigned NOT NULL AUTO_INCREMENT,
  ex_no varchar(32) NOT NULL,
  ex_type varchar(32) NOT NULL COMMENT 'FABRIC_SHORT/PLAN_MISMATCH/CUT_VARIANCE/PROCESS/OTHER',
  customer_order_id bigint unsigned DEFAULT NULL,
  production_order_id bigint unsigned DEFAULT NULL,
  serial_id bigint unsigned DEFAULT NULL,
  material_code varchar(64) DEFAULT NULL,
  duty_role varchar(32) NOT NULL,
  description varchar(1000) NOT NULL,
  action_text varchar(1000) DEFAULT NULL,
  status varchar(16) NOT NULL DEFAULT 'OPEN',
  image_url varchar(500) DEFAULT NULL,
  opened_by bigint unsigned DEFAULT NULL,
  handled_by bigint unsigned DEFAULT NULL,
  handled_at datetime(3) DEFAULT NULL,
  created_at datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  UNIQUE KEY uk_ex_no (ex_no),
  CONSTRAINT fk_ex_order FOREIGN KEY (customer_order_id) REFERENCES mes_customer_order (id),
  CONSTRAINT fk_ex_po FOREIGN KEY (production_order_id) REFERENCES mes_production_order (id),
  CONSTRAINT fk_ex_serial FOREIGN KEY (serial_id) REFERENCES mes_serial (id),
  CONSTRAINT fk_ex_opener FOREIGN KEY (opened_by) REFERENCES mes_employee (id),
  CONSTRAINT fk_ex_handler FOREIGN KEY (handled_by) REFERENCES mes_employee (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程异常';

CREATE TABLE mes_production_confirm (
  id bigint unsigned NOT NULL AUTO_INCREMENT,
  production_order_id bigint unsigned NOT NULL,
  confirm_role varchar(16) NOT NULL COMMENT 'PURCHASE/PROCESS/PRODUCTION',
  emp_id bigint unsigned NOT NULL,
  comment varchar(255) DEFAULT NULL,
  confirmed_at datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  UNIQUE KEY uk_po_role (production_order_id, confirm_role),
  CONSTRAINT fk_confirm_po FOREIGN KEY (production_order_id) REFERENCES mes_production_order (id),
  CONSTRAINT fk_confirm_emp FOREIGN KEY (emp_id) REFERENCES mes_employee (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发布前三方确认';

CREATE TABLE mes_cut_task (
  id bigint unsigned NOT NULL AUTO_INCREMENT,
  task_no varchar(32) NOT NULL,
  production_order_id bigint unsigned NOT NULL,
  marker_name varchar(128) NOT NULL COMMENT '生产单号-尺码',
  size_code varchar(16) NOT NULL,
  order_qty decimal(12,2) NOT NULL,
  actual_qty decimal(12,2) DEFAULT NULL,
  tolerance_rate decimal(6,4) NOT NULL DEFAULT 0.0300,
  rack_code varchar(32) DEFAULT NULL,
  status varchar(16) NOT NULL DEFAULT 'READY',
  started_at datetime(3) DEFAULT NULL,
  finished_at datetime(3) DEFAULT NULL,
  created_by bigint unsigned DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_cut_no (task_no),
  CONSTRAINT fk_cut_po FOREIGN KEY (production_order_id) REFERENCES mes_production_order (id),
  CONSTRAINT fk_cut_emp FOREIGN KEY (created_by) REFERENCES mes_employee (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='裁剪任务';

CREATE TABLE mes_wash_print (
  id bigint unsigned NOT NULL AUTO_INCREMENT,
  print_no varchar(32) NOT NULL,
  production_order_id bigint unsigned NOT NULL,
  product_id bigint unsigned NOT NULL,
  print_version varchar(32) NOT NULL,
  qty decimal(12,2) NOT NULL,
  printed_by bigint unsigned DEFAULT NULL,
  printed_at datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  sent_line tinyint NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_print_no (print_no),
  CONSTRAINT fk_print_po FOREIGN KEY (production_order_id) REFERENCES mes_production_order (id),
  CONSTRAINT fk_print_product FOREIGN KEY (product_id) REFERENCES mes_product (id),
  CONSTRAINT fk_print_emp FOREIGN KEY (printed_by) REFERENCES mes_employee (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='水洗唛打印任务';

CREATE TABLE mes_rfid_bind (
  id bigint unsigned NOT NULL AUTO_INCREMENT,
  tag_code varchar(64) NOT NULL,
  serial_id bigint unsigned NOT NULL,
  customer_order_id bigint unsigned NOT NULL,
  production_order_id bigint unsigned NOT NULL,
  product_id bigint unsigned NOT NULL,
  size_code varchar(16) NOT NULL,
  drop_label varchar(8) NOT NULL,
  bound_by bigint unsigned DEFAULT NULL,
  bound_at datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  UNIQUE KEY uk_rfid_tag (tag_code),
  UNIQUE KEY uk_rfid_serial (serial_id),
  CONSTRAINT fk_rfid_serial FOREIGN KEY (serial_id) REFERENCES mes_serial (id),
  CONSTRAINT fk_rfid_order FOREIGN KEY (customer_order_id) REFERENCES mes_customer_order (id),
  CONSTRAINT fk_rfid_po FOREIGN KEY (production_order_id) REFERENCES mes_production_order (id),
  CONSTRAINT fk_rfid_product FOREIGN KEY (product_id) REFERENCES mes_product (id),
  CONSTRAINT fk_rfid_emp FOREIGN KEY (bound_by) REFERENCES mes_employee (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RFID 与流水号一对一';

CREATE TABLE mes_serial_op (
  id bigint unsigned NOT NULL AUTO_INCREMENT,
  serial_id bigint unsigned NOT NULL,
  process_id bigint unsigned NOT NULL,
  action varchar(16) NOT NULL COMMENT 'START/FINISH/PAUSE/EXCEPTION/REWORK',
  emp_id bigint unsigned DEFAULT NULL,
  equip_id bigint unsigned DEFAULT NULL,
  remark varchar(500) DEFAULT NULL,
  operated_at datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  KEY idx_op_serial (serial_id, process_id),
  CONSTRAINT fk_op_serial FOREIGN KEY (serial_id) REFERENCES mes_serial (id),
  CONSTRAINT fk_op_process FOREIGN KEY (process_id) REFERENCES mes_process (id),
  CONSTRAINT fk_op_emp FOREIGN KEY (emp_id) REFERENCES mes_employee (id),
  CONSTRAINT fk_op_equip FOREIGN KEY (equip_id) REFERENCES mes_equipment (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工序开始、完成、暂停、异常、返工';

CREATE TABLE mes_fg_stock (
  id bigint unsigned NOT NULL AUTO_INCREMENT,
  stock_no varchar(32) NOT NULL,
  production_order_id bigint unsigned NOT NULL,
  customer_order_id bigint unsigned NOT NULL,
  product_id bigint unsigned NOT NULL,
  size_code varchar(16) NOT NULL,
  warehouse_id bigint unsigned NOT NULL,
  location varchar(64) NOT NULL,
  qty decimal(12,2) NOT NULL,
  operator_id bigint unsigned DEFAULT NULL,
  stocked_at datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  UNIQUE KEY uk_fg_no (stock_no),
  CONSTRAINT fk_fg_po FOREIGN KEY (production_order_id) REFERENCES mes_production_order (id),
  CONSTRAINT fk_fg_order FOREIGN KEY (customer_order_id) REFERENCES mes_customer_order (id),
  CONSTRAINT fk_fg_product FOREIGN KEY (product_id) REFERENCES mes_product (id),
  CONSTRAINT fk_fg_wh FOREIGN KEY (warehouse_id) REFERENCES mes_warehouse (id),
  CONSTRAINT fk_fg_emp FOREIGN KEY (operator_id) REFERENCES mes_employee (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成品入库';

CREATE TABLE mes_shipment (
  id bigint unsigned NOT NULL AUTO_INCREMENT,
  ship_no varchar(32) NOT NULL,
  customer_order_id bigint unsigned NOT NULL,
  production_order_id bigint unsigned NOT NULL,
  qty decimal(12,2) NOT NULL,
  ship_date date NOT NULL,
  operator_id bigint unsigned DEFAULT NULL,
  created_at datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  UNIQUE KEY uk_ship_no (ship_no),
  CONSTRAINT fk_ship_order FOREIGN KEY (customer_order_id) REFERENCES mes_customer_order (id),
  CONSTRAINT fk_ship_po FOREIGN KEY (production_order_id) REFERENCES mes_production_order (id),
  CONSTRAINT fk_ship_emp FOREIGN KEY (operator_id) REFERENCES mes_employee (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发货';

CREATE TABLE mes_capacity (
  id bigint unsigned NOT NULL AUTO_INCREMENT,
  work_date date NOT NULL,
  daily_qty decimal(12,2) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_cap_date (work_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='日生产能力';
