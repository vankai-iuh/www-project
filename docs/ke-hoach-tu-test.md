# Kế hoạch tự kiểm thử toàn luồng trước buổi demo

> Lập ngày 30/11/2026, rà soát 01/12/2026. Chạy trên cơ sở dữ liệu `mealplatform` (PostgreSQL cổng 5678, người dùng `vankai`), không chuyển sang cơ sở dữ liệu khác. Dùng gói dữ liệu `development/demo-data` (bản có 12 doanh nghiệp, 9 hợp đồng). Phần A chạy đúng thứ tự năm task của `docs/demo-plan.md`; phần B kiểm các trường hợp có sẵn trong dữ liệu (README gói dữ liệu, mục 5.1); phần C kiểm các tình huống lỗi và phân quyền. Mỗi bước ghi kết quả mong đợi; bước nào không đạt thì ghi vào `docs/backlog-loi-nho.md` (bước, tài khoản, thông báo lỗi, ảnh chụp nếu có).

Mật khẩu chung của mọi tài khoản demo: `Demo1-d2dae1db74033b44`.

## 0. Chuẩn bị

| Bước | Việc làm | Kết quả mong đợi |
|---|---|---|
| 0.1 | Dừng backend. Nạp dữ liệu vào `mealplatform` theo Cách 2 của README gói dữ liệu (giữ cơ sở dữ liệu và cấu trúc bảng, không `dropdb`): trong `development/demo-data` chạy `DB_URL=postgresql://vankai@localhost:5678/mealplatform ./load-demo-data.sh`, gõ `YES`. Không đặt `STORAGE_DIR`: giá trị mặc định `../backend/storage` là đúng (ví dụ trong README trỏ vào chính `demo-data/storage`, không dùng). Cách 1 (`demo-full.sql`) cũng dùng được: file có cấu trúc đến V27, khi khởi động backend Flyway tự chạy các migration mới hơn (V28); nếu dùng thì thêm `-p 5678 -U vankai` vào `dropdb`, `createdb`, `psql`. | Script in `Target database : postgresql://vankai@localhost:5678/mealplatform` và `Loaded: 14 suppliers, 12 companies, 60 orders`. |
| 0.2 | Kiểm tra thư mục `development/backend/storage/dish/` có ảnh món. | Có khoảng 34 file ảnh. |
| 0.3 | Kiểm tra `application-local.yaml` có `app.payment.demo-mode: true`. Chọn cách nhận email: Mailpit (`localhost:1025`, đọc thư tại `http://localhost:8025`) hoặc Gmail theo `docs/demo-plan.md` mục 3 (cấu hình hiện tại đang là Gmail). Kiểm tra `app.mail.link-base-url`: nếu trỏ tới địa chỉ ngrok thì phải bật ngrok trước khi test, nếu không thì đổi về `http://localhost:5173`; sai giá trị này thì link kích hoạt ở A1.2, A1.3, A3.5 không mở được. | Với Gmail, email đăng ký mới dùng bí danh `<gmail>+dn@gmail.com`, `<gmail>+ncc@gmail.com`, `<gmail>+nv@gmail.com`; sau khi chạy lệnh đổi email ở `docs/demo-plan.md` mục 3 bước 4, Sao Việt đăng nhập bằng `<gmail>+saoviet@gmail.com` và Bếp Thủ Đức Xanh bằng `<gmail>+bep12@gmail.com` (áp dụng cho mọi bước ghi "Sao Việt"). |
| 0.4 | Khởi động backend (`./mvnw spring-boot:run`) và frontend (`npm run dev`), mở `http://localhost:5173`. | Trang chủ hiển thị, đăng nhập được bằng `bep.demo@example.test`. |
| 0.5 | Đọc lại giờ đặt món: ca trưa mở 14:00 hôm trước, đóng 09:30 ngày phục vụ, Thứ Hai đến Thứ Sáu; bộ hẹn giờ quét mỗi phút. | Biết trước bước nào phải làm trong khung giờ nào (mục 1). |
| 0.6 | Trong suốt đợt test không chạy `npm run e2e` (thêm doanh nghiệp, nhà cung cấp, hợp đồng vào `mealplatform`, làm lệch các mã mong đợi như `M00042`, `HĐ-2026-0010`, số bảng kê). Nếu chạy `./mvnw test` thì không đặt biến `SPRING_DATASOURCE_URL`: test dùng `mealplatform_test` và xóa sạch cơ sở dữ liệu mà nó trỏ tới. | Dữ liệu `mealplatform` chỉ thay đổi do các bước test. |

