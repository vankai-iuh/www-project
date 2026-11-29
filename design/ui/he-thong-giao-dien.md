# Hệ thống giao diện

> Quy ước nhìn chung cho mọi màn hình: màu, chữ, bố cục, bo góc, đổ bóng. Kiểu dáng lấy cảm hứng từ Apple/iOS (Human Interface Guidelines); màu chủ đạo theo trang sharebite.com/how-it-works/companies: đen kết hợp trắng, vàng, xanh dương (đọc màu nền thật của từng khối bằng trình duyệt ngày 19/11/2026). Do Mai Văn Khai yêu cầu ngày 19/11/2026; Claude đề xuất giá trị cụ thể. Trạng thái: Mai Văn Khai xác nhận ngày 19/11/2026 (phần làm việc nền sáng, phông hệ thống, các giá trị Claude chọn; biểu tượng Phosphor); đã áp vào `development/frontend` (`src/index.css`, component trong `src/components/ui`). Xem trực quan: mở `design/ui/xem-truoc-giao-dien.html` bằng trình duyệt, hoặc xem ảnh chụp `xem-truoc-giao-dien-may-tinh.png` (1280 px) và `xem-truoc-giao-dien-dien-thoai.png` (375 px).

## 1. Nguyên tắc

- Màu chủ đạo là đen `#111111`, đi cùng trắng, màu thương hiệu chính `#008272` (xanh lá đậm) và màu thương hiệu phụ `#D5E5F3` (xanh nhạt). Bố cục theo trang "How Sharebite works for companies": thanh điều hướng, phần mở đầu và chân trang màu đen; các khối nhấn xen kẽ màu thương hiệu chính, màu thương hiệu phụ, trắng. Giá trị màu thương hiệu đổi ngày 27/11/2026 (mục 2.5).
- Phần làm việc của ứng dụng (biểu mẫu, danh sách, bảng dữ liệu) đặt trên nền sáng và thẻ trắng như iOS, vì chữ nhỏ và bảng dày đặc trên nền đen khó đọc lâu. Màu đen dùng cho thanh đầu trang, trang công khai (đăng nhập, đăng ký, kích hoạt) và khối nhấn.
- Kiểu dáng như iOS: chữ to, rõ, ít trang trí; khoảng trắng rộng; bo góc mềm; đổ bóng rất nhẹ; vùng bấm tối thiểu 44 px.
- Nút bo tròn dạng viên thuốc như Sharebite. Trên nền đen: nút màu thương hiệu chính (chữ trắng) hoặc phụ (chữ đen). Trên nền sáng hoặc khối màu thương hiệu: nút đen, chữ trắng.
- Đủ độ tương phản WCAG AA: chữ thường từ 4,5:1, viền ô nhập và biểu tượng từ 3:1. Các cặp màu dưới đây đã tính độ tương phản.

## 2. Màu

### 2.1. Bốn màu chủ đạo

| Tên | Giá trị | Vai trò | Nguồn (trang companies) |
|---|---|---|---|
| Đen | `#111111` | Thanh đầu trang, nền trang công khai, khối nhấn tối, nút chính trên nền sáng, chữ chính | Nền navbar, hero, testimonial, form, footer; nút trên khối màu |
| Trắng | `#FFFFFF` | Thẻ, ô nhập, hộp thoại; chữ trên nền đen | Khối bài viết, thẻ trong khối xanh |
| Thương hiệu chính (`--brand-primary`) | `#008272`, chữ trên nền này `#FFFFFF` | Nút hành động chính trên nền đen; khối nhấn; ô biểu tượng ứng dụng; ô đang chọn trong danh sách chọn (`--accent`) | Vị trí nút "Book A Demo" trên navbar, khối "Discover how Sharebite works" |
| Thương hiệu phụ (`--brand-secondary`) | `#D5E5F3`, chữ trên nền này `#111111` | Nút thứ hai trên nền đen; khối nhấn | Vị trí nút ở hero và form, khối "How companies leverage Sharebite" |
| Cần chú ý (`--attention`) | `#FFD166`, chữ trên nền này `#111111` | Khối báo việc đang chờ xử lý (vd "Có N hồ sơ chờ xác minh"); màu theo nghĩa, không đổi theo màu thương hiệu | |
| Vòng focus (`--ring`) | `#73CAFB` | Vòng focus của mọi ô nhập, nút; đứng riêng, không đổi theo màu thương hiệu | |

