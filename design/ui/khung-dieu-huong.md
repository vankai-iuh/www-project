# Thiết kế giao diện: khung điều hướng bốn vai trò (đợt 0)

> Đợt 0 của `sitemap-va-phan-quyen.md` mục 5.2: bố cục và menu của bốn vai trò sau đăng nhập, trang chủ ở trạng thái trống. Menu theo mục 6 của sitemap (đã xác nhận 19/11/2026); file này chốt cách trình bày. Viết ngày 19/11/2026. Mã: `development/frontend/src/app/routes/navigation.ts`, `app-layout.tsx`.

## 1. Menu theo vai trò

Mỗi người dùng chỉ thấy menu của vai trò chính: quản trị nền tảng, nhà cung cấp, Admin doanh nghiệp, nhân viên (cùng thứ tự với `homePath`). Admin doanh nghiệp có cả quyền nhân viên nhưng chỉ thấy menu Admin doanh nghiệp, trong đó có mục "Đặt món" dẫn tới thực đơn của nhân viên.

| Vai trò | Mục (biểu tượng Phosphor), đường dẫn |
|---|---|
| Nhân viên | Thực đơn (`ForkKnife`) `/employee/menu`; Tài khoản (`UserCircle`) `/account` |
| Admin doanh nghiệp | Tổng quan (`House`) `/company`; Đặt món (`ForkKnife`) `/employee/menu`; Nhà cung cấp (`Storefront`) `/company/suppliers`; Hợp đồng và bảng giá (`FileText`) `/company/contracts`; Đơn hàng (`Package`) `/company/orders`; Thanh toán (`Receipt`) `/company/statements`; Nhân viên (`Users`) `/company/employees`; Tài khoản (`UserCircle`) `/account` |
| Nhà cung cấp | Tổng quan (`House`) `/supplier`; Đơn hàng (`Package`) `/supplier/orders`; Thực đơn tuần (`CalendarBlank`) `/supplier/weekly-menus`; Khách hàng (`Buildings`) `/supplier/customers`; Hợp đồng và bảng giá (`FileText`) `/supplier/contracts`; Món và gói suất (`CookingPot`) `/supplier/dishes`; Thanh toán (`Receipt`) `/supplier/statements`; Hồ sơ (`IdentificationCard`) `/supplier/profile`; Tài khoản (`UserCircle`) `/account` |
| Quản trị nền tảng | Tổng quan (`House`) `/admin`; Xác minh nhà cung cấp (`SealCheck`) `/admin/supplier-verifications`; Doanh nghiệp (`Buildings`) `/admin/companies`; Tài khoản (`UserCircle`) `/account` |

## 2. Trình bày

- Máy tính (từ 768 px): hàng tab dưới thanh đầu trang, nền trắng, đường kẻ mảnh ở dưới; mục đang mở chữ đậm và gạch dưới đen; nhiều mục thì cuộn ngang.
- Điện thoại (dưới 768 px): thanh tab dưới cùng kiểu iOS, nền trắng trong mờ, đường kẻ mảnh ở trên, cao 56 px cộng vùng an toàn của máy (`env(safe-area-inset-bottom)`); mỗi tab gồm biểu tượng 24 px (`regular`, mục đang mở dùng `fill`) và nhãn 11 px; hàng tab ở trên ẩn.
- Nhãn trên thanh tab ngắn như iOS: mục có nhãn dài dùng nhãn rút gọn "Xác minh" (Xác minh nhà cung cấp), "Hợp đồng" (Hợp đồng và bảng giá), "Món" (Món và gói suất); hàng tab trên máy tính và trang "Thêm" dùng nhãn đầy đủ (ảnh chụp ở 375 px cho thấy nhãn đầy đủ làm lệch các ô).
- Tối đa 5 tab: vai trò có hơn 5 mục thì hiện 4 mục đầu và tab "Thêm" (`DotsThreeOutline`); tab "Thêm" mở trang `/more` liệt kê các mục còn lại theo kiểu danh sách iOS (hàng 56 px, biểu tượng, nhãn, mũi tên phải).
- Nội dung trang có khoảng đệm dưới 80 px trên điện thoại để không bị thanh tab che.

## 3. Trang trong đợt 0

Mọi đường dẫn ở mục 1 đều có trang: trang đã làm (tổng quan quản trị) giữ nguyên; trang chưa làm hiện tiêu đề và câu "Màn hình này sẽ có ở <UC>." Trang tổng quan của Admin doanh nghiệp và nhà cung cấp hiện câu "Chưa có việc cần làm." cho tới khi có ô việc cần làm của từng UC (sitemap mục 5.3). `/account` vào được với mọi vai trò đã đăng nhập.

## 4. Kiểm thử

- Vitest: chia mục thành tab hiện và mục "Thêm"; chọn vai trò chính khi người dùng có nhiều vai trò.
- Playwright: điện thoại hiện thanh tab dưới cùng, máy tính hiện hàng tab trên; bấm tab chuyển đúng trang; không tràn ngang.
