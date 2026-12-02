# Kế hoạch demo: 5 task cho 5 thành viên

> Lập ngày 29/11/2026. Buổi demo chạy một luồng nghiệp vụ liền mạch từ đăng ký tới thanh toán (giai đoạn GĐ1 đến GĐ12 và GĐ14 của `analysis/scenario.md`), chia thành 5 đoạn nối tiếp. Mỗi thành viên phụ trách một đoạn: chuẩn bị, chạy thử, nắm đặc tả các use case của đoạn và trình bày. Đoạn sau dùng trạng thái mà đoạn trước để lại.
>
> Demo chạy trên bản tham khảo `development/` với gói dữ liệu `development/demo-data`. Email gửi tới hộp thư Gmail thật (mục 3), không dùng Mailpit.
>
> Buổi chính thức ngày 03/12/2026: hướng dẫn thao tác chi tiết từng task, dữ liệu tiền kiểm (`development/demo-data/pretest-demo.sql`) và hộp thư của từng thành viên ở `docs/huong-dan-demo.md`; tài liệu đó thay mục 3 bước 4 và bổ sung chi tiết cho mục 4 của file này.

## 1. Phân công

Thành viên có thể đổi task cho nhau; khi đổi thì sửa bảng này.

| Task | Người phụ trách | Đoạn kịch bản | Use case |
|---|---|---|---|
| 1. Tham gia nền tảng và quản trị | Mai Văn Khai | GĐ1 | UC-01, UC-02, UC-03, UC-06, UC-41, UC-42 |
| 2. Nhà cung cấp chuẩn bị dữ liệu, tìm kiếm và kết nối | Lê Chuẩn | GĐ2, GĐ3 | UC-11, UC-25, UC-28, UC-12, UC-13, UC-14 |
| 3. Bảng giá, hợp đồng, nhân viên | Hà Chí Thanh | GĐ4 đến GĐ6 | UC-16, UC-17, UC-18, UC-19, UC-04 |
| 4. Thực đơn, đặt món, chốt đơn | Đặng Hoàng Ngọc Huệ | GĐ7 đến GĐ10 | UC-26, UC-27, UC-29, UC-32, UC-34 |
| 5. Giao nhận, thanh toán, kết thúc hợp đồng | Lê Hồng Nhung | GĐ11, GĐ12, GĐ14 | UC-37, UC-38, UC-22, UC-21 |

Tổng cộng 26 use case giai đoạn 1, mỗi use case thuộc đúng một task.

## 2. Tài khoản dùng trong demo

Mật khẩu chung của dữ liệu demo ghi ở `development/demo-data/README.md` mục 5. Trong bảng, `<gmail>` là phần trước `@gmail.com` của hộp thư demo (mục 3).

| Vai trò | Email đăng nhập | Dùng ở task |
|---|---|---|
| Quản trị nền tảng | `admin@ecatering.local` | 1 |
| Nhà cung cấp chính, Bếp Phúc Lộc | `bep.demo@example.test` | 2, 3, 4, 5 |
| Nhà cung cấp chờ xác minh, Bếp Thủ Đức Xanh | `<gmail>+bep12@gmail.com` (đổi từ `bep12.demo@example.test`, mục 3 bước 4) | 1, 2 |
| Doanh nghiệp chính, Công ty An Phát | `congty.demo@example.test` | 5 |
| Doanh nghiệp Sao Việt | `<gmail>+saoviet@gmail.com` (đổi từ `congty2.demo@example.test`, mục 3 bước 4) | 3, 5 |
| Doanh nghiệp Bình Minh | `congty5.demo@example.test` | 2 |
| Doanh nghiệp bị khóa, Tân Tiến | `congty6.demo@example.test` | 1 |
| Nhân viên An Phát | `nv001.anphat@example.test` | 4 |
| Doanh nghiệp, nhà cung cấp, nhân viên tạo mới khi demo | `<gmail>+dn@gmail.com`, `<gmail>+ncc@gmail.com`, `<gmail>+nv@gmail.com` | 1, 3 |

## 3. Gửi email tới Gmail thật

Mã gửi email dùng Spring Mail chuẩn và gửi tới email của tài khoản người nhận, nên chỉ cần đổi cấu hình, không sửa mã.

