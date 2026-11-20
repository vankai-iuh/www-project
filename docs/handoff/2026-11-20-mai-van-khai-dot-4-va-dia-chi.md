# Handoff 2026-11-20, Mai Văn Khai: refactor ERD địa chỉ (V11) và đợt 4 (UC-12, UC-13, UC-14, UC-04)

> Tiếp theo `2026-11-20-mai-van-khai-uc-28-goi-suat-mau.md`. Chi tiết từng thay đổi ở `docs/progress.md` (hai mục mới nhất ngày 20/11).

## Nhánh và commit

Ba nhánh nối tiếp nhau, đã commit, chưa push:

| Nhánh | Commit | Nội dung |
|---|---|---|
| `khai/UC-25-ngan-hang-mon` | `dfa1042` | Đợt 3 (UC-25, UC-28), từ phiên trước |
| `refactor-dia-chi-hanh-chinh-2026-11-20` | `ffe2c4e`, `1248940` | Refactor địa chỉ V11, rebuild graph |
| `khai/dot-4-hop-tac-nhan-vien` | `92c88a9`, `2c2a250` | Đợt 4, rebuild graph; nhánh hiện tại |

## Đã làm

- Thiết kế lại ERD địa chỉ hành chính (DS-02, DS-04) theo yêu cầu trước đợt 4. Thiết kế ở `design/database/thiet-ke-lai-dia-chi.md`, Mai Văn Khai xác nhận, chọn phương án bảng `address` dùng chung.
  - Mô hình mới: bảng `province` (id 1 đến 34 theo tên, collation "C"), `ward.province_id`, bảng `address(street, ward_id)`; `company`, `kitchen`, `delivery_address` trỏ `address_id` (NOT NULL, UNIQUE).
  - Đổi API: `/api/public/provinces` trả `{ id, name }`, `/api/public/wards?provinceId=`. Request đăng ký và hồ sơ giữ nguyên.
  - V11 chép địa chỉ sẵn có. Ba bếp do mã đăng ký bản cũ tạo ra thiếu `ward_id` được điền từ `pending_registration` đã kích hoạt cùng mã số thuế.
  - Đã sửa `domain_model.py`, sinh lại `schema.sql` và ảnh ERD, cập nhật glossary và giải thích Class Diagram.
  - QA APPROVED.
- `/orchestrate đợt 4`, chế độ theo đợt (ADR-008). Thiết kế chung ở `design/ui/dot-4-hop-tac-nhan-vien.md`, Mai Văn Khai xác nhận 12 đề xuất mục 8.
  - Backend: V12, 17 endpoint, 6 mẫu email, 33 test mới.
  - Frontend: 9 trang, ô trang tổng quan của doanh nghiệp và nhà cung cấp, ba spec E2E.
  - Kiểm tra: QA APPROVED, Security PASS. Có một vòng sửa E2E sau khi gộp và một vòng sửa nhỏ ở backend: kích hoạt lại tài khoản thì xóa mật khẩu cũ, giá tham khảo bỏ gói đã xóa, từ khóa tìm kiếm tối đa 255 ký tự.
  - Nghiệm thu: backend 158/158; `tsc`, lint, Vitest 90/90, build đạt; Playwright 92 đạt, 2 bỏ qua có chủ đích; đã xem ảnh hai cỡ màn hình.
- Lập kế hoạch đợt 5, Mai Văn Khai đã xác nhận (mục "Bước tiếp theo").

## File thay đổi

- Thiết kế:
  - `design/database/thiet-ke-lai-dia-chi.md` (mới), `design/ui/dot-4-hop-tac-nhan-vien.md` (mới).
  - `design/tools/domain_model.py`, `design/database/schema.sql`, ảnh ERD 0, 1, 3, `design/database/tools/gen_ward_seed.py`.
  - `design/class/giai-thich-class-diagram.md`, `design/api.md`, `design/ui/sitemap-va-phan-quyen.md`.
- Phân tích: `analysis/glossary.md` (Tỉnh/Thành phố, Địa chỉ), `analysis/use-cases.md` (UC-04, 12, 13, 14).
- `development/backend`:
  - Migration V11, V12.
  - Entity `Province`, `Address`, `Invitation`, `Partnership`.
  - Service `SupplierSearchService`, `InvitationService`, `EmployeeService`.
  - Controller công khai, doanh nghiệp, nhà cung cấp, nhân viên, đặt mật khẩu.
  - `SecurityConfig`, mẫu email, test.
