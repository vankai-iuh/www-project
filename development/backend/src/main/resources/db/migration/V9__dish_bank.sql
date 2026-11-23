-- UC-25 Quản lý ngân hàng món và nhóm món.

-- Mã món duy nhất trong một nhà cung cấp (BR-25.1); chặn hai yêu cầu thêm cùng mã đến cùng lúc.
CREATE UNIQUE INDEX ux_dish_supplier_code ON dish (supplier_id, code);

-- Ảnh món lưu bằng FileStorage (0.8): cột giữ khóa lưu trữ, cùng cách đặt tên với supplier.avatar_file_key (V8).
ALTER TABLE dish RENAME COLUMN image_url TO image_file_key;
