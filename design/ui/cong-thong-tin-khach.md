# Thiết kế giao diện: cổng thông tin cho khách

> Đầu ra của bước "Trước khi lập trình giao diện" (`docs/dev-guides/quy-tac-phat-trien.md` mục 3.1) cho các trang khách xem trước khi đăng ký. Không phải UC riêng: `analysis/actors.md` ghi khách được "xem trang giới thiệu", ngoài UC-01, UC-02, UC-12. Viết ngày 26/11/2026 theo `analysis/scenario.md` (mục 2, 3), `analysis/uc/uc-specs.md` (UC-01, UC-02, UC-12), `design/ui/he-thong-giao-dien.md`, `design/ui/sitemap-va-phan-quyen.md`. Mọi câu chữ trên trang lấy từ nghiệp vụ đã chốt, không có số liệu, khách hàng hay lời nhận xét tự đặt (WR-11, WR-22). Trạng thái: Đã xác nhận, Mai Văn Khai xác nhận ngày 26/11/2026, chốt mục 9 như đề xuất. Phần dùng chung xem `design/ui/README.md`. Xem trực quan: mở `design/ui/xem-truoc-cong-thong-tin.html` bằng trình duyệt (chọn trang bằng `#home`, `#for-companies`, `#for-suppliers`), hoặc xem ảnh `xem-truoc-cong-thong-tin-<trang>-may-tinh.png` (1280 px) và `-dien-thoai.png` (375 px); thẻ nhà cung cấp trong bản xem trước là dữ liệu minh họa.

## 1. Các trang

| Trang | Đường dẫn | Ai vào được | Trạng thái |
|---|---|---|---|
| Trang chủ giới thiệu | `/` | Khách; người đã đăng nhập được chuyển tới trang chủ theo vai trò như hiện nay | Mới |
| Dành cho doanh nghiệp | `/for-companies` | Mọi người | Mới |
| Dành cho nhà cung cấp | `/for-suppliers` | Mọi người | Mới |
| Tìm nhà cung cấp, hồ sơ công khai | `/suppliers`, `/suppliers/:id` | Khách (UC-12) | Đã có, chỉ đổi thanh đầu trang (mục 2) và thêm chân trang |
| Đăng ký, đăng nhập, kích hoạt, đặt và đặt lại mật khẩu | `/register`, `/register/company`, `/register/supplier`, `/login`, `/activate`, `/set-password`, `/forgot-password`, `/reset-password` | Khách | Đã có, chỉ thêm thanh đầu trang (mục 2) |

Đổi `RootRedirect`: khách mở `/` thấy trang chủ giới thiệu thay cho `/login`; người đã đăng nhập vẫn chuyển tới `homePath`. Trang `/meal-types` là trang mẫu kỹ thuật của giai đoạn 0, không thuộc UC nào, đề xuất bỏ khỏi router (mục 9).

## 2. Khung chung của trang công khai

Thanh đầu trang dùng chung cho mọi trang công khai, thay thanh hiện có trong `PublicPage` và thêm vào `PublicShell` (đăng nhập, đăng ký). Kiểu như thanh đầu trang sau đăng nhập: cao 56 px, nền đen trong mờ, dính ở đầu trang (`he-thong-giao-dien.md` mục 5).

```
Máy tính (1280)
+--------------------------------------------------------------------------------+
| [o] Suất ăn doanh nghiệp   Doanh nghiệp  Nhà cung cấp  Tìm nhà cung cấp   Đăng nhập (Đăng ký) |
+--------------------------------------------------------------------------------+
Điện thoại (375)
+-------------------------------------+
| [o] Suất ăn doanh nghiệp  Đăng nhập [=] |
+-------------------------------------+
```

