# Sơ đồ Activity, Class và ERD: cách tạo, kết quả kiểm tra và việc cần quyết

> Soạn ngày 16/11/2026 (Claude, theo yêu cầu của Mai Văn Khai). Bảng kết quả từng mục: `design/review/2026-11-16-kiem-tra-so-do.md` (sinh bằng `python3 design/tools/check_diagrams.py`).
> Mọi sơ đồ đều là bản nháp, chờ duyệt. Chữ đen, viền đen, nền trắng.

## 1. Đã tạo những gì

| Loại | Số sơ đồ | Ảnh | Nguồn và cách vẽ lại |
|---|---|---|---|
| Activity | 26 (mọi UC giai đoạn 1) | `design/activity/UC-xx-*.png` | Bảng truy vết `design/activity/UC-xx-*.md`. UC-13 soạn tay (mẫu thí điểm), 25 UC còn lại sinh từ `analysis/uc/uc-specs.md` bằng `design/activity/tools/gen_trace_from_specs.py`. Vẽ trong Visual Paradigm bằng `python3 design/activity/tools/gen_vp_activity.py` |
| Class | 4 (theo nhóm nghiệp vụ), 36 class, 56 quan hệ | `design/class/class-1-…png` đến `class-4-…png` | Mô hình miền `design/tools/domain_model.py`. Vẽ trong Visual Paradigm bằng `python3 design/class/tools/gen_vp_class.py` |
| ERD | 4 (cùng nhóm với Class), 39 bảng | `design/database/erd-1-…png` đến `erd-4-…png` (kèm `.svg`) | Cùng mô hình miền; DDL `design/database/schema.sql`. Vẽ bằng `python3 design/database/tools/gen_erd.py` |

Project Visual Paradigm: `design/vp/activity.vpp`, `design/vp/class.vpp` (mở được bằng VP để chỉnh tay); XML nguồn tương ứng `design/vp/activity.xml`, `design/vp/class.xml`.

## 2. Vì sao làm như vậy

- **Một nguồn cho mỗi loại sơ đồ.** Activity lấy từ đặc tả UC; Class và ERD lấy chung một mô hình miền. Sửa nguồn rồi chạy lại script, sơ đồ và kết quả kiểm tra cập nhật theo, không lệch nhau.
- **Mỗi phần tử có nguồn.** Bảng truy vết của Activity ghi bước hay ngoại lệ trong đặc tả; mỗi class, thuộc tính và quan hệ trong `domain_model.py` ghi mã BR, Q, G, NFR. Đây là yêu cầu AK-03, CK-02, EK-02 và giúp bạn thấy ngay phần tử nào do máy tự thêm.
- **Vẽ trong Visual Paradigm bằng dòng lệnh.** VP 18.1 có lệnh nhập XML và xuất ảnh; script sinh XML theo định dạng của VP, nên ký hiệu là ký hiệu thật của VP chứ không phải hình vẽ giả.
- **ERD không xuất được từ VP Community Edition.** Bản VP trên máy nhập được bảng và khóa ngoại, nhưng khi xuất ảnh không hiện cột của bảng (đã thử đổi chế độ hiển thị cột, kích thước, kiểu dữ liệu, cột con) và chặn chức năng Reverse DDL ("Feature not supported by current edition"). Vì vậy ERD được vẽ bằng script theo đúng ký hiệu crow's foot của VP (đã đối chiếu hình crow's foot do chính VP vẽ khi thử). Có bản VP đầy đủ thì nhập `schema.sql` để có ERD trong VP.
- **Class tách 4 sơ đồ.** Bản một sơ đồ 36 class có quá nhiều đường cắt nhau, khó đọc; quy tắc VP và câu hỏi 7 của `design/class/drawing-rules.md` gợi ý không dồn mọi thứ vào một bản vẽ. Class của nhóm khác được vẽ lại để thấy quan hệ; mỗi quan hệ có trên ít nhất một sơ đồ.

## 3. Kết quả kiểm tra tự động

