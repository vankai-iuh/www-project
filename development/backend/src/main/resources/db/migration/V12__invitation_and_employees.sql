-- Đợt 4: UC-12 tìm nhà cung cấp, UC-13 và UC-14 lời mời hợp tác, UC-04 quản lý nhân viên.

-- BR-12.7: tên hiển thị và tên pháp lý đã bỏ dấu, chữ thường; Java tính khi lưu, dữ liệu sẵn có điền lúc khởi động.
ALTER TABLE supplier ADD COLUMN search_text VARCHAR(600);

-- UC-13, UC-14: ngày gửi, ngày phản hồi, lý do từ chối, khóa lạc quan.
ALTER TABLE invitation ADD COLUMN created_at TIMESTAMPTZ NOT NULL DEFAULT now();
ALTER TABLE invitation ALTER COLUMN created_at DROP DEFAULT;
ALTER TABLE invitation ADD COLUMN responded_at TIMESTAMPTZ;
ALTER TABLE invitation ADD COLUMN decline_reason TEXT;
ALTER TABLE invitation ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE invitation ALTER COLUMN status SET NOT NULL;

-- BR-13.2, NFR-07: một lời mời đang chờ cho mỗi cặp doanh nghiệp và nhà cung cấp.
CREATE UNIQUE INDEX ux_invitation_pending ON invitation (company_id, supplier_id) WHERE status IN ('SENT', 'VIEWED');

-- BR-14.2: một quan hệ hợp tác ACTIVE cho mỗi cặp.
CREATE UNIQUE INDEX ux_partnership_active ON partnership (company_id, supplier_id) WHERE status = 'ACTIVE';

-- BR-04.1: mã nhân viên duy nhất trong doanh nghiệp, tính cả nhân viên đã vô hiệu hóa.
CREATE UNIQUE INDEX ux_employee_company_code ON employee (company_id, employee_code);

-- Thiết kế đợt 4 mục 8, đề xuất 2: tên phòng ban không trùng trong doanh nghiệp, không phân biệt hoa thường.
CREATE UNIQUE INDEX ux_department_company_name ON department (company_id, lower(name));
