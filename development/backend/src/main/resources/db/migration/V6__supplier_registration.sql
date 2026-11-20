-- UC-02 Đăng ký tài khoản nhà cung cấp, 0.8 lưu file. Khóa lưu trữ là đường dẫn tương đối dưới app.storage.root.

-- Giấy chứng nhận an toàn thực phẩm (BR-02.3): ngày cấp và file; ngày hết hạn đã có ở food_safety_cert_expiry.
ALTER TABLE supplier ADD COLUMN food_safety_cert_issued_on DATE;
ALTER TABLE supplier ADD COLUMN food_safety_cert_file_key VARCHAR(255);
ALTER TABLE supplier ADD COLUMN food_safety_cert_file_name VARCHAR(255);
-- Mã số thuế duy nhất trong các nhà cung cấp (BR-02.1); mọi dòng supplier đều đã kích hoạt.
CREATE UNIQUE INDEX ux_supplier_tax_code ON supplier (tax_code);

-- Phường/Xã của bếp (BR-02.6, BR-02.8).
ALTER TABLE kitchen ADD COLUMN ward_id BIGINT;
ALTER TABLE kitchen ADD CONSTRAINT fk_kitchen_ward_id FOREIGN KEY (ward_id) REFERENCES ward (id);
CREATE INDEX ix_kitchen_ward_id ON kitchen (ward_id);

-- Giấy chứng nhận đăng ký kinh doanh của lần gửi xác minh (BR-02.2, BR-02.9).
ALTER TABLE verification_submission ADD COLUMN business_license_file_key VARCHAR(255);
ALTER TABLE verification_submission ADD COLUMN business_license_file_name VARCHAR(255);

-- Mã nhóm món duy nhất trong một nhà cung cấp (BR-25.6).
CREATE UNIQUE INDEX ux_dish_category_supplier_code ON dish_category (supplier_id, code);
