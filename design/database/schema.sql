-- DS-02: DDL MySQL 8 sinh từ design/tools/domain_model.py bằng design/database/tools/gen_erd.py.
-- Đề xuất, chờ duyệt: tên bảng snake_case, khóa chính thay thế id, cột trạng thái varchar(30),
-- chưa có cột tenant (câu hỏi 6 của design/database/drawing-rules.md).

CREATE TABLE ward (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(255),
  province VARCHAR(255),
  PRIMARY KEY (id)
);

CREATE TABLE company (
  id BIGINT NOT NULL AUTO_INCREMENT,
  legal_name VARCHAR(255),
  tax_code VARCHAR(255),
  address VARCHAR(255),
  workforce_size INT,
  status VARCHAR(30),
  ward_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_company_ward_id FOREIGN KEY (ward_id) REFERENCES ward (id)
);

CREATE TABLE department (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(255),
  company_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_department_company_id FOREIGN KEY (company_id) REFERENCES company (id)
);

CREATE TABLE employee (
  id BIGINT NOT NULL AUTO_INCREMENT,
  employee_code VARCHAR(255),
  full_name VARCHAR(255),
  phone VARCHAR(255),
  company_id BIGINT NOT NULL,
  department_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_employee_company_id FOREIGN KEY (company_id) REFERENCES company (id),
  CONSTRAINT fk_employee_department_id FOREIGN KEY (department_id) REFERENCES department (id)
);

CREATE TABLE supplier (
  id BIGINT NOT NULL AUTO_INCREMENT,
  legal_name VARCHAR(255),
  tax_code VARCHAR(255),
  display_name VARCHAR(255),
  min_capacity INT,
  max_capacity INT,
  serves_vegetarian BOOLEAN,
  food_safety_cert_expiry DATE,
  status VARCHAR(30),
  PRIMARY KEY (id)
);

CREATE TABLE user_account (
  id BIGINT NOT NULL AUTO_INCREMENT,
  account_type VARCHAR(30) NOT NULL,
  email VARCHAR(255),
  password_hash VARCHAR(255),
  full_name VARCHAR(255),
  phone VARCHAR(255),
  status VARCHAR(30),
  role VARCHAR(30),
  employee_id BIGINT,
  supplier_id BIGINT,
  PRIMARY KEY (id),
  CONSTRAINT fk_user_account_employee_id FOREIGN KEY (employee_id) REFERENCES employee (id),
  CONSTRAINT fk_user_account_supplier_id FOREIGN KEY (supplier_id) REFERENCES supplier (id)
);

CREATE TABLE company_lock_log (
  id BIGINT NOT NULL AUTO_INCREMENT,
  new_status VARCHAR(30),
  occurred_at DATETIME,
  reason TEXT,
  company_id BIGINT NOT NULL,
  user_account_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_company_lock_log_company_id FOREIGN KEY (company_id) REFERENCES company (id),
  CONSTRAINT fk_company_lock_log_user_account_id FOREIGN KEY (user_account_id) REFERENCES user_account (id)
);

CREATE TABLE verification_submission (
  id BIGINT NOT NULL AUTO_INCREMENT,
  submitted_at DATETIME,
  status VARCHAR(30),
  reason TEXT,
  reviewed_at DATETIME,
  supplier_id BIGINT NOT NULL,
  user_account_id BIGINT,
  PRIMARY KEY (id),
  CONSTRAINT fk_verification_submission_supplier_id FOREIGN KEY (supplier_id) REFERENCES supplier (id),
  CONSTRAINT fk_verification_submission_user_account_id FOREIGN KEY (user_account_id) REFERENCES user_account (id)
);

CREATE TABLE kitchen (
  id BIGINT NOT NULL AUTO_INCREMENT,
  code VARCHAR(255),
  name VARCHAR(255),
  address VARCHAR(255),
  supplier_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_kitchen_supplier_id FOREIGN KEY (supplier_id) REFERENCES supplier (id)
);

CREATE TABLE invitation (
  id BIGINT NOT NULL AUTO_INCREMENT,
  contact_name VARCHAR(255),
  contact_phone VARCHAR(255),
  contact_email VARCHAR(255),
  request_sample_menu BOOLEAN,
  request_price_list BOOLEAN,
  message TEXT,
  status VARCHAR(30),
  company_id BIGINT NOT NULL,
  supplier_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_invitation_company_id FOREIGN KEY (company_id) REFERENCES company (id),
  CONSTRAINT fk_invitation_supplier_id FOREIGN KEY (supplier_id) REFERENCES supplier (id)
);

CREATE TABLE partnership (
  id BIGINT NOT NULL AUTO_INCREMENT,
  started_at DATETIME,
  status VARCHAR(30),
  company_id BIGINT NOT NULL,
  supplier_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_partnership_company_id FOREIGN KEY (company_id) REFERENCES company (id),
  CONSTRAINT fk_partnership_supplier_id FOREIGN KEY (supplier_id) REFERENCES supplier (id)
);

