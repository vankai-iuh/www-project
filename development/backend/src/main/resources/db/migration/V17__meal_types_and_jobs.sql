-- Đợt 7 lượt 7a (design/ui/dot-7-dat-mon-giao-nhan.md mục 2, 10.1).

-- BR-26.2, BR-26.10: danh mục loại bữa nạp sẵn kèm giờ mẫu (mục 2.1). Tên đã có (không phân biệt hoa thường, chỉ mục
-- ux_meal_type_name) thì giữ nguyên dòng cũ, không đè giờ mẫu đã sửa.
INSERT INTO meal_type (name, default_open_time, default_close_time, default_delivery_time) VALUES
  ('Sáng', '14:00', '20:00', '06:30'),
  ('Trưa', '14:00', '09:00', '11:15'),
  ('Chiều', '08:00', '11:00', '15:00'),
  ('Tối', '08:00', '14:00', '17:30')
ON CONFLICT ((lower(name))) DO NOTHING;

-- BR-29.9: tác vụ mở ca ghi lịch sử lấp ô; người đổi để trống là hệ thống (mục 8, đề xuất 5).
ALTER TABLE menu_cell_history ALTER COLUMN changed_by_id DROP NOT NULL;

-- Tác vụ mở ca và chốt đơn quét theo mốc giờ của các ngày chưa xử lý (mục 8, đề xuất 3).
CREATE INDEX ix_shift_day_open_pending ON shift_day (open_at) WHERE opened = false;
CREATE INDEX ix_shift_day_close_pending ON shift_day (close_at) WHERE closed = false;
