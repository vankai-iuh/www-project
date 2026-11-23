# Thiết kế giao diện đợt 4: Tìm nhà cung cấp, mời hợp tác, phản hồi lời mời, nhân viên

> Đầu ra của bước "Trước khi lập trình giao diện" (`docs/dev-guides/quy-tac-phat-trien.md` mục 3.1) cho đợt 4 của `sitemap-va-phan-quyen.md` mục 5.2, chế độ theo đợt (ADR-008 cập nhật 20/11/2026). Viết ngày 20/11/2026 theo đặc tả UC-12, UC-13, UC-14, UC-04 trong `analysis/uc/uc-specs.md` và hướng dẫn `docs/dev-guides/uc-12-*.md`, `uc-13-*.md`, `uc-14-*.md`, `uc-04-*.md`. Trạng thái: Đã xác nhận, Mai Văn Khai xác nhận ngày 20/11/2026, chốt mục 8 như đề xuất.

## 1. Các trang

| Trang | Đường dẫn | Ai vào được | Nguồn |
|---|---|---|---|
| Tìm nhà cung cấp | `/suppliers` | Khách | UC-12 bước 1 đến 4, luồng 3a, 3b |
| Hồ sơ nhà cung cấp | `/suppliers/:id` | Khách | UC-12 bước 5, 6, luồng 6b, ngoại lệ 6.1 |
| Tìm nhà cung cấp | `/company/suppliers` | `COMPANY_ADMIN` | UC-12, khu vực mặc định (BR-12.2) |
| Hồ sơ nhà cung cấp, gửi lời mời | `/company/suppliers/:id` | `COMPANY_ADMIN` | UC-12 luồng 6a, UC-13 bước 1 đến 4 |
| Lời mời đã gửi | `/company/invitations` | `COMPANY_ADMIN` | UC-13 luồng 1a; kết quả UC-14 |
| Lời mời nhận được | `/supplier/invitations` | `SUPPLIER_ADMIN` | UC-14 bước 1, 2 |
| Chi tiết lời mời | `/supplier/invitations/:id` | `SUPPLIER_ADMIN` | UC-14 bước 3 đến 6, luồng 5a |
| Nhân viên | `/company/employees` | `COMPANY_ADMIN` | UC-04 bước 1 đến 5, luồng 3a đến 3d |
| Đặt mật khẩu | `/set-password?token=` | Khách (link trong email) | UC-04 bước 5, BR-04.9, BR-04.13 |

Hai trang tìm kiếm và hai trang hồ sơ dùng chung component; bản công khai nằm trong `PublicShell`, bản của Admin doanh nghiệp nằm trong `AppLayout`. Admin doanh nghiệp đã đăng nhập mở `/suppliers` hoặc `/suppliers/:id` thì được chuyển sang đường dẫn `/company/...` tương ứng (mục 8, đề xuất 5).

Menu: mục "Nhà cung cấp" của Admin doanh nghiệp sáng cho cả `/company/suppliers` và `/company/invitations`; mục "Khách hàng" của nhà cung cấp trỏ tới `/supplier/invitations` (mục 8, đề xuất 6). Đầu các trang này có một hàng liên kết theo cách của `menu-links.tsx`: "Tìm nhà cung cấp", "Lời mời đã gửi" (doanh nghiệp).

## 2. UC-12 Tìm kiếm và xem hồ sơ nhà cung cấp

### 2.1. Luồng thao tác