CREATE TABLE dish (
  id BIGINT NOT NULL AUTO_INCREMENT,
  code VARCHAR(255),
  name VARCHAR(255),
  description TEXT,
  image_url VARCHAR(255),
  status VARCHAR(30),
  supplier_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_dish_supplier_id FOREIGN KEY (supplier_id) REFERENCES supplier (id)
);

CREATE TABLE dish_category (
  id BIGINT NOT NULL AUTO_INCREMENT,
  code VARCHAR(255),
  name VARCHAR(255),
  status VARCHAR(30),
  supplier_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_dish_category_supplier_id FOREIGN KEY (supplier_id) REFERENCES supplier (id)
);

CREATE TABLE dish_structure_item (
  id BIGINT NOT NULL AUTO_INCREMENT,
  display_name VARCHAR(255),
  status VARCHAR(30),
  dish_category_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_dish_structure_item_dish_category_id FOREIGN KEY (dish_category_id) REFERENCES dish_category (id)
);

CREATE TABLE price_list_version (
  id BIGINT NOT NULL AUTO_INCREMENT,
  version_no INT,
  proposed_effective_date DATE,
  effective_date DATE,
  note TEXT,
  adjustment_reason TEXT,
  reject_reason TEXT,
  status VARCHAR(30),
  partnership_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_price_list_version_partnership_id FOREIGN KEY (partnership_id) REFERENCES partnership (id)
);

CREATE TABLE price_list_package (
  id BIGINT NOT NULL AUTO_INCREMENT,
  unit_price DECIMAL(12,0),
  price_list_version_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_price_list_package_price_list_version_id FOREIGN KEY (price_list_version_id) REFERENCES price_list_version (id)
);

CREATE TABLE meal_package (
  id BIGINT NOT NULL AUTO_INCREMENT,
  code VARCHAR(255),
  name VARCHAR(255),
  status VARCHAR(30),
  supplier_id BIGINT,
  price_list_package_id BIGINT,
  PRIMARY KEY (id),
  CONSTRAINT fk_meal_package_supplier_id FOREIGN KEY (supplier_id) REFERENCES supplier (id),
  CONSTRAINT fk_meal_package_price_list_package_id FOREIGN KEY (price_list_package_id) REFERENCES price_list_package (id)
);

CREATE TABLE portion (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(255),
  meal_package_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_portion_meal_package_id FOREIGN KEY (meal_package_id) REFERENCES meal_package (id)
);

CREATE TABLE portion_dish_group (
  id BIGINT NOT NULL AUTO_INCREMENT,
  role VARCHAR(30),
  selection_quantity INT,
  portion_id BIGINT NOT NULL,
  dish_category_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_portion_dish_group_portion_id FOREIGN KEY (portion_id) REFERENCES portion (id),
  CONSTRAINT fk_portion_dish_group_dish_category_id FOREIGN KEY (dish_category_id) REFERENCES dish_category (id)
);

CREATE TABLE template_price_item (
  id BIGINT NOT NULL AUTO_INCREMENT,
  sample_price DECIMAL(12,0),
  supplier_id BIGINT NOT NULL,
  meal_package_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_template_price_item_supplier_id FOREIGN KEY (supplier_id) REFERENCES supplier (id),
  CONSTRAINT fk_template_price_item_meal_package_id FOREIGN KEY (meal_package_id) REFERENCES meal_package (id)
);

CREATE TABLE contract_template (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(255),
  part_b_text TEXT,
  PRIMARY KEY (id)
);

CREATE TABLE contract (
  id BIGINT NOT NULL AUTO_INCREMENT,
  contract_no VARCHAR(255),
  start_date DATE,
  end_date DATE,
  billing_cycle VARCHAR(30),
  payment_due_days INT,
  payment_method VARCHAR(30),
  bank_account VARCHAR(255),
  representative_a VARCHAR(255),
  representative_b VARCHAR(255),
  notice_days INT,
  part_b_text TEXT,
  status VARCHAR(30),
  partnership_id BIGINT NOT NULL,
  contract_template_id BIGINT NOT NULL,
  kitchen_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_contract_partnership_id FOREIGN KEY (partnership_id) REFERENCES partnership (id),
  CONSTRAINT fk_contract_contract_template_id FOREIGN KEY (contract_template_id) REFERENCES contract_template (id),
  CONSTRAINT fk_contract_kitchen_id FOREIGN KEY (kitchen_id) REFERENCES kitchen (id)
);

