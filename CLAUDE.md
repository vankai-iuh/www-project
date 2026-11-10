# CLAUDE.md

Hướng dẫn cho Claude Code (và cả team) khi làm việc trong repo này. Giữ file này ngắn gọn: chỉ ghi quy tắc và chỉ đường, nội dung chi tiết đặt trong `docs/` và các thư mục giai đoạn.

## Tổng quan dự án

Nền tảng kết nối **Doanh nghiệp** với **Nhà cung cấp suất ăn công nghiệp (NCC)**: tìm kiếm NCC → mời hợp tác → báo giá & xác nhận bảng giá → hợp đồng → thiết lập thực đơn/ca ăn → nhân viên đặt món → chốt đơn → giao nhận → thanh toán.

- Đề tài: **Website Quản Lý Suất Ăn Doanh Nghiệp & Menu NCC** — môn Lập trình WWW Java, Nhóm 14 (5 thành viên, danh sách trong `docs/STATUS.md`).
- Báo cáo nộp: `analysis/report/DacTaHeThong - Nhom 14.docx` (mẫu gốc ở `analysis/references/`). Dàn ý và nguồn từng mục: `analysis/report-outline.md` (đọc file này, không mở .docx).
- Kịch bản nghiệp vụ hoàn chỉnh: [analysis/scenario.md](analysis/scenario.md) (bản research gốc: `analysis/research/System specification scenario.md`)

### Tác nhân (actors)

| Tác nhân | Vai trò chính |
|---|---|
| Khách (Guest) | Tìm kiếm & xem hồ sơ NCC công khai, đăng ký tài khoản |
| Doanh nghiệp (Admin/HR) | Đăng ký tài khoản công ty, tìm NCC, gửi lời mời hợp tác, xác nhận bảng giá & hợp đồng, tạo/import tài khoản nhân viên, nhận món & thanh toán |
| Nhân viên doanh nghiệp | Xem thực đơn, đăng ký suất ăn trong thời gian mở ca |
| Nhà cung cấp (NCC) | Quản lý món/định lượng, bảng giá, tạo hợp đồng (PDF + email), thiết lập ca, cơ cấu phần, thực đơn tuần, giao món |
| Quản trị nền tảng | Hỗ trợ, cảnh báo / vô hiệu hóa NCC vi phạm |

### Thuật ngữ cốt lõi (dùng thống nhất trong mọi tài liệu và code)

- **Ngân hàng món ăn**: danh mục món của NCC, mỗi món có mã (vd `M01`) và **định lượng** nguyên liệu.
- **Ca ăn**: sáng/trưa/chiều/tối…, có giờ mở–đóng đặt món (khóa = chốt số lượng).
- **Thực đơn phục vụ**: một gói suất ăn trong ca, có giá/phần (vd Suất thường 35.000đ).
- **Cơ cấu suất** = **Cơ cấu phần** (vd Phần mặn, Phần chay) → gồm các **Nhóm món** (chính/phụ) → gồm các **Cơ cấu món** (mỗi cơ cấu món = 1 dòng/slot trên thực đơn tuần, có **loại món**). Khai **một lần trong gói suất** (Q-53), thực đơn phục vụ chỉ dùng lại. Cơ cấu dùng để ràng buộc lựa chọn khi nhân viên đặt món, qua thuộc tính "số món được chọn" của nhóm món (Q-11).
- **Thực đơn tuần**: khởi tạo bằng cách chép khung cấu trúc ca/cơ cấu sang tuần mới, sau đó điền món vào từng slot.
- **Bảng giá (có phiên bản)**: tính theo **gói suất** = cơ cấu suất + đơn giá (Q-06, Q-21, Q-53); đổi cơ cấu = phiên bản mới. Giá gắn với cơ cấu, không gắn với món; ngày có cấu trúc khác dùng gói khác. Chỉ có hiệu lực khi Doanh nghiệp xác nhận; áp theo ngày phục vụ (Q-18); đơn đã chốt giữ giá cũ.
- **Hợp đồng**: chứa **địa chỉ giao hàng** (mặc định địa chỉ công ty, sửa được) và **chu kỳ thanh toán Ngày/Tuần/Tháng/Quý** (Q-16, Q-24); thay đổi khi đang hiệu lực đi qua phụ lục. Chỉ chuyển sang *Hiệu lực* khi Doanh nghiệp xác nhận trên hệ thống (kèm bản scan nếu có). Mọi giao dịch (khung, thực đơn, ca, đơn, đặt món) chỉ phát sinh khi hợp đồng đang hiệu lực (Q-09). Một doanh nghiệp có thể hợp tác nhiều NCC, mỗi cặp DN–NCC tối đa 1 hợp đồng hiệu lực (Q-10); dữ liệu giao dịch tách theo hợp đồng.

### Ngoài phạm vi giai đoạn 1

Hóa đơn điện tử VAT, thanh toán trực tuyến qua cổng thanh toán, chữ ký số, giao hàng qua bên thứ ba.

## Tech stack

> **Chưa chốt.** Đề xuất ở `docs/decisions/004-tech-stack.md` (ADR-004, trạng thái Đề xuất), chờ nhóm chốt rồi cập nhật tại đây.

- Kiến trúc: **Multi-tenant SaaS** (ADR-001), mọi dữ liệu nghiệp vụ gắn tenant.
- Đề xuất (ADR-004): Java 21 · Spring Boot 3 (Spring MVC + Thymeleaf, Spring Security, Spring Data JPA) · MySQL 8 + Flyway · Maven

## Cấu trúc thư mục

