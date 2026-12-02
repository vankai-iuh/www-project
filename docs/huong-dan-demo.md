# Hướng dẫn thao tác demo chính thức ngày 03/12/2026

> Lập ngày 02/12/2026. Tài liệu chi tiết hóa `docs/demo-plan.md` cho buổi demo chính thức ngày **Thứ Năm 03/12/2026**: chuẩn bị dữ liệu tiền kiểm, hộp thư thật của từng thành viên, và các bước thao tác của từng task. Phân công, thứ tự task và use case giữ nguyên như `docs/demo-plan.md` mục 1.
>
> Demo chạy trên bản tham khảo `development/` với gói dữ liệu `development/demo-data` cộng script tiền kiểm `development/demo-data/pretest-demo.sql`.

## 1. Tổng quan dữ liệu tiền kiểm

Gói dữ liệu demo có ngày cố định: đơn hàng tới 27/11, thực đơn tuần đã công bố tới tuần 30/11, tuần 07/12 ở Nháp. Script `pretest-demo.sql` bổ sung dữ liệu để khớp với ngày demo 03/12 và đổi email của các tài khoản nhận thư sang hộp thư thật của thành viên.

| Nhóm dữ liệu | Trạng thái sau khi chạy script | Dùng ở task |
|---|---|---|
| Email của 10 tài khoản nhận thư | Đổi sang bí danh có dấu cộng của Gmail thành viên phụ trách (mục 2) | 1 đến 5 |
| Đơn An Phát ngày 27/11 (Trưa, Tối) | Doanh nghiệp đã xác nhận nhận hàng; tuần 23/11 đến 29/11 có đủ 10 đơn hoàn thành, chưa lập bảng kê (11.505.000đ) | 5 |
| Đơn An Phát 30/11 (Trưa, Tối) | Hoàn thành, doanh nghiệp xác nhận đủ số suất | 4, 5 |
| Đơn An Phát 01/12 Trưa | Hoàn thành, nhận thiếu 2 suất Phần mặn có lý do, không tính tiền | 5 |
| Đơn An Phát 01/12 Tối | Hoàn thành do nhà cung cấp đánh dấu (doanh nghiệp không xác nhận) | 5 |
| Đơn An Phát 02/12 Trưa | Đã giao, chờ doanh nghiệp xác nhận nhận hàng (47 suất) | 5 |
| Đơn An Phát 02/12 Tối | Đang giao, người giao quên bấm Đã giao (13 suất) | 5 |
| Lượt đặt An Phát 03/12 Trưa | 44 lượt đang đặt; tác vụ chốt đơn tạo đơn lúc 09:30 ngày 03/12 | 4, 5 |
| Lượt đặt An Phát 03/12 Tối | 15 lượt đang đặt; tác vụ chốt đơn tạo đơn lúc 15:00 ngày 03/12 | 4, 5 |
| Nhân viên NV001 An Phát | Còn trống cả hai ca 03/12 để demo đặt món; có một lượt đã hủy (03/12 Trưa) và lịch sử các lượt đã chốt | 4 |
| Thực đơn tuần 07/12 (Nháp) | Đã điền đủ món, chỉ chừa 3 dòng của Suất thường, Trưa Thứ Hai 07/12: Món mặn 2, Canh 1, Xào 1 | 4 |
| Bảng kê An Phát | BK-2026-00001, 00002 Đã thanh toán; BK-2026-00003 Thanh toán một phần, quá hạn | 5 |

Các dữ liệu khác giữ nguyên như `development/demo-data/README.md` mục 5.1: Bếp Thủ Đức Xanh chờ xác minh, Tân Tiến bị khóa, lời mời của Phương Đông (Đã gửi) và Hưng Thịnh (Đã xem), bảng giá Sao Việt phiên bản 1 chờ xác nhận, các hợp đồng ở đủ 9 trạng thái.

### Lịch ca đặt món ngày 03/12/2026 (hợp đồng An Phát)

| Ca | Mở đặt món | Đóng đặt món (chốt đơn) | Giao dự kiến |
|---|---|---|---|
| Trưa 03/12 | 14:00 ngày 02/12 | 09:30 ngày 03/12 | 11:00 |
| Tối 03/12 | 14:00 ngày 02/12 | 15:00 ngày 03/12 | 17:30 |
| Trưa 04/12 | 14:00 ngày 03/12 | 09:30 ngày 04/12 | 11:00 |
| Tối 04/12 | 14:00 ngày 03/12 | 15:00 ngày 04/12 | 17:30 |

Vì vậy, vào bất kỳ giờ nào trong ngày 03/12 cũng có ít nhất một ca đang mở để demo đặt món (task 4), và từ sau 09:30 đã có đơn mới của ngày 03/12 để demo giao hàng (task 5).

## 2. Hộp thư thật của từng thành viên

### 2.1. Thành viên cần cung cấp

