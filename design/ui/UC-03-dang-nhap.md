# Thiết kế giao diện: UC-03 Đăng nhập

> Đầu ra của bước "Trước khi lập trình giao diện" (`docs/dev-guides/quy-tac-phat-trien.md` mục 3.1). Viết ngày 19/11/2026 theo đặc tả UC-03 và theo mã tham khảo đã làm trước khi có quy tắc này (`development/frontend`). Trạng thái: chờ Mai Văn Khai xác nhận. Phần dùng chung (bộ component, màu, phông, cỡ màn hình) xem `design/ui/README.md`.

## 1. Các trang

| Trang | Đường dẫn | Ai vào được | Nguồn |
|---|---|---|---|
| Đăng nhập | `/login` | Khách; người đã đăng nhập vào trang này thì được chuyển tới trang chủ của mình | UC-03 bước 1, 2 |
| Quên mật khẩu | `/forgot-password` | Khách | UC-03 luồng 3a (trang thật thuộc UC-41; hiện là trang giữ chỗ) |
| Trang chủ quản trị nền tảng | `/admin` | `PLATFORM_ADMIN` | UC-03 bước 5 |
| Trang chủ nhà cung cấp | `/supplier` | `SUPPLIER_ADMIN` | UC-03 bước 5 |
| Trang chủ Admin doanh nghiệp | `/company` | `COMPANY_ADMIN` | UC-03 bước 5 |
| Trang chủ nhân viên (thực đơn) | `/employee/menu` | `EMPLOYEE` | UC-03 bước 5 |
| Gốc | `/` | Mọi người | Chuyển tới trang chủ theo vai trò, chưa đăng nhập thì tới `/login` |

Bốn trang chủ hiện chỉ có tiêu đề; nội dung thật làm ở UC-04, UC-32, UC-11, UC-06.

## 2. Luồng thao tác

Luồng chính (UC-03 bước 1 đến 5):

1. Người dùng mở `/login` (hoặc mở một trang cần đăng nhập và được chuyển tới đây).
2. Trang hiện biểu mẫu Email, Mật khẩu, nút "Đăng nhập", liên kết "Quên mật khẩu".
3. Người dùng nhập và bấm "Đăng nhập". Nút bị khóa trong lúc chờ phản hồi.
4. Đăng nhập thành công: chuyển tới trang chủ theo vai trò. Admin doanh nghiệp có cả vai trò nhân viên nhưng vào trang quản lý doanh nghiệp.

Luồng thay thế:

- 3a: bấm "Quên mật khẩu" thì sang `/forgot-password`.
- 5a: bấm "Đăng xuất" ở thanh đầu trang của mọi trang sau đăng nhập; quay về `/login`, trang hiện "Bạn đã đăng xuất."
- 5b: quá 30 phút không thao tác, lần gọi API kế tiếp không làm mới được phiên; quay về `/login`, trang hiện "Phiên làm việc đã hết hạn. Vui lòng đăng nhập lại."
- Tải lại trang khi phiên còn hiệu lực: giữ đăng nhập (phiên khôi phục bằng cookie), không phải đăng nhập lại.
- Vào trang của vai trò khác (vd nhân viên mở `/admin`): chuyển về trang chủ của mình.

Ngoại lệ (câu hiện dưới biểu mẫu, đúng chữ của đặc tả):

| Ngoại lệ | Câu thông báo |
|---|---|
| 4.1 Sai email hoặc mật khẩu | "Email hoặc mật khẩu không đúng." |
| 4.2 Chưa kích hoạt | "Tài khoản chưa được kích hoạt. Vui lòng kiểm tra email." |
| 4.3 Bị vô hiệu hóa | "Tài khoản đã bị vô hiệu hóa. Vui lòng liên hệ quản trị của tổ chức." |
| 4.4 Sai 5 lần liên tiếp | "Bạn đã nhập sai quá số lần cho phép. Vui lòng thử lại sau 15 phút." |
| 4.5 Doanh nghiệp bị khóa | "Tài khoản của tổ chức đã bị khóa. Vui lòng liên hệ quản trị nền tảng." |