1. Người dùng mở "Tìm nhà cung cấp". Admin doanh nghiệp: ô khu vực điền sẵn Tỉnh và Phường/Xã của công ty (`defaultWard` trong phản hồi), đổi hoặc xóa được (BR-12.2). Khách: ô khu vực trống.
2. Trang hiện ngay danh sách theo bộ lọc mặc định, sắp theo giá tham khảo tăng dần.
3. Bộ lọc: ô tìm theo tên, Tỉnh và Phường/Xã (dùng lại `ProvinceWardFields`), "Số suất cần" (số, so với năng lực tối đa), ô đánh dấu "Có suất chay", ô chọn Ca phục vụ (danh mục loại bữa), "Giá tối đa mỗi suất" (đồng), ô chọn "Sắp xếp" (Giá tăng dần, Giá giảm dần). Nút "Tìm".
4. Có từ khóa thì backend bỏ khu vực mặc định (BR-12.7); frontend vẫn gửi `wardId` nếu người dùng tự chọn khu vực.
5. Thẻ kết quả: ảnh đại diện (không có thì chữ cái đầu), tên hiển thị, nhãn "Đã xác minh", khu vực giao (tối đa ba tên Phường/Xã, còn lại ghi "và <n> nơi khác"), năng lực "<min> đến <max> suất", loại hình ("Mặn", "Mặn, chay"), ca phục vụ, khoảng giá "<thấp nhất> đến <cao nhất> đ/suất" kèm chữ nhỏ "Giá tham khảo", hoặc "Chưa có giá tham khảo" (BR-12.6). Bấm thẻ mở hồ sơ.
6. Mỗi trang 20 thẻ, nút "Xem thêm" ở cuối khi còn trang sau (mục 8, đề xuất 3).
7. Hồ sơ chi tiết dùng lại `SupplierProfileView` của UC-11: thông tin, năng lực, khu vực giao, ca phục vụ, gói mẫu kèm cơ cấu tóm tắt và giá tham khảo, ảnh thực đơn mẫu, ngày xác minh, nhãn "Giấy chứng nhận an toàn thực phẩm còn hiệu lực" nếu có. Dưới khối giá là câu "Giá tham khảo. Giá chính thức theo bảng giá hai bên xác nhận."
8. Nút "Gửi lời mời hợp tác" ở đầu hồ sơ:
   - Khách: hộp thoại câu 6b.2 "Vui lòng đăng nhập hoặc đăng ký tài khoản doanh nghiệp để gửi lời mời." với hai nút "Đăng nhập" (`/login`), "Đăng ký doanh nghiệp" (`/register/company`).
   - Admin doanh nghiệp: sang UC-13 (mục 3). Khi `relation = PARTNER` thì không có nút, thay bằng nhãn "Đang hợp tác" (BR-12.8).

### 2.2. Trạng thái

| Trạng thái | Hiển thị |
|---|---|
| Đang tải | Khung xương ba thẻ |
| Danh sách rỗng | Câu 4.1 "Không tìm thấy nhà cung cấp phù hợp. Hãy thử nới rộng bộ lọc." |
| Hồ sơ 404 | Câu 6.1 "Nhà cung cấp hiện không công khai." kèm liên kết "Quay lại tìm kiếm" |
| Lỗi mạng | Khung báo lỗi chung có nút "Thử lại" |

Điện thoại: bộ lọc gập trong nút "Bộ lọc" phía trên danh sách; thẻ một cột. Máy tính: bộ lọc ở cột trái, thẻ hai cột.

## 3. UC-13 Gửi lời mời hợp tác

### 3.1. Luồng thao tác

1. Admin bấm "Gửi lời mời hợp tác" trên hồ sơ. Frontend gọi API kiểm trước.
2. 409 câu 2.1 "Đã có lời mời đang chờ giữa hai bên." hiện trong khung báo kèm liên kết "Xem lời mời" tới `/company/invitations?highlight=<invitationId>`; 409 câu 2.2 "Doanh nghiệp đang hợp tác với nhà cung cấp này." hiện trong khung báo. Không mở biểu mẫu.
3. Hợp lệ: mở hộp thoại "Gửi lời mời hợp tác tới <tên NCC>":
   - Khối chỉ đọc "Doanh nghiệp": tên pháp lý, mã số thuế, địa chỉ.
   - Khối "Người liên hệ": Họ tên, Số điện thoại, Email, điền sẵn từ tài khoản đang đăng nhập, sửa được.
   - "Yêu cầu kèm theo": hai ô đánh dấu "Gửi thực đơn mẫu", "Gửi bảng giá".
   - "Lời nhắn": ô nhiều dòng, tối đa 1000 ký tự, không bắt buộc.
   - Nút "Gửi", "Hủy".
4. Gửi thành công: đóng hộp thoại, toast "Đã gửi lời mời hợp tác tới <tên NCC>.", nút trên hồ sơ đổi thành nhãn "Đã gửi lời mời" kèm liên kết "Xem lời mời".
5. Thiếu người liên hệ: lỗi dưới từng ô, câu chung 4.1 "Vui lòng nhập họ tên, số điện thoại và email người liên hệ." ở đầu biểu mẫu.

Lời mời đã gửi (`/company/invitations`): danh sách mới nhất trên cùng; mỗi dòng: tên nhà cung cấp (liên kết tới hồ sơ), ngày gửi, nhãn trạng thái (Đã gửi, Đã xem, Đã chấp nhận, Đã từ chối, Đã hủy), lý do từ chối khi `DECLINED`. Dòng `SENT`, `VIEWED` có nút "Hủy" mở hộp xác nhận "Hủy lời mời gửi tới <tên NCC>?"; xong thì toast "Đã hủy lời mời." Tham số `highlight` làm nổi dòng tương ứng. Lọc theo trạng thái bằng ô chọn (Tất cả, Đang chờ, Đã chấp nhận, Đã từ chối, Đã hủy). Rỗng: "Chưa gửi lời mời nào." kèm liên kết "Tìm nhà cung cấp".