## 1. Lịch chạy đề xuất

Đặt món và chốt đơn phụ thuộc giờ thật, nên chia làm hai buổi:

- Buổi 1, sau 14:00 một ngày từ Chủ Nhật đến Thứ Năm (ví dụ 01/12, 02/12 hoặc 03/12/2026, ngày phục vụ còn nằm trong tuần 30/11 đã công bố): phần A task 1, 2, 3, task 4 bước 1 đến 4 (đặt món cho ngày hôm sau), phần B, phần C. Nếu buổi 1 rơi vào chiều Thứ Sáu thì ngày phục vụ là Thứ Hai 07/12, phải làm A4.3 (công bố tuần 07/12) trước A4.4.
- Buổi 2, sau 09:30 ngày hôm sau: task 4 bước 5 (xem đơn vừa chốt), task 5.

Nếu chỉ có một buổi, chạy toàn bộ trong khung 14:00 hôm trước đến 09:30 ngày phục vụ và dùng đơn có sẵn ngày 27/11/2026 cho task 5.

## 2. Quy trình thực hiện

### 2.1. Cách chạy một bước

1. Mỗi vai trò dùng một hồ sơ trình duyệt riêng (hồ sơ Chrome khác nhau, hoặc một cửa sổ thường và một cửa sổ ẩn danh). Refresh token nằm trong cookie dùng chung cho mọi tab của cùng một trình duyệt, nên đăng nhập tài khoản thứ hai trong tab khác sẽ thay phiên của tab đầu.
2. Đăng nhập đúng tài khoản ghi ở cột Tài khoản, mở trang theo bảng 2.2, nhập dữ liệu theo bảng 2.3.
3. So kết quả trên màn hình với cột Kết quả mong đợi. Bước có gửi email thì mở hộp thư (Gmail hoặc Mailpit) để kiểm, thư tới sau vài giây. Bước có thông báo thì đăng nhập tài khoản bên nhận và mở chuông thông báo.
4. Ghi kết quả vào nhật ký (mục 2.4) ngay sau mỗi bước. Bước không đạt thì chụp màn hình, ghi thêm vào `docs/backlog-loi-nho.md` rồi chạy tiếp các bước không phụ thuộc bước đó.
5. Bước sửa dữ liệu dùng chung (gửi, xác nhận, hủy) chỉ chạy được một lần cho mỗi lần nạp dữ liệu. Muốn chạy lại thì nạp lại dữ liệu theo bước 0.1.

### 2.2. Đường đi trên giao diện

| Bước | Trang | Đường dẫn |
|---|---|---|
| A1.1, C7 | Đăng ký doanh nghiệp | `/register/company` |
| A1.2 | Link trong email kích hoạt, sau đó Đăng nhập | `/activate?token=...`, `/login` |
| A1.3 | Đăng ký nhà cung cấp | `/register/supplier` |
| A1.5, B16 | Quản trị: Xác minh nhà cung cấp | `/admin/supplier-verifications` |
| A1.6 | Quản trị: Doanh nghiệp, mở Công ty Tân Tiến | `/admin/companies` |
| A1.7 | Tài khoản; chuông thông báo ở đầu trang | `/account` |
| A2.1, B15 | Nhà cung cấp: Hồ sơ | `/supplier/profile` |
| A2.2, C8 | Nhà cung cấp: Món và gói suất, thẻ Món | `/supplier/dishes` |
| A2.3 | Nhà cung cấp: Món và gói suất, thẻ Gói suất | `/supplier/packages` |
| A2.4 | Khách: Tìm nhà cung cấp | `/suppliers` |
| A2.5, B20, C10 đến C12 | Doanh nghiệp: Nhà cung cấp | `/company/suppliers`, `/company/partners` |
| A2.6 | Nhà cung cấp: Khách hàng, phần lời mời | `/supplier/invitations` |
| A3.1 đến A3.4, A5.6, B1 đến B8, C5, C6 | Hợp đồng và bảng giá (cả hai phía) | `/supplier/contracts`, `/company/contracts` |
| A3.5, B18 | Doanh nghiệp: Nhân viên | `/company/employees` |
| A4.1, A4.2 | Hợp đồng HĐ-2026-0001, phần thiết lập ca ăn và thực đơn phục vụ | `/supplier/contracts/<id>/setup` |
| A4.3 | Nhà cung cấp: Thực đơn tuần | `/supplier/weekly-menus` |
| A4.4, B19, C2 | Nhân viên: Thực đơn | `/employee/menu` |
| A4.5, A5.1, B9, B14 | Nhà cung cấp: Đơn hàng | `/supplier/orders` |
| A5.2, B10 | Doanh nghiệp: Đơn hàng | `/company/orders` |
| A5.3, B11 đến B13 | Nhà cung cấp: Thanh toán | `/supplier/statements` |
| A5.4, A5.5 | Doanh nghiệp: Thanh toán | `/company/statements` |