CREATE TABLE delivery_address (
  id BIGINT NOT NULL AUTO_INCREMENT,
  point_name VARCHAR(255),
  street VARCHAR(255),
  receiver_name VARCHAR(255),
  receiver_phone VARCHAR(255),
  note TEXT,
  contract_id BIGINT NOT NULL,
  ward_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_delivery_address_contract_id FOREIGN KEY (contract_id) REFERENCES contract (id),
  CONSTRAINT fk_delivery_address_ward_id FOREIGN KEY (ward_id) REFERENCES ward (id)
);

CREATE TABLE meal_type (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(255),
  default_open_time TIME,
  default_close_time TIME,
  default_delivery_time TIME,
  PRIMARY KEY (id)
);

CREATE TABLE contract_scope (
  id BIGINT NOT NULL AUTO_INCREMENT,
  serving_weekdays VARCHAR(255),
  expected_min INT,
  expected_max INT,
  contract_id BIGINT NOT NULL,
  meal_type_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_contract_scope_contract_id FOREIGN KEY (contract_id) REFERENCES contract (id),
  CONSTRAINT fk_contract_scope_meal_type_id FOREIGN KEY (meal_type_id) REFERENCES meal_type (id)
);

CREATE TABLE meal_shift (
  id BIGINT NOT NULL AUTO_INCREMENT,
  open_day_offset INT,
  open_time TIME,
  close_time TIME,
  delivery_time TIME,
  contract_id BIGINT NOT NULL,
  meal_type_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_meal_shift_contract_id FOREIGN KEY (contract_id) REFERENCES contract (id),
  CONSTRAINT fk_meal_shift_meal_type_id FOREIGN KEY (meal_type_id) REFERENCES meal_type (id)
);

CREATE TABLE serving_menu (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(255),
  package_code VARCHAR(255),
  applicable_weekdays VARCHAR(255),
  meal_shift_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_serving_menu_meal_shift_id FOREIGN KEY (meal_shift_id) REFERENCES meal_shift (id)
);

CREATE TABLE default_dish (
  id BIGINT NOT NULL AUTO_INCREMENT,
  serving_menu_id BIGINT NOT NULL,
  dish_structure_item_id BIGINT NOT NULL,
  dish_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_default_dish_serving_menu_id FOREIGN KEY (serving_menu_id) REFERENCES serving_menu (id),
  CONSTRAINT fk_default_dish_dish_structure_item_id FOREIGN KEY (dish_structure_item_id) REFERENCES dish_structure_item (id),
  CONSTRAINT fk_default_dish_dish_id FOREIGN KEY (dish_id) REFERENCES dish (id)
);

CREATE TABLE weekly_menu (
  id BIGINT NOT NULL AUTO_INCREMENT,
  week_start_date DATE,
  status VARCHAR(30),
  contract_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_weekly_menu_contract_id FOREIGN KEY (contract_id) REFERENCES contract (id)
);

CREATE TABLE shift_day (
  id BIGINT NOT NULL AUTO_INCREMENT,
  service_date DATE,
  opened BOOLEAN,
  closed BOOLEAN,
  weekly_menu_id BIGINT NOT NULL,
  meal_shift_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_shift_day_weekly_menu_id FOREIGN KEY (weekly_menu_id) REFERENCES weekly_menu (id),
  CONSTRAINT fk_shift_day_meal_shift_id FOREIGN KEY (meal_shift_id) REFERENCES meal_shift (id)
);

CREATE TABLE menu_cell (
  id BIGINT NOT NULL AUTO_INCREMENT,
  package_code VARCHAR(255),
  hidden BOOLEAN,
  shift_day_id BIGINT NOT NULL,
  dish_structure_item_id BIGINT NOT NULL,
  dish_id BIGINT,
  PRIMARY KEY (id),
  CONSTRAINT fk_menu_cell_shift_day_id FOREIGN KEY (shift_day_id) REFERENCES shift_day (id),
  CONSTRAINT fk_menu_cell_dish_structure_item_id FOREIGN KEY (dish_structure_item_id) REFERENCES dish_structure_item (id),
  CONSTRAINT fk_menu_cell_dish_id FOREIGN KEY (dish_id) REFERENCES dish (id)
);

CREATE TABLE statement (
  id BIGINT NOT NULL AUTO_INCREMENT,
  period_start DATE,
  period_end DATE,
  total_amount DECIMAL(12,0),
  due_date DATE,
  status VARCHAR(30),
  overdue BOOLEAN,
  late_supplement BOOLEAN,
  contract_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_statement_contract_id FOREIGN KEY (contract_id) REFERENCES contract (id)
);