### 3.2. Biểu mẫu

| Ô | Kiểm tra (Zod và backend) | Câu lỗi |
|---|---|---|
| Họ tên người liên hệ | Bắt buộc, tối đa 255 | Câu 4.1 |
| Số điện thoại | Bắt buộc, định dạng Q-90 (dùng lại schema của đăng ký) | Câu 4.1; sai định dạng dùng câu sẵn có |
| Email | Bắt buộc, định dạng email | Câu 4.1; sai định dạng dùng câu sẵn có |
| Lời nhắn | Tối đa 1000 ký tự | "Lời nhắn tối đa 1000 ký tự." |

## 4. UC-14 Phản hồi lời mời hợp tác

### 4.1. Luồng thao tác

1. Nhà cung cấp mở "Khách hàng", trang "Lời mời hợp tác" hiện danh sách mới nhất trên cùng: tên doanh nghiệp, ngày gửi, nhãn trạng thái. Dòng `SENT` in đậm và có nhãn "Mới". Lọc theo trạng thái như phía doanh nghiệp.
2. Bấm một dòng mở trang chi tiết: thông tin doanh nghiệp (tên pháp lý, mã số thuế, địa chỉ, quy mô nhân sự), người liên hệ (họ tên, số điện thoại, email; số điện thoại và email là liên kết `tel:`, `mailto:`), yêu cầu kèm theo (dạng nhãn), lời nhắn, ngày gửi. Lần mở đầu chuyển `SENT` sang `VIEWED` (backend làm khi đọc chi tiết).
3. Lời mời `SENT`, `VIEWED`: hai nút "Chấp nhận" và "Từ chối".
   - "Chấp nhận" mở hộp xác nhận "Chấp nhận lời mời của <tên doanh nghiệp>? Hai bên sẽ có quan hệ hợp tác để báo giá và lập hợp đồng." Xong: toast "Đã chấp nhận lời mời của <tên doanh nghiệp>.", trang hiện khung "Hai bên đã có quan hệ hợp tác." kèm nút "Gửi bảng giá" (tới `/supplier/contracts`, trang giữ chỗ của UC-16 cho tới đợt 5).
   - "Từ chối" mở hộp thoại có ô "Lý do từ chối" (bắt buộc, tối đa 1000 ký tự). Trống: câu 5a.2.1 "Vui lòng nhập lý do từ chối." Xong: toast "Đã từ chối lời mời.", trang hiện lý do.
4. Lời mời đã bị hủy: nút ẩn, khung báo "Lời mời đã bị hủy." Nếu doanh nghiệp hủy đúng lúc nhà cung cấp bấm: API trả 409 câu 6.1, frontend hiện câu đó và tải lại chi tiết.
5. Lời mời `ACCEPTED`, `DECLINED`: chỉ xem, kèm ngày phản hồi (và lý do nếu từ chối).

### 4.2. Trang tổng quan nhà cung cấp

Thêm ô "Lời mời mới": số lời mời `SENT`, liên kết tới `/supplier/invitations` (sitemap mục 5.3, đợt 4). Bằng 0 thì ô ghi "Không có lời mời mới."

## 5. UC-04 Quản lý nhân viên doanh nghiệp

### 5.1. Luồng thao tác

