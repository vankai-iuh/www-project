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
| UC-22 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-25 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-26 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-27 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-28 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-29 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-32 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-34 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-37 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-38 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-41 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |
| UC-42 | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt | Đạt |

Chi tiết các mục chưa đạt:

- Không có.

## 2. Class Diagram (4 sơ đồ, 36 class, 56 quan hệ)

| Mục | Kết quả | Chi tiết |
|---|---|---|
| CK-01 | Chưa đạt | 36 class; chưa có trong glossary: ContractScope, DefaultDish, MealType, MenuCell, OrderLine, PriceListPackage, PriceListVersion, ShiftDay, TemplatePriceItem, Ward |
| CK-02 | Đạt | 141 thuộc tính và 56 quan hệ có nguồn |
| CK-03 | Đạt | hai đầu của 56 association có multiplicity |
| CK-04 | Đạt | thoi đặc ở đầu tổng thể, multiplicity đầu tổng thể là 1 ở 22 composition |
| CK-05 | Đạt | literal trạng thái khớp scenario và uc-specs; UserRole, BillingCycle, PaymentMethod là mã đề xuất (tiếng Anh của giá trị trong đặc tả) |
| CK-06 | Đạt | không có class giai đoạn 2 |
| CK-07 | Đạt | mọi thuộc tính private, hiển thị tên : kiểu; chưa có phương thức (góc nhìn conceptual) |
| CK-08 | Đạt | class khớp tên bảng ERD (snake_case); chưa có Sequence Diagram để đối chiếu lifeline |
| CK-09 | Kiểm tay | file mô tả design/class-diagram.md cần rà KT-01 đến KT-07 bằng tay |
| Style | Đạt | nền trắng, viền và chữ đen trong XML; 5 sơ đồ PNG |

## 3. ERD (4 sơ đồ, 39 bảng)

| Mục | Kết quả | Chi tiết |
|---|---|---|
| EK-01 | Chưa đạt | 36 bảng thực thể; chưa có trong glossary: ContractScope, DefaultDish, MealType, MenuCell, OrderLine, PriceListPackage, PriceListVersion, ShiftDay, TemplatePriceItem, Ward |
| EK-02 | Đạt | mọi cột có nguồn (thuộc tính class hoặc quan hệ) |
| EK-03 | Đạt | mỗi bảng có khóa chính; 59 khóa ngoại trỏ tới bảng có thật |
| EK-04 | Đạt | 3 quan hệ nhiều nhiều đã tách bảng nối: supplier_ward, dish_dish_category, meal_registration_dish |
| EK-05 | Kiểm tay | ràng buộc ER-29 (unique, check) chưa vẽ; ghi trong schema.sql khi chốt |
| EK-06 | Đạt | literal trạng thái khớp scenario và uc-specs; UserRole, BillingCycle, PaymentMethod là mã đề xuất (tiếng Anh của giá trị trong đặc tả) |
| EK-07 | Đạt | không có bảng giai đoạn 2 |
| EK-08 | Đạt | tên bảng là tên class viết snake_case |
| EK-09 | Chưa đạt | kiểu MySQL 8; tên trùng từ khóa dành riêng: ['order'] |
| EK-10 | Kiểm tay | file mô tả design/database/erd.md cần rà KT-01 đến KT-07 bằng tay |
| Style | Đạt | crow's foot hai đầu mỗi khóa ngoại, nét đứt non-identifying; nền trắng, viền và chữ đen; vẽ bằng script vì VP Community Edition không hiện cột khi xuất ảnh |