- **Activity:** 26 sơ đồ đạt AK-01 đến AK-09 (mỗi bước có action, mỗi ngoại lệ có decision và guard, mọi phần tử có nguồn, câu thông báo khớp từng chữ với đặc tả, một initial node, mọi nút tới được final node, decision một luồng vào, chỉ dùng ký hiệu đã duyệt). AK-06 đạt về màu và không có tiêu đề, nhưng ảnh có dòng "Powered By Visual Paradigm Community Edition" do bản VP miễn phí tự thêm.
- **Class:** đạt CK-02 đến CK-08. Chưa đạt CK-01: 10 class mới chưa có trong glossary (`ContractScope`, `DefaultDish`, `MealType`, `MenuCell`, `OrderLine`, `PriceListPackage`, `PriceListVersion`, `ShiftDay`, `TemplatePriceItem`, `Ward`). Các class này cần để mô hình hóa đúng đặc tả (vd phạm vi theo loại bữa của Q-78, dòng đơn của BR-34.6, ngày và ca của NFR-06); cần thêm vào `analysis/glossary.md` nếu bạn đồng ý.
- **ERD:** đạt EK-02, EK-03, EK-04, EK-06, EK-07, EK-08. Chưa đạt EK-01 (cùng 10 class trên) và EK-09: bảng `order` trùng từ khóa dành riêng của MySQL, cần đổi tên (đề xuất `orders` hoặc `meal_order`). EK-05 và EK-10 phải kiểm tay.

Máy không tự kiểm được: bố cục có dễ đọc không, và nội dung mô hình có đúng ý nghiệp vụ không. Hai việc này cần bạn xem ảnh.

## 4. Những chỗ bạn nên xem kỹ (máy tự chọn, chờ duyệt)

1. **Activity, guard "Ngược lại".** 25 sơ đồ sinh tự động ghi nhánh đi tiếp là "Ngược lại"; UC-13 (soạn tay) ghi mệnh đề phủ định ("Chưa có lời mời đang chờ"). VP dùng `[else]` cho nhánh còn lại. Cần chọn một cách cho mọi sơ đồ. **Đã chốt 17/11/2026:** nút quyết định ghi điều kiện dạng câu hỏi, hai nhánh ghi `true` và `false` (AD-03); bước "Kiểm tra X, lưu Y" tách đôi để nút quyết định đứng trước việc lưu (AD-26, AK-10).
2. **Activity, vị trí nút quyết định.** Nếu bước của hệ thống chỉ là "Kiểm tra …" thì nút quyết định đặt sau action đó (như mẫu "Thêm sách"); bước khác (vd "Lưu…") thì đặt trước action. Đây là quy tắc máy tự áp dụng.
3. **Activity, câu trên sơ đồ.** Bỏ phần "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51; câu thông báo giữ nguyên văn. Một số action dài vì đặc tả gộp nhiều việc trong một bước.
4. **Activity, nhiều tác nhân.** UC-21 và UC-22 có làn ADMIN DOANH NGHIỆP, NHÀ CUNG CẤP, BỘ HẸN GIỜ theo người thực hiện từng bước. Tên làn viết đủ (NHÀ CUNG CẤP, NHÂN VIÊN DOANH NGHIỆP) theo WR-53.
5. **Class, góc nhìn conceptual.** Có thuộc tính và kiểu khái niệm (String, Money, Date, tên enumeration), chưa có phương thức; thuộc tính camelCase. Enumeration chưa vẽ thành hình riêng (danh sách giá trị ở `ENUMS` trong `domain_model.py`).
6. **Class, các lựa chọn mô hình.** Gói suất mẫu và gói trong phiên bản bảng giá dùng chung class `MealPackage` (giá ở `PriceListPackage` và `TemplatePriceItem`); `ShiftDay` là ngày và ca cụ thể của một tuần (giữ cờ mở ca, chốt đơn); `MenuCell` là một ô của thực đơn tuần. Kiểm tra lại có khớp cách nhóm hiểu nghiệp vụ không.
7. **ERD, quy ước.** Bảng snake_case, khóa chính `id` BIGINT tự tăng, khóa ngoại `<bảng>_id`, cột trạng thái varchar(30), "(N)" nghĩa là NOT NULL, mọi khóa ngoại vẽ nét đứt (non-identifying). Chưa có cột tenant (ADR-001) và các ràng buộc unique; chờ chốt ADR-004 và câu hỏi 6 của `design/database/drawing-rules.md`.
8. **Bố cục Class.** Một số đường nối đi qua hình hoặc nhãn multiplicity đè chữ (nhất là sơ đồ 4). Mở `design/vp/class.vpp` trong VP để kéo lại nếu cần trước khi đưa vào báo cáo.

## 5. Việc cần làm tiếp

1. Duyệt mẫu UC-13 và 4 câu hỏi của nó, rồi chọn cách ghi guard (mục 4.1). Sửa `drawing-rules.md` nếu cần; chạy lại hai script Activity.
2. Đồng ý hay không thêm 10 class vào glossary; đổi tên bảng `order`.
3. Trả lời mục 8 "Câu hỏi còn mở" của `design/class/drawing-rules.md` và `design/database/drawing-rules.md`.
4. Nếu nhóm có bản VP đầy đủ: nhập `design/database/schema.sql` để có ERD trong VP và bỏ dòng chữ Community Edition trên ảnh.