Mỗi thành viên cung cấp **một địa chỉ Gmail của mình** (không có dấu `+`), gửi riêng cho người chuẩn bị máy trình chiếu. Script tự tạo bí danh có dấu cộng từ địa chỉ đó, ví dụ `ten.cua.ban@gmail.com` thành `ten.cua.ban+saoviet@gmail.com`. Gmail chuyển mọi bí danh về cùng hộp thư gốc, nên thành viên không cần tạo thêm tài khoản.

| Biến của script | Thành viên | Task |
|---|---|---|
| `mail1` | Mai Văn Khai | 1 |
| `mail2` | Lê Chuẩn | 2 |
| `mail3` | Hà Chí Thanh | 3 |
| `mail4` | Đặng Hoàng Ngọc Huệ | 4 |
| `mail5` | Lê Hồng Nhung | 5 |

Trong tài liệu này, `<mailN>` là phần trước `@` của Gmail thành viên N, ví dụ `<mail3>+saoviet@gmail.com`.

### 2.2. Tài khoản gửi thư (SMTP)

Ứng dụng gửi mọi thư qua **một** tài khoản Gmail cấu hình trên máy trình chiếu. Người giữ máy trình chiếu dùng Gmail của mình (hoặc Gmail riêng của nhóm), bật xác minh hai bước, tạo Mật khẩu ứng dụng 16 ký tự và cấu hình như `docs/demo-plan.md` mục 3 bước 2. Không gửi mật khẩu ứng dụng qua nhóm chat.

Thư tới người nhận hiển thị như sau:

- Địa chỉ người gửi luôn là tài khoản Gmail gửi thư (Gmail thay mọi địa chỉ khác bằng tài khoản đăng nhập).
- Thư lời mời hợp tác và thư phản hồi lời mời có tên hiển thị "<tên tổ chức> qua E-Catering" và Reply-To là email của tổ chức đó; bấm Trả lời thì thư đi thẳng tới tổ chức.

### 2.3. Tài khoản đổi email và hộp thư nhận

Sau khi chạy script, các tài khoản dưới đây **đăng nhập bằng email mới**; mật khẩu vẫn là mật khẩu demo `Demo1-d2dae1db74033b44`.

| Tài khoản cũ | Email mới | Tổ chức | Thư nhận trong demo | Hộp thư của |
|---|---|---|---|---|
| `bep12.demo@example.test` | `<mail1>+bep12@gmail.com` | Bếp Thủ Đức Xanh | Hồ sơ đã được xác minh (task 1); lời mời hợp tác của Bình Minh (task 2) | Thành viên 1 |
| `bep13.demo@example.test` | `<mail1>+bep13@gmail.com` | Suất Ăn Đông Á | Xác minh hoặc yêu cầu bổ sung (dự phòng task 1) | Thành viên 1 |
| `congty6.demo@example.test` | `<mail1>+tantien@gmail.com` | Tân Tiến | Doanh nghiệp đã được mở khóa (task 1) | Thành viên 1 |
| `congty3.demo@example.test` | `<mail2>+phuongdong@gmail.com` | Phương Đông | Bếp Phúc Lộc chấp nhận lời mời (task 2) | Thành viên 2 |
| `congty4.demo@example.test` | `<mail2>+hungthinh@gmail.com` | Hưng Thịnh | Bếp Phúc Lộc từ chối lời mời (task 2) | Thành viên 2 |
| `congty5.demo@example.test` | `<mail2>+binhminh@gmail.com` | Bình Minh | Phản hồi lời mời của Thủ Đức Xanh nếu có | Thành viên 2 |
| `congty2.demo@example.test` | `<mail3>+saoviet@gmail.com` | Sao Việt | Hợp đồng kèm PDF (task 3); xác nhận hủy hợp đồng (task 5) | Thành viên 3 |
| `bep.demo@example.test` | `<mail3>+phucloc@gmail.com` | Bếp Phúc Lộc | Doanh nghiệp xác nhận bảng giá, hợp đồng (task 3); phiếu thanh toán, chuyển khoản mô phỏng, đề xuất hủy hợp đồng (task 5) | Thành viên 3 |
| `nv001.anphat@example.test` | `<mail4>+nv001@gmail.com` | Nhân viên An Phát | Thực đơn tuần đã công bố (task 4) | Thành viên 4 |
| `congty.demo@example.test` | `<mail5>+anphat@gmail.com` | An Phát | Đơn đang giao, đã giao, bảng kê mới, xác nhận đã thu, nhắc bảng kê quá hạn (task 5) | Thành viên 5 |

Các địa chỉ tạo mới trong lúc demo (không có trong cơ sở dữ liệu trước):

