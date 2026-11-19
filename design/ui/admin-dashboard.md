# Thiết kế giao diện: trang tổng quan quản trị nền tảng

> Trang chủ của Quản trị nền tảng (`/admin`). Mai Văn Khai yêu cầu dựng ngay ở frontend ngày 19/11/2026, dùng dữ liệu minh họa, truy vấn thật làm sau (thay cho đợt 10 của `sitemap-va-phan-quyen.md`). Không phải UC riêng: chỉ hiện dữ liệu của hai UC quản trị giai đoạn 1 là UC-06 (xác minh nhà cung cấp) và UC-42 (khóa, mở khóa doanh nghiệp); dashboard thống kê đầy đủ là UC-10, giai đoạn 2. Mã: `development/frontend/src/app/routes/admin/dashboard-page.tsx`.

## 1. Nội dung

| Khối | Dữ liệu | Nguồn trong mô hình | Bấm vào |
|---|---|---|---|
| Bốn ô số liệu | Hồ sơ chờ xác minh; nhà cung cấp đã xác minh; doanh nghiệp đang hoạt động; doanh nghiệp đang bị khóa | Lần gửi xác minh `SUBMITTED`, `RESUBMITTED` (BR-06.5); `supplier.status = VERIFIED`; `company.status` `ACTIVE`, `DISABLED` | Ô chờ xác minh tới `/admin/supplier-verifications`; hai ô doanh nghiệp tới `/admin/companies` |
| Khối nhấn vàng | "Có N hồ sơ chờ xác minh", ngày gửi của hồ sơ cũ nhất, nút "Xác minh ngay"; ẩn khi N = 0 | Như trên | `/admin/supplier-verifications` |
| Hàng chờ xác minh | Tối đa 5 dòng, cũ nhất lên trước (BR-06.5): tên pháp lý, mã số thuế, ngày gửi, huy hiệu "Gửi lần đầu" (`SUBMITTED`, thông tin) hoặc "Gửi lại" (`RESUBMITTED`, đang chờ); liên kết "Xem tất cả" | `verification_submission` | Mỗi dòng tới `/admin/supplier-verifications/:id` |
| Khóa, mở khóa gần đây | Tối đa 5 dòng mới nhất: tên doanh nghiệp, huy hiệu "Khóa" (lỗi) hoặc "Mở khóa" (thành công), thời điểm, lý do | `company_lock_log` (BR-42.8) | Mỗi dòng tới `/admin/companies/:id` |

Không có số liệu nào khác (doanh thu, số đơn, biểu đồ): quản trị nền tảng không vào dữ liệu giao dịch (BR-03.9), và thống kê thuộc UC-10.

## 2. Bố cục

- Thanh đầu trang đen như mọi trang sau đăng nhập; dưới thanh đầu trang là menu quản trị: Tổng quan, Xác minh nhà cung cấp, Doanh nghiệp (cuộn ngang trên điện thoại).
- Tiêu đề "Tổng quan" cỡ Large Title (máy tính) hoặc Title 1 (điện thoại); dòng phụ "Dữ liệu minh họa" màu chữ mờ cho tới khi có truy vấn thật.
- Bốn ô số liệu: thẻ trắng bo 16 px; máy tính 4 cột, điện thoại 2 cột. Mỗi ô: biểu tượng Phosphor 24 px, số cỡ Title 1, nhãn cỡ Subhead.
- Khối nhấn vàng bo 24 px, nút đen.
- Hai danh sách: máy tính hai cột cạnh nhau, điện thoại xếp dọc; kiểu danh sách iOS (hàng tối thiểu 56 px, đường phân cách thụt lề trái), huy hiệu không xuống dòng.

## 3. Trạng thái

| Trạng thái | Hiển thị |
|---|---|
| Đang tải | Bốn ô hiện "…" thay cho số; danh sách hiện "Đang tải…" |
| Lỗi | Câu lỗi trong ô nền đỏ nhạt, `role="alert"` |
| Không có hồ sơ chờ | Ẩn khối nhấn vàng; danh sách hiện "Không có hồ sơ nào chờ xác minh." |
| Chưa có lịch sử khóa | "Chưa có doanh nghiệp nào bị khóa hoặc mở khóa." |

## 4. Dữ liệu minh họa và việc còn lại

- Dữ liệu minh họa nằm trong `src/features/account/api/admin-dashboard.ts` (hook `useAdminDashboard`, có ghi chú `shortcut:`). Tên đơn vị ngoài An Phát, Phúc Lộc là hư cấu.
- Khi làm truy vấn thật: một API `GET /api/admin/dashboard` trả đúng cấu trúc `AdminDashboard`, sinh kiểu bằng `npm run gen:api`, thay thân hàm `queryFn`; giao diện không đổi. API làm cùng UC-06 (đợt 2) hoặc UC-42 (đợt 9).
- `/admin/supplier-verifications`, `/admin/companies` hiện là trang giữ chỗ.
- Menu quản trị hiện là hàng tab dưới thanh đầu trang, cuộn ngang trên điện thoại (`src/app/routes/navigation.ts`, `app-layout.tsx`). Thanh tab dưới cùng kiểu iOS cho điện thoại (`sitemap-va-phan-quyen.md` mục 6) chốt khi làm khung đợt 0.

## 5. Đã làm và kiểm thử (19/11/2026)

Bốn ô số liệu (`components/stat-tile.tsx`, dùng lại cho trang chủ các vai trò khác), khối nhấn vàng, hai danh sách, menu quản trị, hàm `formatDate`, `formatDateTime` (giờ Việt Nam). Kiểm tra: tsc, lint, Vitest 13/13 (thêm test hai danh sách và định dạng ngày giờ), build, Playwright 12/12 (gồm không tràn ngang ở `/admin` hai cỡ màn hình). Ảnh chụp phát hiện và đã sửa: huy hiệu mất viền, thấp hơn 28 px (lớp có sẵn của Badge thắng tiện ích); thanh đầu trang lặp "Quản trị nền tảng" khi họ tên trùng tên tổ chức.