1. Nhóm tạo một tài khoản Gmail dùng riêng cho demo, bật xác minh hai bước, sau đó tạo Mật khẩu ứng dụng (App password, 16 ký tự) tại trang bảo mật của tài khoản Google. Không dùng Gmail cá nhân của thành viên.
2. Trên máy trình chiếu, sửa `development/backend/src/main/resources/application-local.yaml`. File này nằm trong `.gitignore`, không commit, không gửi mật khẩu ứng dụng qua nhóm chat.

   ```yaml
   spring:
     mail:
       host: smtp.gmail.com
       port: 587
       username: <gmail>@gmail.com
       password: <mật khẩu ứng dụng>
       properties:
         mail.smtp.auth: true
         mail.smtp.starttls.enable: true

   app:
     mail:
       from: <gmail>@gmail.com
   ```

   `app.mail.from` phải trùng tài khoản Gmail, vì Gmail thay địa chỉ người gửi khác tài khoản đăng nhập bằng chính tài khoản đó.
3. Mọi địa chỉ nhận dùng bí danh có dấu cộng của hộp thư demo, nên mọi thư về cùng một hộp thư: doanh nghiệp đăng ký mới `<gmail>+dn@gmail.com`, nhà cung cấp đăng ký mới `<gmail>+ncc@gmail.com`, nhân viên tạo mới `<gmail>+nv@gmail.com`. Nạp lại dữ liệu demo sẽ xóa các tài khoản này, nên lần chạy sau dùng lại được các địa chỉ đó.
4. Tài khoản có sẵn trong dữ liệu demo dùng đuôi `@example.test`, thư gửi tới đó không tới ai (Gmail gửi thư báo lỗi về hộp thư demo, ứng dụng vẫn chạy bình thường). Để email xác minh của Bếp Thủ Đức Xanh (UC-06), email lời mời (UC-13) và email hợp đồng kèm PDF của Sao Việt (UC-18) hiện trong Gmail, sau mỗi lần nạp dữ liệu demo chạy lệnh sau (thay `<gmail>`):

   ```sql
   UPDATE user_account SET email = '<gmail>+bep12@gmail.com'   WHERE email = 'bep12.demo@example.test';
   UPDATE user_account SET email = '<gmail>+saoviet@gmail.com' WHERE email = 'congty2.demo@example.test';
   ```

   Chạy bằng `psql -d mealplatform` khi backend đã dừng hoặc đang chạy đều được. Từ đó hai tài khoản này đăng nhập bằng email mới (mục 2).
5. Khi chạy kiểm thử E2E (`npm run e2e`) hoặc test backend, đưa cấu hình `spring.mail` về Mailpit (`host: localhost`, `port: 1025`, bỏ `username`, `password`, `properties`). Kiểm thử E2E đọc token từ cơ sở dữ liệu, không cần hộp thư, nhưng sẽ gửi hàng trăm thư thật tới địa chỉ giả và chạm giới hạn khoảng 500 thư mỗi ngày của Gmail.
6. Thư tới sau vài giây (tác vụ gửi chạy mỗi 5 giây, cộng thời gian của Gmail). Ở lần chạy thử đầu tiên, kiểm tra cả mục Thư rác và đánh dấu "Không phải thư rác". Nếu thư không tới, xem log backend dòng `Sending outbox email ... failed`: thường do sai mật khẩu ứng dụng hoặc chưa bật xác minh hai bước.

## 4. Chi tiết từng task

### Task 1. Tham gia nền tảng và quản trị (Mai Văn Khai)

Đoạn kịch bản: GĐ1. Tài khoản: Khách, `admin@ecatering.local`, `congty6.demo@example.test`.

1. Khách mở trang chủ, đăng ký doanh nghiệp với email `<gmail>+dn@gmail.com`; mở Gmail, bấm link kích hoạt, đặt mật khẩu (UC-01).
2. Khách đăng ký nhà cung cấp với email `<gmail>+ncc@gmail.com`, đính kèm giấy tờ mẫu trong `development/demo-data/storage/registration/`; kích hoạt qua Gmail (UC-02).
3. Đăng nhập bằng tài khoản doanh nghiệp vừa tạo; thử nhập sai mật khẩu một lần để thấy thông báo lỗi, không thử quá số lần cho phép vì tài khoản bị khóa 15 phút (UC-03).
4. Quản trị nền tảng duyệt hồ sơ Bếp Thủ Đức Xanh; mở Gmail xem thư báo đã duyệt (UC-06).
5. Quản trị nền tảng mở khóa Công ty Tân Tiến, sau đó đăng nhập bằng `congty6.demo@example.test` để chứng minh đã vào được (UC-42).
6. Mở trang tài khoản cá nhân: đổi thông tin liên hệ, xem chuông thông báo và danh sách thông báo (UC-41).