| Địa chỉ | Dùng ở | Hộp thư của |
|---|---|---|
| `<mail1>+dn@gmail.com` | Doanh nghiệp đăng ký mới (task 1) | Thành viên 1 |
| `<mail1>+ncc@gmail.com` | Nhà cung cấp đăng ký mới (task 1) | Thành viên 1 |
| `<mail3>+nv@gmail.com` | Nhân viên Sao Việt tạo mới (task 3) | Thành viên 3 |

Lưu ý:

- Mọi tài khoản khác vẫn dùng đuôi `@example.test`. Thư gửi tới đó không tới ai; Gmail gửi thư báo lỗi (bounce) về hộp thư của tài khoản gửi thư. Bỏ qua các thư báo lỗi này. Đáng kể nhất: khi task 4 công bố thực đơn tuần, hệ thống gửi thư cho khoảng 59 tài khoản An Phát, chỉ thư của NV001 tới hộp thư thật.
- Khi backend khởi động ngày 03/12, tác vụ nhắc quá hạn gửi ngay thư "Bảng kê BK-2026-00003 đã quá hạn thanh toán" tới An Phát (thành viên 5). Đây là dữ liệu đúng, dùng được khi trình bày task 5.
- Từ 08:00 ngày 03/12, tác vụ nhắc đơn tồn gửi một thư tổng hợp các đơn ngày trước chưa hoàn thành (đơn 02/12) cho An Phát (thành viên 5) và Bếp Phúc Lộc (thành viên 3).
- Trước buổi demo, mỗi thành viên kiểm tra mục Thư rác và đánh dấu "Không phải thư rác" cho thư đầu tiên nhận được.

## 3. Chuẩn bị máy trình chiếu

Làm vào **tối 02/12 hoặc sáng 03/12, trước 09:30**. Nếu làm sau 09:30 ngày 03/12 thì đơn Trưa 03/12 vẫn được tạo ngay khi backend khởi động, nhưng nên làm sớm để có thời gian chạy thử.

1. Kéo mã mới nhất (`git pull`), cấu hình `application-local.yaml` như `docs/demo-plan.md` mục 3 bước 2 và `development/demo-data/README.md` mục 3 (`app.payment.demo-mode: true`).
2. Dừng backend. Dựng lại cơ sở dữ liệu từ gói demo theo `development/demo-data/README.md` mục 4, Cách 1 (thay cổng, người dùng cho đúng máy):

   ```bash
   cd development/demo-data
   export PGHOST=localhost PGPORT=5432 PGUSER=postgres PGCLIENTENCODING=UTF8 PGPASSWORD='<mật khẩu postgres>'
   dropdb --if-exists mealplatform
   createdb --template=template0 --encoding=UTF8 --locale-provider=icu --icu-locale=vi --locale=C mealplatform
   psql -v ON_ERROR_STOP=1 -q -d mealplatform -f demo-full.sql
   mkdir -p ../backend/storage && cp -R storage/. ../backend/storage/
   ```

3. Chạy script tiền kiểm, **vẫn khi backend đang dừng**, thay năm địa chỉ Gmail của thành viên:

   ```bash
   psql -v ON_ERROR_STOP=1 -d mealplatform \
     -v mail1=<gmail thành viên 1> -v mail2=<gmail thành viên 2> -v mail3=<gmail thành viên 3> \
     -v mail4=<gmail thành viên 4> -v mail5=<gmail thành viên 5> \
     -f pretest-demo.sql
   ```

   Script in ba bảng tóm tắt: đơn hàng từ 27/11, số lượt đặt theo ngày và ca, danh sách email đã đổi. Script chạy trong một giao dịch; nếu báo `Not a fresh demo load` nghĩa là cơ sở dữ liệu không phải bản vừa dựng, quay lại bước 2. Không cần chạy lệnh SQL đổi email ở `docs/demo-plan.md` mục 3 bước 4 nữa.
4. Khởi động backend (`./mvnw spring-boot:run` trong `development/backend`) và frontend (`npm run dev` trong `development/frontend`). Flyway tự cập nhật cấu trúc bảng lên bản mới nhất khi khởi động.
5. Kiểm tra nhanh:
   - Đăng nhập `<mail4>+nv001@gmail.com`: trang Thực đơn hiện tuần 30/11 đến 06/12, ca 03/12 đang mở, chưa có lượt đặt; trang Suất đã đặt có một lượt Đã hủy ngày 03/12.
   - Đăng nhập `<mail3>+phucloc@gmail.com`: mục Thanh toán có kỳ chờ lập "HĐ-2026-0001, 23/11 đến 29/11/2026, 10 đơn"; mục Đơn hàng ngày 02/12 có một đơn Đã giao và một đơn Đang giao.
   - Mỗi thành viên nhờ người giữ máy gửi thử một thư (ví dụ quên mật khẩu với email của mình ở mục 2.3) để kiểm tra thư tới được.
6. Sau buổi chạy thử cả nhóm, lặp lại bước 2 đến 4 để có dữ liệu sạch cho buổi chính thức. Mỗi lần dựng lại phải chạy lại script tiền kiểm.