### 2.3. Dữ liệu nhập mẫu

Các giá trị dưới đây không trùng với dữ liệu demo (mã số thuế demo của doanh nghiệp là `0900001011`, `0310002xxx`, `0311000xxx`, `0311001xxx`; của nhà cung cấp là `0800001011`, `08100xxxxx`). Sau khi nạp lại dữ liệu, dùng lại được đúng các giá trị này. Trong bảng, `<gmail>` là hộp thư demo theo `docs/demo-plan.md` mục 3; nếu dùng Mailpit thì thay bằng địa chỉ ghi trong ngoặc.

| Bước | Ô nhập | Giá trị |
|---|---|---|
| A1.1 | Tên pháp lý | Công ty TNHH Kiểm Thử Nhóm 14 |
| A1.1 | Mã số thuế | `0319990011` |
| A1.1 | Quy mô nhân sự | 200 |
| A1.1 | Số nhà và đường; Tỉnh/Thành phố; Phường/Xã | 25 Nguyễn Tất Thành; Thành phố Hồ Chí Minh; Phường Khánh Hội |
| A1.1 | Họ tên người liên hệ; Số điện thoại | Nguyễn Văn Kiểm; `0901234567` |
| A1.1 | Email; Mật khẩu | `<gmail>+dn@gmail.com` (Mailpit: `dn.kiemthu@example.test`); `Test2026abc` |
| A1.3 | Tên pháp lý; Mã số thuế | Công ty TNHH Bếp Kiểm Thử; `0819990022` |
| A1.3 | Số nhà và đường; Tỉnh/Thành phố; Phường/Xã | 88 Lê Văn Việt; Thành phố Hồ Chí Minh; Phường Bình Trưng |
| A1.3 | Họ tên người liên hệ; Số điện thoại | Trần Thị Bếp; `0907654321` |
| A1.3 | Email; Mật khẩu | `<gmail>+ncc@gmail.com` (Mailpit: `ncc.kiemthu@example.test`); `Test2026abc` |
| A1.3 | Giấy chứng nhận đăng ký kinh doanh | File PDF trong `development/demo-data/storage/registration/` |
| A1.3 | Giấy chứng nhận an toàn thực phẩm (tùy chọn) | Cùng file PDF; ngày cấp 01/06/2026, ngày hết hạn 01/06/2029. Để trống cả ba ô cũng được |
| A1.4 | Mật khẩu sai | `Sai2026abc` |
| A1.7 | Số điện thoại mới | `0912345678` |
| A2.1 | Mô tả | Bếp chuyên suất ăn công nghiệp ca trưa, ca tối, có suất chay, giao trong ngày. |
| A2.1 | Khu vực giao thêm | Phường Bình Trưng |
| A2.2 | Tên món; Nhóm món; Mô tả | Gà kho gừng; Món mặn; Gà ta kho gừng, nước sốt sệt |
| A2.2 | Ảnh | Một file JPG hoặc PNG dưới 5 MB, ví dụ chép một ảnh trong `development/backend/storage/dish/` |
| A2.5 | Lời nhắn | Công ty cần khoảng 90 suất ca trưa mỗi ngày tại Phường Khánh Hội, mong được hợp tác. |
| A2.6 | Lý do từ chối Hưng Thịnh | Bếp đã kín công suất ca trưa đến hết tháng 12/2026. |
| A3.3 | Ngày bắt đầu; Ngày kết thúc | 07/12/2026; 30/06/2027 |
| A3.3 | Địa chỉ giao hàng | Tên điểm nhận: Cổng số 2; Số nhà, đường: 45 Nguyễn Hữu Thọ (giữ Phường/Xã mặc định); Người nhận hàng: Lê Văn Nhận; Số điện thoại: `0938000111` |
| A3.3 | Chu kỳ thanh toán; Hạn thanh toán | Tuần; 7 ngày |
| A3.5 | Mã nhân viên; Họ tên; Phòng ban | `KT001`; Phạm Thị Nhân; Hành chính |
| A3.5 | Email nhân viên; Mật khẩu đặt qua link | `<gmail>+nv@gmail.com` (Mailpit: `nv.kiemthu@example.test`); `Test2026abc` |
| A4.4 | Lựa chọn khi đặt | Một suất thường, chọn món đầu tiên của mỗi nhóm; khi sửa, đổi sang món thứ hai của nhóm món mặn |
| A5.2 | Số nhận thử (phần mặn) | Nhỏ hơn số giao 2 suất; lý do: Thiếu 2 suất khi kiểm tại cổng |
| A5.6 | Lý do hủy | Doanh nghiệp tạm dừng dự án, chưa cần suất ăn từ tháng 12/2026. |
| B4 | Lý do từ chối HĐ-2026-0005 | Đề nghị đổi chu kỳ thanh toán sang Tuần. |
| B6 | Lý do từ chối đề xuất hủy | Bếp đã chuẩn bị nguyên liệu cho tuần đầu, đề nghị giữ hợp đồng. |
| B16 | Lý do yêu cầu bổ sung | Giấy chứng nhận an toàn thực phẩm bị mờ, vui lòng tải bản rõ hơn. |
| C1 | Mật khẩu sai, nhập 5 lần | `Sai2026abc` |
| C3 | Đường dẫn thử | `/company/statements/1`, `/company/contracts/1` khi đăng nhập `congty7` |
| C5 | Thời hạn hợp đồng thử | 15/12/2026 đến 31/03/2027 (giao với HĐ-2026-0003 đang chạy tới 31/12/2026; chọn ngày bắt đầu sau ngày chạy test để không bị chặn vì ngày đã qua) |
| C7 | Mã số thuế trùng; email trùng | `0900001011`; `congty.demo@example.test` |
| C8 | File thử | Một file PDF đổi đuôi thành `.jpg`; một ảnh lớn hơn 5 MB |

