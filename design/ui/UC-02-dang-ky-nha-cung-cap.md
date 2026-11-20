# Thiết kế giao diện: UC-02 Đăng ký tài khoản nhà cung cấp

> Đầu ra của bước "Trước khi lập trình giao diện" (`docs/dev-guides/quy-tac-phat-trien.md` mục 3.1). Viết ngày 20/11/2026 theo đặc tả UC-02 và hợp đồng API đã chốt khi chạy `/orchestrate UC-02`. Dùng lại phần lớn thiết kế UC-01 (`UC-01-dang-ky-doanh-nghiep.md`); file này chỉ ghi chỗ khác. Trạng thái: Đã xác nhận, Mai Văn Khai xác nhận ngày 20/11/2026, chốt cả ba mục ở mục 7 như đề xuất.

## 1. Các trang

| Trang | Đường dẫn | Ai vào được | Nguồn |
|---|---|---|---|
| Chọn loại đăng ký (đã có) | `/register` | Khách | UC-02 bước 1; thẻ "Nhà cung cấp" dẫn tới trang dưới |
| Đăng ký nhà cung cấp | `/register/supplier` | Khách | UC-02 bước 2 đến 5 |
| Kích hoạt tài khoản (đã có, dùng chung UC-01) | `/activate?token=…` | Khách | UC-02 bước 6, 7 |
| Đăng nhập (đã có) | `/login` | Khách | Hiện câu bước 8 sau khi kích hoạt |

## 2. Luồng thao tác

Luồng chính:

1. Ở `/register`, khách chọn "Nhà cung cấp", tới `/register/supplier`.
2. Trang hiện biểu mẫu bốn nhóm: thông tin pháp lý, địa chỉ bếp, người liên hệ, giấy tờ (BR-02.10).
3. Khách nhập, chọn file, bấm "Đăng ký". Nút bị khóa trong lúc gửi.
4. Thành công: biểu mẫu được thay bằng khung "Vui lòng kiểm tra email để kích hoạt tài khoản." kèm nút "Gửi lại email kích hoạt" (như UC-01).
5. Khách bấm link trong email; trang `/activate` kích hoạt (dùng chung UC-01).
6. Kích hoạt thành công: chuyển tới `/login`, trang hiện "Tài khoản đang chờ xác minh. Bạn có thể chuẩn bị hồ sơ, ngân hàng món và gói suất trong lúc chờ." (bước 8). Khách đăng nhập và vào `/supplier`.

Luồng thay thế 6a, 6b: như UC-01.

Ngoại lệ (câu đúng chữ của đặc tả):

| Ngoại lệ | Câu thông báo | Hiển thị |
|---|---|---|
| 4.1 Thiếu hoặc sai định dạng, thiếu giấy chứng nhận đăng ký kinh doanh | "Vui lòng kiểm tra lại các trường được đánh dấu." | Câu chung dưới biểu mẫu; ô sai viền đỏ, câu riêng dưới ô |
| 4.2 Mã số thuế đã thuộc nhà cung cấp đã kích hoạt | "Mã số thuế đã được đăng ký. Vui lòng liên hệ quản trị nền tảng để xác minh quyền sở hữu." | Khung lỗi dưới biểu mẫu |
| 4.3 File sai loại hoặc quá 5 MB | "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB." | Dưới ô file tương ứng, ô viền đỏ; báo ngay khi chọn file |
| 4.4 Ngày hết hạn giấy ATTP không sau ngày cấp | "Ngày hết hạn phải sau ngày cấp." | Dưới ô Ngày hết hạn |
| 4.5 Email đã có tài khoản | "Email đã được sử dụng." | Dưới ô Email |
| 4.6 Mã số thuế đang chờ kích hoạt | "Mã số thuế đang chờ kích hoạt. Link kích hoạt đã gửi tới t\*\*\*@phucloc.vn." | Khung lỗi dưới biểu mẫu, kèm nút "Gửi lại link" |
| 7.1, 7.2 | Như UC-01 | Trang `/activate` |

Mã số thuế trùng với một doanh nghiệp không phải lỗi (BR-02.1): một pháp nhân vừa mua vừa bán suất ăn có hai tài khoản.

## 3. Biểu mẫu và kiểm dữ liệu