- Bên trái: biểu tượng ứng dụng và tên nền tảng, bấm về `/`.
- Giữa (từ `md`): ba liên kết "Doanh nghiệp" (`/for-companies`), "Nhà cung cấp" (`/for-suppliers`), "Tìm nhà cung cấp" (`/suppliers`); liên kết của trang đang mở có `aria-current="page"` và gạch chân.
- Bên phải: liên kết "Đăng nhập" và nút vàng "Đăng ký" (`/register`).
- Điện thoại: giữ tên nền tảng và "Đăng nhập"; ba liên kết giữa và "Đăng ký" nằm trong bảng trượt từ trên xuống mở bằng nút biểu tượng `ListIcon` có `aria-label="Mở menu"`.

Chân trang nền đen ở các trang giới thiệu và trang tìm nhà cung cấp (không có ở trang biểu mẫu): tên nền tảng, một câu mô tả "Nền tảng kết nối doanh nghiệp với nhà cung cấp suất ăn công nghiệp.", hai cột liên kết (Doanh nghiệp: Đăng ký doanh nghiệp, Tìm nhà cung cấp; Nhà cung cấp: Đăng ký nhà cung cấp, Đăng nhập), dòng cuối ghi nguồn gốc dự án (câu chữ chờ chốt, mục 9).

## 3. Trang chủ giới thiệu `/`

Năm khối từ trên xuống, xen màu theo nguyên tắc của `he-thong-giao-dien.md` mục 1 (đen, trắng, vàng, xanh dương).

```
Máy tính (1280)                                        Điện thoại (375)
+----------------------------------------------------+ +-----------------------+
| [thanh đầu trang]                                  | | [thanh đầu trang]     |
| Khối 1 nền đen                                     | | Khối 1 nền đen        |
| Kết nối doanh nghiệp với nhà cung cấp             | | Kết nối doanh nghiệp  |
| suất ăn công nghiệp                                | | với nhà cung cấp ...  |
| (mô tả 1 câu)                                      | | (mô tả)               |
| (Tìm nhà cung cấp) (Đăng ký doanh nghiệp)          | | (Tìm nhà cung cấp)    |
| Bạn là nhà cung cấp? Đăng ký nhà cung cấp          | | (Đăng ký doanh nghiệp)|
| [Tên nhà cung cấp     ][Tỉnh v][Phường/Xã v][Tìm] | | [Tên] [Tỉnh] [Tìm]    |
+----------------------------------------------------+ +-----------------------+
| Khối 2 nền trắng: Cách nền tảng vận hành           | | 6 bước xếp dọc        |
| [1][2][3]                                          | |                       |
| [4][5][6]                                          | |                       |
+----------------------------------------------------+ +-----------------------+
| Khối 3 nền vàng: Dành cho ai                       | | 3 thẻ xếp dọc         |
| [Doanh nghiệp] [Nhân viên] [Nhà cung cấp]          | |                       |
+----------------------------------------------------+ +-----------------------+
| Khối 4 nền sáng: Nhà cung cấp đã xác minh          | | 3 thẻ xếp dọc         |
| [thẻ][thẻ][thẻ]                   Xem tất cả       | |                       |
+----------------------------------------------------+ +-----------------------+
| Khối 5 nền xanh dương: Câu hỏi thường gặp          | | danh sách mở rộng     |
+----------------------------------------------------+ +-----------------------+
| [chân trang đen]                                   | | [chân trang]          |
+----------------------------------------------------+ +-----------------------+
```

Khối 1, phần mở đầu (nền đen, chữ trắng):

- Tiêu đề Large Title: "Kết nối doanh nghiệp với nhà cung cấp suất ăn công nghiệp".
- Mô tả: "Tìm nhà cung cấp đã được xác minh, thống nhất bảng giá và hợp đồng ngay trên hệ thống, để nhân viên tự đặt suất ăn theo thực đơn tuần."
- Nút chính vàng "Tìm nhà cung cấp" (`/suppliers`), nút thứ hai xanh dương "Đăng ký doanh nghiệp" (`/register/company`); dòng chữ phụ "Bạn là nhà cung cấp?" kèm liên kết "Đăng ký nhà cung cấp" (`/register/supplier`).
- Ô tìm nhanh trong thẻ trắng: tên nhà cung cấp, Tỉnh/Thành phố, Phường/Xã (dùng lại `ProvinceWardFields`), nút "Tìm"; bấm thì mở `/suppliers` kèm tham số đã nhập. Bộ lọc đầy đủ vẫn ở trang tìm kiếm (UC-12 bước 3).