### 2.4. Nhật ký kết quả

Chép bảng sau vào cuối file này hoặc một file riêng, mỗi bước một dòng.

| Bước | Thời điểm chạy | Kết quả (Đạt, Không đạt, Bỏ qua) | Ghi chú, thông báo lỗi |
|---|---|---|---|
| A1.1 | | | |

## Phần A. Luồng chính theo kế hoạch demo

### Task 1. Tham gia nền tảng và quản trị

| Bước | Tài khoản | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| A1.1 | Khách | Đăng ký doanh nghiệp mới (mã số thuế chưa có trong hệ thống). | Báo đã gửi link kích hoạt; có email kích hoạt. |
| A1.2 | Khách | Mở link kích hoạt trong email, sau đó đăng nhập bằng email và mật khẩu đã khai ở A1.1 (mật khẩu đặt lúc đăng ký, trang kích hoạt không có ô mật khẩu). | Vào được trang doanh nghiệp, tổng quan không lỗi. |
| A1.3 | Khách | Đăng ký nhà cung cấp, đính kèm file trong `demo-data/storage/registration/`, kích hoạt. | Đăng nhập được; hồ sơ ở trạng thái chờ xác minh. |
| A1.4 | Doanh nghiệp vừa tạo | Nhập sai mật khẩu một lần. | Báo sai email hoặc mật khẩu; không khóa tài khoản. |
| A1.5 | `admin@ecatering.local` | Duyệt hồ sơ Bếp Thủ Đức Xanh. | Hồ sơ chuyển Đã xác minh; nhà cung cấp nhận thông báo. |
| A1.6 | `admin@ecatering.local` | Mở khóa Công ty Tân Tiến, sau đó đăng nhập `congty6.demo@example.test`. | Trước khi mở khóa không đăng nhập được; sau khi mở khóa đăng nhập được. |
| A1.7 | Bất kỳ | Sửa thông tin liên hệ ở trang tài khoản; mở chuông thông báo. | Lưu thành công; danh sách thông báo hiển thị, đánh dấu đã đọc được. |