## 4. Hướng dẫn từng task

Quy ước: "Đăng nhập X" nghĩa là đăng xuất tài khoản đang dùng (hoặc mở cửa sổ ẩn danh khác) rồi đăng nhập X với mật khẩu demo. Nên mở mỗi vai trò trong một hồ sơ trình duyệt riêng để chuyển nhanh. Đường dẫn ghi dạng `/supplier/orders` là phần sau `http://localhost:5173`.

### Task 1. Tham gia nền tảng và quản trị (Mai Văn Khai)

Use case: UC-01, UC-02, UC-03, UC-06, UC-41, UC-42. Hộp thư: thành viên 1.

**Bước 1. Doanh nghiệp đăng ký (UC-01).**

1. Mở trang chủ, bấm "Đăng ký", chọn đăng ký doanh nghiệp (`/register/company`).
2. Nhập dữ liệu mẫu:

   | Trường | Giá trị |
   |---|---|
   | Tên công ty | Công ty TNHH Cơ khí Chính xác Tân Phú |
   | Mã số thuế | 0318880033 |
   | Địa chỉ | TP. Hồ Chí Minh, Phường Bình Trưng, 25 Đường số 7 |
   | Người liên hệ | Nguyễn Thị Thu Hà |
   | Email | `<mail1>+dn@gmail.com` |
   | Số điện thoại | 0908 123 456 |
   | Mật khẩu | Tanphu2026a |

3. Bấm "Đăng ký". Hệ thống báo đã gửi link kích hoạt.
4. Mở Gmail của thành viên 1, mở thư kích hoạt, bấm link. Trang kích hoạt báo thành công.

**Bước 2. Nhà cung cấp đăng ký (UC-02).**

1. Mở `/register/supplier`, nhập:

   | Trường | Giá trị |
   |---|---|
   | Tên pháp lý | Công ty TNHH Dịch vụ Suất ăn Hương Quê |
   | Mã số thuế | 0318880044 |
   | Địa chỉ bếp | TP. Hồ Chí Minh, Phường Tân Thuận, 18 Đường Huỳnh Tấn Phát |
   | Người liên hệ | Trần Văn Lộc, `<mail1>+ncc@gmail.com`, 0907 654 321 |
   | Mật khẩu | Huongque2026a |
   | Giấy chứng nhận đăng ký kinh doanh | File PDF trong `development/demo-data/storage/registration/` |

2. Bấm "Đăng ký", mở Gmail, bấm link kích hoạt. Nhà cung cấp mới ở trạng thái chờ xác minh.

**Bước 3. Đăng nhập (UC-03).** Đăng nhập `<mail1>+dn@gmail.com` với mật khẩu sai một lần để thấy thông báo lỗi, sau đó đăng nhập đúng. Không nhập sai quá số lần cho phép (tài khoản bị khóa 15 phút).

**Bước 4. Quản trị xác minh nhà cung cấp (UC-06).**

1. Đăng nhập `admin@ecatering.local`, mở "Xác minh nhà cung cấp" (`/admin/supplier-verifications`).
2. Danh sách có Bếp Thủ Đức Xanh (mới gửi), Suất Ăn Đông Á (đã gửi lại sau khi bổ sung), Bếp Sen Vàng (đang chờ bổ sung) và Hương Quê vừa đăng ký.
3. Mở Bếp Thủ Đức Xanh, xem giấy tờ, bấm "Xác minh" và xác nhận.
4. Mở Gmail thành viên 1: thư báo hồ sơ đã được xác minh gửi tới `<mail1>+bep12@gmail.com`.
5. Nếu còn thời gian: mở Hương Quê, bấm "Gửi yêu cầu bổ sung", ghi lý do "Vui lòng bổ sung Giấy chứng nhận cơ sở đủ điều kiện an toàn thực phẩm còn hiệu lực."; thư gửi tới `<mail1>+ncc@gmail.com`.

**Bước 5. Mở khóa doanh nghiệp (UC-42).**

1. Vẫn tài khoản quản trị, mở "Doanh nghiệp" (`/admin/companies`), mở Công ty TNHH Bao bì Tân Tiến (đang bị khóa), xem lịch sử khóa.
2. Bấm "Mở khóa", nhập lý do "Doanh nghiệp đã bổ sung giấy phép kinh doanh, xác minh lại thông tin hợp lệ." và xác nhận.
3. Mở Gmail: thư báo mở khóa tới `<mail1>+tantien@gmail.com`.
4. Đăng nhập `<mail1>+tantien@gmail.com` để chứng minh đã vào được.

**Bước 6. Tài khoản và thông báo (UC-41).** Với tài khoản Tân Tiến hoặc doanh nghiệp vừa tạo: mở "Tài khoản", đổi số điện thoại liên hệ, lưu; bấm chuông thông báo, mở danh sách thông báo.