Khối 2, "Cách nền tảng vận hành" (nền trắng): sáu bước theo `analysis/scenario.md` mục 3, mỗi bước một thẻ có số thứ tự, biểu tượng Phosphor và một câu.

| Bước | Tiêu đề | Câu mô tả | Nguồn |
|---|---|---|---|
| 1 | Tìm và mời hợp tác | Doanh nghiệp lọc nhà cung cấp theo khu vực giao, số suất, ca phục vụ, mức giá rồi gửi lời mời. | GĐ3, UC-12, UC-13 |
| 2 | Thống nhất bảng giá | Nhà cung cấp gửi bảng giá theo gói suất; bảng giá chỉ có hiệu lực khi doanh nghiệp xác nhận. | GĐ4, UC-16, UC-17 |
| 3 | Lập hợp đồng | Nhà cung cấp gửi hợp đồng kèm file PDF; doanh nghiệp xác nhận trên hệ thống. | GĐ5, UC-18, UC-19 |
| 4 | Công bố thực đơn tuần | Nhà cung cấp lập ca ăn và thực đơn tuần cho từng hợp đồng. | GĐ7, GĐ8, UC-26, UC-27, UC-29 |
| 5 | Nhân viên tự đặt món | Nhân viên đặt suất trong giờ mở ca; tới giờ đóng ca, hệ thống chốt số lượng và lập đơn. | GĐ9, GĐ10, UC-32, UC-34 |
| 6 | Giao nhận và thanh toán | Doanh nghiệp xác nhận số suất nhận được; nhà cung cấp lập bảng kê theo chu kỳ Ngày, Tuần, Tháng hoặc Quý của hợp đồng. | GĐ11, GĐ12, UC-37, UC-38, UC-22 |

Máy tính: lưới ba cột hai hàng; điện thoại: một cột.

Khối 3, "Dành cho ai" (khối nhấn vàng, bo góc 24 px, chữ đen): ba thẻ trắng.

| Thẻ | Nội dung (ba ý ngắn) | Liên kết |
|---|---|---|
| Doanh nghiệp | Tìm và so sánh nhà cung cấp đã xác minh; xác nhận bảng giá, hợp đồng; tạo tài khoản cho từng nhân viên. | "Tìm hiểu thêm" (`/for-companies`) |
| Nhân viên | Xem thực đơn tuần; tự đặt suất trong giờ mở ca; đổi hoặc hủy lượt đặt trước giờ đóng ca. | Không có (nhân viên do Admin doanh nghiệp tạo tài khoản, không tự đăng ký) |
| Nhà cung cấp | Hồ sơ công khai sau khi được xác minh; nhận lời mời hợp tác; quản lý món, gói suất, thực đơn, giao hàng và bảng kê. | "Tìm hiểu thêm" (`/for-suppliers`) |

Khối 4, "Nhà cung cấp đã xác minh" (nền `#F5F5F7`): ba thẻ đầu tiên của `GET /api/public/suppliers` với bộ lọc mặc định (đã có, sắp theo giá tham khảo tăng dần, BR-12.4), dùng lại thẻ kết quả của UC-12; liên kết "Xem tất cả" tới `/suppliers`. Không có nhà cung cấp nào thì ẩn cả khối. Đang tải: khung xương ba thẻ; lỗi: ẩn khối, không hiện câu lỗi trên trang giới thiệu.

Khối 5, "Câu hỏi thường gặp" (khối nhấn xanh dương, chữ đen): danh sách mở rộng (Accordion của shadcn/ui), mỗi câu trả lời lấy từ quy tắc đã chốt.

