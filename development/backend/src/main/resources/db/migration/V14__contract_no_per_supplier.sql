-- BR-18.9: số hợp đồng theo dãy riêng của từng nhà cung cấp và năm, nên hai nhà cung cấp cùng có HĐ-<năm>-0001.
-- Tính duy nhất theo nhà cung cấp do khóa chính (supplier_id, year) của contract_number_counter bảo đảm.
ALTER TABLE contract DROP CONSTRAINT ux_contract_contract_no;