```
analysis/            Giai đoạn 1: thu thập & đặc tả yêu cầu
  report-outline.md  ⭐ Dàn ý báo cáo .docx ↔ file nguồn Markdown ↔ phụ trách
  scenario.md        ⭐ Kịch bản nghiệp vụ hoàn chỉnh theo 15 giai đoạn, dữ liệu mẫu, trạng thái (bản chuẩn)
  scenario-narrative.md  Cùng kịch bản viết dạng văn xuôi liền mạch (cho báo cáo 3.1, người mới)
  use-cases.md       ⭐ Danh sách UC + module + phụ trách + trạng thái (ma trận truy vết)
  uc/UC-xx-*.md      Mỗi UC một file, tạo từ uc/_template.md
  glossary.md        Thuật ngữ ↔ tên trong code (entity/bảng)
  actors.md, nfr.md  Tác nhân & vai trò; yêu cầu phi chức năng
  question-bank.md   Ngân hàng câu hỏi 5W+1H theo module (dùng với /elicit)
  research/          Kịch bản nghiệp vụ, tài liệu tham khảo
  references/        Mẫu báo cáo, mẫu đặc tả UC, tài liệu kỹ thuật thu thập yêu cầu, lỗi thường gặp khi vẽ UC — chỉ tham chiếu
  report/            Tài liệu đặc tả hoàn chỉnh để nộp
design/              Giai đoạn 2: thiết kế
  architecture.md    DS-01 kiến trúc · database/erd.md DS-02 · api.md DS-03 · class-diagram.md DS-04
  activity/UC-xx-*.md  Activity diagram theo UC (báo cáo mục 3.4)
  sequence/UC-xx-*.md  Sequence diagram theo UC, tạo từ sequence/_template.md · ui/ wireframe
  vp/                Project Visual Paradigm (.vpp), mỗi module một file + common.vpp
development/         Giai đoạn 3: mã nguồn (package theo module nghiệp vụ)
docs/           Context dùng chung cho team & Claude
  progress.md   Nhật ký tiến độ: mỗi lần thay đổi một mục, mới nhất ở trên
  STATUS.md     ⭐ Trạng thái hiện tại: giai đoạn, task đã xong/đang làm/tiếp theo, ai phụ trách
  decisions/    Quyết định đã chốt (ADR): NNN-ten-quyet-dinh.md
  handoff/      Tóm tắt cuối mỗi phiên: YYYY-MM-DD-<tên>-<chủ-đề>.md
```

## Quy trình làm việc (bắt buộc với Claude)

1. **Đầu phiên**: đọc `docs/STATUS.md` và 1–2 file mới nhất trong `docs/handoff/` trước khi làm. **Không** đọc lại toàn bộ dự án; dùng grep theo mã truy vết (bên dưới) để tìm đúng phần liên quan.
2. **Không bàn lại** những gì đã có trong `docs/decisions/` trừ khi người dùng yêu cầu.
3. **Cuối phiên** (hoặc khi người dùng gõ "handoff"): cập nhật `docs/STATUS.md` và tạo một file trong `docs/handoff/` ghi: đã làm gì, file nào thay đổi, vấn đề còn mở, bước tiếp theo.
4. Nếu `docs/STATUS.md` hoặc các thư mục trong `docs/` chưa tồn tại, hãy đề xuất tạo trước khi tiếp tục.
5. **Sau mỗi lần thay đổi tài liệu/code**: thêm 1 mục vào đầu `docs/progress.md` (thời điểm, nội dung, Q-xx/UC-xx liên quan, file đã sửa, tiến độ Q-xx đã chốt). Đây là "ảnh chụp" tiến độ theo yêu cầu của nhóm.
6. Lệnh tắt: `/start` (bước 1), `/handoff` (bước 3), `/elicit` (thu thập & làm rõ yêu cầu cho một UC bằng 5W+1H, ghi vào `analysis/uc/`). Định nghĩa trong `.claude/skills/`.

## Quy ước

- **Ngôn ngữ**: tài liệu viết bằng tiếng Việt; code, tên biến, tên bảng, commit message bằng tiếng Anh.
- **Module nghiệp vụ** (dùng cho UC, thiết kế và package code): `account`, `supplier`, `contract`, `menu`, `order`, `payment`, `report`.
- **Diagram** (ADR-002): mọi sơ đồ vẽ bằng **Visual Paradigm**. File `.vpp` trong `design/vp/` tách theo module (không merge được, báo nhóm trước khi sửa `common.vpp`). Mỗi sơ đồ = ảnh PNG export + file `.md` cùng tên mô tả bằng chữ. **Claude soạn mô tả** (dùng tên phần tử VP, đủ chi tiết để vẽ không cần đoán), **thành viên vẽ** trong VP theo mô tả đó.
- **Định dạng tài liệu làm việc**: Markdown. Chỉ xuất `.docx`/`.pdf` khi nộp báo cáo (đặt trong `analysis/report/`).
- **Mã truy vết** (ghi trong tài liệu, thiết kế, code và test để grep được):
  - Use case: `UC-01`, `UC-02`… · Yêu cầu chức năng: `FR-01.1` · Phi chức năng: `NFR-01`
  - Thiết kế: `DS-01` · Quyết định: `ADR-001` · Câu hỏi nghiệp vụ còn mở: `Q-01`
- **Git**: mỗi người làm trên branch riêng (`<tên>/<UC-xx>-mo-ta-ngan`), merge vào `main` qua pull request. Luôn `git pull` trước khi bắt đầu phiên.