### Task 2. Nhà cung cấp chuẩn bị dữ liệu, tìm kiếm và kết nối

| Bước | Tài khoản | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| A2.1 | `bep.demo@example.test` | Sửa mô tả và khu vực giao hàng trong hồ sơ công khai. | Lưu thành công; trang hồ sơ công khai hiển thị nội dung mới. |
| A2.2 | `bep.demo@example.test` | Thêm một món có ảnh, gắn nhóm món. | Món có mã do hệ thống cấp `M00042`; ảnh hiển thị. |
| A2.3 | `bep.demo@example.test` | Mở gói suất G00001. | Thấy hai phần (mặn, chay), các yêu cầu nhóm món, số lượng chọn. |
| A2.4 | Khách | Tìm nhà cung cấp theo khu vực, mở hồ sơ Bếp Thủ Đức Xanh. | Bếp Thủ Đức Xanh xuất hiện; Bếp Sen Vàng và Suất Ăn Đông Á (chưa xác minh) không xuất hiện. |
| A2.5 | `congty5.demo@example.test` | Gửi lời mời hợp tác cho Bếp Thủ Đức Xanh. | Lời mời ở Đã gửi; nhà cung cấp nhận thông báo. |
| A2.6 | `bep.demo@example.test` | Nhận lời mời của Phương Đông; từ chối lời mời của Hưng Thịnh kèm lý do. | Phương Đông xuất hiện trong danh sách đối tác; Hưng Thịnh thấy lý do từ chối. |

### Task 3. Bảng giá, hợp đồng, nhân viên

| Bước | Tài khoản | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| A3.1 | `bep.demo@example.test` | Mở bảng giá của Sao Việt (phiên bản 1, chờ xác nhận, hiệu lực đề xuất 07/12/2026). | Thấy gói G00001 giá 33.000đ. |
| A3.2 | `congty2.demo@example.test` (hoặc email Gmail đã đổi) | Xác nhận bảng giá. | Bảng giá chuyển Đã xác nhận. |
| A3.3 | `bep.demo@example.test` | Lập hợp đồng cho Sao Việt bắt đầu 07/12/2026, sửa địa chỉ giao hàng, chọn chu kỳ thanh toán, gửi. | Số hợp đồng tự cấp `HĐ-2026-0010`; email kèm file PDF. |
| A3.4 | Sao Việt | Xác nhận hợp đồng. | Hợp đồng chuyển Chờ hiệu lực. |
| A3.5 | Sao Việt | Tạo một nhân viên có email mới; kích hoạt qua email; đăng nhập bằng tài khoản nhân viên. | Nhân viên đăng nhập được; chưa có thực đơn vì hợp đồng chưa tới ngày bắt đầu. |

### Task 4. Thực đơn, đặt món, chốt đơn

| Bước | Tài khoản | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| A4.1 | `bep.demo@example.test` | Mở ca ăn của hợp đồng An Phát. | Ca trưa và ca tối với giờ mở, đóng, giao. |
| A4.2 | `bep.demo@example.test` | Mở thực đơn phục vụ của ca trưa. | Suất thường 35.000đ, Suất cao cấp 45.000đ theo bảng giá. |
| A4.3 | `bep.demo@example.test` | Mở thực đơn tuần 07/12/2026 (Nháp), điền các dòng còn trống, công bố. | Công bố thành công; thực đơn chuyển Đã công bố. Thử công bố khi còn dòng trống trước đó: hệ thống chặn hoặc cảnh báo. |
| A4.4 | `nv001.anphat@example.test` | Trong giờ mở ca: xem thực đơn có ảnh, đặt một suất, sửa lựa chọn, hủy, đặt lại. | Mỗi thao tác báo thành công; ngoài giờ mở ca chỉ xem được, nút đặt bị khóa. |
| A4.5 | `bep.demo@example.test` | Sau 09:30 ngày phục vụ: mở danh sách đơn của ngày đó. | Có đơn mới mã `HĐ-2026-0001-<ngày>-01`, số suất bằng số lượt đặt. |

### Task 5. Giao nhận, thanh toán, kết thúc hợp đồng