1. Admin mở "Nhân viên". Bảng (máy tính) hoặc danh sách thẻ (điện thoại): mã NV, họ tên, phòng ban, email, vai trò (Admin, Nhân viên), trạng thái (Chờ đặt mật khẩu, Đang hoạt động, Đã vô hiệu hóa). Sắp theo mã NV. Ô chọn "Phòng ban" để lọc (Tất cả và các phòng ban của doanh nghiệp). Không phân trang (mục 8, đề xuất 9).
2. Nút "Thêm nhân viên" mở hộp thoại: Mã NV, Họ tên, Phòng ban, Email, Số điện thoại. Lưu xong: toast "Đã thêm nhân viên <họ tên> (<mã NV>).", dòng mới ở trạng thái "Chờ đặt mật khẩu".
3. Mỗi dòng có menu thao tác:
   - "Sửa": hộp thoại như thêm, ô Email chỉ đọc (Q-72). Lưu xong toast "Đã lưu thông tin nhân viên."
   - "Nâng lên Admin" hoặc "Hạ quyền Admin": hộp xác nhận; xong toast "Đã cập nhật quyền của <họ tên>."
   - "Vô hiệu hóa": hộp xác nhận "Vô hiệu hóa tài khoản <họ tên> (<mã NV>)? Nhân viên sẽ bị đăng xuất, các lượt đặt chưa chốt bị hủy, lịch sử đặt món được giữ." Xong toast "Đã vô hiệu hóa tài khoản <họ tên>."
   - "Kích hoạt lại" (chỉ dòng `DISABLED`): hộp xác nhận; xong toast câu 3d.2 "Đã kích hoạt lại tài khoản <họ tên> (<mã NV>)."
   - "Gửi lại email đặt mật khẩu" (chỉ dòng `PENDING_ACTIVATION`): xong toast "Đã gửi lại email đặt mật khẩu." (BR-04.9).
   - Dòng của chính người đang đăng nhập không có "Vô hiệu hóa" và "Hạ quyền Admin" (mục 8, đề xuất 10).
4. Ngoại lệ Admin cuối cùng: 409 câu 3b.2.1, 3c.2.1 "Doanh nghiệp phải còn ít nhất một Admin đang hoạt động." hiện bằng toast lỗi.
5. Mã NV trùng hoặc email đã dùng: 409 câu 4.1 "Mã NV đã tồn tại trong doanh nghiệp hoặc email đã được sử dụng." hiện ở đầu hộp thoại, giữ dữ liệu đã nhập.

### 5.2. Biểu mẫu nhân viên

| Ô | Kiểm tra | Câu lỗi |
|---|---|---|
| Mã NV | Bắt buộc, trim, tối đa 30 ký tự | "Vui lòng nhập mã nhân viên." |
| Họ tên | Bắt buộc, tối đa 255 | "Vui lòng nhập họ tên." |
| Phòng ban | Bắt buộc; ô nhập có gợi ý tên phòng ban sẵn có, tối đa 100; tên mới thì backend tạo phòng ban (so tên không phân biệt hoa thường) (mục 8, đề xuất 2) | "Vui lòng nhập phòng ban." |
| Email | Bắt buộc khi thêm, định dạng email; không gửi khi sửa | "Vui lòng nhập email." hoặc câu định dạng sẵn có |
| Số điện thoại | Bắt buộc, định dạng Q-90 | Câu sẵn có của đăng ký |

### 5.3. Trang đặt mật khẩu `/set-password?token=`

Ô "Mật khẩu mới", "Nhập lại mật khẩu" theo quy tắc Q-89 (dùng lại schema mật khẩu của đăng ký). Thành công: câu "Đã đặt mật khẩu. Bạn có thể đăng nhập." kèm nút "Đăng nhập". Token sai, đã dùng hoặc quá 24 giờ: câu "Link đặt mật khẩu không hợp lệ hoặc đã hết hạn. Vui lòng liên hệ Admin doanh nghiệp để được gửi lại." Bố cục như trang `/activate`.

### 5.4. Trang tổng quan Admin doanh nghiệp

Thêm ô nhắc "Cập nhật mã nhân viên tạm" khi hồ sơ nhân viên của người đang đăng nhập có mã `ADMIN-01` (BR-01.9, BR-04.10, sitemap mục 5.3), liên kết tới `/company/employees`. Ô thứ hai "Lời mời đang chờ": số lời mời `SENT`, `VIEWED` đã gửi, liên kết tới `/company/invitations`.

## 6. Thông báo (email)

Cả đợt chỉ gửi email qua `notification_outbox` (`EmailService.enqueue`, khóa chống trùng); thông báo trong hệ thống (chuông) làm ở UC-41 đợt 9, như UC-02 đã làm (mục 8, đề xuất 1).

| Sự kiện | Người nhận | Tiêu đề |
|---|---|---|
| Lời mời mới | Admin nhà cung cấp | "Lời mời hợp tác mới từ <tên doanh nghiệp>" |
| Doanh nghiệp hủy lời mời | Admin nhà cung cấp | "<tên doanh nghiệp> đã hủy lời mời hợp tác" |
| Nhà cung cấp chấp nhận | Các Admin doanh nghiệp đang hoạt động | "<tên NCC> đã chấp nhận lời mời hợp tác" |
| Nhà cung cấp từ chối | Các Admin doanh nghiệp đang hoạt động | "<tên NCC> đã từ chối lời mời hợp tác" (kèm lý do) |
| Thêm nhân viên, kích hoạt lại, gửi lại link | Nhân viên | "Đặt mật khẩu tài khoản <tên doanh nghiệp>" (link `/set-password?token=`, hạn 24 giờ) |
| Nâng, hạ quyền Admin | Nhân viên | "Quyền của bạn trên <tên doanh nghiệp> đã thay đổi" |

