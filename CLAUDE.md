# CLAUDE.md

Hướng dẫn cho Claude Code (và cả team) khi làm việc trong repo này. Giữ file này ngắn gọn: chỉ ghi quy tắc và chỉ đường, nội dung chi tiết đặt trong `docs/` và các thư mục giai đoạn.

## Tổng quan dự án

Nền tảng kết nối **Doanh nghiệp** với **Nhà cung cấp suất ăn công nghiệp (NCC)**: tìm kiếm NCC → mời hợp tác → báo giá & xác nhận bảng giá → hợp đồng → thiết lập thực đơn/ca ăn → nhân viên đặt món → chốt đơn → giao nhận → thanh toán.

- Môn học / dự án: Java WWW (ứng dụng web Java).
- Team: 3–5 thành viên.
- Kịch bản nghiệp vụ gốc: [Requirements/research/System specification scenario.md](Requirements/research/System%20specification%20scenario.md)

### Tác nhân (actors)

| Tác nhân | Vai trò chính |
|---|---|
| Doanh nghiệp (Admin/HR) | Đăng ký tài khoản công ty, tìm NCC, gửi lời mời hợp tác, xác nhận bảng giá & hợp đồng, tạo/import tài khoản nhân viên, nhận món & thanh toán |
| Nhân viên doanh nghiệp | Xem thực đơn, đăng ký suất ăn trong thời gian mở ca |
| Nhà cung cấp (NCC) | Quản lý món/định lượng, bảng giá, tạo hợp đồng (PDF + email), thiết lập ca, cơ cấu phần, thực đơn tuần, giao món |
| Quản trị nền tảng | Hỗ trợ, cảnh báo / vô hiệu hóa NCC vi phạm |

### Thuật ngữ cốt lõi (dùng thống nhất trong mọi tài liệu và code)

- **Ngân hàng món ăn**: danh mục món của NCC, mỗi món có mã (vd `M01`) và **định lượng** nguyên liệu.
- **Ca ăn**: sáng/trưa/chiều/tối…, có giờ mở–đóng đặt món (khóa = chốt số lượng).
- **Thực đơn phục vụ**: một gói suất ăn trong ca, có giá/phần (vd Suất thường 35.000đ).
- **Cơ cấu phần** (vd Phần mặn, Phần chay) → gồm các **Nhóm món** (chính/phụ) → gồm các **Cơ cấu món** (mỗi cơ cấu món = 1 dòng/slot trên thực đơn tuần). Cơ cấu dùng để ràng buộc lựa chọn khi nhân viên đặt món.
- **Thực đơn tuần**: khởi tạo bằng cách chép khung cấu trúc ca/cơ cấu sang tuần mới, sau đó điền món vào từng slot.
- **Bảng giá (có phiên bản)**: chỉ có hiệu lực khi Doanh nghiệp xác nhận; đơn đã chốt giữ giá cũ.
- **Hợp đồng**: chỉ chuyển sang *Hiệu lực* khi Doanh nghiệp xác nhận trên hệ thống (kèm bản scan nếu có). Mọi giao dịch (thực đơn, ca, đơn, đặt món) chỉ phát sinh khi hợp đồng đang hiệu lực.

### Ngoài phạm vi giai đoạn 1

Hóa đơn điện tử VAT, thanh toán gom theo tuần/tháng/quý (giai đoạn 1 cố định **theo ngày**), tính năng "Bổ sung suất ăn", chữ ký số, giao hàng qua bên thứ ba.

## Tech stack

> TODO: team chốt rồi cập nhật tại đây (và ghi lý do vào `docs/decisions/`).

- Backend: _chưa chốt_ (Spring Boot? Jakarta EE?)
- Frontend: _chưa chốt_
- Database: _chưa chốt_
- Build: _chưa chốt_ (Maven/Gradle)

## Cấu trúc thư mục

```
Requirements/   Giai đoạn 1: thu thập & đặc tả yêu cầu
  research/     Kịch bản nghiệp vụ, tài liệu tham khảo
  templates/    Mẫu đặc tả (.docx/.pdf) — chỉ để tham chiếu định dạng
  report/       Tài liệu đặc tả hoàn chỉnh để nộp
Design/         Giai đoạn 2: thiết kế (kiến trúc, ERD, sequence, UI)
Develop/        Giai đoạn 3: mã nguồn
docs/           Context dùng chung cho team & Claude
  STATUS.md     ⭐ Trạng thái hiện tại: giai đoạn, task đã xong/đang làm/tiếp theo, ai phụ trách
  decisions/    Quyết định đã chốt (ADR): NNN-ten-quyet-dinh.md
  handoff/      Tóm tắt cuối mỗi phiên: YYYY-MM-DD-<tên>-<chủ-đề>.md
```

## Quy trình làm việc (bắt buộc với Claude)

1. **Đầu phiên**: đọc `docs/STATUS.md` và 1–2 file mới nhất trong `docs/handoff/` trước khi làm. **Không** đọc lại toàn bộ dự án; dùng grep theo mã truy vết (bên dưới) để tìm đúng phần liên quan.
2. **Không bàn lại** những gì đã có trong `docs/decisions/` trừ khi người dùng yêu cầu.
3. **Cuối phiên** (hoặc khi người dùng gõ "handoff"): cập nhật `docs/STATUS.md` và tạo một file trong `docs/handoff/` ghi: đã làm gì, file nào thay đổi, vấn đề còn mở, bước tiếp theo.
4. Nếu `docs/STATUS.md` hoặc các thư mục trong `docs/` chưa tồn tại, hãy đề xuất tạo trước khi tiếp tục.
5. Lệnh tắt: `/start` (bước 1) và `/handoff` (bước 3), định nghĩa trong `.claude/skills/`.

## Quy ước

- **Ngôn ngữ**: tài liệu viết bằng tiếng Việt; code, tên biến, tên bảng, commit message bằng tiếng Anh.
- **Định dạng tài liệu làm việc**: Markdown. Chỉ xuất `.docx`/`.pdf` khi nộp báo cáo (đặt trong `Requirements/report/`).
- **Mã truy vết** (ghi trong tài liệu, thiết kế, code và test để grep được):
  - Use case: `UC-01`, `UC-02`… · Yêu cầu chức năng: `FR-01.1` · Phi chức năng: `NFR-01`
  - Thiết kế: `DS-01` · Quyết định: `ADR-001` · Câu hỏi nghiệp vụ còn mở: `Q-01`
- **Git**: mỗi người làm trên branch riêng (`<tên>/<UC-xx>-mo-ta-ngan`), merge vào `main` qua pull request. Luôn `git pull` trước khi bắt đầu phiên.