Để lại cho task 2: Bếp Thủ Đức Xanh đã xác minh, xuất hiện trong trang tìm kiếm.

### Task 2. Nhà cung cấp chuẩn bị dữ liệu, tìm kiếm và kết nối (Lê Chuẩn)

Use case: UC-11, UC-25, UC-28, UC-12, UC-13, UC-14. Hộp thư: thành viên 2 (và thành viên 1 cho thư tới Bếp Thủ Đức Xanh).

Chuẩn bị trước: một ảnh món ăn JPG hoặc PNG dưới 5 MB, ví dụ ảnh gà nướng.

**Bước 1. Sửa hồ sơ công khai (UC-11).** Đăng nhập `<mail3>+phucloc@gmail.com` (Bếp Phúc Lộc), mở "Hồ sơ" (`/supplier/profile`). Sửa mô tả thành "Bếp suất ăn công nghiệp 12 năm kinh nghiệm, phục vụ khu chế xuất Tân Thuận và khu công nghệ cao, năng lực 3.000 suất mỗi ngày, có suất chay hằng ngày." Thêm khu vực giao hàng Phường Bình Trưng. Lưu.

**Bước 2. Thêm món vào ngân hàng món (UC-25).** Mở "Món và gói suất" (`/supplier/dishes`), bấm "Thêm món":

| Trường | Giá trị |
|---|---|
| Tên món | Gà nướng mật ong |
| Nhóm món | Món mặn |
| Mô tả | Đùi gà ướp mật ong, nướng than, ăn kèm dưa leo |
| Ảnh | Ảnh đã chuẩn bị |

Lưu, chỉ ra mã món do hệ thống cấp (dạng M000xx), không nhập tay.

**Bước 3. Gói suất mẫu (UC-28).** Mở "Gói suất" (`/supplier/packages`), mở G00001 Suất thường. Giải thích: cơ cấu suất gồm Phần mặn và Phần chay; mỗi phần có các yêu cầu nhóm món (Món chính, Món phụ) với số lượng chọn; mỗi cơ cấu món là một dòng trên thực đơn tuần.

**Bước 4. Khách tìm nhà cung cấp (UC-12).** Đăng xuất, mở trang chủ, vào trang tìm nhà cung cấp (`/suppliers`). Chọn Tỉnh/Thành phố là TP. Hồ Chí Minh, bấm "Tìm"; thấy Bếp Thủ Đức Xanh vừa được xác minh ở task 1. Mở hồ sơ công khai của Bếp Phúc Lộc, chỉ ra mô tả vừa sửa ở bước 1.

**Bước 5. Doanh nghiệp gửi lời mời (UC-13).**

1. Đăng nhập `<mail2>+binhminh@gmail.com` (Công ty Bình Minh), mở "Nhà cung cấp", tìm "Thủ Đức Xanh", mở hồ sơ, bấm "Gửi lời mời hợp tác".
2. Nhập: người liên hệ Lê Văn Bình, số điện thoại 0912 345 678, email liên hệ `<mail2>+binhminh@gmail.com`, chọn đề nghị gửi thực đơn mẫu, lời nhắn "Công ty cần khoảng 250 suất trưa từ Thứ Hai đến Thứ Sáu, giao tại Khu công nghiệp Tân Bình, dự kiến bắt đầu từ tháng 01/2027." Bấm "Gửi lời mời hợp tác".
3. Thư "Lời mời hợp tác mới từ Công ty ... Bình Minh" tới `<mail1>+bep12@gmail.com`, nằm trong **hộp thư thành viên 1**. Mở thư, chỉ ra tên hiển thị "Bình Minh qua E-Catering" và địa chỉ Reply-To là email liên hệ vừa nhập.

**Bước 6. Nhà cung cấp phản hồi lời mời (UC-14).**

1. Đăng nhập `<mail3>+phucloc@gmail.com`, mở "Khách hàng", mục lời mời (`/supplier/invitations`).
2. Mở lời mời của Công ty Phương Đông (Đã gửi), bấm "Chấp nhận", xác nhận. Thư "Phúc Lộc đã chấp nhận lời mời hợp tác" tới `<mail2>+phuongdong@gmail.com`.
3. Mở lời mời của Công ty Hưng Thịnh (Đã xem), bấm "Từ chối", lý do "Khu vực giao hàng tại Khu công nghiệp Long Hậu hiện nằm ngoài phạm vi phục vụ của bếp." Thư từ chối tới `<mail2>+hungthinh@gmail.com`.
4. Mở Gmail thành viên 2, chỉ ra Reply-To của hai thư là email tài khoản Bếp Phúc Lộc.

Để lại: quan hệ hợp tác Phương Đông với Phúc Lộc.

### Task 3. Bảng giá, hợp đồng, nhân viên (Hà Chí Thanh)

Use case: UC-16, UC-17, UC-18, UC-19, UC-04. Hộp thư: thành viên 3.

