# Thiết kế giao diện

> Đầu ra của bước "Trước khi lập trình giao diện" (`docs/dev-guides/quy-tac-phat-trien.md` mục 3.1). Mỗi UC có giao diện một file `UC-xx-<tên>.md`, được xác nhận trước khi viết mã giao diện của UC đó. File này ghi phần dùng chung cho cả dự án; file của từng UC chỉ ghi phần khác biệt.

## Phần dùng chung

| Mục | Quy ước | Nguồn trong mã |
|---|---|---|
| Bộ component | shadcn/ui, thư viện nền Radix UI, bộ giao diện `radix-nova` | `frontend/components.json`, `src/components/ui/` |
| Phông chữ | Geist (`@fontsource-variable/geist`) | `src/index.css` |
| Màu | Biến của theme (`--primary`, `--destructive`, `--muted-foreground`…), dùng qua lớp Tailwind; không ghi mã màu cứng | `src/index.css` |
| Biểu tượng | `lucide-react` | |
| Cỡ màn hình kiểm tra | Điện thoại 375 x 812, máy tính 1280 x 800; viết theo hướng điện thoại trước, `sm:`, `md:`, `lg:` cho màn hình lớn hơn | |
| Bố cục sau đăng nhập | Thanh đầu trang có họ tên, tên tổ chức và nút "Đăng xuất" ở mọi trang (BR-03.10) | `src/app/routes/app-layout.tsx` |
| Trang chủ theo vai trò | Quản trị nền tảng `/admin`, nhà cung cấp `/supplier`, Admin doanh nghiệp `/company`, nhân viên `/employee/menu` (UC-03 bước 5) | `src/lib/auth/session.ts` (`homePath`) |
| Trạng thái màn hình | Đang tải: chữ "Đang tải…"; lỗi: câu `detail` của backend, màu `text-destructive`, `role="alert"`; dữ liệu trống: câu nói rõ chưa có gì và việc có thể làm | `src/app/routes/public/meal-types-page.tsx` |
| Biểu mẫu | `Field`, `FieldLabel`, `FieldError` với `react-hook-form` và `zod`; câu lỗi chép đúng đặc tả | `src/features/account/components/login-form.tsx` |
| Thông báo ngắn | `sonner` (`toast.success`, `toast.error`) với câu thông báo của đặc tả | `src/app/provider.tsx` |
| Định dạng | Ngày `dd/mm/yyyy`, giờ `hh:mm`, tiền `35.000đ` (WR-41) | `src/lib/format.ts` |

Đường dẫn mã tính từ `development/frontend/` (dự án tham khảo) hoặc `frontend/` của repo mã nguồn.

## Thiết kế theo UC

| UC | File | Trạng thái |
|---|---|---|
| UC-03 Đăng nhập | [UC-03-dang-nhap.md](UC-03-dang-nhap.md) (viết sau mã, theo mã tham khảo) | Chờ xác nhận |
| UC-01 Đăng ký tài khoản doanh nghiệp | [UC-01-dang-ky-doanh-nghiep.md](UC-01-dang-ky-doanh-nghiep.md) (viết trước mã giao diện) | Chờ xác nhận |
