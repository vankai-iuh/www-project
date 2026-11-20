# Thiết kế giao diện: UC-06 Xác minh tài khoản nhà cung cấp

> Đầu ra của bước "Trước khi lập trình giao diện" (`docs/dev-guides/quy-tac-phat-trien.md` mục 3.1). Viết ngày 20/11/2026 theo đặc tả UC-06 và hợp đồng API chốt khi chạy `/orchestrate UC-06`. Khung trang quản trị theo `khung-dieu-huong.md`; trang tổng quan theo `admin-dashboard.md`. Trạng thái: Đã xác nhận, Mai Văn Khai xác nhận ngày 20/11/2026, chốt cả năm mục ở mục 7 như đề xuất.

## 1. Các trang

| Trang | Đường dẫn | Ai vào được | Nguồn |
|---|---|---|---|
| Danh sách chờ xác minh | `/admin/supplier-verifications` | `PLATFORM_ADMIN` | UC-06 bước 1, 2; ngoại lệ 2.1 |
| Chi tiết và xử lý | `/admin/supplier-verifications/:supplierId` | `PLATFORM_ADMIN` | UC-06 bước 3 đến 6; luồng 5a |
| Tổng quan quản trị (đã có) | `/admin` | `PLATFORM_ADMIN` | Thay dữ liệu minh họa bằng dữ liệu thật (`admin-dashboard.md` mục 4) |

## 2. Luồng thao tác

Luồng chính:

1. Quản trị bấm menu "Xác minh nhà cung cấp" hoặc nút "Xác minh ngay" ở trang tổng quan.
2. Danh sách hiện các nhà cung cấp chờ xét, cũ nhất lên trước (BR-06.5): tên pháp lý, mã số thuế, ngày gửi, huy hiệu "Gửi lần đầu" hoặc "Gửi lại".
3. Quản trị bấm một dòng, sang trang chi tiết.
4. Trang chi tiết hiện: tên pháp lý, mã số thuế, địa chỉ bếp (số nhà và đường, Phường/Xã, Tỉnh/Thành phố), người liên hệ (họ tên, email, số điện thoại), giấy chứng nhận đăng ký kinh doanh (nút "Xem file"), giấy an toàn thực phẩm nếu có (nút "Xem file", ngày cấp, ngày hết hạn), lịch sử các lần gửi.
5. Quản trị bấm "Xác minh", hộp xác nhận hiện "Xác minh <tên pháp lý>? Nhà cung cấp sẽ hiện trên trang tìm kiếm.", bấm "Xác minh" lần nữa.
6. Thành công: thông báo ngắn "Đã xác minh nhà cung cấp.", quay về danh sách; nhà cung cấp nhận email "Tài khoản đã được xác minh và hiện trên trang tìm kiếm."

Luồng thay thế 5a: bấm "Từ chối", hộp thoại có ô "Lý do" (nhiều dòng) và nút "Gửi yêu cầu bổ sung". Thành công: thông báo ngắn "Đã gửi yêu cầu bổ sung.", quay về danh sách; nhà cung cấp nhận email "Hồ sơ cần bổ sung: <lý do>."

Xem file: mở trong tab mới (file được tải kèm token rồi mở, vì tab mới không tự gửi token).

Ngoại lệ và trường hợp khác:

| Trường hợp | Câu thông báo | Hiển thị |
|---|---|---|
| 2.1 Không có nhà cung cấp chờ | "Không có nhà cung cấp nào đang chờ xác minh." | Thay cho danh sách |
| 5a.2.1 Chưa nhập lý do | "Vui lòng nhập lý do từ chối." | Dưới ô Lý do, hộp thoại không đóng |
| Lý do quá dài | "Lý do tối đa 1000 ký tự." | Dưới ô Lý do |
| Quản trị khác đã xử lý trước (NFR-14) | "Trạng thái đã thay đổi, vui lòng tải lại." | Thông báo lỗi; trang chi tiết tải lại dữ liệu |
| Mở chi tiết của nhà cung cấp đã xác minh hoặc đang chờ bổ sung | Không có nút "Xác minh", "Từ chối"; dòng trạng thái "Đã xác minh" hoặc "Đang chờ nhà cung cấp bổ sung" | Đầu trang chi tiết |
| Không tìm thấy nhà cung cấp | "Không tìm thấy nhà cung cấp." | Thay cho nội dung |

## 3. Bố cục

