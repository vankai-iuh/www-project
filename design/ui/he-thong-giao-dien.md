# Hệ thống giao diện

> Quy ước nhìn chung cho mọi màn hình: màu, chữ, bố cục, bo góc, đổ bóng. Kiểu dáng lấy cảm hứng từ Apple/iOS (Human Interface Guidelines); màu chủ đạo theo trang sharebite.com/how-it-works/companies: đen kết hợp trắng, vàng, xanh dương (đọc màu nền thật của từng khối bằng trình duyệt ngày 19/11/2026). Do Mai Văn Khai yêu cầu ngày 19/11/2026; Claude đề xuất giá trị cụ thể. Trạng thái: Mai Văn Khai xác nhận ngày 19/11/2026 (phần làm việc nền sáng, phông hệ thống, các giá trị Claude chọn; biểu tượng Phosphor); đã áp vào `development/frontend` (`src/index.css`, component trong `src/components/ui`). Xem trực quan: mở `design/ui/xem-truoc-giao-dien.html` bằng trình duyệt, hoặc xem ảnh chụp `xem-truoc-giao-dien-may-tinh.png` (1280 px) và `xem-truoc-giao-dien-dien-thoai.png` (375 px).

## 1. Nguyên tắc

- Màu chủ đạo là đen `#111111`, đi cùng trắng, vàng lemon `#FFE86D` và xanh dương blueberry `#73CAFB`, như trang "How Sharebite works for companies": thanh điều hướng, phần mở đầu và chân trang màu đen; các khối nhấn xen kẽ màu vàng, xanh dương, trắng.
- Phần làm việc của ứng dụng (biểu mẫu, danh sách, bảng dữ liệu) đặt trên nền sáng và thẻ trắng như iOS, vì chữ nhỏ và bảng dày đặc trên nền đen khó đọc lâu. Màu đen dùng cho thanh đầu trang, trang công khai (đăng nhập, đăng ký, kích hoạt) và khối nhấn.
- Kiểu dáng như iOS: chữ to, rõ, ít trang trí; khoảng trắng rộng; bo góc mềm; đổ bóng rất nhẹ; vùng bấm tối thiểu 44 px.
- Nút bo tròn dạng viên thuốc như Sharebite. Trên nền đen: nút vàng hoặc xanh dương, chữ đen. Trên nền sáng, vàng hoặc xanh dương: nút đen, chữ trắng.
- Đủ độ tương phản WCAG AA: chữ thường từ 4,5:1, viền ô nhập và biểu tượng từ 3:1. Các cặp màu dưới đây đã tính độ tương phản.

## 2. Màu

### 2.1. Bốn màu chủ đạo

| Tên | Giá trị | Vai trò | Nguồn (trang companies) |
|---|---|---|---|
| Đen | `#111111` | Thanh đầu trang, nền trang công khai, khối nhấn tối, nút chính trên nền sáng, chữ chính | Nền navbar, hero, testimonial, form, footer; nút trên khối màu |
| Trắng | `#FFFFFF` | Thẻ, ô nhập, hộp thoại; chữ trên nền đen | Khối bài viết, thẻ trong khối xanh |
| Vàng (lemon) | `#FFE86D` | Nút hành động chính trên nền đen; khối nhấn; trạng thái đang chờ | Nút "Book A Demo" trên navbar, khối "Discover how Sharebite works" |
| Xanh dương (blueberry) | `#73CAFB` | Nút thứ hai trên nền đen; khối nhấn; vòng focus; trạng thái thông tin | Nút ở hero và form, khối "How companies leverage Sharebite" |

Độ tương phản đã tính: chữ đen trên vàng 15,30; chữ đen trên xanh dương 10,40; chữ trắng trên đen 18,88; chữ vàng trên đen 15,30; chữ xanh dương trên đen 10,40. Không dùng chữ trắng trên vàng hoặc xanh dương (trắng trên xanh dương chỉ 1,82).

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
| Chính | Nền `#111111`, chữ trắng; rê chuột `#333333` | Nền vàng `#FFE86D`, chữ `#111111` | Mỗi màn hình một nút chính |
| Thứ hai | Nền trắng, viền `#8E8E93`, chữ `#111111` | Nền xanh dương `#73CAFB`, chữ `#111111` | |
| Nhạt | Trong suốt, chữ `#111111`; rê chuột `#F0F0F0` | Trong suốt, chữ trắng; rê chuột `rgba(255,255,255,0.1)` | Vd "Đăng xuất" |
| Nguy hiểm | Nền `#D70015`, chữ trắng | Như trên nền sáng | Vd "Hủy lần thu" |
| Vòng focus | Viền 2 px `#73CAFB` cách 2 px | Như nhau | Như vòng focus của iOS |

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
- Độ đậm `regular` cho biểu tượng thường (nét mảnh như SF Symbols của iOS); `bold` cho biểu tượng nhỏ trên nền màu (vd biểu tượng ứng dụng trên ô vàng); `fill` cho trạng thái đang chọn (vd mục điều hướng hiện tại).
- Cỡ: 16 px trong nút và ô nhập, 20 px trong danh sách, 24 px ở thanh điều hướng.
- Biểu tượng luôn đi kèm chữ, hoặc có `aria-label` khi đứng một mình (vd nút đóng hộp thoại); biểu tượng trang trí gắn `aria-hidden`.
- Import từng biểu tượng theo tên có hậu tố `Icon` (vd `import { ForkKnifeIcon } from "@phosphor-icons/react"`) để Vite chỉ đóng gói biểu tượng được dùng.