| Bước | Tài khoản | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| A5.1 | `bep.demo@example.test` | Chuyển đơn đã chốt (bước A4.5, hoặc đơn mới) sang Đang giao rồi Đã giao. | Trạng thái đổi đúng thứ tự; doanh nghiệp nhận thông báo. |
| A5.2 | `congty.demo@example.test` | Xác nhận nhận hàng đơn ngày 27/11/2026 (Đã giao). | Đơn chuyển Hoàn thành. Thử nhập số nhận ít hơn số giao: bắt buộc nhập lý do. |
| A5.3 | `bep.demo@example.test` | Lập bảng kê kỳ 23/11 đến 29/11/2026 cho An Phát; kiểm tổng tiền; gửi. | Bảng kê nháp chưa có số; tổng tiền bằng tổng các đơn hoàn thành trong kỳ; khi gửi được cấp số `BK-2026-00007` (số cấp lúc gửi, theo thứ tự gửi: nếu B13 đã chạy trước thì là `BK-2026-00008`); gửi xong doanh nghiệp thấy bảng kê. |
| A5.4 | `congty.demo@example.test` | Mở bảng kê vừa nhận, tạo phiếu thanh toán chuyển khoản, xem mã VietQR, bấm nút mô phỏng chuyển khoản. | Phiếu ghi nhận nguồn mô phỏng; bảng kê chuyển Đã thanh toán. |
| A5.5 | `congty.demo@example.test` | Mở BK-2026-00003 (Thanh toán một phần) và sổ đối soát. | Còn phải thu 5.717.000đ; bảng kê được đánh dấu quá hạn (hạn 29/11/2026). |
| A5.6 | Sao Việt, sau đó `bep.demo@example.test` | Sao Việt đề xuất hủy hợp đồng Chờ hiệu lực ở bước A3.4, nhập lý do. Bếp mở hợp đồng, chấp nhận đề xuất hủy. | Sau bước của Sao Việt: đề xuất hủy đang chờ, hợp đồng vẫn Chờ hiệu lực, nhà cung cấp nhận thông báo. Sau khi bếp chấp nhận: hợp đồng chuyển Đã hủy, hai bên nhận thông báo. |

## Phần B. Các trường hợp có sẵn trong dữ liệu

Các bước dưới đây độc lập với phần A, chạy theo thứ tự nào cũng được, trừ hai ràng buộc: chạy C6 trước B8 (C6 cần bảng giá Thành Công chưa được xác nhận), và chạy B13 sau A5.3 nếu muốn giữ đúng số bảng kê ghi ở A5.3. Mọi hợp đồng thuộc Bếp Phúc Lộc.

