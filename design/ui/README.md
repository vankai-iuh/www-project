# Thiết kế giao diện

> Đầu ra của bước "Trước khi lập trình giao diện" (`docs/dev-guides/quy-tac-phat-trien.md` mục 3.1). Mỗi UC có giao diện một file `UC-xx-<tên>.md`, được xác nhận trước khi viết mã giao diện của UC đó. File này ghi phần dùng chung cho cả dự án; file của từng UC chỉ ghi phần khác biệt.

Danh sách màn hình, ai được vào màn hình nào, thứ tự xây dựng: [sitemap-va-phan-quyen.md](sitemap-va-phan-quyen.md) (đã xác nhận 19/11/2026).

Màu, chữ, bo góc, đổ bóng, bố cục (kiểu Apple/iOS, màu Sharebite): [he-thong-giao-dien.md](he-thong-giao-dien.md), xem trước ở `xem-truoc-giao-dien.html`. Đã xác nhận và áp vào mã ngày 19/11/2026.

## Phần dùng chung

| Mục | Quy ước | Nguồn trong mã |
|---|---|---|
| Bộ component | shadcn/ui, thư viện nền Radix UI, bộ giao diện `radix-nova` | `frontend/components.json`, `src/components/ui/` |
| Phông chữ | Phông hệ thống (SF Pro trên máy Apple, Segoe UI trên Windows), thang chữ iOS | `src/index.css` |
| Màu | Đen, trắng, vàng, xanh dương (he-thong-giao-dien.md mục 2); biến của theme dùng qua lớp Tailwind (`bg-primary`, `bg-brand-yellow`, `text-status-success`…); không ghi mã màu cứng | `src/index.css` |
| Biểu tượng | Phosphor (`@phosphor-icons/react`), độ đậm `regular` | `components.json` (`iconLibrary`) |
| Cỡ màn hình kiểm tra | Điện thoại 375 x 812, máy tính 1280 x 800; viết theo hướng điện thoại trước, `sm:`, `md:`, `lg:` cho màn hình lớn hơn | |
| Bố cục sau đăng nhập | Thanh đầu trang đen trong mờ có họ tên, tên tổ chức và nút "Đăng xuất" ở mọi trang (BR-03.10); dưới 640 px chỉ còn biểu tượng và nút Đăng xuất | `src/app/routes/app-layout.tsx` |
| Trang chủ theo vai trò | Quản trị nền tảng `/admin`, nhà cung cấp `/supplier`, Admin doanh nghiệp `/company`, nhân viên `/employee/menu` (UC-03 bước 5) | `src/lib/auth/session.ts` (`homePath`) |
| Huy hiệu trạng thái | `Badge` với variant `pending`, `info`, `success`, `warning`, `danger`: nền trắng, viền và chấm cùng màu chữ | `src/components/ui/badge.tsx` |
| Trạng thái màn hình | Đang tải: chữ "Đang tải…"; lỗi: câu `detail` của backend trong ô nền `bg-status-danger-bg`, chữ `text-destructive`, `role="alert"`; dữ liệu trống: câu nói rõ chưa có gì và việc có thể làm | `src/app/routes/admin/companies-page.tsx` |
| Biểu mẫu | `Field`, `FieldLabel`, `FieldError` với `react-hook-form` và `zod`; câu lỗi chép đúng đặc tả | `src/features/account/components/login-form.tsx` |
| Thông báo ngắn | `sonner` (`toast.success`, `toast.error`) với câu thông báo của đặc tả | `src/app/provider.tsx` |
| Định dạng | Ngày `dd/mm/yyyy`, giờ `hh:mm`, tiền `35.000đ` (WR-41) | `src/lib/format.ts` |

Đường dẫn mã tính từ `development/frontend/` (dự án tham khảo) hoặc `frontend/` của repo mã nguồn.

## Thiết kế theo UC

| UC | File | Trạng thái |
|---|---|---|
| UC-03 Đăng nhập | [UC-03-dang-nhap.md](UC-03-dang-nhap.md) (viết sau mã, theo mã tham khảo) | Chờ xác nhận |
| Khung điều hướng bốn vai trò (đợt 0) | [khung-dieu-huong.md](khung-dieu-huong.md) | Đã làm 19/11/2026 |
| Trang tổng quan quản trị (dữ liệu minh họa) | [admin-dashboard.md](admin-dashboard.md) | Đã làm theo yêu cầu 19/11/2026 |
| UC-01 Đăng ký tài khoản doanh nghiệp | [UC-01-dang-ky-doanh-nghiep.md](UC-01-dang-ky-doanh-nghiep.md) (viết trước mã giao diện) | Đã xác nhận và làm 19/11/2026 |
| UC-02 Đăng ký tài khoản nhà cung cấp | [UC-02-dang-ky-nha-cung-cap.md](UC-02-dang-ky-nha-cung-cap.md) | Đã xác nhận 20/11/2026 và làm |
| UC-06 Xác minh tài khoản nhà cung cấp | [UC-06-xac-minh-nha-cung-cap.md](UC-06-xac-minh-nha-cung-cap.md) | Đã xác nhận 20/11/2026 và làm |
| UC-11 Quản lý hồ sơ công khai nhà cung cấp | [UC-11-ho-so-nha-cung-cap.md](UC-11-ho-so-nha-cung-cap.md) | Đã xác nhận 20/11/2026 và làm |
| Cổng thông tin cho khách (trang chủ giới thiệu, trang cho doanh nghiệp, nhà cung cấp) | [cong-thong-tin-khach.md](cong-thong-tin-khach.md) | Đã xác nhận 26/11/2026 |
