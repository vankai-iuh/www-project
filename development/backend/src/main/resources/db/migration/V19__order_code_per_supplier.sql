-- Đợt 7 lượt 7c: số hợp đồng chỉ duy nhất trong một nhà cung cấp (V14), nên mã đơn <số hợp đồng>-<ngày>-<nn> (BR-34.9,
-- Q-92) có thể trùng giữa hai nhà cung cấp. Chỉ mục duy nhất toàn hệ thống làm tác vụ chốt đơn lỗi mãi ở nhà cung cấp
-- thứ hai; tính duy nhất theo hợp đồng đã do ux_meal_order_contract_date_seq bảo đảm.
DROP INDEX ux_meal_order_code;
CREATE INDEX ix_meal_order_code ON meal_order (order_code);