**Bước 1. Xem bảng giá (UC-16).** Đăng nhập `<mail3>+phucloc@gmail.com`, mở "Hợp đồng và bảng giá", mở bảng giá của Công ty Sao Việt: phiên bản 1 đang chờ doanh nghiệp xác nhận, ngày hiệu lực đề xuất 07/12/2026. Giải thích gói suất, đơn giá theo gói, phiên bản.

**Bước 2. Doanh nghiệp xác nhận bảng giá (UC-17).** Đăng nhập `<mail3>+saoviet@gmail.com`, mở "Hợp đồng và bảng giá", mở bảng giá phiên bản 1 của Bếp Phúc Lộc, bấm "Xác nhận". Bảng giá chuyển sang đã xác nhận, chờ tới ngày hiệu lực 07/12. Thư báo đã xác nhận tới `<mail3>+phucloc@gmail.com`.

**Bước 3. Lập và gửi hợp đồng (UC-18).**

1. Đăng nhập `<mail3>+phucloc@gmail.com`, mở "Hợp đồng và bảng giá" hoặc khách hàng Sao Việt, bấm "Tạo hợp đồng", chọn mẫu hợp đồng của nền tảng.
2. Nhập dữ liệu mẫu:

   | Mục, trường | Giá trị |
   |---|---|
   | Bên A: người đại diện, chức vụ | Nguyễn Văn Phúc, Giám đốc |
   | Bên B: người đại diện, chức vụ | Võ Thanh Tùng, Giám đốc nhân sự |
   | Phạm vi phục vụ: đối tượng, loại bữa | Cán bộ công nhân viên nhà máy, bữa Trưa |
   | Số suất dự kiến tối thiểu, tối đa | 80, 150 |
   | Địa chỉ giao hàng: tên điểm nhận, số nhà và đường | Nhà ăn tầng trệt; giữ địa chỉ mặc định của công ty |
   | Người nhận hàng, số điện thoại | Phạm Thị Hồng, 0938 222 333 |
   | Ngày bắt đầu, ngày kết thúc | 07/12/2026 (không trước ngày hiệu lực bảng giá), 30/06/2027 |
   | Chu kỳ thanh toán, hạn thanh toán | Tuần, 7 ngày sau khi kỳ kết thúc |
   | Số ngày báo trước khi chấm dứt | 30 |

3. Bấm "Lưu nháp", "Xuất PDF" để xem bản hợp đồng, sau đó gửi hợp đồng cho doanh nghiệp (hộp thoại "Gửi hợp đồng").
4. Mở Gmail thành viên 3: thư hợp đồng kèm file PDF tới `<mail3>+saoviet@gmail.com`.

**Bước 4. Doanh nghiệp xác nhận hợp đồng (UC-19).** Đăng nhập `<mail3>+saoviet@gmail.com`, mở hợp đồng vừa nhận, bấm "Xác nhận hợp đồng". Hợp đồng chuyển sang Chờ hiệu lực (bắt đầu 07/12). Thư báo tới `<mail3>+phucloc@gmail.com`.

**Bước 5. Tạo nhân viên (UC-04).**

1. Vẫn tài khoản Sao Việt, mở "Nhân viên", bấm "Thêm nhân viên":

   | Trường | Giá trị |
   |---|---|
   | Mã NV | NV013 |
   | Họ tên | Trần Thị Mai Anh |
   | Phòng ban | Chọn một phòng ban có sẵn |
   | Email | `<mail3>+nv@gmail.com` |
   | Số điện thoại | 0903 456 789 |

2. Lưu. Mở Gmail, mở thư đặt mật khẩu, bấm link, đặt mật khẩu `Maianh2026a`.
3. Đăng nhập `<mail3>+nv@gmail.com`: nhân viên thấy trang Thực đơn (chưa có thực đơn vì hợp đồng chưa tới ngày bắt đầu).

Để lại cho task 5: hợp đồng Sao Việt ở Chờ hiệu lực.

### Task 4. Thực đơn, đặt món, chốt đơn (Đặng Hoàng Ngọc Huệ)

Use case: UC-26, UC-27, UC-29, UC-32, UC-34. Hộp thư: thành viên 4. Dùng hợp đồng HĐ-2026-0001 của An Phát.

**Bước 1. Ca ăn (UC-26).** Đăng nhập `<mail3>+phucloc@gmail.com`, mở hợp đồng HĐ-2026-0001, phần thiết lập (`/supplier/contracts/<id>/setup`). Chỉ ra ca Trưa (mở 14:00 hôm trước, đóng 09:30, giao 11:00) và ca Tối (đóng 15:00, giao 17:30).

**Bước 2. Thực đơn phục vụ (UC-27).** Trong ca Trưa, mở thực đơn phục vụ Suất thường (Thứ Hai đến Thứ Sáu) và Suất cao cấp (Thứ Hai, Thứ Tư, Thứ Sáu); giải thích gói suất áp dụng trong ca và giá lấy theo bảng giá.

