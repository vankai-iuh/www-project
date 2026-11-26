# Thiết kế đợt 9 (phần UC-41): Tài khoản cá nhân và thông báo

> Đầu ra của bước "Trước khi lập trình giao diện" (`docs/dev-guides/quy-tac-phat-trien.md` mục 3.1) cho phần UC-41 của đợt 9 (`sitemap-va-phan-quyen.md` mục 5.2), chế độ một phiên. Viết ngày 25/11/2026 theo đặc tả UC-41 (BR-41.1 đến BR-41.6), Q-71, Q-72, Q-73, Q-89, Q-90, NFR-13, `docs/development-plan.md` mục 0.6 bước 4. Trạng thái: **Làm trước theo yêu cầu của Mai Văn Khai ngày 25/11/2026, chờ xác nhận** (mục 6 là các đề xuất đã áp dụng). UC-21, UC-42 của đợt 9 làm sau.

## 1. Các trang

| Trang | Đường dẫn | Ai vào được | Nguồn |
|---|---|---|---|
| Tài khoản cá nhân: thông tin, đổi mật khẩu | `/account` | Mọi người đã đăng nhập | Bước 1 đến 4, luồng 3a |
| Quên mật khẩu | `/forgot-password` | Khách | Luồng 1a bước 1a.1, 1a.2 |
| Đặt lại mật khẩu | `/reset-password?token=` | Khách | Luồng 1a bước 1a.3, 1a.4 |
| Chuông thông báo (thanh đầu trang, mọi trang sau đăng nhập) | Hộp danh sách mở từ chuông | Mọi người đã đăng nhập | Luồng 1b, 1c |

Trang chờ `todo("/account")` và `/forgot-password` trong `router.tsx` được thay bằng trang thật; trang đăng nhập đã có liên kết "Quên mật khẩu".

## 2. Trang `/account`

- Khung "Thông tin cá nhân": email (chỉ đọc, ghi chú "Email không đổi được"), vai trò, tổ chức (chỉ đọc), họ tên, số điện thoại, nút "Lưu". Thành công: "Đã cập nhật thông tin cá nhân."; lỗi: "Vui lòng kiểm tra lại họ tên và số điện thoại." (4.1). Lưu xong, tên trên thanh đầu trang đổi theo.
- Khung "Đổi mật khẩu": mật khẩu hiện tại, mật khẩu mới, nhập lại mật khẩu mới, nút "Đổi mật khẩu". Thành công: "Đã đổi mật khẩu."; sai mật khẩu hiện tại: "Mật khẩu hiện tại không đúng." (3a.2.1); mật khẩu mới yếu hoặc không khớp: "Mật khẩu mới chưa đạt yêu cầu hoặc hai lần nhập không khớp." (3a.2.2). Quy tắc độ mạnh như đăng ký: tối thiểu 8 ký tự, có chữ và số, tối đa 72 byte (Q-89).

## 3. Quên và đặt lại mật khẩu (luồng 1a, BR-41.4)

- `/forgot-password`: ô email, nút "Gửi hướng dẫn"; luôn hiện "Nếu email có tài khoản, chúng tôi đã gửi hướng dẫn đặt lại mật khẩu." Chỉ tài khoản `ACTIVE` thuộc tổ chức không bị khóa nhận email; link cũ chưa dùng bị vô hiệu khi gửi link mới.
- Email "Đặt lại mật khẩu" chứa link `/reset-password?token=...`, hiệu lực 24 giờ, dùng một lần (token `RESET_PASSWORD` của `account_token`, lưu bản băm).
- `/reset-password`: mật khẩu mới, nhập lại; nút "Đặt lại mật khẩu". Thành công: chuyển `/login` kèm "Đặt lại mật khẩu thành công."; link hết hạn hoặc đã dùng: "Link đặt lại mật khẩu không còn hiệu lực. Vui lòng yêu cầu lại." (1a.4.1) kèm liên kết tới `/forgot-password`; mật khẩu yếu hoặc không khớp: câu 1a.4.2.

## 4. Thông báo trong hệ thống (luồng 1b, 1c, BR-41.5, BR-41.6)

- Mỗi email nghiệp vụ có liên kết tới một trang của ứng dụng (bảng giá, hợp đồng, đơn, bảng kê, thực đơn...) đồng thời là một thông báo trong hệ thống: tiêu đề bằng tiêu đề email, liên kết bằng đường dẫn trang. Email chứa token (kích hoạt, đặt mật khẩu, đặt lại mật khẩu) không thành thông báo.
- Thông báo được ghi trong cùng giao dịch nghiệp vụ (`notification_outbox`), nên vẫn có khi gửi email lỗi (NFR-13).
- Chuông trên thanh đầu trang hiện số chưa đọc (ẩn khi 0, hiện "99+" khi quá 99); làm mới mỗi 60 giây. Bấm chuông mở hộp danh sách 30 thông báo mới nhất, chưa đọc in đậm kèm chấm; bấm một thông báo thì đánh dấu đã đọc và mở trang liên quan; nút "Đánh dấu tất cả đã đọc". Không có thông báo: "Chưa có thông báo nào."

