# Thiết kế giao diện: UC-01 Đăng ký tài khoản doanh nghiệp

> Đầu ra của bước "Trước khi lập trình giao diện" (`docs/dev-guides/quy-tac-phat-trien.md` mục 3.1). Viết ngày 19/11/2026 theo đặc tả UC-01 (kèm BR-01.11, Q-89, Q-90) và API backend đã làm trong `development/backend`. Trạng thái: Mai Văn Khai xác nhận ngày 19/11/2026; chốt mục 7 như ghi ở đó. Phần dùng chung xem `design/ui/README.md`.

## 1. Các trang

| Trang | Đường dẫn | Ai vào được | Nguồn |
|---|---|---|---|
| Chọn loại đăng ký | `/register` | Khách (đã đăng nhập thì chuyển về trang chủ của mình) | UC-01 bước 1 |
| Đăng ký doanh nghiệp | `/register/company` | Khách | UC-01 bước 2 đến 5 |
| Kích hoạt tài khoản | `/activate?token=…` | Khách (mở từ link trong email) | UC-01 bước 6, 7 |
| Đăng nhập (đã có, UC-03) | `/login` | Khách | Thêm liên kết "Đăng ký"; hiện câu "Kích hoạt tài khoản thành công." sau bước 7 |

Lựa chọn "Nhà cung cấp" ở trang `/register` dẫn tới trang của UC-02 (làm sau; trước mắt là trang giữ chỗ).

## 2. Luồng thao tác

Luồng chính:

1. Ở `/login` hoặc trang công khai, khách bấm "Đăng ký", tới `/register`, chọn "Dành cho công ty".
2. `/register/company` hiện biểu mẫu hai nhóm: thông tin công ty, thông tin người liên hệ (BR-01.10).
3. Khách nhập và bấm "Đăng ký". Nút bị khóa trong lúc gửi.
4. Thành công: biểu mẫu được thay bằng khung thông báo "Vui lòng kiểm tra email để kích hoạt tài khoản." kèm nút "Gửi lại email kích hoạt" (luồng 6a).
5. Khách mở email, bấm link; trang `/activate` gửi token lên backend, hiện "Đang kích hoạt…".
6. Kích hoạt thành công: chuyển tới `/login`, trang đăng nhập hiện "Kích hoạt tài khoản thành công."; khách đăng nhập và vào trang quản lý doanh nghiệp (UC-03).

Chọn Tỉnh/Thành phố trước, ô Phường/Xã mới mở và chỉ liệt kê Phường/Xã của tỉnh đã chọn (BR-01.2). Đổi tỉnh thì ô Phường/Xã bị xóa lựa chọn cũ.

Luồng thay thế:

- 6a: bấm "Gửi lại email kích hoạt" (ở khung thông báo bước 4, ở câu 4.4, ở câu 7.1): gửi lại tới email đã khai, link cũ hết hiệu lực. Hiện câu xác nhận ngắn (xem mục 5, cần chốt câu chữ).
- 6b: bản đăng ký quá 7 ngày bị hủy tự động; không có màn hình riêng. Link cũ khi đó nhận câu 7.1 nhưng không có nút gửi lại.

Ngoại lệ (câu đúng chữ của đặc tả):

| Ngoại lệ | Câu thông báo | Hiển thị |
|---|---|---|
| 4.1 Thiếu hoặc sai định dạng | "Vui lòng kiểm tra lại các trường được đánh dấu." | Câu chung dưới biểu mẫu; từng ô sai có viền đỏ và câu riêng dưới ô (mục 3) |
| 4.2 Mã số thuế đã thuộc doanh nghiệp đã kích hoạt | "Mã số thuế đã được đăng ký. Vui lòng liên hệ quản trị nền tảng để xác minh quyền sở hữu." | Khung lỗi dưới biểu mẫu |
| 4.3 Email đã có tài khoản | "Email đã được sử dụng." | Dưới ô Email, ô có viền đỏ |
| 4.4 Mã số thuế đang chờ kích hoạt | "Mã số thuế đang chờ kích hoạt. Link kích hoạt đã gửi tới l\*\*\*@anphat.vn." | Khung lỗi dưới biểu mẫu, kèm nút "Gửi lại link" |
| 7.1 Link hết hạn hoặc đã dùng | "Link kích hoạt không còn hiệu lực." | Trang `/activate`, kèm nút "Gửi lại email kích hoạt" khi bản đăng ký còn chờ |
| 7.2 Mã số thuế vừa bị doanh nghiệp khác kích hoạt | "Mã số thuế đã được đăng ký. Vui lòng liên hệ quản trị nền tảng để xác minh quyền sở hữu." | Trang `/activate`, kèm liên kết về trang đăng ký |

## 3. Biểu mẫu và kiểm dữ liệu

