-- Đợt 5: UC-16, UC-17 bảng giá; UC-18, UC-19 hợp đồng (thiết kế design/ui/dot-5-bang-gia-hop-dong.md mục 9.1).

-- BR-16.10: mỗi gói mẫu có tối đa một giá mẫu, giá lớn hơn 0.
ALTER TABLE template_price_item ALTER COLUMN sample_price SET NOT NULL;
ALTER TABLE template_price_item ADD CONSTRAINT ux_template_price_item_supplier_package UNIQUE (supplier_id, meal_package_id);
ALTER TABLE template_price_item ADD CONSTRAINT ck_template_price_item_sample_price CHECK (sample_price > 0);

-- BR-16.12, BR-17.1, BR-17.5: khóa lạc quan, thời điểm gửi và phản hồi, người xác nhận, cờ đổi cơ cấu, nguồn chép.
ALTER TABLE price_list_version ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE price_list_version ADD COLUMN created_at TIMESTAMPTZ NOT NULL DEFAULT now();
ALTER TABLE price_list_version ALTER COLUMN created_at DROP DEFAULT;
ALTER TABLE price_list_version ADD COLUMN sent_at TIMESTAMPTZ;
ALTER TABLE price_list_version ADD COLUMN responded_at TIMESTAMPTZ;
ALTER TABLE price_list_version ADD COLUMN confirmed_by_id BIGINT;
ALTER TABLE price_list_version ADD CONSTRAINT fk_price_list_version_confirmed_by_id
    FOREIGN KEY (confirmed_by_id) REFERENCES user_account (id);
ALTER TABLE price_list_version ADD COLUMN structure_changed BOOLEAN;
ALTER TABLE price_list_version ADD COLUMN source_version_id BIGINT;
ALTER TABLE price_list_version ADD CONSTRAINT fk_price_list_version_source_version_id
    FOREIGN KEY (source_version_id) REFERENCES price_list_version (id);
ALTER TABLE price_list_version ALTER COLUMN status SET NOT NULL;

-- BR-16.12 một bản nháp, BR-16.6 một bản chờ xác nhận, BR-16.2 số phiên bản không trùng trong cặp.
CREATE UNIQUE INDEX ux_price_list_version_draft ON price_list_version (partnership_id) WHERE status = 'DRAFT';
CREATE UNIQUE INDEX ux_price_list_version_pending ON price_list_version (partnership_id) WHERE status = 'PENDING';
CREATE UNIQUE INDEX ux_price_list_version_no ON price_list_version (partnership_id, version_no)
    WHERE version_no IS NOT NULL;

-- BR-16.3: bản nháp cho phép đơn giá trống.
ALTER TABLE price_list_package ADD CONSTRAINT ck_price_list_package_unit_price
    CHECK (unit_price IS NULL OR unit_price >= 0);

-- Q-84: mỗi gói trong phiên bản có đúng một bản chép gói suất.
CREATE UNIQUE INDEX ux_meal_package_price_list_package ON meal_package (price_list_package_id)
    WHERE price_list_package_id IS NOT NULL;

-- BR-18.9, BR-18.12, BR-18.13, BR-19.2: hợp đồng.
ALTER TABLE contract ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE contract ADD COLUMN representative_a_title VARCHAR(255);
ALTER TABLE contract ADD COLUMN representative_b_title VARCHAR(255);
ALTER TABLE contract ADD COLUMN serving_target VARCHAR(255);
ALTER TABLE contract ADD COLUMN sent_at TIMESTAMPTZ;
ALTER TABLE contract ADD COLUMN sent_pdf_key VARCHAR(255);
ALTER TABLE contract ADD COLUMN confirmed_at TIMESTAMPTZ;
ALTER TABLE contract ADD COLUMN confirmed_by_id BIGINT;
ALTER TABLE contract ADD CONSTRAINT fk_contract_confirmed_by_id FOREIGN KEY (confirmed_by_id) REFERENCES user_account (id);
ALTER TABLE contract ADD COLUMN scan_file_key VARCHAR(255);
ALTER TABLE contract ADD COLUMN scan_file_name VARCHAR(255);
ALTER TABLE contract ADD COLUMN reject_reason TEXT;
ALTER TABLE contract ADD COLUMN cancel_reason TEXT;
ALTER TABLE contract ADD COLUMN created_at TIMESTAMPTZ NOT NULL DEFAULT now();
ALTER TABLE contract ALTER COLUMN created_at DROP DEFAULT;
ALTER TABLE contract ALTER COLUMN contract_no SET NOT NULL;
ALTER TABLE contract ALTER COLUMN status SET NOT NULL;

-- BR-18.9 số hợp đồng duy nhất; BR-18.2 một hợp đồng đang soạn hoặc chờ xác nhận cho mỗi cặp.
ALTER TABLE contract ADD CONSTRAINT ux_contract_contract_no UNIQUE (contract_no);
CREATE UNIQUE INDEX ux_contract_open ON contract (partnership_id) WHERE status IN ('DRAFT', 'SENT', 'REJECTED');

-- BR-18.9: bộ đếm số hợp đồng theo nhà cung cấp và năm (INSERT ... ON CONFLICT DO UPDATE ... RETURNING last_no).
CREATE TABLE contract_number_counter (
  supplier_id BIGINT NOT NULL,
  year INTEGER NOT NULL,
  last_no INTEGER NOT NULL,
  PRIMARY KEY (supplier_id, year),
  CONSTRAINT fk_contract_number_counter_supplier_id FOREIGN KEY (supplier_id) REFERENCES supplier (id)
);