Để lại cho task 2: Bếp Thủ Đức Xanh đã xác minh, xuất hiện trong trang tìm kiếm.

### Task 2. Nhà cung cấp chuẩn bị dữ liệu, tìm kiếm và kết nối (Lê Chuẩn)

Đoạn kịch bản: GĐ2, GĐ3. Tài khoản: `bep.demo@example.test`, `congty5.demo@example.test`, Khách.

1. Bếp Phúc Lộc sửa hồ sơ công khai (mô tả, khu vực giao hàng) (UC-11).
2. Thêm một món có ảnh vào ngân hàng món, gắn nhóm món; chỉ ra mã món do hệ thống cấp (UC-25).
3. Mở gói suất mẫu G00001: giải thích cơ cấu suất, cơ cấu phần, yêu cầu nhóm món, số lượng chọn (UC-28).
4. Khách tìm nhà cung cấp theo khu vực, mở hồ sơ công khai; thấy Bếp Thủ Đức Xanh vừa được duyệt ở task 1 (UC-12).
5. Công ty Bình Minh đăng nhập, tìm và gửi lời mời hợp tác cho Bếp Thủ Đức Xanh; mở Gmail xem thư báo có lời mời (UC-13).
6. Bếp Phúc Lộc nhận lời mời của Công ty Phương Đông (đang Đã gửi) và từ chối lời mời của Công ty Hưng Thịnh (đang Đã xem) kèm lý do (UC-14).

Để lại: quan hệ hợp tác Phương Đông với Phúc Lộc (task 5 có thể dùng để kết thúc quan hệ).

### Task 3. Bảng giá, hợp đồng, nhân viên (Hà Chí Thanh)

Đoạn kịch bản: GĐ4 đến GĐ6. Tài khoản: `bep.demo@example.test`, `<gmail>+saoviet@gmail.com`.

Dùng cặp Sao Việt với Phúc Lộc có sẵn: đã hợp tác, bảng giá phiên bản 1 đã gửi, hiệu lực đề xuất 07/12/2026.

1. Bếp Phúc Lộc mở bảng giá của Sao Việt, giải thích gói suất và đơn giá, phiên bản, ngày hiệu lực (UC-16). Nếu còn thời gian, lập một bảng giá mới cho Công ty Phương Đông vừa nhận lời ở task 2.
2. Sao Việt xác nhận bảng giá (UC-17).
3. Bếp Phúc Lộc lập hợp đồng cho Sao Việt: thời hạn bắt đầu từ ngày hiệu lực của bảng giá, địa chỉ giao hàng, chu kỳ thanh toán, phạm vi phục vụ; gửi hợp đồng; mở Gmail xem thư kèm file PDF (UC-18).
4. Sao Việt xác nhận hợp đồng; hợp đồng chuyển sang Chờ hiệu lực (UC-19).
5. Sao Việt tạo một nhân viên với email `<gmail>+nv@gmail.com`; mở Gmail, kích hoạt, đăng nhập bằng tài khoản nhân viên (UC-04).

Để lại cho task 5: hợp đồng Sao Việt ở Chờ hiệu lực.

### Task 4. Thực đơn, đặt món, chốt đơn (Đặng Hoàng Ngọc Huệ)

Đoạn kịch bản: GĐ7 đến GĐ10. Tài khoản: `bep.demo@example.test`, `nv001.anphat@example.test`.

Chuyển sang An Phát vì hợp đồng HĐ-2026-0001 đang hiệu lực và đã chạy nhiều tuần, còn hợp đồng Sao Việt chưa tới ngày bắt đầu.

1. Bếp Phúc Lộc mở ca ăn của hợp đồng An Phát, giải thích giờ mở và giờ đóng đặt món (UC-26).
2. Mở thực đơn phục vụ: gói suất áp dụng trong ca, giá theo bảng giá (UC-27).
3. Mở thực đơn tuần 07/12/2026 đang Nháp, điền món vào các dòng còn trống, công bố (UC-29).
4. Nhân viên An Phát đăng nhập, xem thực đơn có ảnh món, đặt một suất, sửa lựa chọn, hủy rồi đặt lại (UC-32). Chỉ đặt được trong giờ mở ca: từ 14:00 hôm trước tới 09:30 ngày phục vụ, Thứ Hai đến Thứ Sáu.
5. Chốt đơn (UC-34) do bộ hẹn giờ chạy lúc đóng ca. Nếu buổi demo vắt qua 09:30 thì mở danh sách đơn của Bếp Phúc Lộc xem đơn vừa sinh; nếu không, giải thích tác vụ chốt đơn trên đơn đã có (ngày 27/11/2026) và cách cấp mã đơn.

