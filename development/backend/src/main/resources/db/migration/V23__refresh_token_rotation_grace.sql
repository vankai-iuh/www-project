-- Backlog UC-03: refresh token vừa xoay vòng được dùng lại trong 10 giây (tải lại trang khi yêu cầu làm mới đang chạy).
-- replaced_by_id phân biệt token bị thay khi xoay vòng với token bị thu hồi khi đăng xuất, đổi mật khẩu, khóa.
ALTER TABLE refresh_token ADD COLUMN replaced_by_id BIGINT;
ALTER TABLE refresh_token ADD CONSTRAINT fk_refresh_token_replaced_by_id
  FOREIGN KEY (replaced_by_id) REFERENCES refresh_token (id);