| Bước | Tài khoản | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| B1 | `bep.demo@example.test` | Mở danh sách hợp đồng, lọc theo từng trạng thái. | Đủ 9 trạng thái: Nháp (0009), Đã gửi (0005), Bị từ chối (0007), Chờ hiệu lực (0004), Hiệu lực (0001), Sắp chấm dứt (0003), Hết hạn (0002), Đã chấm dứt (0008), Đã hủy (0006). |
| B2 | `bep.demo@example.test` | Mở danh sách bảng giá. | Đủ 7 trạng thái; bảng giá Hòa Bình có ba phiên bản với lý do điều chỉnh và lý do từ chối. |
| B3 | `bep.demo@example.test` | Gửi hợp đồng nháp HĐ-2026-0009 (Việt Úc). | Chuyển Đã gửi; Việt Úc (`congty12`) thấy hợp đồng cần xác nhận. |
| B4 | `congty9.demo@example.test` | Mở HĐ-2026-0005, từ chối kèm lý do. Sau đó bếp sửa và gửi lại, doanh nghiệp xác nhận. | Lần lượt Bị từ chối, Đã gửi, Chờ hiệu lực. |
| B5 | `bep.demo@example.test` | Mở HĐ-2026-0007 (Phú Thịnh, bị từ chối), đọc lý do, sửa chu kỳ thanh toán, gửi lại. | Chuyển Đã gửi. |
| B6 | `bep.demo@example.test` | Mở HĐ-2026-0004 (Minh Quang), xử lý đề xuất hủy đang mở: lần đầu từ chối kèm lý do. | Đề xuất Bị từ chối, hợp đồng vẫn Chờ hiệu lực; Minh Quang nhận thông báo. |
| B7 | `bep.demo@example.test` | Mở HĐ-2026-0003 (Hòa Bình). | Thấy ngày chấm dứt 31/12/2026, lịch sử hai yêu cầu: thỏa thuận bị từ chối, thông báo đơn phương. Nút đề xuất chấm dứt mới bị ẩn hoặc bị chặn. |
| B8 | `bep.demo@example.test` | Gửi bảng giá nháp phiên bản 2 cho Thành Công; đăng nhập `congty10` để xác nhận. | Bảng giá chuyển Chờ xác nhận rồi Đã xác nhận. |
| B9 | `bep.demo@example.test` | Mở danh sách đơn, xem mục đơn quá hạn. Chuyển đơn Hòa Bình 27/11 sang Đã giao. | Đơn 26/11 và 27/11 của Hòa Bình nằm trong danh sách quá hạn; chuyển trạng thái thành công. |
| B10 | `congty7.demo@example.test` | Xác nhận nhận hàng đơn 26/11, rồi đơn 27/11. | Hai đơn chuyển Hoàn thành. |
| B11 | `bep.demo@example.test` | Mở BK-2026-00005 (quá hạn), xác nhận phiếu chuyển khoản PM-2026-00006 đang chờ. | Bảng kê chuyển Đã thanh toán, hết đánh dấu quá hạn. |
| B12 | `bep.demo@example.test` | Mở BK-2026-00004, xem lần thu PM-2026-00004 bị hủy và lý do. | Lần thu bị hủy không cộng vào số đã thu. |
| B13 | `bep.demo@example.test` | Kiểm bảng kê Nháp kỳ 16/11 đến 22/11 của Hòa Bình (dữ liệu demo ghi sẵn số BK-2026-00006) rồi gửi. Đăng nhập `congty7` trước và sau khi gửi. | Trước khi gửi doanh nghiệp không thấy bảng kê; sau khi gửi thấy và tạo được phiếu thanh toán. Số được cấp lại lúc gửi (`BK-2026-00008` nếu A5.3 đã gửi trước, `BK-2026-00007` nếu chưa), không giữ BK-2026-00006; đây là lỗi dữ liệu demo đã ghi ở `docs/backlog-loi-nho.md`. |
| B14 | `bep.demo@example.test` | Mở đơn Hòa Bình ngày 18/11/2026. | Phần mặn giao 120, nhận 117, có lý do; tổng tiền tính theo số nhận. |
| B15 | `bep14.demo@example.test` | Mở hồ sơ, đọc lý do cần bổ sung, tải lại giấy tờ, gửi lại. | Hồ sơ chuyển Đã gửi lại; xuất hiện trong hàng chờ của quản trị. |
| B16 | `admin@ecatering.local` | Xem hàng chờ xác minh; yêu cầu bổ sung hồ sơ Suất Ăn Đông Á (đã gửi lại) hoặc duyệt. | Trạng thái đổi đúng; nhà cung cấp nhận email. |
| B17 | `nv011.congty7@example.test`, `nv012.congty7@example.test` | Đăng nhập. | Người thứ nhất báo tài khoản đã bị vô hiệu hóa; người thứ hai báo sai email hoặc mật khẩu vì chưa kích hoạt. |
| B18 | `congty7.demo@example.test` | Mở danh sách nhân viên; mở lại tài khoản `nv011`; gửi lại link kích hoạt cho `nv012`. | Thao tác thành công; `nv011` đăng nhập lại được. |
| B19 | `nv001.congty7@example.test` | Xem thực đơn trong tuần. | Có thực đơn ca trưa của Bếp Phúc Lộc; đặt được trong giờ mở ca vì hợp đồng còn tới 31/12/2026. |
| B20 | `congty5.demo@example.test` | Mở danh sách đối tác. | Quan hệ với nhà cung cấp `bep4` ở trạng thái đã kết thúc, không lập được bảng giá hoặc hợp đồng mới. |

## Phần C. Tình huống lỗi và phân quyền

