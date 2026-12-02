-- Email gửi thay một tổ chức (vd lời mời hợp tác của doanh nghiệp): tên hiển thị "<tổ chức> qua <nền tảng>" và
-- Reply-To là email liên hệ của tổ chức. Địa chỉ người gửi vẫn là của nền tảng (SPF, DKIM). NULL là email của nền tảng.
ALTER TABLE notification_outbox ADD COLUMN sender_name VARCHAR(255);
ALTER TABLE notification_outbox ADD COLUMN reply_to VARCHAR(320);
