# DS-02: ERD

> Sinh bằng `python3 design/database/tools/gen_erd.py` (16/11/2026, bản nháp chờ duyệt) từ `design/tools/domain_model.py`, cùng nguồn với Class Diagram. DDL MySQL 8: `design/database/schema.sql`.
> Vẽ theo ký hiệu crow's foot của Visual Paradigm (`design/database/drawing-rules.md`); không xuất từ VP vì bản Community Edition không hiện cột khi xuất ảnh (xem `design/review/2026-11-16-giai-thich.md`).
> Ký hiệu trong bảng: PK khóa chính, FK khóa ngoại, PF vừa là khóa chính vừa là khóa ngoại, (N) là NOT NULL. Đường nét đứt là khóa ngoại non-identifying.
> Kế thừa của Class Diagram (DS-04, cập nhật 17/11/2026): bốn loại tài khoản lưu chung bảng `user_account`, cột `account_type` (NOT NULL) cho biết loại, cột `role` chỉ dùng cho tài khoản doanh nghiệp; `Organization` không có bảng, `legal_name`, `tax_code` nằm ở `company` và `supplier`. `meal_registration` có thêm `serving_menu_id` và `portion_id` (gói, phần đã chọn). Khóa ngoại tới chủ tài khoản nằm ở `user_account` (`employee_id`, `supplier_id`, cho phép rỗng theo loại tài khoản); `employee` có `department_id` tới bảng `department`. Quan hệ nhiều–nhiều không có dữ liệu riêng sinh bảng nối (`PortionDishGroup` với `DishStructureItem` giữ tên ngắn `portion_item`); `meal_package` có `supplier_id` (gói mẫu) và `price_list_package_id` (bản chép trong phiên bản, Q-84), cả hai cho phép rỗng và đúng một cột có giá trị (ràng buộc CHECK, kiểm tay theo EK-05); `CREATE TABLE` sắp theo thứ tự khóa ngoại để chạy được từ đầu tới cuối; Association Class `DefaultDish` sinh bảng `default_dish` giữ khóa ngoại tới hai đầu và tới món (câu hỏi 5 của `design/class/drawing-rules.md`).

| Sơ đồ | Nhóm nghiệp vụ |
|---|---|
| ![](erd-0-tong-hop.png) | Tổng hợp: mọi class (bảng) và quan hệ của 4 sơ đồ nhóm bên dưới |
| ![](erd-1-tai-khoan-nha-cung-cap.png) | Tài khoản, doanh nghiệp, nhà cung cấp, lời mời, quan hệ hợp tác |
| ![](erd-2-mon-goi-suat.png) | Ngân hàng món, nhóm món, gói suất và cơ cấu suất |
| ![](erd-3-bang-gia-hop-dong.png) | Bảng giá, hợp đồng, phạm vi, địa chỉ giao hàng |
| ![](erd-4-thuc-don-dat-mon-thanh-toan.png) | Ca ăn, thực đơn, đặt món, đơn hàng, bảng kê, thanh toán |