Độ tương phản đã tính: chữ trắng trên màu chính 4,73; chữ đen trên màu chính chỉ 3,99 nên không dùng; chữ đen trên màu phụ 14,68; chữ trắng trên đen 18,88; nút màu chính trên nền đen 3,99 (đạt mức 3:1 của thành phần giao diện). Không dùng chữ trắng trên màu phụ (1,29). Khối màu phụ gần trùng nền trang (1,18) nên thẻ trắng bên trong có đổ bóng `--shadow-card`.

### 2.2. Màu trung tính

| Tên | Giá trị | Dùng cho | Tương phản |
|---|---|---|---|
| Nền ứng dụng | `#F5F5F7` | Nền trang làm việc (Apple) | |
| Bề mặt | `#FFFFFF` | Thẻ, hộp thoại, ô nhập | |
| Chữ chính | `#111111` | Trên nền sáng | 18,88 trên trắng |
| Chữ phụ | `#4A4A4A` | Mô tả trên nền sáng (Sharebite) | 8,86 |
| Chữ mờ | `#707070` | Chú thích, placeholder trên nền sáng (Sharebite) | 4,95 trên trắng; 4,55 trên nền ứng dụng |
| Chữ phụ trên nền đen | `#A1A1A6` | Mô tả, chú thích trên nền đen (iOS) | 7,34 trên đen |
| Viền ô nhập | `#8E8E93` | Viền ô nhập trên nền sáng (iOS systemGray) | 3,26 trên trắng |
| Viền ô nhập trên nền đen | `#6E6E73` | Ô nhập đặt trực tiếp trên nền đen | 3,72 trên đen |
| Đường phân cách | `#E5E5EA` trên nền sáng; `#2C2C2E` trên nền đen | Đường kẻ mảnh (iOS) | Trang trí |
| Nền phụ | `#F0F0F0` | Hàng khi rê chuột, nút phụ (Sharebite) | |

Không dùng `#D8D8D8` của Sharebite cho viền ô nhập (1,43:1) và `#949494` cho placeholder (3,03:1).

### 2.3. Màu trạng thái

Huy hiệu trạng thái (Mai Văn Khai chốt 19/11/2026): nền trắng, viền 1 px và chấm tròn cùng màu với chữ. Mỗi trạng thái chỉ cần một màu; màu chữ đậm để đạt 4,5:1 trên trắng, nên viền cũng đạt mức 3:1 của thành phần giao diện.

| Trạng thái | Màu chữ, viền, chấm | Họ màu | Tương phản trên trắng |
|---|---|---|---|
| Đang chờ (chờ xác nhận, chờ kích hoạt) | `#8A6D00` | Vàng lemon | 4,82 |
| Thông tin (đã gửi) | `#0B6BA8` | Xanh dương blueberry | 5,34 |
| Thành công (hiệu lực, đã thu) | `#1D7A3A` | Xanh lá edamame | 5,26 |
| Cảnh báo (sắp chấm dứt) | `#C2410C` | Cam butter chicken | 4,81 |
| Lỗi, quá hạn | `#D70015` | Đỏ (Apple) | 5,38 |

Năm màu chữ do Claude chọn đậm hơn màu pastel cùng họ của Sharebite. Ô thông báo dạng khối (vd câu lỗi dưới biểu mẫu, câu "Kích hoạt tài khoản thành công.") vẫn dùng nền nhạt của Sharebite: lỗi `#FFF1F0`, thành công `#F6FFF2`, chờ `#FFFDF1`, thông tin `#EFF9FF`, cảnh báo `#FFF5EC`, chữ cùng màu ở bảng trên. Chữ lỗi trên nền đen (vd trang đăng nhập) dùng `#FF8A80` (8,27 trên đen).

### 2.4. Nút