CREATE TABLE order (
  id BIGINT NOT NULL AUTO_INCREMENT,
  order_code VARCHAR(255),
  service_date DATE,
  type VARCHAR(30),
  status VARCHAR(30),
  delivery_address_snapshot TEXT,
  delivered_at DATETIME,
  delivered_time_by_company BOOLEAN,
  contract_id BIGINT NOT NULL,
  shift_day_id BIGINT NOT NULL,
  statement_id BIGINT,
  PRIMARY KEY (id),
  CONSTRAINT fk_order_contract_id FOREIGN KEY (contract_id) REFERENCES contract (id),
  CONSTRAINT fk_order_shift_day_id FOREIGN KEY (shift_day_id) REFERENCES shift_day (id),
  CONSTRAINT fk_order_statement_id FOREIGN KEY (statement_id) REFERENCES statement (id)
);

CREATE TABLE meal_registration (
  id BIGINT NOT NULL AUTO_INCREMENT,
  placed_at DATETIME,
  status VARCHAR(30),
  employee_id BIGINT NOT NULL,
  shift_day_id BIGINT NOT NULL,
  serving_menu_id BIGINT NOT NULL,
  portion_id BIGINT NOT NULL,
  order_id BIGINT,
  PRIMARY KEY (id),
  CONSTRAINT fk_meal_registration_employee_id FOREIGN KEY (employee_id) REFERENCES employee (id),
  CONSTRAINT fk_meal_registration_shift_day_id FOREIGN KEY (shift_day_id) REFERENCES shift_day (id),
  CONSTRAINT fk_meal_registration_serving_menu_id FOREIGN KEY (serving_menu_id) REFERENCES serving_menu (id),
  CONSTRAINT fk_meal_registration_portion_id FOREIGN KEY (portion_id) REFERENCES portion (id),
  CONSTRAINT fk_meal_registration_order_id FOREIGN KEY (order_id) REFERENCES order (id)
);

CREATE TABLE order_line (
  id BIGINT NOT NULL AUTO_INCREMENT,
  package_code VARCHAR(255),
  package_name VARCHAR(255),
  portion_name VARCHAR(255),
  dish_code VARCHAR(255),
  dish_name VARCHAR(255),
  unit_price DECIMAL(12,0),
  ordered_qty INT,
  delivered_qty INT,
  accepted_qty INT,
  shortage_reason TEXT,
  order_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_order_line_order_id FOREIGN KEY (order_id) REFERENCES order (id)
);

CREATE TABLE payment (
  id BIGINT NOT NULL AUTO_INCREMENT,
  amount DECIMAL(12,0),
  paid_date DATE,
  method VARCHAR(30),
  transaction_ref VARCHAR(255),
  status VARCHAR(30),
  void_reason TEXT,
  statement_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_payment_statement_id FOREIGN KEY (statement_id) REFERENCES statement (id)
);

CREATE TABLE notification_outbox (
  id BIGINT NOT NULL AUTO_INCREMENT,
  event_type VARCHAR(255),
  recipient_email VARCHAR(255),
  attempts INT,
  sent_at DATETIME,
  user_account_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_notification_outbox_user_account_id FOREIGN KEY (user_account_id) REFERENCES user_account (id)
);

CREATE TABLE supplier_ward (
  supplier_id BIGINT NOT NULL,
  ward_id BIGINT NOT NULL,
  PRIMARY KEY (supplier_id, ward_id),
  CONSTRAINT fk_supplier_ward_supplier_id FOREIGN KEY (supplier_id) REFERENCES supplier (id),
  CONSTRAINT fk_supplier_ward_ward_id FOREIGN KEY (ward_id) REFERENCES ward (id)
);

CREATE TABLE dish_dish_category (
  dish_id BIGINT NOT NULL,
  dish_category_id BIGINT NOT NULL,
  PRIMARY KEY (dish_id, dish_category_id),
  CONSTRAINT fk_dish_dish_category_dish_id FOREIGN KEY (dish_id) REFERENCES dish (id),
  CONSTRAINT fk_dish_dish_category_dish_category_id FOREIGN KEY (dish_category_id) REFERENCES dish_category (id)
);

CREATE TABLE portion_item (
  portion_dish_group_id BIGINT NOT NULL,
  dish_structure_item_id BIGINT NOT NULL,
  PRIMARY KEY (portion_dish_group_id, dish_structure_item_id),
  CONSTRAINT fk_portion_item_portion_dish_group_id FOREIGN KEY (portion_dish_group_id) REFERENCES portion_dish_group (id),
  CONSTRAINT fk_portion_item_dish_structure_item_id FOREIGN KEY (dish_structure_item_id) REFERENCES dish_structure_item (id)
);

CREATE TABLE meal_registration_dish (
  meal_registration_id BIGINT NOT NULL,
  dish_id BIGINT NOT NULL,
  PRIMARY KEY (meal_registration_id, dish_id),
  CONSTRAINT fk_meal_registration_dish_meal_registration_id FOREIGN KEY (meal_registration_id) REFERENCES meal_registration (id),
  CONSTRAINT fk_meal_registration_dish_dish_id FOREIGN KEY (dish_id) REFERENCES dish (id)
);
