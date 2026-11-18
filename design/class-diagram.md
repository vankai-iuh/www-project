# DS-04: Class Diagram

> Vẽ trong Visual Paradigm bằng `python3 design/class/tools/gen_vp_class.py` (16/11/2026, bản nháp chờ duyệt). Project `design/vp/class.vpp`, XML `design/vp/class.xml`.
> Nguồn duy nhất: `design/tools/domain_model.py` (class, thuộc tính, quan hệ, mỗi dòng ghi nguồn BR, Q, G, NFR). Quy tắc: `design/class/drawing-rules.md`. Kết quả tự kiểm tra và giải thích: `design/review/2026-11-16-kiem-tra-so-do.md`, `design/review/2026-11-16-giai-thich.md`.
> Tên class theo cột "Tên trong code" của `analysis/glossary.md` (mọi class đã có trong glossary, CK-01).
> Mô tả từng lớp, cách xác định quan hệ và lý do của từng quan hệ: `design/class/giai-thich-class-diagram.md` (quan hệ nhiều–nhiều và Association Class ở mục 5.8).
> Cập nhật 17/11/2026: thêm kế thừa, quan hệ đặt món với gói và phần, đường nối vuông góc không cắt class, nhãn multiplicity ngoài khung (CK-10, CK-11).

## Kế thừa

- **Tài khoản:** `UserAccount` (trừu tượng; email, mật khẩu, họ tên, số điện thoại, trạng thái; dùng chung cho Đăng nhập) có ba lớp con theo tác nhân (ADR-006): `CompanyUserAccount` (Admin doanh nghiệp hoặc nhân viên, gắn đúng một `Employee`, vai trò `CompanyRole`), `SupplierUserAccount` (gắn đúng một `Supplier`, vai trò `SupplierRole`, giai đoạn 1 chỉ có `MANAGER`), `PlatformAdminAccount`. Nhờ đó tài khoản nhà cung cấp không thể gắn với hồ sơ nhân viên.
- **Tổ chức:** `Organization` (trừu tượng; tên pháp lý, mã số thuế) là lớp cha của `Company` và `Supplier` (tenant, ADR-001). Trạng thái giữ ở lớp con vì hai bên có tập trạng thái khác nhau.
- **Chuẩn bị cho giai đoạn 2:** tài khoản trỏ tới chủ của nó (khóa ngoại `user_account.employee_id`, `user_account.supplier_id`), nên hồ sơ nhân viên chưa có tài khoản (thực tập sinh chưa có email, đặt hộ) và nhiều tài khoản cho một nhà cung cấp (Bếp, Giao hàng, Q-33) chỉ cần đổi multiplicity, không đổi bảng. Phòng ban là class `Department` thuộc doanh nghiệp (mặc định "Chưa phân loại", BR-01.9) để giai đoạn 2 gán Trưởng bộ phận (Q-50).
- **Ánh xạ sang ERD (DS-02):** tài khoản dùng một bảng `user_account` có cột `account_type` (single table); tổ chức không có bảng riêng, cột `legal_name`, `tax_code` chép xuống `company` và `supplier`.

## Quản trị nền tảng

`PlatformAdminAccount` nối với hai việc của Quản trị nền tảng ở giai đoạn 1 (cập nhật 19/11/2026): xét lần gửi xác minh (`reviews` `VerificationSubmission`, kèm `reviewedAt`; BR-06.4, UC-06 bước 6) và lịch sử khóa, mở khóa doanh nghiệp (`performs` `CompanyLockLog`; `Company` ◆ `CompanyLockLog`; BR-42.8, G-26).

## Gói trong phiên bản bảng giá

Gói trong mỗi phiên bản là bản chép riêng kèm cơ cấu suất (Q-84): `PriceListPackage` (đơn giá) ◆ `MealPackage`. Mỗi `MealPackage` thuộc đúng một trong hai: bảng giá mẫu của nhà cung cấp hoặc một gói trong phiên bản, nên cả hai đầu toàn thể là 0..1.

## Đặt món

`MealRegistration` nối với `ServingMenu` (gói đã chọn) và `Portion` (phần đã chọn), ngoài các món đã chọn (`Dish`), theo UC-32 bước 5 và BR-34.6 (đơn đếm số suất theo gói và phần).

| Sơ đồ | Nhóm nghiệp vụ |
|---|---|
| ![](class/class-0-tong-hop.png) | Tổng hợp: mọi class (bảng) và quan hệ của 4 sơ đồ nhóm bên dưới |
| ![](class/class-1-tai-khoan-nha-cung-cap.png) | Tài khoản, doanh nghiệp, nhà cung cấp, lời mời, quan hệ hợp tác |
| ![](class/class-2-mon-goi-suat.png) | Ngân hàng món, nhóm món, gói suất và cơ cấu suất |
| ![](class/class-3-bang-gia-hop-dong.png) | Bảng giá, hợp đồng, phạm vi, địa chỉ giao hàng |
| ![](class/class-4-thuc-don-dat-mon-thanh-toan.png) | Ca ăn, thực đơn, đặt món, đơn hàng, bảng kê, thanh toán |