| Nút | Trên nền sáng | Trên nền đen | Ghi chú |
|---|---|---|---|
| Chính | Nền `#111111`, chữ trắng; rê chuột `#333333` | Nền màu chính `#008272`, chữ `#FFFFFF` (biến thể `brand`) | Mỗi màn hình một nút chính |
| Thứ hai | Nền trắng, viền `#8E8E93`, chữ `#111111` | Nền màu phụ `#D5E5F3`, chữ `#111111` (biến thể `brand-secondary`) | |
| Nhạt | Trong suốt, chữ `#111111`; rê chuột `#F0F0F0` | Trong suốt, chữ trắng; rê chuột `rgba(255,255,255,0.1)` | Vd "Đăng xuất" |
| Nguy hiểm | Nền `#D70015`, chữ trắng | Như trên nền sáng | Vd "Hủy lần thu" |
| Vòng focus | Viền 2 px `#73CAFB` cách 2 px | Như nhau | Như vòng focus của iOS |

### 2.5. Đổi màu thương hiệu và lịch sử giá trị

Mọi màn hình dùng màu thương hiệu qua bốn biến trong `:root` của `development/frontend/src/index.css`: `--brand-primary`, `--brand-primary-foreground`, `--brand-secondary`, `--brand-secondary-foreground`. `--accent` của shadcn lấy theo `--brand-primary`. Đổi màu chỉ sửa bốn dòng này, không sửa component. Mỗi lần đổi phải tính lại tương phản: chữ trên nền màu từ 4,5:1, nút trên nền đen từ 3:1; chọn màu chữ `#FFFFFF` hoặc `#111111` cho đạt. Hai trang xem trước dùng biến cùng tên (`--brand-primary-fg`, `--brand-secondary-fg`), sửa trong `:root` của từng trang.

| Ngày | `--brand-primary` / chữ | `--brand-secondary` / chữ | `--ring` | Ghi chú |
|---|---|---|---|---|
| 19/11/2026 | `#FFE86D` / `#111111` | `#73CAFB` / `#111111` | `#73CAFB` | Bộ màu Sharebite ban đầu (tên biến cũ `--brand-yellow`, `--brand-blue`) |
| 27/11/2026 | `#008272` / `#FFFFFF` | `#D5E5F3` / `#111111` | `#73CAFB` | Mai Văn Khai yêu cầu; vòng focus giữ nguyên |

Quy tắc: màu thương hiệu chỉ dùng cho trang trí, nút và logo; khối báo trạng thái hoặc việc cần làm dùng màu theo nghĩa (`--attention` cho việc đang chờ; ô thông báo dùng `--status-*-bg` ở mục 2.3). Lý do: màu chính `#008272` gần màu thành công `#1D7A3A`, khối báo việc chờ mang màu này dễ bị đọc thành đã xong. `--attention` thêm ngày 27/11/2026 (Mai Văn Khai chọn), chữ đen trên nền 13,10:1, khối tách khỏi nền trang 1,32:1; cùng họ vàng với huy hiệu Đang chờ.

Quay lại bộ màu cũ: điền giá trị dòng 19/11/2026 vào bốn biến trên (và `:root` của hai trang xem trước); không cần sửa nơi khác.

## 3. Chữ

- Phông: phông hệ thống, `-apple-system, BlinkMacSystemFont, "SF Pro Text", "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif`. Trên máy Apple hiện SF Pro (đúng chất iOS), trên Windows hiện Segoe UI; đều có đủ dấu tiếng Việt. Bỏ phông Geist đang cài. Không dùng Roobert của Sharebite vì là phông thương mại.
- Thang chữ theo iOS (cỡ px, độ cao dòng px, độ đậm):

| Kiểu | Cỡ, dòng | Đậm | Dùng cho |
|---|---|---|---|
| Large Title | 34, 41 | 700 | Tiêu đề trang ở máy tính, tiêu đề trang công khai |
| Title 1 | 28, 34 | 700 | Tiêu đề trang ở điện thoại |
| Title 2 | 22, 28 | 600 | Tiêu đề nhóm, hộp thoại |
| Headline | 17, 22 | 600 | Tiêu đề thẻ nhỏ, nhãn quan trọng |
| Body | 16, 24 | 400 | Nội dung, ô nhập |
| Subhead | 15, 20 | 400 | Mô tả dưới tiêu đề; nhãn ô nhập (500) |
| Footnote | 13, 18 | 400 | Chú thích, câu lỗi dưới ô |

Body 16 px thay vì 17 px của iOS để biểu mẫu dài gọn hơn; ô nhập không nhỏ hơn 16 px để Safari trên iPhone không tự phóng to. Tiêu đề dùng `letter-spacing: -0.01em`.

## 3a. Biểu tượng

