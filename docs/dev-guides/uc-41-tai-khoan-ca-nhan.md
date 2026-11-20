# UC-41 Quản lý tài khoản cá nhân và thông báo

> Giai đoạn 8, module `account`, mức Should. Cần có trước: 0.4, 0.6 (API chuông đã làm khung). Đặc tả: UC-41.

## 1. Mục tiêu

Mọi người dùng đã đăng nhập xem và sửa họ tên, số điện thoại của chính mình, đổi mật khẩu; người quên mật khẩu đặt lại qua link email; người dùng xem danh sách thông báo, mở đúng đối tượng liên quan và đánh dấu đã đọc.

## 2. Tổng quan

Bốn phần độc lập:

| Phần | Đầu vào | Quy tắc chính |
|---|---|---|
| Thông tin cá nhân | Họ tên, số điện thoại | Email chỉ đọc, không đổi được ở mọi giai đoạn (BR-41.2, Q-72) |
| Đổi mật khẩu | Mật khẩu hiện tại, mới, nhập lại | Kiểm mật khẩu hiện tại, độ mạnh, khớp nhau |
| Quên mật khẩu | Email | Luôn trả cùng một câu, không lộ email nào đã đăng ký; link 24 giờ, dùng một lần; chỉ gửi cho tài khoản `ACTIVE` (BR-41.4) |
| Thông báo | | Mới nhất trên cùng; đánh dấu từng cái hoặc tất cả; chuông hiện số chưa đọc; bấm mở đúng đối tượng (BR-41.5) |

Họ tên và số điện thoại ở đây là của tài khoản. Với nhân viên doanh nghiệp, hồ sơ nhân viên (`employee`) cũng có họ tên, số điện thoại; nhóm quyết định sửa ở đây có cập nhật luôn hồ sơ nhân viên hay không và ghi lại quyết định.

## 3. Các vấn đề cần giải quyết

1. **Không lộ email** khi quên mật khẩu (BR-41.4): thời gian phản hồi và câu trả lời phải giống nhau dù email có hay không.
2. **Link đặt lại** an toàn: ngẫu nhiên, lưu bản băm, 24 giờ, một lần.
3. **Đổi hoặc đặt lại mật khẩu** thì các phiên khác nên bị thu hồi (người lạ đang dùng mật khẩu cũ phải bị đẩy ra).
4. **Mở đúng đối tượng** từ thông báo: thông báo phải lưu loại và id đối tượng; frontend ánh xạ sang đường dẫn trang.
5. **Đếm chưa đọc** nhanh vì chuông hiện trên mọi trang.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | API luôn trả 200 với câu cố định; việc tìm tài khoản và gửi email ghi vào outbox (0.6), không gửi đồng bộ, nên thời gian phản hồi gần như nhau |
| 2 | `account_token` mục đích `RESET_PASSWORD` (0.2), băm SHA-256 |
| 3 | `TokenRevocation.revokeAccount` (0.4) sau khi đổi; giữ phiên hiện tại bằng cách cấp lại refresh token mới cho phiên đang thao tác |
| 4 | Theo cách chốt ở 0.6 (bảng `notification` có loại và id đối tượng); frontend có bảng ánh xạ loại đối tượng sang đường dẫn |
| 5 | Chỉ mục `(user_account_id, read_at)`; API đếm riêng |

## 5. Các bước thực hiện

### Bước 1. API thông tin cá nhân

- `GET /api/account/me/profile`: họ tên, email, số điện thoại, vai trò, tên tổ chức.
- `PUT /api/account/me/profile`: họ tên không trống, số điện thoại đúng định dạng; sai thì câu 4.1 "Vui lòng kiểm tra lại họ tên và số điện thoại."; câu "Đã cập nhật thông tin cá nhân."

### Bước 2. Đổi mật khẩu `POST /api/account/me/password`

1. Mật khẩu hiện tại sai: câu 3a.2.1 "Mật khẩu hiện tại không đúng."
2. Mật khẩu mới chưa đủ mạnh hoặc hai lần nhập không khớp: câu 3a.2.2.
3. Lưu băm mới; thu hồi refresh token khác; câu "Đã đổi mật khẩu."

Quy tắc độ mạnh mật khẩu dùng chung với UC-01, UC-02, UC-04 (một hàm, một bộ quy tắc Zod ở frontend).

### Bước 3. Quên mật khẩu

- `POST /api/public/password/forgot` (email): luôn trả câu 1a.2 "Nếu email có tài khoản, chúng tôi đã gửi hướng dẫn đặt lại mật khẩu."; nếu email thuộc tài khoản `ACTIVE`: tạo token 24 giờ (vô hiệu token đặt lại cũ chưa dùng), ghi thông báo "chỉ email".
- `POST /api/public/password/reset` (token, mật khẩu, nhập lại): token không hợp lệ, hết hạn hoặc đã dùng: câu 1a.4.1; mật khẩu chưa đạt: câu 1a.4.2; lưu, đánh dấu token đã dùng, thu hồi mọi refresh token; frontend chuyển trang đăng nhập với câu "Đặt lại mật khẩu thành công."

API đặt mật khẩu lần đầu của UC-04 (`/password/set`) dùng chung phần kiểm token và lưu mật khẩu.

### Bước 4. Thông báo

Hoàn thiện các API khung của 0.6: danh sách (mới nhất trên cùng, phân trang), đếm chưa đọc, đánh dấu một, đánh dấu tất cả. API danh sách trả `objectType`, `objectId` để mở đúng trang.

### Bước 5. Frontend

- Trang "Tài khoản cá nhân": biểu mẫu thông tin, thẻ "Đổi mật khẩu".
- Trang "Quên mật khẩu" và trang "Đặt lại mật khẩu" (đọc token từ URL), liên kết từ trang đăng nhập.
- Chuông trên thanh đầu trang: số chưa đọc (TanStack Query tải lại định kỳ, ví dụ mỗi 60 giây, và khi chuyển trang); bảng thả xuống danh sách thông báo; bấm thì đánh dấu đã đọc và chuyển tới trang của đối tượng; nút "Đánh dấu tất cả đã đọc".

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Sửa họ tên trống | Câu 4.1 |
| Gửi email trong yêu cầu sửa | Bị bỏ qua, email không đổi |
| Đổi mật khẩu với mật khẩu hiện tại sai | Câu 3a.2.1 |
| Đổi mật khẩu xong, phiên ở máy khác làm mới token | Bị từ chối |
| Quên mật khẩu với email không tồn tại; email của tài khoản `DISABLED` | Cùng câu 1a.2; không có email gửi đi |
| Link sau 24 giờ; link dùng lần hai | Câu 1a.4.1 |
| Bấm thông báo "Bảng giá phiên bản 2 đã được gửi" | Mở đúng trang bảng giá; số chuông giảm 1 |
| Đánh dấu tất cả | Số chuông về 0 |

## 7. Tài liệu liên quan

- `docs/dev-guides/0-4-xac-thuc-phan-quyen.md`, `0-6-thong-bao-email.md`, `uc-04-quan-ly-nhan-vien.md`
- BR-41.1 đến BR-41.6; Q-46, Q-71, Q-72, Q-73