**Bước 3. Điền và công bố thực đơn tuần (UC-29).**

1. Mở "Thực đơn tuần" (`/supplier/weekly-menus`), mở tuần 07/12/2026 của An Phát (Nháp).
2. Thứ Hai 07/12, ca Trưa, Suất thường có ba dòng trống: Món mặn 2, Canh 1, Xào 1. Điền: Món mặn 2 chọn "Cá basa kho tộ", Canh 1 chọn "Canh bí đỏ thịt bằm", Xào 1 chọn "Su su xào trứng" (ô chỉ hiện món thuộc đúng nhóm món của dòng).
3. Bấm "Công bố", xác nhận. Thư "thực đơn tuần đã công bố" tới `<mail4>+nv001@gmail.com` (các tài khoản An Phát khác dùng địa chỉ giả, xem mục 2.3).

**Bước 4. Nhân viên đặt món (UC-32).**

1. Đăng nhập `<mail4>+nv001@gmail.com`. Trang Thực đơn hiện tuần 30/11 đến 06/12 (Thứ Hai đến Chủ Nhật); các ngày đã qua ở trạng thái đã đóng, kèm lượt đặt đã chốt của NV001.
2. Chọn ngày và ca đang mở theo giờ demo:

   | Giờ demo | Ca để đặt |
   |---|---|
   | Trước 09:30 | Trưa 03/12 hoặc Tối 03/12 |
   | 09:30 đến 14:00 | Tối 03/12 |
   | 14:00 đến 15:00 | Tối 03/12, Trưa 04/12, Tối 04/12 |
   | Sau 15:00 | Trưa 04/12 hoặc Tối 04/12 |

3. Bấm "Chọn món", chọn Suất thường, Phần mặn, chọn 1 món mặn, bấm "Đặt món". Hệ thống báo "Đã đặt Suất thường, Phần mặn, ... cho bữa ...".
4. Bấm "Đổi hoặc hủy", đổi sang Phần chay, lưu. Sau đó hủy lượt đặt, xác nhận; rồi đặt lại Phần mặn.
5. Thử đặt trùng: bấm đặt thêm một suất cùng loại bữa cùng ngày để thấy thông báo "Bạn đã có suất ...".
6. Bấm "Suất đã đặt" (nút trên trang Thực đơn hoặc mục trên thanh điều hướng): danh sách có lượt vừa đặt (Đã đặt), lượt 03/12 Trưa (Đã hủy) và các lượt đã chốt của tuần trước.
7. Bấm "Tuần sau": tuần 07/12 vừa công bố ở bước 3 hiện ra, các ca chưa mở (mở từ 14:00 Chủ Nhật 06/12).

**Bước 5. Chốt đơn (UC-34).** Tác vụ chốt đơn chạy tự động khi tới giờ đóng ca.

- Demo sau 09:30: đăng nhập `<mail3>+phucloc@gmail.com`, mở "Đơn hàng" ngày 03/12: đơn HĐ-2026-0001-20261203-01 (ca Trưa, khoảng 44 suất) ở trạng thái đã chốt, có số suất theo gói, phần và số phần theo từng món. Nếu demo vắt qua 15:00 thì chờ thêm một phút để thấy đơn ca Tối (-02) xuất hiện.
- Demo trước 09:30: giải thích trên đơn ngày 02/12 (đã có sẵn) và cách cấp mã đơn `<số hợp đồng>-<ngày>-<số thứ tự ca>`.

Để lại cho task 5: đơn mới ngày 03/12 (nếu đã chốt) và lượt đặt của NV001.

### Task 5. Giao nhận, thanh toán, kết thúc hợp đồng (Lê Hồng Nhung)

Use case: UC-37, UC-38, UC-22, UC-21. Hộp thư: thành viên 5 (An Phát) và thành viên 3 (Bếp Phúc Lộc, Sao Việt).

**Bước 1. Giao hàng (UC-37).** Đăng nhập `<mail3>+phucloc@gmail.com`, mở "Đơn hàng".

- Demo sau 09:30: chọn ngày 03/12, mở đơn HĐ-2026-0001-20261203-01 (đã chốt), bấm "Xuất giao"; thư "đang được giao" tới `<mail5>+anphat@gmail.com`. Sau đó bấm "Đã giao", giữ số giao mặc định bằng số suất của đơn.
- Demo trước 09:30: chọn ngày 02/12, mở đơn HĐ-2026-0001-20261202-02 (Đang giao, người giao quên bấm), bấm "Đã giao".

Chỉ ra khung đơn tồn ngày trước chưa hoàn thành (đơn của Hòa Bình 26/11, 27/11).

**Bước 2. Xác nhận nhận hàng (UC-38).**