| Câu hỏi | Trả lời | Nguồn |
|---|---|---|
| Giá trên hồ sơ nhà cung cấp có phải giá chính thức không? | Không. Đó là giá tham khảo; giá chính thức theo bảng giá hai bên xác nhận. | UC-12 mục 2.1 bước 7 của `dot-4-hop-tac-nhan-vien.md`, Q-06 |
| Khi nào nhà cung cấp xuất hiện trên trang tìm kiếm? | Khi quản trị nền tảng đã xác minh tài khoản và nhà cung cấp đã khai đủ thông tin bắt buộc của hồ sơ. | BR-12.1, BR-02.4 |
| Nhân viên đặt suất ăn như thế nào? | Admin doanh nghiệp tạo tài khoản cho từng nhân viên có email. Nhân viên tự đặt suất trong giờ mở ca; tới giờ đóng ca, số lượng được chốt. | UC-04, UC-32, UC-34 |
| Thanh toán diễn ra thế nào? | Theo chu kỳ ghi trong hợp đồng. Nhà cung cấp lập bảng kê; doanh nghiệp thanh toán bằng chuyển khoản (có mã VietQR) hoặc tiền mặt theo phương thức nhà cung cấp khai báo, nhà cung cấp xác nhận đã thu. Nền tảng không thu tiền thay hai bên. | UC-22, Q-87, Q-93, CLAUDE.md mục Ngoài phạm vi |
| Một email đăng ký được mấy tài khoản? | Một email chỉ có một tài khoản trên toàn nền tảng. | Q-45 |

## 4. Trang Dành cho doanh nghiệp `/for-companies`

Ba khối: phần mở đầu nền đen, các bước nền trắng, khối kêu gọi nền vàng.

- Mở đầu: tiêu đề "Dành cho doanh nghiệp", mô tả "Quản lý suất ăn của nhân viên với các nhà cung cấp đang hợp tác, từ bảng giá, hợp đồng tới đơn hàng và thanh toán."; nút vàng "Đăng ký doanh nghiệp", nút xanh dương "Tìm nhà cung cấp".
- Các bước của doanh nghiệp (danh sách đánh số, mỗi bước một câu):
  1. Đăng ký tài khoản công ty và kích hoạt qua link trong email (UC-01).
  2. Tìm nhà cung cấp và gửi lời mời hợp tác (UC-12, UC-13).
  3. Xem và xác nhận bảng giá; từ chối thì ghi lý do (UC-17).
  4. Xác nhận hợp đồng trên hệ thống, kèm bản scan nếu có (UC-19).
  5. Tạo tài khoản cho từng nhân viên; nhân viên tự đặt mật khẩu qua email (UC-04).
  6. Xác nhận số suất nhận được khi nhà cung cấp giao hàng (UC-38).
  7. Xem bảng kê và thanh toán theo chu kỳ của hợp đồng (UC-22).
- Khối "Một doanh nghiệp, nhiều nhà cung cấp" (một câu): "Doanh nghiệp có thể hợp tác với nhiều nhà cung cấp cùng lúc; dữ liệu đơn hàng và thanh toán tách theo từng hợp đồng." (CLAUDE.md mục Hợp đồng, Q-10).
- Khối kêu gọi nền vàng: "Bắt đầu với tài khoản doanh nghiệp", nút đen "Đăng ký doanh nghiệp".

## 5. Trang Dành cho nhà cung cấp `/for-suppliers`

Cùng bố cục mục 4.