- Bộ biểu tượng Phosphor (phosphoricons.com), gói `@phosphor-icons/react`; theo yêu cầu của Mai Văn Khai ngày 19/11/2026, thay `lucide-react`. `components.json` đặt `"iconLibrary": "phosphor"` nên component thêm bằng `npx shadcn@latest add` tự dùng Phosphor.
- Độ đậm `regular` cho biểu tượng thường (nét mảnh như SF Symbols của iOS); `bold` cho biểu tượng nhỏ trên nền màu (vd biểu tượng ứng dụng trên ô màu thương hiệu chính); `fill` cho trạng thái đang chọn (vd mục điều hướng hiện tại).
- Cỡ: 16 px trong nút và ô nhập, 20 px trong danh sách, 24 px ở thanh điều hướng.
- Biểu tượng luôn đi kèm chữ, hoặc có `aria-label` khi đứng một mình (vd nút đóng hộp thoại); biểu tượng trang trí gắn `aria-hidden`.
- Import từng biểu tượng theo tên có hậu tố `Icon` (vd `import { ForkKnifeIcon } from "@phosphor-icons/react"`) để Vite chỉ đóng gói biểu tượng được dùng.

## 4. Bo góc và đổ bóng

| Thành phần | Bo góc | Đổ bóng |
|---|---|---|
| Nút, huy hiệu | 9999 px (viên thuốc, như nút 100 px của Sharebite) | Không |
| Ô nhập, ô chọn | 12 px | Không; focus có vòng xanh dương |
| Thẻ, nhóm danh sách | 16 px | `0 1px 2px rgba(0,0,0,0.04), 0 4px 16px rgba(0,0,0,0.05)` trên nền sáng; không đổ bóng trên nền đen |
| Khối nhấn (màu thương hiệu chính, phụ, đen) trong trang làm việc | 24 px | Không |
| Hộp thoại, bảng trượt từ dưới lên (điện thoại) | 24 px | `0 12px 40px rgba(0,0,0,0.12)` |
| Menu thả xuống, thông báo ngắn | 14 px | `0 4px 24px rgba(0,0,0,0.08)` |

Biến `--radius` của shadcn đặt 12 px.

## 5. Bố cục

- Lưới 4 px; khoảng cách dùng 4, 8, 12, 16, 24, 32, 48.
- Lề trang: 16 px trên điện thoại, 24 px từ `md`; nội dung rộng tối đa 1120 px căn giữa.
- Thanh đầu trang: cao 56 px, nền đen trong mờ `rgba(17,17,17,0.88)` với làm mờ phía sau (`backdrop-filter: blur(20px)`), chữ trắng, đường kẻ mảnh `#2C2C2E` ở dưới; dính ở đầu trang khi cuộn. Dưới 640 px (điện thoại) chỉ còn biểu tượng ứng dụng và nút "Đăng xuất"; tên ứng dụng, họ tên và tên tổ chức ẩn (khi chạy thử ở 375 px, giữ đủ thì tràn và bị cắt).
- Trang công khai (đăng nhập, đăng ký, kích hoạt): nền đen toàn trang, tiêu đề lớn chữ trắng, biểu mẫu đặt trong thẻ trắng ở giữa; nút chính trong thẻ trắng là nút đen.
- Trang làm việc sau đăng nhập: nền `#F5F5F7`, thẻ trắng; được dùng một khối nhấn màu (màu thương hiệu chính, phụ, đen, hoặc màu cần chú ý khi khối báo việc đang chờ, mục 2.5) ở đầu trang chủ của từng vai trò để nêu việc quan trọng nhất, như cách Sharebite xen khối màu giữa các phần.
- Biểu mẫu: nhóm ô trong thẻ trắng có tiêu đề nhóm (kiểu "inset grouped" của iOS); nhãn trên ô; ô cao 44 px; câu lỗi dưới ô cỡ Footnote màu lỗi.
- Danh sách: hàng cao tối thiểu 56 px, đường phân cách mảnh thụt lề trái như iOS; máy tính có thể dùng bảng (Data Table) cùng màu và bo góc.
- Huy hiệu trạng thái không xuống dòng và không bị co; chữ bên cạnh xuống dòng thay cho huy hiệu.
- Điện thoại: hộp thoại hiện dạng bảng trượt từ dưới lên; nút hành động chính rộng hết chiều ngang ở cuối biểu mẫu.