| Nhóm | Ô | Kiểu nhập | Kiểm tại trình duyệt (trùng câu với backend) |
|---|---|---|---|
| Thông tin pháp lý | Tên pháp lý, Mã số thuế | Như UC-01 | Như UC-01 |
| Địa chỉ bếp | Số nhà và đường, Tỉnh/Thành phố, Phường/Xã | Như UC-01 | Như UC-01 (BR-02.6) |
| Người liên hệ | Họ tên, Email, Số điện thoại, Mật khẩu | Như UC-01 | Như UC-01 (Q-89, Q-90) |
| Giấy tờ | Giấy chứng nhận đăng ký kinh doanh | Chọn file (PDF, JPG, PNG) | Bắt buộc: "Vui lòng đính kèm giấy chứng nhận đăng ký kinh doanh."; loại hoặc dung lượng sai: câu 4.3 |
| | Giấy chứng nhận an toàn thực phẩm (tùy chọn) | Chọn file | Loại hoặc dung lượng sai: câu 4.3 |
| | Ngày cấp, Ngày hết hạn | Ô ngày (`dd/mm/yyyy` theo trình duyệt) | Có file thì bắt buộc hai ngày: "Vui lòng nhập ngày cấp.", "Vui lòng nhập ngày hết hạn."; hết hạn không sau ngày cấp: câu 4.4. Có ngày mà không có file: "Vui lòng đính kèm giấy chứng nhận an toàn thực phẩm." |

Không có ô Quy mô nhân sự (chỉ doanh nghiệp có). Trình duyệt kiểm loại file theo đuôi và kiểu để báo sớm; backend kiểm lại theo nội dung file.

## 4. Bố cục

```
Máy tính (1280)                                   Điện thoại (375)
+------------------------------------------+      +---------------------+
| Đăng ký tài khoản nhà cung cấp            |      | Đăng ký tài khoản   |
| Thông tin pháp lý                         |      | nhà cung cấp        |
| [Tên pháp lý              ][Mã số thuế  ] |      | (các nhóm xếp dọc,  |
| Địa chỉ bếp                               |      |  một cột)           |
| [Số nhà và đường                         ] |      | ...                 |
| [Tỉnh/Thành phố v        ][Phường/Xã v  ] |      | Giấy tờ             |
| Người liên hệ                             |      | [Chọn file]         |
| [Họ tên                  ][Email        ] |      | tenfile.pdf  1,2 MB |
| [Số điện thoại           ][Mật khẩu     ] |      | [Chọn file] (tùy    |
| Giấy tờ                                   |      |  chọn)              |
| Giấy CN đăng ký kinh doanh  [Chọn file]   |      | [Ngày cấp]          |
|   tenfile.pdf · 1,2 MB          [Bỏ]      |      | [Ngày hết hạn]      |
| Giấy CN an toàn thực phẩm (tùy chọn)      |      | [     Đăng ký     ] |
|   [Chọn file] [Ngày cấp   ][Ngày hết hạn] |      +---------------------+
| (câu lỗi chung, nút Gửi lại link nếu 4.6) |
| [               Đăng ký                 ] |
| Đã có tài khoản? Đăng nhập                |
+------------------------------------------+
```

- Khung như UC-01: nền đen, thẻ trắng rộng tối đa 672 px, ô hai cột từ cỡ `md`, các nhóm cách nhau bằng `Separator`.
- Ô chọn file: `Input type="file"` (component sẵn có) với `accept=".pdf,.jpg,.jpeg,.png"`; sau khi chọn hiện tên file và dung lượng; chọn lại thì thay file cũ. Dòng gợi ý dưới ô: "PDF, JPG, PNG, tối đa 5 MB."
- Ô ngày: `Input type="date"` (lịch của trình duyệt), không thêm thư viện chọn ngày.

## 5. Trạng thái

Như UC-01 mục 5. Thêm: đang gửi biểu mẫu có file lớn thì nút "Đăng ký" hiện "Đang gửi…" và bị khóa.

## 6. Kiểm thử giao diện

- Vitest: thiếu giấy chứng nhận đăng ký kinh doanh; file sai loại hoặc lớn hơn 5 MB báo câu 4.3; nhóm ATTP (có file thiếu ngày, có ngày thiếu file, hết hạn không sau ngày cấp).
- Playwright (hai cỡ màn hình): chọn "Nhà cung cấp", đăng ký kèm file PDF nhỏ, lấy link từ `notification_outbox`, kích hoạt, trang đăng nhập hiện câu bước 8, đăng nhập vào `/supplier`; câu 4.6 có nút gửi lại; mã số thuế đã có doanh nghiệp vẫn đăng ký được; `/register/supplier` không tràn ngang.

## 7. Đã chốt (20/11/2026)

1. Nhóm ATTP: có file thì bắt buộc ngày cấp và ngày hết hạn; có ngày mà không có file thì báo ở ô file (đặc tả BR-02.3 chỉ nói "file tùy chọn, kèm ngày cấp, ngày hết hạn"). Ba câu theo trường ở mục 3 là đề xuất.
2. Câu riêng khi thiếu giấy chứng nhận đăng ký kinh doanh: "Vui lòng đính kèm giấy chứng nhận đăng ký kinh doanh." (đề xuất; câu chung vẫn là câu 4.1).
3. Câu bước 8 hiện ở trang đăng nhập (giống câu kích hoạt của UC-01), không làm trang riêng.