- `development/frontend`:
  - `locations.ts`, `ProvinceWardFields`, `DeliveryAreaField`.
  - Trang mới trong `src/app/routes/{public,company,supplier}`, feature supplier và account, `router.tsx`, `navigation.ts`, `schema.d.ts`.
  - E2E `supplier-search`, `invitation`, `employees`, `partner-helpers`.
- Tài liệu:
  - `docs/dev-guides/uc-04-*.md`, `uc-12-*.md`, `uc-13-*.md`, `uc-14-*.md` (chỉ thêm ghi chú đường dẫn API).
  - `docs/backlog-loi-nho.md`, `docs/STATUS.md`, `docs/progress.md`.

## Quyết định mới

- Không có ADR mới. Các quyết định đã chốt nằm trong hai file thiết kế:
  - `thiet-ke-lai-dia-chi.md` mục 5.
  - `dot-4-hop-tac-nhan-vien.md` mục 8.
- Kế hoạch đợt 5 đã xác nhận ngày 20/11:
  - Phần phụ thuộc đợt 6 (BR-16.13, BR-17.3, BR-17.5) để hàm rỗng có ghi chú `shortcut:`.
  - Gói trong phiên bản bảng giá là bản chép riêng (Q-84), sửa cơ cấu bằng `PackageEditor`.
  - Claude soạn Phần B của mẫu hợp đồng để nhóm duyệt.
  - Outbox lưu file đính kèm; chỉ gửi email.
  - **Tác vụ 00:00 (BR-17.4, BR-19.3) dời lại**, thay bằng nút xác nhận thủ công chuyển `CONFIRMED` sang `ACTIVE`. Vai trò được bấm và điều kiện bấm chốt trong thiết kế đợt 5. Đề xuất: bên nhận bảng giá hoặc hợp đồng bấm, khi đã tới ngày hiệu lực; ghi `shortcut:` và backlog vì lệch đặc tả.

## Vấn đề còn mở

- Ảnh Class Diagram chưa sinh lại theo mô hình địa chỉ mới; cần Visual Paradigm, chạy `python3 design/class/tools/gen_vp_class.py`.
- `docs/backlog-loi-nho.md` có thêm 8 mục: 3 mục của refactor địa chỉ, 5 mục của đợt 4. Gồm phòng ban tạo đồng thời có thể trả 500, giao diện điện thoại ngắt email và tên dài, hai trang thiếu trong `responsive.spec.ts`, một số test bảo mật còn thiếu.
- Hướng dẫn tự code còn nợ cho UC-28, UC-04, UC-12, UC-13, UC-14; viết lại sau khi xong hết tính năng.
- Máy nào từng chạy test với bản V11 cũ (trước vòng sửa bếp thiếu Phường/Xã) thì Flyway báo sai checksum ở cơ sở dữ liệu test: xóa và tạo lại schema `public` của `mealplatform_test`, hoặc chạy `flyway repair`.
- Hợp đồng chưa có entity `DeliveryAddress`; UC-18 thêm với `@OneToOne Address`.
- Chưa push ba nhánh; PR #13 (Class, ERD) đã nằm trong lịch sử các nhánh này.

## Bước tiếp theo (cho người kế tiếp)

1. Mở phiên mới, `/start`.
2. `/orchestrate đợt 5` (UC-16, UC-17, UC-18, UC-19) theo kế hoạch đã xác nhận:
   - Tách nhánh `khai/dot-5-bang-gia-hop-dong` từ `khai/dot-4-hop-tac-nhan-vien`.
   - Viết `design/ui/dot-5-bang-gia-hop-dong.md` (migration V13), rồi dừng chờ Mai Văn Khai xác nhận.
   - Phát triển hai lượt nối tiếp. Lượt 5a gồm bảng giá mẫu, trang đối tác `/supplier/customers` và `/company/partners`, phiên bản bảng giá, nối nút "Gửi bảng giá" của đợt 4. Lượt 5b gồm hợp đồng, PDF dùng openhtmltopdf và phông Noto Sans, email kèm PDF.
   - QA và Security một lần, sửa một vòng, nghiệm thu, commit, `/handoff`.
3. Push các nhánh và mở pull request khi nhóm sẵn sàng.