## 6. Chuyển động

Hiệu ứng 200 ms, `ease-out`; hộp thoại và bảng trượt 250 ms. Người dùng bật "giảm chuyển động" (`prefers-reduced-motion`) thì tắt hiệu ứng.

## 7. Ánh xạ sang biến của shadcn/ui

Khi được xác nhận, các giá trị trên ghi vào `src/index.css` qua biến sẵn có của shadcn/ui; component giữ nguyên, chỉ đổi biến và vài lớp:

| Biến shadcn | Giá trị |
|---|---|
| `--background` | `#F5F5F7` |
| `--foreground`, `--card-foreground`, `--popover-foreground` | `#111111` |
| `--card`, `--popover` | `#FFFFFF` |
| `--primary` / `--primary-foreground` | `#111111` / `#FFFFFF` |
| `--secondary` / `--secondary-foreground` | `#F0F0F0` / `#111111` |
| `--muted` / `--muted-foreground` | `#F0F0F0` / `#707070` |
| `--accent` / `--accent-foreground` | `var(--brand-primary)` / `var(--brand-primary-foreground)` |
| `--destructive` | `#D70015` |
| `--border` | `#E5E5EA` |
| `--input` | `#8E8E93` |
| `--ring` | `#73CAFB` |
| `--radius` | `0.75rem` (12 px) |

Thêm biến riêng `--brand-primary`, `--brand-primary-foreground`, `--brand-secondary`, `--brand-secondary-foreground`, `--surface-dark`, `--text-on-dark-muted` và các màu trạng thái để dùng qua lớp Tailwind (vd `bg-brand-primary text-brand-primary-foreground`). Chế độ tối toàn ứng dụng chưa làm ở giai đoạn 1.

## 8. Đã xác nhận (19/11/2026)

1. Phần làm việc giữ nền sáng, chỉ thanh đầu trang, trang công khai và khối nhấn màu đen (đề xuất); hay toàn ứng dụng nền đen như trang Sharebite.
2. Bỏ phông Geist, dùng phông hệ thống (SF Pro trên máy Apple).
3. Các giá trị Claude tự chọn: năm màu trạng thái (mục 2.3), nền lỗi `#FFF1F0`, chữ lỗi trên nền đen `#FF8A80`, chữ phụ trên nền đen `#A1A1A6`, hai màu viền ô nhập.

## 9. Làm mới giao diện (28/11/2026, chờ nhóm xác nhận)

Đợt làm mới trên nhánh `thanh/ui-redesign` để giao diện trực quan hơn và có hình ảnh món ăn. Các quy tắc ở mục 1 đến 8 vẫn giữ, mục này chỉ bổ sung; nhóm xem bản chạy thử rồi xác nhận hoặc yêu cầu sửa trước khi gộp vào `main`.

