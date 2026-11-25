-- Đợt 8 lượt 8b (design/ui/dot-8-bang-ke-thanh-toan.md mục 5, 11.1; UC-22 bước 7 đến 10, luồng 8a, 10a; Q-82, Q-87, Q-93).

-- Phiếu thanh toán (lần thu): phương thức trên phiếu (payment_method_id) và phương thức thực tế khi xác nhận
-- (received_method_id, BR-22.13); nguồn MANUAL hoặc SIMULATED (BR-22.17); người và thời điểm (NFR-09, thiết kế mục 5.5).
ALTER TABLE payment
  ADD COLUMN received_method_id BIGINT,
  ADD COLUMN source VARCHAR(20),
  ADD COLUMN created_at TIMESTAMPTZ NOT NULL,
  ADD COLUMN created_by_id BIGINT,
  ADD COLUMN recorded_at TIMESTAMPTZ,
  ADD COLUMN recorded_by_id BIGINT,
  ADD COLUMN voided_at TIMESTAMPTZ,
  ADD COLUMN voided_by_id BIGINT,
  ADD COLUMN version BIGINT NOT NULL DEFAULT 0,
  ADD CONSTRAINT fk_payment_received_method_id FOREIGN KEY (received_method_id) REFERENCES payment_method (id),
  ADD CONSTRAINT fk_payment_created_by_id FOREIGN KEY (created_by_id) REFERENCES user_account (id),
  ADD CONSTRAINT fk_payment_recorded_by_id FOREIGN KEY (recorded_by_id) REFERENCES user_account (id),
  ADD CONSTRAINT fk_payment_voided_by_id FOREIGN KEY (voided_by_id) REFERENCES user_account (id),
  ALTER COLUMN requested_amount TYPE NUMERIC(14,0),
  ALTER COLUMN requested_amount SET NOT NULL,
  ALTER COLUMN amount TYPE NUMERIC(14,0),
  ALTER COLUMN code SET NOT NULL,
  ALTER COLUMN status SET NOT NULL;

CREATE INDEX ix_payment_received_method_id ON payment (received_method_id);
CREATE INDEX ix_payment_created_by_id ON payment (created_by_id);
CREATE INDEX ix_payment_recorded_by_id ON payment (recorded_by_id);
CREATE INDEX ix_payment_voided_by_id ON payment (voided_by_id);
-- BR-22.14: mỗi bảng kê tối đa một phiếu chờ xác nhận.
CREATE UNIQUE INDEX ux_payment_pending ON payment (statement_id) WHERE status = 'PENDING';
-- BR-22.8: tác vụ quét hạn đọc bảng kê đã gửi chưa thu đủ.
CREATE INDEX ix_statement_open_due ON statement (due_date) WHERE status IN ('UNPAID', 'PARTIALLY_PAID');