Kiểm tại trình duyệt trước khi gửi: bỏ trống email thì "Vui lòng nhập email."; email sai dạng thì "Email không đúng định dạng."; bỏ trống mật khẩu thì "Vui lòng nhập mật khẩu." (cùng câu với backend).

## 3. Bố cục

Trang đăng nhập (giống nhau ở hai cỡ màn hình, chỉ khác độ rộng):

```
+--------------------------------------+
|              (giữa màn hình)         |
|   +------------------------------+   |
|   | Đăng nhập                    |   |
|   | [Bạn đã đăng xuất.]  (nếu có) |   |
|   | Email                        |   |
|   | [__________________________] |   |
|   | Mật khẩu                     |   |
|   | [__________________________] |   |
|   | (câu lỗi của backend)        |   |
|   | [        Đăng nhập         ] |   |
|   | Quên mật khẩu        Đăng ký |   |
|   +------------------------------+   |
+--------------------------------------+
```

- Nền đen toàn trang (trang công khai, `he-thong-giao-dien.md` mục 5); thẻ trắng rộng tối đa 384 px, căn giữa theo cả hai chiều; trên điện thoại 375 px thẻ chiếm hết bề ngang trừ lề 16 px mỗi bên. Nút "Đăng nhập" màu đen rộng hết thẻ.
- Thông báo sau đăng xuất hoặc hết phiên: ô nền xanh nhạt `bg-status-info-bg`, chữ `text-status-info` ở đầu thẻ.
- Lỗi của từng ô: dưới ô, màu `destructive`, ô có viền đỏ. Lỗi từ backend: ô nền đỏ nhạt dưới biểu mẫu, chữ `destructive`, `role="alert"`.

Trang sau đăng nhập:

```
+--------------------------------------------------------------+
| Nguyễn Thị Lan · Công ty An Phát                [Đăng xuất]  |
+--------------------------------------------------------------+
| Tiêu đề trang chủ theo vai trò                               |
```

- Thanh đầu trang đen trong mờ: biểu tượng ứng dụng (ô vàng), tên ứng dụng, họ tên, tên tổ chức màu xám, nút "Đăng xuất" dạng nhạt chữ trắng ở bên phải. Dưới 640 px chỉ còn biểu tượng và nút "Đăng xuất".

## 4. Trạng thái

| Trạng thái | Hiển thị |
|---|---|
| Đang khôi phục phiên khi mở ứng dụng | "Đang tải…" thay cho nội dung trang cần đăng nhập |
| Đang gửi đăng nhập | Nút "Đăng nhập" bị khóa |
| Lỗi | Như mục 2 (câu của đặc tả) |
| Dữ liệu trống | Không áp dụng |

## 5. Kiểm thử giao diện

- Vitest: biểu mẫu báo thiếu dữ liệu và hiện câu của backend; chọn trang chủ theo vai trò; làm mới token một lần, gửi lại khi gặp 401, báo hết phiên.
- Playwright (End-to-End và Responsive, `development/frontend/e2e/`): đăng nhập sai rồi đúng, vào đúng trang chủ, tải lại vẫn giữ phiên, đăng xuất hiện đúng câu, chưa đăng nhập mở trang quản trị thì về `/login`; không tràn ngang ở 375 x 812 và 1280 x 800.

Kịch bản đăng nhập có cho tài khoản quản trị nền tảng và, từ 19/11/2026, cho Admin doanh nghiệp vừa đăng ký và kích hoạt qua UC-01 (`e2e/register-company.spec.ts`, vào `/company`). Trang chủ nhà cung cấp chờ UC-02; trang chủ nhân viên chờ UC-04. Hai trang này đã được kiểm ở test backend và Vitest (`homePath`, `primaryRole`). Liên kết "Đăng ký" ở cuối thẻ dẫn tới `/register` (UC-01).
