-- UC-06 Xác minh tài khoản nhà cung cấp.

-- Cột user_account_id của lần gửi là người xử lý (quan hệ "reviews" của PlatformAdminAccount, BR-06.4).
-- UC-02 đã ghi nhầm tài khoản người đăng ký vào đây: xóa ở các lần gửi chưa được xử lý.
UPDATE verification_submission SET user_account_id = NULL WHERE reviewed_at IS NULL;

-- Khóa lạc quan: hai quản trị xử lý cùng một lần gửi, người sau nhận 409 (NFR-14).
ALTER TABLE verification_submission ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- Thời điểm xác minh nhà cung cấp (UC-06 bước 6); người xác minh là người xử lý của lần gửi VERIFIED.
ALTER TABLE supplier ADD COLUMN verified_at TIMESTAMPTZ;