## 4. Bo góc và đổ bóng

| Thành phần | Bo góc | Đổ bóng |
|---|---|---|
| Nút, huy hiệu | 9999 px (viên thuốc, như nút 100 px của Sharebite) | Không |
| Ô nhập, ô chọn | 12 px | Không; focus có vòng xanh dương |
| Thẻ, nhóm danh sách | 16 px | `0 1px 2px rgba(0,0,0,0.04), 0 4px 16px rgba(0,0,0,0.05)` trên nền sáng; không đổ bóng trên nền đen |
| Khối nhấn (vàng, xanh dương, đen) trong trang làm việc | 24 px | Không |
| Hộp thoại, bảng trượt từ dưới lên (điện thoại) | 24 px | `0 12px 40px rgba(0,0,0,0.12)` |
| Menu thả xuống, thông báo ngắn | 14 px | `0 4px 24px rgba(0,0,0,0.08)` |

Biến `--radius` của shadcn đặt 12 px.

## 5. Bố cục

- Lưới 4 px; khoảng cách dùng 4, 8, 12, 16, 24, 32, 48.
- Lề trang: 16 px trên điện thoại, 24 px từ `md`; nội dung rộng tối đa 1120 px căn giữa.
- Thanh đầu trang: cao 56 px, nền đen trong mờ `rgba(17,17,17,0.88)` với làm mờ phía sau (`backdrop-filter: blur(20px)`), chữ trắng, đường kẻ mảnh `#2C2C2E` ở dưới; dính ở đầu trang khi cuộn. Dưới 640 px (điện thoại) chỉ còn biểu tượng ứng dụng và nút "Đăng xuất"; tên ứng dụng, họ tên và tên tổ chức ẩn (khi chạy thử ở 375 px, giữ đủ thì tràn và bị cắt).
- Trang công khai (đăng nhập, đăng ký, kích hoạt): nền đen toàn trang, tiêu đề lớn chữ trắng, biểu mẫu đặt trong thẻ trắng ở giữa; nút chính trong thẻ trắng là nút đen.
- Trang làm việc sau đăng nhập: nền `#F5F5F7`, thẻ trắng; được dùng một khối nhấn màu (vàng, xanh dương hoặc đen) ở đầu trang chủ của từng vai trò để nêu việc quan trọng nhất, như cách Sharebite xen khối màu giữa các phần.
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
| `--accent` / `--accent-foreground` | `#FFE86D` / `#111111` |
| `--destructive` | `#D70015` |
| `--border` | `#E5E5EA` |
| `--input` | `#8E8E93` |
| `--ring` | `#73CAFB` |
| `--radius` | `0.75rem` (12 px) |

Thêm biến riêng `--brand-yellow`, `--brand-blue`, `--surface-dark`, `--text-on-dark-muted` và các màu trạng thái để dùng qua lớp Tailwind (vd nút vàng trên nền đen). Chế độ tối toàn ứng dụng chưa làm ở giai đoạn 1.

## 8. Đã xác nhận (19/11/2026)

1. Phần làm việc giữ nền sáng, chỉ thanh đầu trang, trang công khai và khối nhấn màu đen (đề xuất); hay toàn ứng dụng nền đen như trang Sharebite.
2. Bỏ phông Geist, dùng phông hệ thống (SF Pro trên máy Apple).
3. Các giá trị Claude tự chọn: năm màu trạng thái (mục 2.3), nền lỗi `#FFF1F0`, chữ lỗi trên nền đen `#FF8A80`, chữ phụ trên nền đen `#A1A1A6`, hai màu viền ô nhập.