-- BR-18.7: mỗi loại bữa một dòng phạm vi; BR-18.5: mỗi hợp đồng một địa chỉ giao.
ALTER TABLE contract_scope ADD CONSTRAINT ux_contract_scope_contract_meal_type UNIQUE (contract_id, meal_type_id);
ALTER TABLE delivery_address ADD CONSTRAINT ux_delivery_address_contract UNIQUE (contract_id);

-- Thiết kế đợt 5 mục 8, đề xuất 14: file đính kèm email (file PDF hợp đồng đã gửi).
ALTER TABLE notification_outbox ADD COLUMN attachment_file_key VARCHAR(255);
ALTER TABLE notification_outbox ADD COLUMN attachment_name VARCHAR(255);

-- BR-18.3, thiết kế đợt 5 mục 8, đề xuất 15: mẫu hợp đồng mặc định của nền tảng; Phần B theo Phụ lục A.
INSERT INTO contract_template (name, part_b_text) VALUES ('Hợp đồng cung cấp suất ăn công nghiệp (mẫu chuẩn)', $partb$Điều 1. Đối tượng hợp đồng. Bên B cung cấp suất ăn công nghiệp cho người lao động của Bên A theo phạm vi phục vụ, ngày phục vụ, địa chỉ giao hàng và thời hạn ghi tại Phần A. Số suất của từng ngày, từng ca là số lượng được chốt trên hệ thống khi ca đóng đặt món. Số suất dự kiến tại Phần A chỉ có giá trị tham khảo.

Điều 2. Thực đơn và đặt suất ăn. Bên B công bố thực đơn tuần trên hệ thống trước thời điểm mở đặt món của ca đầu tiên trong tuần. Người lao động của Bên A tự đặt suất ăn trên hệ thống trong thời gian mở đặt món của từng ca. Khi ca đóng đặt món, số lượng được chốt và là căn cứ để giao hàng và thanh toán.

Điều 3. Đơn giá và cơ cấu suất ăn. Đơn giá và cơ cấu suất ăn áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ. Mọi thay đổi về đơn giá hoặc cơ cấu suất ăn chỉ có hiệu lực khi Bên A xác nhận trên hệ thống và không áp dụng cho những ngày đã chốt số lượng. Đơn giá đã bao gồm chi phí vận chuyển đến địa chỉ giao hàng.

Điều 4. Giao nhận. Bên B giao suất ăn tại địa chỉ giao hàng ghi tại Phần A, đúng giờ giao của từng ca. Người nhận hàng của Bên A kiểm đếm và ghi nhận số suất thực nhận trên hệ thống. Suất ăn thiếu, hư hỏng hoặc không đạt chất lượng được hai bên ghi nhận ngay khi nhận và không tính tiền.

Điều 5. Chất lượng và an toàn thực phẩm. Bên B bảo đảm nguyên liệu có nguồn gốc rõ ràng, chế biến và vận chuyển theo quy định về an toàn thực phẩm, duy trì giấy chứng nhận cơ sở đủ điều kiện an toàn thực phẩm còn hiệu lực và lưu mẫu thức ăn theo quy định. Bên B chịu trách nhiệm trước pháp luật và bồi thường thiệt hại phát sinh do suất ăn không bảo đảm an toàn thực phẩm.

Điều 6. Thanh toán. Bên A thanh toán theo chu kỳ và hạn thanh toán ghi tại Phần A, căn cứ bảng kê lập trên hệ thống từ số suất thực nhận. Thuế giá trị gia tăng và các khoản phụ phí, nếu có, theo ghi chú của bảng giá đã xác nhận. Phương thức thanh toán do Bên B thông báo trên hệ thống.

Điều 7. Quyền và nghĩa vụ của Bên A. Bên A cung cấp đầy đủ, chính xác thông tin người lao động và địa điểm nhận hàng; bố trí người nhận hàng theo giờ giao; thanh toán đúng hạn; phản hồi kịp thời về chất lượng suất ăn.

Điều 8. Quyền và nghĩa vụ của Bên B. Bên B cung cấp suất ăn đúng thực đơn, cơ cấu, số lượng và thời gian đã chốt; thông báo sớm cho Bên A khi không thể giao đúng hẹn; được thanh toán đầy đủ, đúng hạn theo bảng kê đã đối soát.

Điều 9. Chấm dứt hợp đồng. Hợp đồng chấm dứt khi hết thời hạn ghi tại Phần A. Mỗi bên được chấm dứt hợp đồng trước thời hạn khi báo trước cho bên kia theo số ngày báo trước ghi tại Phần A. Các suất ăn đã chốt số lượng trước ngày chấm dứt vẫn được giao và thanh toán theo hợp đồng.

Điều 10. Giải quyết tranh chấp. Tranh chấp phát sinh được hai bên thương lượng trên tinh thần hợp tác. Trường hợp không thương lượng được, một trong hai bên có quyền đưa tranh chấp ra Tòa án nhân dân có thẩm quyền để giải quyết.

Điều 11. Điều khoản chung. Hợp đồng có hiệu lực từ ngày bắt đầu ghi tại Phần A, sau khi Bên A xác nhận trên hệ thống. Hợp đồng được lập thành hai bản giấy có giá trị pháp lý như nhau, mỗi bên giữ một bản. Các vấn đề chưa quy định trong hợp đồng thực hiện theo quy định của pháp luật hiện hành.$partb$);
