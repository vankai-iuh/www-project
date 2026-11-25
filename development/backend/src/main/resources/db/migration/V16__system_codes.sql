-- Q-91: mã món (M00001) và mã gói (G00001) do hệ thống cấp theo dãy riêng của từng nhà cung cấp;
-- nhóm món bỏ mã, tên nhóm duy nhất trong một nhà cung cấp (không phân biệt hoa thường).
CREATE TABLE supplier_code_counter (
  supplier_id BIGINT NOT NULL,
  prefix VARCHAR(1) NOT NULL,
  last_no INTEGER NOT NULL,
  PRIMARY KEY (supplier_id, prefix),
  CONSTRAINT fk_supplier_code_counter_supplier_id FOREIGN KEY (supplier_id) REFERENCES supplier (id)
);

-- Dữ liệu cũ giữ nguyên mã; dãy bắt đầu sau số lớn nhất của các mã đã đúng dạng.
INSERT INTO supplier_code_counter (supplier_id, prefix, last_no)
SELECT supplier_id, 'M', max(substring(code FROM 2)::INTEGER) FROM dish
WHERE code ~ '^M[0-9]{5,9}$' GROUP BY supplier_id;
INSERT INTO supplier_code_counter (supplier_id, prefix, last_no)
SELECT supplier_id, 'G', max(substring(code FROM 2)::INTEGER) FROM meal_package
WHERE supplier_id IS NOT NULL AND code ~ '^G[0-9]{5,9}$' GROUP BY supplier_id;

DROP INDEX ux_dish_category_supplier_code;
ALTER TABLE dish_category DROP COLUMN code;
CREATE UNIQUE INDEX ux_dish_category_supplier_name ON dish_category (supplier_id, lower(name));