1. Đăng nhập `<mail5>+anphat@gmail.com`, mở "Đơn hàng", chọn ngày 02/12, mở đơn HĐ-2026-0001-20261202-01 (Đã giao, 47 suất).
2. Ở mỗi dòng suất, bấm số suất (ví dụ "40 suất") hoặc nút "Xem" để hiện danh sách nhân viên đã đặt (mã NV, họ tên, phòng ban, món).
3. Nhập số thực nhận: giữ đủ cho mọi dòng, bấm "Xác nhận nhận hàng". Đơn chuyển Hoàn thành, hiện giá trị đơn.
4. Để minh họa nhận thiếu, mở đơn 01/12 Trưa đã hoàn thành: nhận thiếu 2 suất Phần mặn kèm lý do, giá trị đơn chỉ tính số nhận. Đơn 01/12 Tối minh họa nhà cung cấp đánh dấu hoàn thành khi doanh nghiệp không xác nhận.

**Bước 3. Lập và gửi bảng kê (UC-22).** Chi tiết thao tác ở `docs/huong-dan-lap-bang-ke-thu-cong.md`.

1. Đăng nhập `<mail3>+phucloc@gmail.com`, mở "Thanh toán". Khung "Kỳ chờ lập bảng kê" có dòng HĐ-2026-0001, Công ty An Phát, 23/11 đến 29/11/2026, 10 đơn, 11.505.000đ.
2. Bấm "Lập bảng kê". Hệ thống tạo bảng kê nháp, đề xuất hạn thanh toán 06/12/2026 (ngày cuối kỳ cộng 7 ngày).
3. Kiểm tổng tiền, bấm "Gửi bảng kê". Bảng kê được cấp số kế tiếp (dạng BK-2026-000xx). Thư bảng kê mới tới `<mail5>+anphat@gmail.com`.

**Bước 4. Thanh toán (UC-22).**

1. Đăng nhập `<mail5>+anphat@gmail.com`, mở "Thanh toán", mở bảng kê vừa nhận, bấm "Thanh toán": phiếu thanh toán có mã VietQR và nội dung chuyển khoản.
2. Bấm "Mô phỏng" để giả lập chuyển khoản. Bếp Phúc Lộc nhận hai thư: doanh nghiệp tạo phiếu thanh toán và doanh nghiệp đã chuyển khoản (mô phỏng), cả hai tới `<mail3>+phucloc@gmail.com`.
3. Đăng nhập `<mail3>+phucloc@gmail.com`, mở bảng kê, bấm "Xác nhận đã thu". Bảng kê chuyển Đã thanh toán; thư xác nhận đã thu tới `<mail5>+anphat@gmail.com`.
4. Xem thêm BK-2026-00003 (Thanh toán một phần, quá hạn; thư nhắc quá hạn đã tới hộp thư thành viên 5 khi backend khởi động) và sổ đối soát.

**Bước 5. Hủy hợp đồng (UC-21).**

1. Đăng nhập `<mail3>+saoviet@gmail.com`, mở hợp đồng Sao Việt đang Chờ hiệu lực từ task 3, bấm "Đề xuất hủy hợp đồng", lý do "Công ty thay đổi kế hoạch sản xuất quý 1/2027, tạm dừng nhu cầu suất ăn tại nhà máy mới." Thư đề xuất tới `<mail3>+phucloc@gmail.com`.
2. Đăng nhập `<mail3>+phucloc@gmail.com`, mở hợp đồng đó, bấm "Xác nhận hủy". Hợp đồng chuyển Đã hủy; thư báo hợp đồng đã bị hủy gửi cho cả hai bên (`<mail3>+saoviet@gmail.com` và `<mail3>+phucloc@gmail.com`).
3. Không chấm dứt hợp đồng An Phát, vì các lần demo sau cần hợp đồng này.

Kết thúc demo: tóm tắt vòng đời vừa chạy và các tính năng giai đoạn 2.

## 5. Việc của từng thành viên trước buổi demo

| Thành viên | Việc cần làm |
|---|---|
| Tất cả | Gửi địa chỉ Gmail cho người giữ máy trình chiếu trước tối 02/12; đọc đặc tả các use case của mình và task tương ứng ở mục 4; đăng nhập Gmail trên máy trình chiếu (hoặc chuẩn bị chiếu từ điện thoại) để mở thư khi tới lượt |
| Người giữ máy trình chiếu | Cấu hình Gmail gửi thư (mục 2.2); làm mục 3 tối 02/12 hoặc sáng 03/12; dựng lại dữ liệu sau buổi chạy thử |
| Thành viên 2 | Chuẩn bị ảnh món ăn JPG hoặc PNG dưới 5 MB |
| Thành viên 4 | Chốt giờ demo để chọn ca đặt món theo bảng ở task 4 bước 4 |
| Thành viên 5 | Biết trước giờ demo trước hay sau 09:30 để chọn đơn ở bước 1 |