- Mở đầu: tiêu đề "Dành cho nhà cung cấp", mô tả "Giới thiệu bếp tới doanh nghiệp, nhận lời mời hợp tác và quản lý thực đơn, giao hàng, bảng kê trên một tài khoản."; nút vàng "Đăng ký nhà cung cấp", nút xanh dương "Đăng nhập".
- Các bước:
  1. Đăng ký kèm giấy phép kinh doanh và kích hoạt qua email (UC-02).
  2. Hoàn thiện hồ sơ: khu vực giao, năng lực phục vụ, ca phục vụ, giấy chứng nhận an toàn thực phẩm, ảnh thực đơn mẫu; gửi xác minh (UC-11).
  3. Quản trị nền tảng xác minh; từ lúc đó nhà cung cấp hiện trên trang tìm kiếm (UC-06, BR-12.1).
  4. Chuẩn bị ngân hàng món, gói suất mẫu và giá tham khảo (UC-25, UC-28).
  5. Nhận lời mời, gửi bảng giá và hợp đồng cho doanh nghiệp (UC-14, UC-16, UC-18).
  6. Lập ca ăn, thực đơn tuần; giao hàng theo đơn đã chốt (UC-26, UC-27, UC-29, UC-37).
  7. Lập bảng kê và ghi nhận thanh toán (UC-22).
- Ghi chú phạm vi (chữ phụ): "Mỗi nhà cung cấp dùng một tài khoản cho mọi chức năng." (ADR-006).
- Khối kêu gọi nền vàng: "Đưa bếp của bạn lên nền tảng", nút đen "Đăng ký nhà cung cấp".

## 6. Trạng thái và hành vi

| Tình huống | Hiển thị |
|---|---|
| Người đã đăng nhập mở `/` | Chuyển tới trang chủ theo vai trò (không đổi) |
| Người đã đăng nhập mở `/for-companies`, `/for-suppliers` | Xem được; thanh đầu trang thay "Đăng nhập", "Đăng ký" bằng nút "Vào trang của tôi" (`homePath`) |
| Đang tải phiên | Thanh đầu trang chưa hiện hai nút bên phải; nội dung trang vẫn hiện ngay vì không phụ thuộc phiên |
| Khối nhà cung cấp đang tải, trống, lỗi | Theo mục 3 khối 4 |
| Giảm chuyển động | Tắt hiệu ứng mở bảng trượt và danh sách mở rộng (`he-thong-giao-dien.md` mục 6) |

Trợ năng: mỗi trang một `h1`, tiêu đề khối là `h2`; thanh điều hướng là `nav` có `aria-label="Điều hướng chính"`; nút trên khối vàng, xanh dương là nút đen theo mục 2.4 của hệ thống giao diện; không đặt chữ trắng trên vàng hoặc xanh dương.

## 7. Thành phần và mã

- Trang mới trong `src/app/routes/public/portal-pages.tsx`; câu chữ lấy từ backend và do quản trị nền tảng sửa (mục 10).
- `public-shell.tsx`: tách `PublicHeader` (thanh đầu trang mục 2) và `PublicFooter`; `PublicPage` và `PublicShell` cùng dùng `PublicHeader`.
- Dùng lại: `Button`, `Card`, `ProvinceWardFields`, thẻ kết quả nhà cung cấp của UC-12, `Skeleton`. Câu hỏi thường gặp dùng phần tử `details` (mục 10).
- Backend: khối 4 dùng `GET /api/public/suppliers` đã có; câu chữ theo mục 10.
- `router.tsx`: thêm ba đường dẫn; `RootRedirect` trả `HomePage` khi chưa đăng nhập.
- Cập nhật `design/ui/sitemap-va-phan-quyen.md` mục vùng công khai và bảng phân quyền.

## 8. Kiểm thử giao diện

- Vitest: thanh đầu trang hiện "Đăng nhập", "Đăng ký" khi chưa đăng nhập và "Vào trang của tôi" khi đã đăng nhập; ô tìm nhanh chuyển tới `/suppliers` đúng tham số; khối nhà cung cấp ẩn khi danh sách trống.
- Playwright, hai cỡ màn hình 375 x 812 và 1280 x 800: khách mở `/` thấy tiêu đề trang chủ (thay ca cũ "mở `/` thì về `/login`" trong `navigation.spec.ts` nếu có); đi từ trang chủ tới `/register/company`, `/register/supplier`, `/suppliers`; mở và đóng menu trên điện thoại; ba trang mới và trang có thanh đầu trang mới không tràn ngang (`responsive.spec.ts`).