## 5. Ngoài phạm vi

| Việc | Ghi chú |
|---|---|
| Tùy chọn tắt email | BR-41.6: giai đoạn 1 không có |
| Đổi email | Q-72: không có ở mọi giai đoạn |
| Giới hạn số lần gửi email quên mật khẩu | Ghi backlog (chống spam) |
| Trang danh sách thông báo đầy đủ có phân trang | Hộp chuông hiện 30 thông báo mới nhất |

## 6. Đề xuất đã áp dụng (chờ xác nhận)

| Số | Vấn đề | Đề xuất |
|---|---|---|
| 1 | Nơi lưu thông báo trong hệ thống (`development-plan.md` mục 0.6 bước 4) | Dùng chung `notification_outbox`, thêm `in_app`, `link_path`, `read_at`, `created_at`; không thêm bảng mới. `EmailService.enqueue` tự đặt `in_app` khi biến `link` là trang của ứng dụng và không chứa token |
| 2 | Đổi mật khẩu và các phiên khác | Thu hồi mọi refresh token khác của tài khoản, giữ phiên đang dùng; endpoint nằm dưới `/api/account/auth/` để đọc cookie refresh token |
| 3 | Đặt lại mật khẩu | Thu hồi mọi phiên của tài khoản; xóa bộ đếm sai mật khẩu và khóa tạm (BR-03) |
| 4 | Số điện thoại | Không bắt buộc, trống thì xóa; có thì đúng định dạng Q-90. Tài khoản gắn hồ sơ nhân viên (UC-04) bắt buộc số điện thoại, và họ tên, số điện thoại được cập nhật cả ở hồ sơ nhân viên |
| 5 | Chuông | Làm mới mỗi 60 giây; hộp danh sách 30 thông báo mới nhất |

## 7. Ma trận kiểm thử

Mã ca `T9-xx` ghi trong `@DisplayName` của test backend hoặc tên test Vitest, Playwright. Loại: B tích hợp backend, V Vitest, E Playwright, R responsive.

| Mã | Tình huống | Loại | Kết quả mong đợi |
|---|---|---|---|
| T9-01 | Xem thông tin cá nhân | B, E | Họ tên, email, số điện thoại, vai trò, tổ chức |
| T9-02 | Sửa họ tên, số điện thoại (có dấu cách, dấu chấm) | B, E | 200 "Đã cập nhật thông tin cá nhân."; số điện thoại lưu dạng chỉ chữ số |
| T9-03 | Họ tên trống; số điện thoại sai định dạng | B, V | 400 "Vui lòng kiểm tra lại họ tên và số điện thoại." |
| T9-04 | Tài khoản nhân viên sửa thông tin; xóa số điện thoại | B | Hồ sơ nhân viên cập nhật theo; xóa số thì 400 câu T9-03 |
| T9-05 | Đổi mật khẩu đúng | B, E | 200 "Đã đổi mật khẩu."; phiên khác không làm mới được, phiên hiện tại vẫn làm mới được |
| T9-06 | Mật khẩu hiện tại sai | B, E | 400 "Mật khẩu hiện tại không đúng." |
| T9-07 | Mật khẩu mới yếu; nhập lại không khớp | B, V | 400 "Mật khẩu mới chưa đạt yêu cầu hoặc hai lần nhập không khớp." |
| T9-08 | Quên mật khẩu: email có tài khoản ACTIVE; không có; tài khoản bị vô hiệu hóa | B, E | Cùng câu BR-41.4; chỉ tài khoản ACTIVE có email đặt lại; gửi lần hai thì link cũ hết hiệu lực |
| T9-09 | Đặt lại mật khẩu đúng | B, E | 200 "Đặt lại mật khẩu thành công."; đăng nhập được bằng mật khẩu mới; mọi phiên cũ bị thu hồi |
| T9-10 | Link quá 24 giờ; link đã dùng | B | 410 "Link đặt lại mật khẩu không còn hiệu lực. Vui lòng yêu cầu lại." |
| T9-11 | Đặt lại với mật khẩu yếu hoặc không khớp | B | 400 câu T9-07 |
| T9-12 | Sự kiện có liên kết trang tạo thông báo; email kích hoạt, đặt mật khẩu, đặt lại mật khẩu không tạo | B | Đúng `in_app`, `link_path` |
| T9-13 | Danh sách thông báo | B, E | Mới nhất ở trên, số chưa đọc đúng, chỉ của chính người dùng |
| T9-14 | Bấm một thông báo | B, E | Đã đọc, số giảm, mở đúng trang |
| T9-15 | Đánh dấu tất cả đã đọc | B, E | Số về 0 |
| T9-16 | Đánh dấu đọc thông báo của người khác | B | 404 |
| T9-70 | Không có token gọi `/api/account/me`, `/api/account/notifications`, đổi mật khẩu | B | 401 |
| T9-73 | Ảnh `/account`, `/forgot-password`, `/reset-password`, hộp chuông ở 375 x 812 và 1280 x 800 | R | Không tràn ngang, nút bấm được |

