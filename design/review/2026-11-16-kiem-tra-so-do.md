# Kết quả tự kiểm tra sơ đồ ngày 16/11/2026

> Sinh bằng `python3 design/tools/check_diagrams.py`. Giải thích và việc cần quyết ở `design/review/2026-11-16-giai-thich.md`.

## 1. Activity (26 sơ đồ)

| UC | AK-01 | AK-02 | AK-03 | AK-04 | AK-05 | AK-06 | AK-07 | AK-08 | AK-09 | AK-10 |
|---|---|---|---|---|---|---|---|---|---|---|
| UC-01 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-02 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-03 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-04 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-06 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-11 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-12 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-13 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-14 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-16 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-17 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-18 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-19 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-21 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-22 | Chưa đạt | Chưa đạt | Chưa đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-25 | Đạt | Đạt | Đạt | Chưa đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-26 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-27 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-28 | Đạt | Đạt | Đạt | Chưa đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-29 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-32 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-34 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-37 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-38 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-41 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-42 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |

Chi tiết các mục chưa đạt:

- UC-22 AK-01: thiếu bước [10]
- UC-22 AK-02: 9 ngoại lệ, 6 decision; thiếu ['2.1', '2.2', '4.1', '4.2', '4.3', '6.1', '8.1', '8.2', '10.1']
- UC-22 AK-03: luồng chưa liệt kê ['10a.1', '10a.2', '10a.2.1', '3a.1', '3a.2', '5a.1', '5a.2', '5b.1', '5b.2', '5b.2.1', '8a.1', '8a.2']
- UC-25 AK-04: 4 câu thông báo; lệch: [', nhập mã món, tên món, chọn một hoặc nhiều nhóm món, nhập mô tả và ảnh (tùy chọn), rồi bấm ', 'Mã món đã tồn tại.']
- UC-28 AK-04: 7 câu thông báo; lệch: ['Mã gói đã tồn tại.']

## 2. Class Diagram (4 sơ đồ, 47 class, 74 quan hệ)

| Mục | Kết quả | Chi tiết |
|---|---|---|
| CK-01 | Chưa đạt | 47 class; chưa có trong glossary: Bank, ContractTerminationRequest, SupplierMenuPhoto |
| CK-02 | Đạt | 232 thuộc tính và 74 quan hệ có nguồn |
| CK-03 | Chưa đạt | multiplicity sai cú pháp: ['Supplier-SupplierMenuPhoto'] |
| CK-04 | Đạt | thoi đặc ở đầu tổng thể, multiplicity đầu tổng thể là 1 ở 26 composition |
| CK-05 | Chưa đạt | literal không thấy trong scenario/uc-specs: ['TerminationKind.AGREEMENT', 'TerminationKind.UNILATERAL', 'TerminationKind.CANCEL', 'TerminationStatus.OPEN', 'TerminationStatus.WITHDRAWN', 'PaymentSource.MANUAL', 'PaymentSource.SIMULATED'] |
| CK-06 | Đạt | không có class giai đoạn 2 |
| CK-07 | Đạt | mọi thuộc tính private, hiển thị tên : kiểu; chưa có phương thức (góc nhìn conceptual) |
| CK-08 | Đạt | class khớp tên bảng ERD (snake_case); chưa có Sequence Diagram để đối chiếu lifeline |
| CK-09 | Kiểm tay | file mô tả design/class-diagram.md cần rà KT-01 đến KT-07 bằng tay |
| CK-10 | Đạt | không đường nào cắt class, không đoạn trùng, nhãn ngoài khung và không đè đường khác |
| CK-11 | Đạt | 5 quan hệ kế thừa, 2 class trừu tượng |
| CK-12 | Chưa đạt | association chưa có tên: ['Bank-PaymentMethod']; composition có tên: ['Contract-ContractTerminationRequest'] |
| CK-13 | Đạt | 1 Association Class, không có class nối rỗng |
| Style | Đạt | nền trắng, viền và chữ đen trong XML; 5 sơ đồ PNG |

## 3. ERD (4 sơ đồ, 51 bảng)

| Mục | Kết quả | Chi tiết |
|---|---|---|
| EK-01 | Chưa đạt | 43 bảng thực thể; chưa có trong glossary: Bank, ContractTerminationRequest, SupplierMenuPhoto |
| EK-02 | Đạt | mọi cột có nguồn (thuộc tính class hoặc quan hệ) |
| EK-03 | Đạt | mỗi bảng có khóa chính; 83 khóa ngoại trỏ tới bảng có thật |
| EK-04 | Đạt | 5 quan hệ nhiều nhiều đã tách bảng nối: supplier_meal_type, supplier_ward, dish_dish_category, portion_item, meal_registration_dish |
| EK-05 | Kiểm tay | ràng buộc ER-29 (unique, check) chưa vẽ; ghi trong schema.sql khi chốt |
| EK-06 | Chưa đạt | literal không thấy trong scenario/uc-specs: ['TerminationKind.AGREEMENT', 'TerminationKind.UNILATERAL', 'TerminationKind.CANCEL', 'TerminationStatus.OPEN', 'TerminationStatus.WITHDRAWN', 'PaymentSource.MANUAL', 'PaymentSource.SIMULATED'] |
| EK-07 | Đạt | không có bảng giai đoạn 2 |
| EK-08 | Đạt | tên bảng là tên class viết snake_case, trừ TABLE_NAMES trong domain_model.py (Order: meal_order) |
| EK-09 | Đạt | kiểu PostgreSQL; không có tên bảng trùng từ khóa dành riêng |
| EK-10 | Kiểm tay | file mô tả design/database/erd.md cần rà KT-01 đến KT-07 bằng tay |
| Style | Đạt | crow's foot hai đầu mỗi khóa ngoại, nét đứt non-identifying; nền trắng, viền và chữ đen; vẽ bằng script vì VP Community Edition không hiện cột khi xuất ảnh |