## 9. Đã chốt (26/11/2026, như đề xuất)

1. Khách mở `/` thấy trang chủ giới thiệu thay cho trang đăng nhập (đề xuất).
2. Tên nền tảng trên thanh đầu trang: giữ "Suất ăn doanh nghiệp" như hiện nay (đề xuất), hay dùng tên khác do nhóm đặt.
3. Khối 4 lấy ba nhà cung cấp đầu tiên theo giá tham khảo tăng dần của API tìm kiếm (đề xuất, không thêm API); hay bỏ khối này.
4. Không hiện số liệu thống kê (số nhà cung cấp, số suất đã phục vụ) vì chưa có API công khai và dashboard thống kê thuộc giai đoạn 2 (UC-10) (đề xuất).
5. Không dùng ảnh chụp món ăn hay con người vì nhóm chưa có ảnh được phép dùng; minh họa bằng khối màu và biểu tượng Phosphor (đề xuất). Nhóm có ảnh thì ghi nguồn và quyền sử dụng trước khi đưa vào.
6. Chân trang: dòng cuối ghi "Đồ án môn Lập trình WWW Java, Nhóm 14." (đề xuất); chưa có email hay số điện thoại hỗ trợ nên không có trang Liên hệ. Có thông tin liên hệ thật thì thêm.
7. Phí sử dụng nền tảng chưa có trong đặc tả nên trang không nhắc tới; nếu cần nêu thì chốt nghiệp vụ trước ở `analysis/scenario.md`.
8. Bỏ trang mẫu `/meal-types` khỏi router (đề xuất); API `/api/public/meal-types` vẫn giữ vì UC-11, UC-12 dùng.
9. Đường dẫn tiếng Anh `/for-companies`, `/for-suppliers`, thống nhất với `/suppliers`, `/register` (đề xuất).

## 10. Quản trị nội dung trang giới thiệu (làm ngày 26/11/2026, ngoài 26 UC giai đoạn 1)

Mai Văn Khai yêu cầu ngày 26/11/2026 cho quản trị nền tảng tự sửa câu chữ của ba trang giới thiệu, làm ngay trong mã tham khảo (cách 3 trong trao đổi cùng ngày). Theo yêu cầu, phần này chưa đưa vào đặc tả UC, kịch bản, ERD, Class Diagram và báo cáo; mục này là nơi ghi đủ để chuyển sang repo mã nguồn và mở rộng ở giai đoạn sau (gợi ý gộp vào UC-09 Quản lý danh mục hệ thống của giai đoạn 2).

Cơ sở dữ liệu (`V26__portal_content.sql`): bảng `portal_content` một dòng (`id = 1`, ràng buộc CHECK), cột `content` kiểu JSONB, `version` (khóa lạc quan, `@Version`), `updated_at`, `updated_by_name` (họ tên người sửa gần nhất). Không có khóa ngoại tới `user_account`, vì chỉ cần hiển thị họ tên và vì test tích hợp dọn `user_account` bằng `truncate ... cascade`. Migration nạp sẵn nội dung đã xác nhận ở mục 3 đến 5.

Cấu trúc `content` (record `entity/account/PortalTexts`, giới hạn kiểm ở backend và biểu mẫu):

| Nhóm | Trường | Giới hạn |
|---|---|---|
| `home` | `heroTitle`, `heroLead` | bắt buộc; 150, 500 ký tự |
| | `steps[]` gồm `title`, `text` | 1 đến 9 bước; 100, 300 ký tự |
| | `company`, `employee`, `supplier` gồm `points[]`, `note` | 1 đến 6 ý, mỗi ý 150 ký tự; `note` không bắt buộc, 300 ký tự |
| | `faq[]` gồm `question`, `answer` | 0 đến 20 câu (0 thì ẩn khối); 200, 1000 ký tự |
| `forCompanies` | `lead`, `steps[]`, `highlightTitle`, `highlightText`, `ctaTitle` | 1 đến 12 bước, mỗi bước 300 ký tự |
| `forSuppliers` | `lead`, `steps[]`, `note`, `ctaTitle` | như trên; `note` không bắt buộc |
| `footer` | `description`, `bottomNote` | `bottomNote` không bắt buộc |