```
Máy tính (1280)                                        Điện thoại (375)
+----------------------------------------------+       +---------------------+
| Xác minh nhà cung cấp                         |       | Xác minh nhà cung   |
| +------------------------------------------+ |       | cấp                 |
| | Công ty Suất ăn Phúc Lộc     [Gửi lần đầu]| |       | +-----------------+ |
| | 0316789012 · Gửi 15/11/2026            > | |       | | Phúc Lộc  [Gửi  | |
| |------------------------------------------| |       | | lần đầu]      > | |
| | Công ty TNHH Bếp Xanh           [Gửi lại]| |       | | 0316789012      | |
| | 0317654321 · Gửi 17/11/2026            > | |       | | 15/11/2026      | |
| +------------------------------------------+ |       | +-----------------+ |
+----------------------------------------------+       +---------------------+

Chi tiết (máy tính hai cột, điện thoại một cột)
+----------------------------------------------+
| < Danh sách                                   |
| Công ty Suất ăn Phúc Lộc        [Gửi lần đầu] |
| +--------------------+ +-------------------+ |
| | Thông tin pháp lý  | | Giấy tờ           | |
| | Mã số thuế ...     | | Giấy CN ĐKKD      | |
| | Địa chỉ bếp ...    | |   [Xem file]      | |
| | Người liên hệ ...  | | Giấy ATTP ...     | |
| +--------------------+ +-------------------+ |
| Lịch sử các lần gửi (mới nhất trên cùng)      |
|  Gửi 15/11 · Gửi lần đầu · chờ xét            |
|  Gửi 02/11 · Cần bổ sung · "Thiếu trang 2"    |
|          · bởi Quản trị nền tảng 03/11 10:20  |
|                       [Từ chối]  [Xác minh]   |
+----------------------------------------------+
```

- Danh sách kiểu iOS như trang tổng quan (hàng tối thiểu 56 px, huy hiệu không xuống dòng, mũi tên phải); dùng lại `VerificationQueue`.
- Chi tiết: hai thẻ trắng bo 16 px; lịch sử là danh sách, mỗi lần gửi một hàng với huy hiệu trạng thái: "Gửi lần đầu" (thông tin), "Gửi lại" (đang chờ), "Cần bổ sung" (cảnh báo), "Đã xác minh" (thành công).
- Hai nút ở cuối: "Từ chối" (viền), "Xác minh" (đen). Trên điện thoại hai nút rộng hết hàng, xếp dọc, "Xác minh" ở trên.
- Hộp thoại dùng `Dialog` sẵn có; ô Lý do dùng `Textarea` (thêm bằng `npx shadcn@latest add textarea`).

## 4. Trang tổng quan

Bỏ dòng phụ "Dữ liệu minh họa". Bốn ô số liệu, khối nhấn vàng, hàng chờ lấy từ `GET /api/admin/dashboard`. Mỗi dòng hàng chờ dẫn tới `/admin/supplier-verifications/:supplierId`. Khối "Khóa, mở khóa gần đây" đọc `company_lock_log` (đang trống cho tới UC-42) nên hiện câu trống đã có.

## 5. Trạng thái

| Trạng thái | Hiển thị |
|---|---|
| Đang tải | "Đang tải…" |
| Lỗi tải | Câu lỗi trong ô nền đỏ nhạt, `role="alert"` |
| Đang gửi xác minh, từ chối | Nút trong hộp thoại bị khóa |
| Đang mở file | Nút "Xem file" bị khóa tới khi mở xong; lỗi thì thông báo ngắn câu lỗi |

## 6. Kiểm thử giao diện

- Vitest: hộp từ chối báo câu 5a.2.1 khi bỏ trống, câu lý do quá dài; trang chi tiết ẩn hai nút khi lần gửi mới nhất không còn chờ xét; danh sách trống hiện câu 2.1.
- Playwright (hai cỡ màn hình): đăng ký và kích hoạt một nhà cung cấp (dùng lại cách của `register-supplier.spec.ts`), quản trị đăng nhập, thấy nhà cung cấp trong danh sách, mở chi tiết, từ chối có lý do; rồi một nhà cung cấp khác được xác minh và không còn trong danh sách; trang tổng quan hiện số đúng. Thêm hai đường dẫn vào `responsive.spec.ts`.

## 7. Đã chốt (20/11/2026)

1. Câu thông báo cho quản trị sau khi xử lý: "Đã xác minh nhà cung cấp.", "Đã gửi yêu cầu bổ sung." (đặc tả chỉ có câu gửi nhà cung cấp).
2. Giới hạn lý do 1000 ký tự, câu "Lý do tối đa 1000 ký tự."
3. Hộp xác nhận trước khi xác minh (đặc tả không có bước này; thêm để tránh bấm nhầm vì xác minh không hoàn tác được ở giai đoạn 1).
4. Thông báo cho nhà cung cấp gửi qua email (thông báo trong hệ thống làm sau, như UC-02).
5. Trang tổng quan dùng dữ liệu thật trong UC này.
