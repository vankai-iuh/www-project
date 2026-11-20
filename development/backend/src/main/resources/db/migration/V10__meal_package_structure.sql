-- UC-28 Thiết lập gói suất mẫu và cơ cấu suất.

-- Xóa gói chỉ ghi thời điểm xóa, giữ dòng để mã gói không bị tái sử dụng (BR-28.7, BR-28.11).
ALTER TABLE meal_package ADD COLUMN deleted_at TIMESTAMPTZ;

-- Mã gói mẫu duy nhất trong một nhà cung cấp, gồm cả gói đã xóa; bản chép trong bảng giá không có supplier_id.
CREATE UNIQUE INDEX ux_meal_package_supplier_code ON meal_package (supplier_id, code) WHERE supplier_id IS NOT NULL;

-- Tên cơ cấu món không trùng trong một nhóm món (luồng 8a).
CREATE UNIQUE INDEX ux_dish_structure_item_category_name ON dish_structure_item (dish_category_id, lower(display_name));

-- Chốt chặn của BR-28.2 và BR-28.4 ở cơ sở dữ liệu.
CREATE UNIQUE INDEX ux_portion_dish_group_portion_category ON portion_dish_group (portion_id, dish_category_id);
ALTER TABLE portion_dish_group ADD CONSTRAINT ck_portion_dish_group_quantity CHECK (selection_quantity >= 1);