Để lại cho task 5: lượt đặt hoặc đơn mới (nếu đã chốt).

### Task 5. Giao nhận, thanh toán, kết thúc hợp đồng (Lê Hồng Nhung)

Đoạn kịch bản: GĐ11, GĐ12, GĐ14. Tài khoản: `bep.demo@example.test`, `congty.demo@example.test`, `<gmail>+saoviet@gmail.com`.

1. Bếp Phúc Lộc mở danh sách đơn, chuyển đơn đã chốt sang đang giao rồi đã giao (UC-37). Nếu task 4 chưa sinh đơn mới, giải thích trên đơn ngày 27/11/2026.
2. An Phát xác nhận nhận hàng đơn ngày 27/11/2026 đang Đã giao (UC-38).
3. Bếp Phúc Lộc lập bảng kê kỳ 23/11 đến 29/11/2026 ở Nháp, kiểm tổng tiền, gửi cho An Phát (UC-22).
4. An Phát mở bảng kê, mở phiếu thanh toán có mã VietQR, bấm nút mô phỏng chuyển khoản; Bếp Phúc Lộc xác nhận lần thu. Xem thêm bảng kê BK-2026-00003 đang thanh toán một phần và sổ đối soát (UC-22).
5. Sao Việt hủy hợp đồng đang Chờ hiệu lực từ task 3, có lý do (UC-21). Cách khác: kết thúc quan hệ hợp tác Phương Đông với Phúc Lộc từ task 2. Không chấm dứt hợp đồng An Phát, vì các lần demo sau cần hợp đồng đó.

Kết thúc demo: tóm tắt vòng đời vừa chạy và các tính năng giai đoạn 2.

## 5. Chuẩn bị chung

1. Máy trình chiếu: một máy duy nhất chạy đủ 5 task theo thứ tự, vì task sau cần trạng thái task trước. Cài đặt theo `development/demo-data/README.md`, đặt `app.payment.demo-mode: true`, cấu hình Gmail theo mục 3, chạy backend và frontend (`npm run dev`).
2. Trước buổi chính thức: nạp lại dữ liệu demo, chạy lại lệnh SQL ở mục 3 bước 4, đăng nhập thử từng tài khoản ở mục 2.
3. Giờ demo: chọn giờ còn mở ca đặt món (mục task 4). Nếu demo sau tuần 07/12/2026 thì công bố thêm thực đơn tuần tới ngày demo trước khi cho nhân viên đặt món.
4. Mỗi thành viên:
   - đọc đặc tả các use case của mình trong `analysis/uc/uc-specs.md` và đoạn tương ứng trong `analysis/scenario.md`;
   - chạy thử đoạn của mình ít nhất một lần trên dữ liệu vừa nạp, ghi lại lỗi nếu có;
   - chuẩn bị một câu chuyển đoạn nói rõ trạng thái giao lại cho người kế tiếp.
5. Buổi chạy thử cả nhóm: chạy đủ 5 task liền một lượt, bấm giờ từng đoạn, sau đó nạp lại dữ liệu.

## 6. Điểm cần xác nhận ở lần chạy thử đầu tiên

Các điểm sau chưa chạy thử trên giao diện khi lập kế hoạch (nạp dữ liệu demo xóa cơ sở dữ liệu hiện có):

- Lập được hợp đồng Sao Việt với ngày bắt đầu từ 07/12/2026 (task 3).
- Hủy được hợp đồng Sao Việt ở Chờ hiệu lực (task 5).
- Lập được bảng kê kỳ 23/11 đến 29/11/2026 sau khi kỳ kết thúc (task 5).
- Ô email ở form đăng ký và form tạo nhân viên nhận địa chỉ có dấu `+`.
- Gmail nhận đủ thư kích hoạt, thư báo xác minh, thư lời mời, thư hợp đồng kèm PDF.

Điểm nào không đạt thì ghi vào `docs/backlog-loi-nho.md` và sửa bước tương ứng trong file này.