## 8. Hợp đồng API

| Phương thức | Đường dẫn | Ai gọi | Request | Response, lỗi |
|---|---|---|---|---|
| GET | `/api/account/me` | Đã đăng nhập | | 200 `MeResponse` thêm `phone` |
| PUT | `/api/account/me` | Đã đăng nhập | `{ fullName, phone }` | 200 `{ me, message }`. 400 T9-03 |
| POST | `/api/account/auth/change-password` | Đã đăng nhập (đọc cookie refresh token) | `{ currentPassword, newPassword, confirmPassword }` | 200 `{ message }`. 400 T9-06, T9-07; 401 |
| POST | `/api/public/password/forgot` | Khách | `{ email }` | 200 `{ message }` luôn cùng câu |
| POST | `/api/public/password/reset` | Khách | `{ token, password, confirmPassword }` | 200 `{ message }`. 400 T9-11; 410 T9-10 |
| GET | `/api/account/notifications` | Đã đăng nhập | | 200 `{ unread, items: { id, title, link, createdAt, read }[] }` (30 mới nhất) |
| POST | `/api/account/notifications/{id}/read` | Đã đăng nhập | | 200 `{ unread }`. 404 T9-16 |
| POST | `/api/account/notifications/read-all` | Đã đăng nhập | | 200 `{ unread: 0 }` |

Cơ sở dữ liệu (V22): `notification_outbox` thêm `in_app BOOLEAN NOT NULL DEFAULT false`, `link_path VARCHAR(500)`, `read_at TIMESTAMPTZ`, `created_at TIMESTAMPTZ NOT NULL DEFAULT now()`; chỉ mục (`user_account_id`, `id`) WHERE `in_app`.

## 9. Ghi chú khi làm (25/11/2026)

- V22 thêm `in_app`, `link_path`, `read_at`, `created_at` vào `notification_outbox`; `EmailService.enqueue` tự đặt `in_app` theo biến `link` (trang của ứng dụng, không chứa `token=`). Thông báo trước V22 không hiện trong chuông.
- `MeResponse` thêm `phone`; phiên đăng nhập ở frontend có `setUser` để tên trên thanh đầu trang đổi ngay sau khi lưu.
- Đổi mật khẩu đặt ở `/api/account/auth/change-password` (nhóm mở cho khách để nhận cookie refresh token), tự đòi người đã đăng nhập (401 khi không có token).
- Trang đặt lại mật khẩu dùng câu "Mật khẩu mới chưa đạt yêu cầu hoặc hai lần nhập không khớp." cho cả lỗi độ mạnh và lỗi nhập lại, đúng đặc tả 1a.4.2, 3a.2.2.
- Kiểm tra: backend 340/340 (thêm `ProfileTests` 11 test); `tsc`, lint, Vitest 132/132, build đạt; Playwright toàn bộ 113 đạt, 1 hỏng chập chờn (`meal-package.spec.ts` thẻ Cơ cấu món trên mobile, hết 30 giây; chạy lại 3 lần đều đạt, ghi backlog), 2 bỏ qua có chủ đích; đã xem ảnh trang tài khoản, chuông, đặt lại mật khẩu ở hai cỡ màn hình.
- Tự kiểm QA: không có lỗi Critical, Major. Tự kiểm Security: PASS (mọi thao tác theo `accountId` của `CurrentUser`; thông báo của người khác 404; quên mật khẩu luôn cùng câu, không lộ email; token đặt lại lưu bản băm, 24 giờ, một lần, gửi link mới thì link cũ hết hiệu lực; email chứa token không thành thông báo trong hệ thống; đổi mật khẩu thu hồi phiên khác, đặt lại thu hồi mọi phiên). Chưa giới hạn số lần gửi email quên mật khẩu (backlog). Kiểm tra không độc lập.
