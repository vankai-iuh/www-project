-- Đợt 9 UC-41 (design/ui/dot-9-tai-khoan-thong-bao.md mục 4, mục 6 đề xuất 1): thông báo trong hệ thống dùng chung
-- notification_outbox. Email có liên kết tới một trang của ứng dụng là một thông báo (in_app); email chứa token thì không.
ALTER TABLE notification_outbox
  ADD COLUMN in_app BOOLEAN NOT NULL DEFAULT false,
  ADD COLUMN link_path VARCHAR(500),
  ADD COLUMN read_at TIMESTAMPTZ,
  ADD COLUMN created_at TIMESTAMPTZ NOT NULL DEFAULT now();

CREATE INDEX ix_notification_outbox_in_app ON notification_outbox (user_account_id, id) WHERE in_app;