## 7. Kiểm thử giao diện

- Vitest: schema biểu mẫu lời mời, nhân viên, đặt mật khẩu; hàm định dạng khoảng giá và khu vực giao của thẻ.
- Playwright `e2e/supplier-search.spec.ts`: khách tìm và mở hồ sơ, bấm mời thì thấy câu 6b.2; Admin doanh nghiệp thấy khu vực mặc định, tìm theo tên không dấu.
- Playwright `e2e/invitation.spec.ts`: doanh nghiệp gửi lời mời, gửi lần hai thấy câu 2.1; nhà cung cấp mở (thành `VIEWED`), từ chối thiếu lý do, từ chối có lý do; lời mời mới, doanh nghiệp hủy; lời mời mới, nhà cung cấp chấp nhận, hồ sơ hiện "Đang hợp tác".
- Playwright `e2e/employees.spec.ts`: thêm nhân viên, trùng mã, đặt mật khẩu bằng token đọc từ cơ sở dữ liệu kiểm thử rồi đăng nhập, nâng quyền, vô hiệu hóa (đăng nhập bị chặn), kích hoạt lại, chặn hạ quyền Admin cuối cùng.
- Ảnh hai cỡ màn hình cho các trang mới; thêm vào `e2e/responsive.spec.ts`.

## 8. Cần xác nhận

| Số | Vấn đề | Đề xuất |
|---|---|---|
| 1 | Thông báo trong hệ thống (chuông) cho lời mời, kết quả phản hồi, đổi quyền | Đợt 4 chỉ gửi email qua outbox; chuông làm ở UC-41 đợt 9 (`shortcut` như UC-02) |
| 2 | Phòng ban: đặc tả không có UC quản lý phòng ban | Ô nhập có gợi ý trong biểu mẫu nhân viên; tên chưa có thì tạo phòng ban mới cho doanh nghiệp. Không làm trang sửa, xóa phòng ban |
| 3 | Phân trang kết quả tìm kiếm | 20 thẻ mỗi lần, nút "Xem thêm" |
| 4 | Tìm không dấu (BR-12.7) | Cột `supplier.search_text` chuẩn hóa ở Java (`Normalizer`, `đ` thành `d`), cập nhật khi lưu hồ sơ UC-11 và khi đổi tên pháp lý (UC-06, UC-11 luồng 1a); không dùng extension `unaccent` |
| 5 | Admin doanh nghiệp mở `/suppliers` | Chuyển sang `/company/suppliers` để có menu và khu vực mặc định; vai trò khác (nhà cung cấp, quản trị) xem như khách, không có nút mời |
| 6 | Vị trí trang lời mời trong menu | Doanh nghiệp: mục "Nhà cung cấp" gồm hai trang tìm kiếm và lời mời đã gửi. Nhà cung cấp: mục "Khách hàng" trỏ tới `/supplier/invitations`; danh sách doanh nghiệp đang hợp tác (`/supplier/customers`, `/company/partners`) để tới đợt 5 khi UC-16 cần chọn quan hệ hợp tác |
| 7 | Nút "Gửi bảng giá" sau khi chấp nhận | Có nút, trỏ tới trang giữ chỗ `/supplier/contracts` cho tới UC-16 |
| 8 | Hủy lượt đặt `PLACED` khi vô hiệu hóa (BR-04.7) | Chưa có module đặt món; để một hàm rỗng có ghi chú `shortcut`, nối vào ở UC-32 đợt 7 |
| 9 | Danh sách nhân viên | Không phân trang, không ô tìm; chỉ lọc phòng ban như đặc tả |
| 10 | Admin tự vô hiệu hóa hoặc tự hạ quyền | Ẩn hai thao tác này trên dòng của chính mình (frontend) và backend trả 400 "Không thể tự vô hiệu hóa hoặc hạ quyền chính mình." để tránh tự khóa ngoài ý muốn |
| 11 | Số điện thoại nhân viên | Bắt buộc như hướng dẫn UC-04 |
| 12 | Ô nhắc `ADMIN-01` và ô "Lời mời đang chờ" trên trang tổng quan doanh nghiệp | Làm trong đợt này (mục 5.4) |

## 9. Hợp đồng API