| Nhóm | Ô | Kiểu nhập | Kiểm tại trình duyệt (trùng câu với backend) |
|---|---|---|---|
| Thông tin công ty | Tên pháp lý | Chữ | Bắt buộc: "Vui lòng nhập tên pháp lý." |
| | Mã số thuế | Chữ (cho nhập khoảng trắng, dấu gạch) | Bắt buộc; sau khi bỏ khoảng trắng, dấu chấm, dấu gạch phải là 10 hoặc 13 chữ số: "Mã số thuế gồm 10 chữ số, hoặc 10 chữ số kèm 3 chữ số chi nhánh." |
| | Số nhà và đường | Chữ | Bắt buộc: "Vui lòng nhập số nhà và đường." |
| | Tỉnh/Thành phố | Chọn từ danh mục | Bắt buộc trước khi chọn Phường/Xã |
| | Phường/Xã | Chọn từ danh mục của tỉnh đã chọn | Bắt buộc: "Vui lòng chọn Phường/Xã." |
| | Quy mô nhân sự | Số nguyên dương | Bắt buộc: "Vui lòng nhập quy mô nhân sự."; lớn hơn 0: "Quy mô nhân sự phải lớn hơn 0." |
| Người liên hệ | Họ tên | Chữ | Bắt buộc: "Vui lòng nhập họ tên người liên hệ." |
| | Email | Email | Bắt buộc, đúng định dạng: "Email không đúng định dạng." |
| | Số điện thoại | Số (cho nhập khoảng trắng, dấu chấm) | 10 chữ số bắt đầu bằng 0: "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0." (Q-90) |
| | Mật khẩu | Mật khẩu | 8 đến 72 ký tự, có chữ và số: "Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số." (Q-89) |

Không thêm ô "Nhập lại mật khẩu" vì BR-01.10 không có; nếu nhóm muốn thì bổ sung vào đặc tả trước.

## 4. Bố cục

Trang chọn loại đăng ký: hai thẻ bấm được "Dành cho công ty" và "Nhà cung cấp", mỗi thẻ một dòng mô tả ngắn; máy tính hai thẻ cạnh nhau, điện thoại xếp dọc.

Trang đăng ký doanh nghiệp:

```
Máy tính (1280)                                   Điện thoại (375)
+------------------------------------------+      +---------------------+
| Đăng ký tài khoản doanh nghiệp            |      | Đăng ký tài khoản   |
| Thông tin công ty                         |      | doanh nghiệp        |
| [Tên pháp lý              ][Mã số thuế  ] |      | Thông tin công ty   |
| [Số nhà và đường                         ] |      | [Tên pháp lý      ] |
| [Tỉnh/Thành phố v][Phường/Xã v][Quy mô  ] |      | [Mã số thuế       ] |
| Người liên hệ                             |      | [Số nhà và đường  ] |
| [Họ tên                  ][Email        ] |      | [Tỉnh/Thành phố v ] |
| [Số điện thoại           ][Mật khẩu     ] |      | [Phường/Xã v      ] |
| (câu lỗi chung, nút Gửi lại link nếu 4.4) |      | [Quy mô nhân sự   ] |
| [               Đăng ký                 ] |      | Người liên hệ       |
| Đã có tài khoản? Đăng nhập                |      | [Họ tên] [Email] …  |
+------------------------------------------+      | [     Đăng ký     ] |
                                                  +---------------------+
```

- Thẻ rộng tối đa 672 px, căn giữa; ô xếp hai cột từ cỡ `md` trở lên, một cột trên điện thoại.
- Hai nhóm có tiêu đề nhóm, cách nhau bằng đường phân cách (`Separator`).
- Trang kích hoạt: thẻ nhỏ căn giữa như trang đăng nhập, chỉ có câu trạng thái và nút tương ứng.

Component dùng: `Card`, `Field`, `Input`, `Select`, `Button`, `Separator`, `sonner` (đã có trong dự án).

## 5. Trạng thái

| Trạng thái | Hiển thị |
|---|---|
| Đang tải danh mục tỉnh | Ô Tỉnh/Thành phố hiện "Đang tải…" và bị khóa |
| Danh mục trống | Ô hiện "Chưa có dữ liệu Phường/Xã. Vui lòng liên hệ quản trị nền tảng." (đề xuất, cần chốt câu chữ; xảy ra khi chưa nạp danh mục) |
| Đang gửi đăng ký, đang gửi lại link | Nút tương ứng bị khóa |
| Đang kích hoạt | "Đang kích hoạt…" |
| Gửi lại link thành công | Thông báo ngắn "Đã gửi lại email kích hoạt." (đề xuất, đặc tả luồng 6a chưa có câu này, cần chốt) |
| Lỗi mạng hoặc lỗi không lường trước | "Đã có lỗi xảy ra. Vui lòng thử lại." (câu chung của client API) |

## 6. Kiểm thử giao diện

- Vitest: biểu mẫu báo đúng câu cho từng ô sai; chuẩn hóa mã số thuế và số điện thoại trước khi kiểm; Phường/Xã bị xóa khi đổi tỉnh.
- Playwright (hai cỡ màn hình): đăng ký, lấy link kích hoạt, kích hoạt, đăng nhập, vào trang quản lý doanh nghiệp; câu 4.4 có nút gửi lại; link sai hiện câu 7.1; trang `/register`, `/register/company`, `/activate` không tràn ngang.
- Lấy link kích hoạt trong kịch bản Playwright: đọc từ Mailpit (`http://localhost:8025`, cần cài Mailpit) hoặc từ bảng `notification_outbox`; cách làm chốt khi viết kịch bản.

## 7. Đã chốt (19/11/2026)

1. Gửi lại link thành công: thông báo ngắn "Đã gửi lại email kích hoạt."
2. Danh mục Phường/Xã trống: giữ câu "Chưa có dữ liệu Phường/Xã. Vui lòng liên hệ quản trị nền tảng." (chỉ hiện khi cơ sở dữ liệu chưa chạy migration V5).
3. Kịch bản Playwright lấy link kích hoạt từ bảng `notification_outbox` (không cần cài Mailpit); Claude chọn vì Mai Văn Khai chưa chọn, đổi sang Mailpit khi nhóm cài.
