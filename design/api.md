# DS-03: Danh sách endpoint

> Backend là REST API (ADR-004, chốt 19/11/2026). Danh sách endpoint đầy đủ lấy từ đặc tả OpenAPI do springdoc sinh ra khi chạy backend (`/v3/api-docs`, giao diện xem tại `/swagger-ui.html`); frontend sinh kiểu TypeScript từ cùng đặc tả này. Bảng dưới chỉ ghi endpoint khi cần truy vết tới UC trước lúc có code.

## Quy ước

- Đường dẫn: `/api/<module>/<tài nguyên>`, với module là một trong `account`, `supplier`, `contract`, `menu`, `order`, `payment`, `report`. Ví dụ `/api/contract/contracts/{id}`.
- Xác thực bằng JWT (ADR-004): access token gửi trong header `Authorization: Bearer`; refresh token nằm trong cookie HttpOnly, chỉ gửi tới nhóm đường dẫn `/api/account/auth` (làm mới token, đăng xuất).
- Mã lỗi:

| Mã | Khi nào |
|---|---|
| 400 | Dữ liệu vào không hợp lệ; nội dung trả về có câu thông báo theo đặc tả |
| 401 | Chưa đăng nhập, access token hết hạn, hoặc tài khoản, doanh nghiệp đã bị khóa (NFR-01, BR-42.4) |
| 403 | Không đúng vai trò, hoặc truy cập dữ liệu của tenant khác (NFR-10) |
| 404 | Không có đối tượng |
| 409 | Xung đột phiên bản hoặc trạng thái đã đổi (NFR-14), vi phạm ràng buộc duy nhất (NFR-07) |

## Endpoint

| Method | Path | UC | Vai trò | Mô tả |
|---|---|---|---|---|
| | | | | |