1. Phông chữ: dùng Be Vietnam Pro (gói `@fontsource/be-vietnam-pro`, các độ đậm 400 đến 800), thiết kế riêng cho dấu tiếng Việt; phông hệ thống là phương án dự phòng. Thay quyết định 2 của mục 8.
2. Biến màu mới trong `:root` của `src/index.css`: `--brand-tint` (`#E3F2EF`, nền ô biểu tượng và khối nhấn nhạt), `--brand-deep` (`#00594E`, chữ trên `--brand-tint`, tương phản 8,9:1, và nền khối chào), bốn biến của thanh bên (`--sidebar`, `--sidebar-foreground`, `--sidebar-muted`, `--sidebar-active`) cùng họ đen của thanh đầu trang; bóng `--shadow-lift` khi rê chuột lên thẻ. Nền trang đổi từ `#F5F5F7` sang `#F4F6F5`, ngả nhẹ về màu thương hiệu.
3. Khung điều hướng: từ cỡ màn hình `md` có cột thanh bên tối bên trái, nền kéo dài hết chiều cao trang và nội dung dính ở đầu màn hình khi cuộn (từ `md` đến dưới `lg` chỉ hiện biểu tượng, từ `lg` có nhãn, tên vai trò và thẻ người dùng). Thanh trên của vùng nội dung nền sáng, có lời chào, tên người dùng, chuông thông báo và nút Đăng xuất. Điện thoại giữ thanh đầu trang đen và thanh tab dưới cùng như `design/ui/khung-dieu-huong.md`; mục đang chọn của thanh tab tô màu thương hiệu.
4. Trang tổng quan (nhà cung cấp, doanh nghiệp): khối chào có ảnh món ăn phủ màu `--brand-deep`, bốn ô số liệu (ô biểu tượng có màu theo nghĩa: thương hiệu cho số liệu vận hành, cảnh báo khi có việc chờ), danh sách đơn của ngày hôm nay, danh sách việc cần làm, bảng kê còn nợ và ô lối tắt. Số liệu lấy từ các API sẵn có (đơn theo ngày, bảng kê, số lời mời, số bảng giá và hợp đồng chờ), không thêm API.
5. Ảnh món: ngân hàng món hiển thị dạng lưới thẻ có ảnh (tỉ lệ 4:3, mã món trên ảnh, món ngừng sử dụng hiện ảnh xám), có ô tìm theo tên hoặc mã. Món chưa có ảnh hiện ô màu có biểu tượng theo loại món đoán từ tên (canh, cơm, cá, tôm, gà, rau, trái cây, tráng miệng); màu của các ô này chỉ để trang trí, không mang nghĩa trạng thái.
6. Thực đơn của nhân viên: thẻ ca có biểu tượng theo tên ca và xem trước tối đa bốn món kèm ảnh; hộp chọn món hiển thị mỗi món là một thẻ ảnh bấm để chọn, món được chọn có viền và dấu chọn màu thương hiệu (ô chọn vẫn có cho trình đọc màn hình). Ảnh món đọc qua API mới `GET /api/employee/dishes/{id}/image`, chỉ trả ảnh của món có trong thực đơn tuần của công ty người xem.
7. Ảnh minh họa của khối chào nằm trong `development/frontend/public/images`, lấy từ Wikimedia Commons theo giấy phép CC0, CC BY, CC BY-SA hoặc phạm vi công cộng; nguồn và tác giả ghi ở `public/images/CREDITS.md`.
8. Trang công khai: logo có biểu tượng dao nĩa; khối mở đầu của trang chủ có ba ảnh món ăn xếp ghép, trang cho doanh nghiệp và cho nhà cung cấp mỗi trang một ảnh (ẩn trên điện thoại); số bước dùng ô màu `--brand-tint`; trang đăng nhập, đăng ký có khung ảnh bữa cơm bên trái từ `lg`; thẻ nhà cung cấp chưa có ảnh đại diện hiện hai chữ cái đầu trên nền màu theo mã nhà cung cấp; chân trang ghi nguồn ảnh.
9. Trang danh sách: phiếu giao nhận có nút ngày trước, ngày sau, Hôm nay và dòng tổng số đơn, số suất của ngày, mỗi thẻ đơn có số suất cỡ lớn bên phải; bảng kê có thanh tiến độ phần đã thanh toán (màu cảnh báo khi quá hạn); trang nhân viên có ô tìm theo mã, họ tên, email; nút xóa trong bảng gói suất và thẻ món là nút biểu tượng thùng rác (nhãn đọc màn hình giữ nguyên).
10. Điện thoại (dưới `md`): thông báo nổi hiện ở giữa phía trên, ngay dưới thanh đầu trang, để không che thanh tab dưới cùng và nút vừa bấm; máy tính giữ góc dưới bên phải. Mọi lưới chia cột trên `md` khai báo `grid-cols-1` ở cỡ nhỏ để cột không phình theo nội dung (ô ngày, ô chọn file) làm trang tràn ngang.
11. Tiêu đề trang danh sách dùng component `PageTitle` (`src/components/page-title.tsx`): ô biểu tượng nền `--brand-tint`, tiêu đề cấp 1 và một dòng mô tả ngắn công dụng của trang. Áp dụng cho Hợp đồng và bảng giá, Nhân viên, Lời mời, Đối tác, Thực đơn của nhân viên, Đơn hàng, Phiếu giao nhận, Thanh toán, Ngân hàng món, Gói suất mẫu, Bảng giá mẫu, Thực đơn tuần, Hồ sơ công khai, Tài khoản; trang chi tiết giữ tiêu đề cũ. Trên điện thoại, thanh chọn ngày của đơn hàng đặt nút lùi, ô ngày, nút tiến cùng một hàng và thanh lọc nhân viên đặt ô tìm kiếm một hàng riêng.