Quy ước lỗi như các đợt trước: `ProblemDetail` có `detail` là câu thông báo, `errors` theo trường khi 400. Mọi endpoint ngoài `/api/public/**` lọc theo `companyId` hoặc `supplierId` của người gọi; bản ghi của tổ chức khác trả 404 (0.5).

### 9.1. Thay đổi cơ sở dữ liệu (V12)

| Bảng | Thay đổi | Nguồn |
|---|---|---|
| `supplier` | Thêm `search_text VARCHAR(600)` (tên hiển thị và tên pháp lý đã chuẩn hóa), cập nhật cho dữ liệu sẵn có trong migration hoặc khi khởi động | BR-12.7 |
| `invitation` | Thêm `created_at TIMESTAMPTZ NOT NULL`, `responded_at TIMESTAMPTZ`, `decline_reason TEXT`, `version BIGINT NOT NULL DEFAULT 0`; `status` NOT NULL | UC-13, UC-14 |
| `invitation` | `CREATE UNIQUE INDEX ux_invitation_pending ON invitation (company_id, supplier_id) WHERE status IN ('SENT','VIEWED')` | BR-13.2, NFR-07 |
| `partnership` | `CREATE UNIQUE INDEX ux_partnership_active ON partnership (company_id, supplier_id) WHERE status = 'ACTIVE'` | BR-14.2 |
| `employee` | `CREATE UNIQUE INDEX ux_employee_company_code ON employee (company_id, employee_code)` | BR-04.1 |
| `department` | `CREATE UNIQUE INDEX ux_department_company_name ON department (company_id, lower(name))` | Đề xuất 2 |

Cập nhật `design/tools/domain_model.py`, `design/database/schema.sql` theo các cột mới. Đợt này dựa trên mô hình địa chỉ mới (`design/database/thiet-ke-lai-dia-chi.md`, V11): Phường/Xã của công ty là `company.address.ward`, `WardResponse { id, name, provinceId, provinceName }`; các thay đổi của đợt 4 vì vậy đánh số V12.

### 9.2. UC-12 (công khai, đọc JWT nếu có)

| Phương thức | Đường dẫn | Vai trò | Request | Response, lỗi |
|---|---|---|---|---|
| GET | `/api/public/suppliers` | Khách, mọi vai trò | Query: `q`, `wardId`, `minCapacity`, `vegetarian` (boolean), `mealTypeId`, `maxPrice`, `sort` (`price_asc` mặc định, `price_desc`), `page` (từ 0) | 200 `SupplierSearchResponse { items: SupplierCard[], page, totalPages, totalItems, defaultWard: WardResponse \| null }`. `SupplierCard { id, displayName, hasAvatar, verified: true, deliveryWards: string[], minCapacity, maxCapacity, servesVegetarian, mealTypes: string[], minPrice: number \| null, maxPrice: number \| null }`. 400 tham số sai kiểu |
| GET | `/api/public/suppliers/{id}` | Khách, mọi vai trò | | 200 `PublicSupplierProfile { id, displayName, hasAvatar, businessContact, deliveryWards: WardResponse[], minCapacity, maxCapacity, servesVegetarian, mealTypes, kitchen { name, address, wardName, dailyOutput, prepTimeNote } , menuPhotoIds: number[], verifiedAt, foodSafetyCertValid: boolean, samplePackages: { code, name, structureSummary: string[], samplePrice }[], minPrice, maxPrice, relation }`; `relation`: `GUEST` (không phải Admin doanh nghiệp), `NONE`, `PENDING_INVITATION`, `PARTNER`; `pendingInvitationId` khi `PENDING_INVITATION`. 404 câu 6.1 "Nhà cung cấp hiện không công khai." |
| GET | `/api/public/suppliers/{id}/avatar` | Như trên | | Ảnh `inline`, `X-Content-Type-Options: nosniff`; 404 cùng điều kiện hiển thị |
| GET | `/api/public/suppliers/{id}/menu-photos/{photoId}` | Như trên | | Như trên; ảnh không thuộc nhà cung cấp 404 |

Quy tắc:

- Hiển thị (BR-12.1): `status = VERIFIED`, tên hiển thị không trống, có ít nhất một khu vực giao, có `min_capacity`, `max_capacity`, có ít nhất một ca phục vụ (cùng điều kiện `Supplier.missingProfileFields()`, viết thành điều kiện SQL).
- Lọc (BR-12.3): `wardId` có trong `supplier_ward`; `max_capacity >= minCapacity`; `vegetarian=true` thì `serves_vegetarian`; `mealTypeId` có trong `supplier_meal_type`; `maxPrice`: `min(template_price_item.sample_price) <= maxPrice`, không có giá mẫu thì không khớp.
- Khu vực mặc định (BR-12.2, BR-12.7): người gọi là `COMPANY_ADMIN`, không có `q`, không truyền `wardId` thì dùng Phường/Xã của công ty; `defaultWard` luôn trả Phường/Xã công ty với `COMPANY_ADMIN`, null với người khác. Frontend lần tải đầu không gửi `wardId`, sau đó gửi đúng giá trị trên ô (gửi `wardId` rỗng khi người dùng xóa ô; backend hiểu tham số có mặt nhưng rỗng là "mọi khu vực").
- Sắp (BR-12.4): theo giá mẫu thấp nhất, `NULLS LAST` cả hai chiều, bằng nhau theo `display_name`.
- Tìm tên (BR-12.7): chuẩn hóa `q` cùng cách với `search_text`, so `like '%q%'`.
- Hồ sơ (BR-12.8): không hiển thị thì chỉ trả khi người gọi là `COMPANY_ADMIN` có `partnership` `ACTIVE` với nhà cung cấp, không thì 404 câu 6.1.
- DTO công khai không chứa mã số thuế, tên pháp lý, giấy phép, người liên hệ đăng ký, trạng thái nội bộ. Gói mẫu lấy từ `template_price_item` của nhà cung cấp (trống cho tới UC-16).

### 9.3. UC-13 (`COMPANY_ADMIN`)

| Phương thức | Đường dẫn | Request | Response, lỗi |
|---|---|---|---|
| GET | `/api/company/invitations/prefill?supplierId=` | | 200 `{ supplier { id, displayName }, company { legalName, taxCode, address }, contact { name, phone, email } }`. 404 nhà cung cấp không `VERIFIED` hoặc không hiển thị (câu 6.1). 409 câu 2.1 "Đã có lời mời đang chờ giữa hai bên." kèm thuộc tính `invitationId`; 409 câu 2.2 "Doanh nghiệp đang hợp tác với nhà cung cấp này." |
| POST | `/api/company/invitations` | `{ supplierId, contactName, contactPhone, contactEmail, requestSampleMenu, requestPriceList, message }` | 201 `{ id, message: "Đã gửi lời mời hợp tác tới <tên NCC>." }`. 400 câu 4.1 kèm `errors` theo trường; 400 lời nhắn quá 1000 ký tự; 404, 409 như trên (kiểm lại trong giao dịch; vi phạm `ux_invitation_pending` đổi thành câu 2.1, vi phạm do có quan hệ thành câu 2.2) |
| GET | `/api/company/invitations?status=` | `status`: `PENDING` (SENT, VIEWED), `ACCEPTED`, `DECLINED`, `CANCELLED`, trống là tất cả | 200 `SentInvitation[] { id, supplierId, supplierName, createdAt, status, respondedAt, declineReason }`, mới nhất trước |
| POST | `/api/company/invitations/{id}/cancel` | | 200 `SentInvitation`. 404 không thuộc doanh nghiệp; 409 "Lời mời không còn ở trạng thái chờ phản hồi." khi không phải `SENT`, `VIEWED` (kể cả xung đột `@Version` với lần chấp nhận) |

Hàm `cancelPendingByCompany(companyId)` trong service lời mời để UC-42 gọi (BR-13.7); chưa có nơi gọi trong đợt này.

### 9.4. UC-14 (`SUPPLIER_ADMIN`)

| Phương thức | Đường dẫn | Request | Response, lỗi |
|---|---|---|---|
| GET | `/api/supplier/invitations?status=` | Như phía doanh nghiệp | 200 `ReceivedInvitation[] { id, companyName, createdAt, status }`, mới nhất trước |
| GET | `/api/supplier/invitations/{id}` | | 200 `InvitationDetail { id, status, createdAt, respondedAt, declineReason, company { legalName, taxCode, address, workforceSize }, contact { name, phone, email }, requestSampleMenu, requestPriceList, message, partnershipId }`; `SENT` chuyển `VIEWED` trong cùng yêu cầu (BR-14.1). 404 không thuộc nhà cung cấp |
| POST | `/api/supplier/invitations/{id}/accept` | | 200 `InvitationDetail` có `partnershipId`. Một giao dịch: đổi `ACCEPTED`, `responded_at`, tạo `partnership` `ACTIVE` (`started_at = now`), xếp email. 409 câu 6.1 "Lời mời đã bị hủy." khi `CANCELLED` (kể cả xung đột `@Version` với lần hủy); 409 "Lời mời đã được phản hồi." khi `ACCEPTED`, `DECLINED`; 404 |
| POST | `/api/supplier/invitations/{id}/decline` | `{ reason }` | 200 `InvitationDetail`. 400 câu 5a.2.1 "Vui lòng nhập lý do từ chối." (trống sau trim), 400 lý do quá 1000 ký tự; 409, 404 như trên |
| GET | `/api/supplier/invitations/new-count` | | 200 `{ count }` số lời mời `SENT` (ô trang tổng quan) |

