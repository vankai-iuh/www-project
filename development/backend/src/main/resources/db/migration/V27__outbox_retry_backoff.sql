-- Email gửi lỗi chờ lâu dần trước lần thử kế tiếp (30 giây, 1, 2, 4 phút): hàng đợi quét mỗi 5 giây để email mới
-- đi ngay mà lỗi SMTP ngắn không làm hết 5 lần thử trong vài chục giây. NULL là gửi được ngay.
ALTER TABLE notification_outbox ADD COLUMN next_attempt_at TIMESTAMPTZ;
