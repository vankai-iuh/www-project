-- Đợt 7 lượt 7b (design/ui/dot-7-dat-mon-giao-nhan.md mục 3, 4, 8 đề xuất 7 đến 10, 10.1): đặt món, chốt đơn.

-- BR-32.4, Q-83: mỗi nhân viên tối đa một suất cho mỗi loại bữa mỗi ngày, tính trên lượt chưa hủy. Hai cột phi chuẩn
-- (chép từ ngày của ca) để chỉ mục duy nhất chặn được hai yêu cầu cùng lúc ở hai nhà cung cấp.
ALTER TABLE meal_registration
  ADD COLUMN service_date DATE,
  ADD COLUMN meal_type_id BIGINT,
  ADD COLUMN updated_at TIMESTAMPTZ,
  ADD CONSTRAINT fk_meal_registration_meal_type_id FOREIGN KEY (meal_type_id) REFERENCES meal_type (id);

UPDATE meal_registration r SET service_date = sd.service_date, meal_type_id = ms.meal_type_id,
  placed_at = coalesce(r.placed_at, now()), status = coalesce(r.status, 'PLACED')
FROM shift_day sd JOIN meal_shift ms ON ms.id = sd.meal_shift_id
WHERE sd.id = r.shift_day_id;

ALTER TABLE meal_registration
  ALTER COLUMN service_date SET NOT NULL,
  ALTER COLUMN meal_type_id SET NOT NULL,
  ALTER COLUMN status SET NOT NULL,
  ALTER COLUMN placed_at SET NOT NULL;

CREATE INDEX ix_meal_registration_meal_type_id ON meal_registration (meal_type_id);
CREATE UNIQUE INDEX ux_meal_registration_one_per_meal ON meal_registration (employee_id, service_date, meal_type_id)
  WHERE status <> 'CANCELLED';

-- BR-34.2, BR-34.6, BR-34.9, Q-92: mã đơn theo hợp đồng và ngày phục vụ, bản sao giao hàng; cột của UC-37, UC-38
-- thêm luôn ở đây để lượt 7c không cần migration mới.
ALTER TABLE meal_order
  ADD COLUMN seq_no INTEGER NOT NULL,
  ADD COLUMN receiver_name VARCHAR(255),
  ADD COLUMN receiver_phone VARCHAR(20),
  ADD COLUMN delivery_instruction TEXT,
  ADD COLUMN expected_delivery_at TIMESTAMPTZ,
  ADD COLUMN dispatched_at TIMESTAMPTZ,
  ADD COLUMN completed_at TIMESTAMPTZ,
  ADD COLUMN completed_by_type VARCHAR(20),
  ADD COLUMN confirmed_by_id BIGINT,
  ADD COLUMN delivery_note TEXT,
  ADD COLUMN receipt_note TEXT,
  ADD COLUMN total_amount NUMERIC(14,0),
  ADD COLUMN version BIGINT NOT NULL DEFAULT 0,
  ADD CONSTRAINT fk_meal_order_confirmed_by_id FOREIGN KEY (confirmed_by_id) REFERENCES user_account (id),
  ALTER COLUMN order_code SET NOT NULL,
  ALTER COLUMN service_date SET NOT NULL,
  ALTER COLUMN type SET NOT NULL,
  ALTER COLUMN status SET NOT NULL;

CREATE INDEX ix_meal_order_confirmed_by_id ON meal_order (confirmed_by_id);
CREATE UNIQUE INDEX ux_meal_order_contract_date_seq ON meal_order (contract_id, service_date, seq_no);
CREATE UNIQUE INDEX ux_meal_order_shift_day_type ON meal_order (shift_day_id, type);
CREATE UNIQUE INDEX ux_meal_order_code ON meal_order (order_code);

-- BR-34.6, BR-34.8: dòng suất (PORTION) mang đơn giá, số giao, số nhận; dòng món (DISH) chỉ có số phần.
ALTER TABLE order_line
  ADD COLUMN line_type VARCHAR(10) NOT NULL,
  ALTER COLUMN package_code SET NOT NULL,
  ALTER COLUMN package_name SET NOT NULL,
  ALTER COLUMN portion_name SET NOT NULL,
  ALTER COLUMN ordered_qty SET NOT NULL;