### 9.5. UC-04 (`COMPANY_ADMIN`, trừ đặt mật khẩu)

| Phương thức | Đường dẫn | Request | Response, lỗi |
|---|---|---|---|
| GET | `/api/company/employees?departmentId=` | | 200 `EmployeeRow[] { id, employeeCode, fullName, departmentId, departmentName, email, phone, role: COMPANY_ADMIN \| EMPLOYEE, status, self: boolean }`, sắp theo mã NV |
| GET | `/api/company/departments` | | 200 `{ id, name }[]` sắp theo tên |
| POST | `/api/company/employees` | `{ employeeCode, fullName, departmentName, email, phone }` | 201 `{ employee: EmployeeRow, message: "Đã thêm nhân viên <họ tên> (<mã NV>)." }`. Tạo phòng ban nếu chưa có, `employee`, `user_account` (`COMPANY` account, `PENDING_ACTIVATION`, vai trò `EMPLOYEE`), token `SET_PASSWORD` 24 giờ, email. 400 `errors` theo trường; 409 câu 4.1 "Mã NV đã tồn tại trong doanh nghiệp hoặc email đã được sử dụng." (kiểm trước và bắt vi phạm `ux_employee_company_code`, `ux_user_account_email`) |
| PUT | `/api/company/employees/{id}` | `{ employeeCode, fullName, departmentName, phone }` | 200 `EmployeeRow`. 400; 409 câu 4.1 khi mã trùng; 404. Đổi họ tên, số điện thoại cập nhật cả `user_account` |
| POST | `/api/company/employees/{id}/role` | `{ role: COMPANY_ADMIN \| EMPLOYEE }` | 200 `EmployeeRow`. Khóa `company` (`PESSIMISTIC_WRITE`) rồi đếm Admin `ACTIVE`; 409 câu 3b.2.1 khi hạ Admin cuối; 400 câu tự hạ quyền (đề xuất 10); 404. Email báo nhân viên |
| POST | `/api/company/employees/{id}/disable` | | 200 `EmployeeRow`. Khóa `company`, 409 câu 3c.2.1 khi là Admin `ACTIVE` cuối; 400 câu tự vô hiệu hóa; chuyển `DISABLED`, thu hồi mọi refresh token của tài khoản, gọi hàm hủy lượt đặt (rỗng, đề xuất 8); 404 |
| POST | `/api/company/employees/{id}/enable` | | 200 `{ employee, message: "Đã kích hoạt lại tài khoản <họ tên> (<mã NV>)." }`. Chỉ từ `DISABLED`, không thì 409 "Trạng thái đã thay đổi, vui lòng tải lại."; chuyển `ACTIVE`, token `SET_PASSWORD` mới (vô hiệu token cũ), email; 404 |
| POST | `/api/company/employees/{id}/resend-setup` | | 204. Chỉ `PENDING_ACTIVATION`, không thì 409 như trên; token mới, token cũ hết hiệu lực, email |
| POST | `/api/public/password/set` | `{ token, password }` | 200 `{ message: "Đã đặt mật khẩu. Bạn có thể đăng nhập." }`. Token `SET_PASSWORD` hợp lệ: lưu mật khẩu, `PENDING_ACTIVATION` thành `ACTIVE` (đang `ACTIVE` sau kích hoạt lại thì giữ), đánh dấu token đã dùng. 400 mật khẩu sai quy tắc Q-89 (`errors.password`); 410 câu mục 5.3 khi token sai, đã dùng, hết hạn, hoặc tài khoản `DISABLED` |
| GET | `/api/company/dashboard` | | 200 `{ tempEmployeeCode: boolean, pendingInvitations: number }` (mục 5.4) |

Đường dẫn dùng tiền tố `/api/company/**` (vai trò `COMPANY_ADMIN`) và `/api/supplier/**` (vai trò `SUPPLIER_ADMIN`) theo vai trò người gọi, khác đường dẫn trong hướng dẫn tự code (`/api/account/employees`, `/api/supplier/invitations/sent`); hướng dẫn sẽ sửa theo mã ở đợt viết hướng dẫn cuối.