| Bước | Thao tác | Kết quả mong đợi |
|---|---|---|
| C1 | Đăng nhập sai mật khẩu 5 lần liên tiếp bằng một tài khoản không dùng trong demo (ví dụ `nv050.anphat@example.test`). | Lần thứ 5 khóa tài khoản 15 phút; nhập đúng mật khẩu vẫn bị chặn tới khi hết thời gian khóa. |
| C2 | Nhân viên An Phát đặt món ngoài giờ mở ca, hoặc cho ngày đã chốt. | Không đặt được, có thông báo rõ lý do. |
| C3 | Đăng nhập `congty7`, sửa id trên thanh địa chỉ sang hợp đồng hoặc bảng kê của An Phát (ví dụ bảng kê id 1). | Báo không tìm thấy; không lộ dữ liệu doanh nghiệp khác. |
| C4 | Đăng nhập nhân viên, mở trực tiếp đường dẫn trang quản trị hoặc trang nhà cung cấp. | Bị chặn hoặc chuyển về trang của vai trò mình. |
| C5 | Bếp lập hợp đồng thứ hai cho Hòa Bình có thời hạn giao với HĐ-2026-0003. | Bị chặn vì thời hạn giao nhau. |
| C6 | Bếp lập hợp đồng cho Thành Công khi bảng giá chưa được xác nhận (bắt buộc chạy trước bước B8). | Bị chặn, yêu cầu có bảng giá đã xác nhận. |
| C7 | Đăng ký doanh nghiệp với mã số thuế đã có (`0900001011`) hoặc email đã có. | Báo trùng, không tạo tài khoản. |
| C8 | Tải ảnh món dạng file không phải ảnh, hoặc vượt dung lượng cho phép. | Báo lỗi định dạng hoặc dung lượng. |
| C9 | Thu nhỏ trình duyệt về cỡ điện thoại, lướt các trang chính của từng vai trò. | Không vỡ bố cục, thanh điều hướng không che nội dung. |
| C10 | Đăng nhập `congty.demo@example.test`, mở trang Nhà cung cấp. | Ô Tỉnh/Thành phố và Phường/Xã để trống; danh sách gồm mọi nhà cung cấp đang hiển thị, không giới hạn ở Phường Tân Thuận của công ty. |
| C11 | Ở trang trên, chọn Tỉnh/Thành phố là An Giang, để trống Phường/Xã, bấm Tìm. Sau đó chọn Thành phố Hồ Chí Minh, Phường Khánh Hội, bấm Tìm. | An Giang: danh sách rỗng, vì mọi nhà cung cấp demo chỉ giao ở Thành phố Hồ Chí Minh. Phường Khánh Hội: có Bếp Phúc Lộc (Demo), và Bếp Thủ Đức Xanh nếu đã duyệt ở A1.5. |
| C12 | Ở trang trên, nhập "suất 27 ngàn, ca trưa khoảng 3000 suất", bấm Tìm; nếu hiện nhãn "Đã hiểu" thì bấm "Tìm đúng nguyên văn". | Lần tìm đầu có thể ra kết quả (tìm gần nghĩa, cần Ollama và Qdrant đang chạy). Sau khi bấm "Tìm đúng nguyên văn": danh sách rỗng, vì không nhà cung cấp nào có tên chứa đúng chuỗi này. |

C10 đến C12 kiểm các thay đổi ngày 01/12/2026 (lọc theo Tỉnh/Thành phố, bỏ khu vực mặc định, "Tìm đúng nguyên văn" chỉ khớp chữ); backend phải được khởi động lại sau khi kéo mã mới.

## 3. Sau khi test

1. Ghi các bước không đạt vào `docs/backlog-loi-nho.md`; bước phụ thuộc dữ liệu thì sửa lại `docs/demo-plan.md`.
2. Nạp lại dữ liệu demo vào `mealplatform` bằng đúng lệnh ở bước 0.1 (backend dừng) để quay về trạng thái ban đầu trước buổi demo chính thức. Các tài khoản tạo mới khi test bị xóa, nên lần sau dùng lại được cùng email. Nếu buổi demo có tìm kiếm nhà cung cấp theo câu (tìm kiếm ngữ nghĩa), đồng bộ lại chỉ mục vector sau khi khởi động backend bằng API `POST /api/admin/supplier-embeddings/sync` với token của `admin@ecatering.local` (chưa có giao diện); tìm theo khu vực không cần bước này.
3. Nếu demo bằng Gmail, chạy lại lệnh đổi email ở `docs/demo-plan.md` mục 3 bước 4 sau khi nạp.