Tiêu đề khối ("Cách nền tảng vận hành", "Dành cho ai"…), tiêu đề hai trang con, nhãn và đích của nút vẫn cố định trong mã, vì gắn với điều hướng.

API (`controller/account/PortalContentController`):

| Phương thức | Đường dẫn | Quyền | Ghi chú |
|---|---|---|---|
| GET | `/api/public/portal-content` | Mọi người | Trả `PortalTexts` |
| GET | `/api/admin/portal-content` | `PLATFORM_ADMIN` | Trả nội dung kèm `version`, `updatedAt`, `updatedByName` |
| PUT | `/api/admin/portal-content` | `PLATFORM_ADMIN` | Thân `{ content, version }`; thành công trả câu "Đã lưu nội dung trang giới thiệu."; 400 kèm `errors` theo đường dẫn (vd `content.home.company.points[1]`), câu "Vui lòng nhập nội dung.", "Tối đa n ký tự.", "Cần từ a đến b mục."; 409 khi `version` đã cũ: "Nội dung vừa được người khác cập nhật. Vui lòng tải lại để xem bản mới nhất." |

Giao diện quản trị `/admin/portal-content` (menu quản trị "Trang giới thiệu", tab điện thoại "Giới thiệu"): bốn thẻ Trang chủ, Doanh nghiệp, Nhà cung cấp, Chân trang; danh sách bước và câu hỏi thêm, xóa được; danh sách ý và bước của hai trang con nhập mỗi dòng một mục; hỏi trước khi rời trang khi còn thay đổi chưa lưu; ba liên kết "Xem …" mở trang ở thẻ mới (trang chủ xem qua `/home` vì người đã đăng nhập mở `/` được chuyển về trang chủ theo vai trò). Trang công khai giữ nội dung 5 phút ở trình duyệt; quản trị lưu thì làm mới ngay trên trình duyệt của quản trị.

Lệch so với mục 1 đến 9 khi làm: câu hỏi thường gặp dùng phần tử `details` có sẵn của trình duyệt thay cho Accordion của shadcn/ui (không thêm phụ thuộc); thêm đường dẫn `/home`; bỏ trang mẫu `/meal-types` và component `meal-type-list.tsx`.

File: backend `V26__portal_content.sql`, `entity/account/{PortalContent,PortalTexts}`, `repository/account/PortalContentRepository`, `service/account/PortalContentService`, `dto/account/PortalContentDtos`, `controller/account/PortalContentController`, test `account/PortalContentTests`; frontend `features/account/api/portal-content.ts`, `features/account/portal-content-schema.ts`, `features/account/components/portal-content-form.tsx` (kèm test), `app/routes/admin/portal-content-page.tsx`, `app/routes/public/{portal-pages,public-shell}.tsx` (kèm test), `app/routes/root-redirect.tsx`, `app/router.tsx`, `app/routes/navigation.ts`, `features/supplier/components/supplier-search.tsx` (đọc `q`, `province`, `wardId` trên địa chỉ), E2E `portal.spec.ts`.

Khi chuyển sang repo `enterprise-catering-platform` (ADR-007): đánh lại số migration theo thứ tự của repo đó; giữ nguyên cấu trúc JSON để chép nội dung đang dùng bằng một câu `UPDATE`.

Hướng mở rộng đã cân nhắc nhưng chưa làm: lưu lịch sử các phiên bản và khôi phục bản cũ; bản nháp và xem trước trước khi công bố; cho sửa cả tiêu đề khối và nhãn nút; ảnh minh họa (cần quyền sử dụng ảnh, mục 9 điểm 5); nhiều ngôn ngữ; số liệu thống kê công khai (gắn UC-10).
