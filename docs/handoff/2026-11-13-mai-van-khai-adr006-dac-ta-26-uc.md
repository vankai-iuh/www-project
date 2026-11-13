# Handoff 2026-11-13 — Mai Văn Khai — ADR-006, Q-58 → Q-75, đặc tả đủ 26 UC giai đoạn 1, xuất lại kịch bản Word

Tiếp theo handoff `2026-11-10-mai-van-khai-q55-q56-uc-diagram.md`. Gồm các việc trên nhánh `uc-spec` từ 11/11 đến 13/11/2026. **Toàn bộ thay đổi chưa commit.** Chi tiết từng bước nằm trong `docs/progress.md` (các mục ngày 11/11 và 13/11).

## Đã làm

- **Bản nháp đặc tả** `analysis/uc/_draft-uc-must.md` (11/11):
  - Lúc đầu gồm 23 UC Must, theo đúng khung trong `CLAUDE.md`, kèm 17 giả định G-01 → G-17.
  - Ngày 13/11 bổ sung thành **đủ 26 UC giai đoạn 1**.
- **Q-58, Q-59** (cơ cấu suất theo mô hình CaterSoft):
  - Nhóm món là danh mục món của NCC. Loại món là Món chính hoặc Món phụ.
  - Mỗi dòng cơ cấu nhận diện bằng cặp (mã gói, cơ cấu món).
  - Bỏ nhóm món khỏi một món đang dùng thì bị chặn.
- **ADR-006** (phạm vi giai đoạn 1):
  - Giai đoạn 1 có 25 UC; 16 UC chuyển sang giai đoạn 2, nội dung nghiệp vụ lưu ở `analysis/scenario-phase2.md`.
  - NCC dùng một tài khoản Admin NCC duy nhất.
  - Sau đó thêm **UC-42 Khóa / mở khóa doanh nghiệp** (Q-61), nên giai đoạn 1 thành **26 UC** (23 Must, 3 Should).
- **Q-60 → Q-73** (quyết định cho bản rà soát điểm mù `analysis/review/2026-11-12-blind-spot-review.md`):

  | Mã | Nội dung |
  |---|---|
  | Q-60 | Mã số thuế duy nhất theo loại tổ chức và chỉ tính tổ chức đã kích hoạt; bản đăng ký chưa kích hoạt quá 7 ngày thì tự hủy |
  | Q-61 | Khóa doanh nghiệp (UC-42) |
  | Q-62 | Hồ sơ nhân viên tạm `ADMIN-01` cho người đăng ký doanh nghiệp |
  | Q-63 | Mỗi NCC một bếp ở giai đoạn 1 |
  | Q-64 | Phiên hết hạn sau 30 phút; đổi quyền có hiệu lực ngay |
  | Q-65 | Mỗi lần NCC gửi hồ sơ xác minh có trạng thái riêng |
  | Q-66 | Quan hệ hợp tác `ACTIVE` / `ENDED` |
  | Q-67 | Hợp đồng kế tiếp; khung và thực đơn tuần lập được từ khi hợp đồng `CONFIRMED` |
  | Q-68 | Hủy hợp đồng `CONFIRMED` theo thỏa thuận |
  | Q-69 | Ngày chấm dứt là ngày phục vụ cuối; mỗi hợp đồng chỉ một yêu cầu chấm dứt đang mở |
  | Q-70 | Bảng kê cuối và bảng kê bổ sung "Trễ" |
  | Q-71 | Người nhận thông báo; hàng đợi thông báo (NFR-13) |
  | Q-72 | Email không đổi được |
  | Q-73 | Các chi tiết Claude bổ sung khi ghi Q-60 → Q-72, người dùng đã xác nhận |

- **Q-45 bỏ hẳn**: một email chỉ có một tài khoản trên toàn nền tảng, ở mọi giai đoạn. Đổi email cũng bỏ hẳn (Q-72).
- **Q-42 cập nhật**: danh mục nguyên liệu và định lượng chuyển sang giai đoạn 2. UC-25 đổi tên thành "Quản lý ngân hàng món & danh mục nhóm món".
- **Q-74**: Số lượng chọn dùng chung cho mọi nhóm món, kể cả Món phụ.
  - Mặc định 1, và 1 ≤ n ≤ số cơ cấu món của nhóm. n nhỏ hơn số cơ cấu món thì nhân viên chọn từ 1 tới n món; bằng thì cả nhóm đi kèm.
  - Nhóm có lựa chọn bắt buộc chọn ít nhất 1 món.
  - Để mặc định 1 không làm đổi nghĩa gói đã báo giá: hệ thống hỏi lại n khi thêm cơ cấu món, và hiện nghĩa của n trên bảng giá.
  - Đây là phương án (2) của R-25 trong bản rà soát.
- **Q-75**: doanh nghiệp bị khóa không tính vào ràng buộc duy nhất của mã số thuế. Đây là giả định G-27, người dùng đã chấp nhận.
- **Đồng bộ tài liệu chung cho 26 UC**:
  - `CLAUDE.md`, ADR-003, ADR-004, ADR-006.
  - `use-cases.md`, `actors.md`, `glossary.md`, `nfr.md` (NFR-01, NFR-13), `conclusion.md`, `report-outline.md`, `scenario-narrative.md`.
  - Sơ đồ Use Case tổng quát: 26 UC, 31 association, 21 «include», 1 «extend», 4 generalization. Lưới hàng giảm còn 90 px để vừa khổ A4.
- **Đặc tả (B3)**:
  - Sửa 18 UC theo Q-60 → Q-75.
  - Viết mới UC-41, UC-42 (mục 3.1) và UC-21 (mục 3.8).
  - Thêm giả định G-25 → G-28. G-05, G-08, G-27 ghi là đã chốt.
- **Xuất lại `analysis/report/KichBanNghiepVu - Nhom 14.docx`** (B4), 58 trang:
  - Gói Word lấy từ file chuẩn `DacTaHeThong - Nhom 14.docx`; giữ trang bìa của bản cũ.
  - Mục lục có liên kết tới các mục; có 32 tiểu mục cấp 3.
  - Dòng tiêu đề bảng tô xám `B7B7B7`.
  - Chữ trong ô bảng căn trái, khác file chuẩn (căn đều hai bên).
  - File đạt bước kiểm tra cấu trúc của skill docx; đã chuyển PDF bằng LibreOffice và xem lại.
- **`docs/STATUS.md`** cập nhật theo 26 UC và Q-75.

## File thay đổi

- `analysis/scenario.md`: Q-58 → Q-75 ở mục 5; GĐ1–GĐ14 sửa theo các quyết định; bảng sự kiện thông báo ở cuối mục 4.
- `analysis/scenario-phase2.md` (mới): nội dung nghiệp vụ giai đoạn 2. Có thêm GĐ2 danh mục nguyên liệu, định lượng, và các ghi chú theo Q-74.
- `analysis/scenario-narrative.md`: viết lại cho giai đoạn 1 theo Q-60, Q-67, Q-69, Q-70, Q-74.
- `analysis/uc/_draft-uc-must.md` (mới): bản nháp đặc tả 26 UC.
- `analysis/review/2026-11-12-blind-spot-review.md`, `analysis/review/2026-11-12-uc-spec-review.md` (mới): bản rà soát; đã điền quyết định và ghi chú.
- `analysis/use-cases.md`, `analysis/actors.md`, `analysis/glossary.md`, `analysis/nfr.md`, `analysis/conclusion.md`, `analysis/report-outline.md`: đồng bộ 26 UC.
- `analysis/use-case-diagram.md`, `analysis/use-case-diagrams/` (mới): mô tả sơ đồ, `gen_uc_overview.py`, ảnh SVG và PNG.
- `CLAUDE.md`: thuật ngữ (ngân hàng món, loại món, số lượng chọn, hợp đồng), tác nhân, phạm vi giai đoạn 2, quy tắc tiền điều kiện.
- `docs/decisions/006-pham-vi-giai-doan-1.md` (mới), `003-moscow-development-scope.md`, `004-tech-stack.md`.
- `analysis/report/KichBanNghiepVu - Nhom 14.docx`: xuất lại. File này chưa từng được git theo dõi, nên không còn bản 11/11 trong repo.
- `docs/STATUS.md`, `docs/progress.md`.

## Quyết định mới

- **ADR-006**: phạm vi giai đoạn 1, cập nhật thành 26 UC.
- Các quy tắc nghiệp vụ mới ghi thành Q-58 → Q-75 ở mục 5 của `scenario.md`, không tạo ADR riêng.

## Vấn đề còn mở

- **Giả định chờ nhóm duyệt** trong bản nháp: G-01 → G-03, G-06, G-07, G-09, G-11 → G-17, G-25 (link đặt lại mật khẩu), G-26 (lịch sử khóa doanh nghiệp), G-28 (xác nhận đề xuất chấm dứt khi ngày đã qua).
  - Mục S-03 của bản rà soát đặc tả đề xuất dùng G-18 → G-24, nhưng chưa quyết. Vì vậy các giả định mới đánh số từ G-25.
- **Bản rà soát điểm mù**: 57/134 mục chờ quyết.
- **Bản rà soát đặc tả**: còn S-02 → S-19.
- **Vài luồng thiếu câu kết thúc**: UC-12, UC-17, UC-34, UC-37, UC-38 có luồng thay thế chưa có "quay lại bước …" hoặc "Kết thúc use case" (có từ trước, chưa sửa).
- **Q-57** (ai vận hành quầy phát suất): để giai đoạn 2.
- **ADR-004** (tech stack) vẫn ở trạng thái Đề xuất.
- **Script xuất Word** chỉ nằm trong thư mục tạm của phiên, không lưu trong repo. Xuất lại lần sau phải dựng lại cách làm (xem mục 2026-11-13 trong `progress.md`), hoặc đưa script vào repo.

## Bước tiếp theo (cho người kế tiếp)

1. Review và commit nhánh `uc-spec` (gợi ý message ở cuối), rồi mở pull request vào `main`.
2. Họp nhóm:
   - chốt ADR-004;
   - rà 26 UC và phân công (cột "Phụ trách" trong `use-cases.md`);
   - đọc `scenario.md`, `scenario-phase2.md` và bản Word mới.
3. Review bản nháp đặc tả và duyệt các giả định còn chờ. Sau đó tách mỗi UC thành `analysis/uc/UC-xx-*.md` theo `_template.md` và chép vào báo cáo mục 3.3.2.
4. Quyết 57 mục còn chờ của bản rà soát điểm mù. Mục nào đã quyết thì ghi thành Q-76 trở đi trong `scenario.md`.
5. Vẽ Activity (PlantUML, `design/activity/`) cho các UC đã được duyệt đặc tả.

Gợi ý commit message: `docs: phase-1 scope 26 UC (ADR-006), Q-58..Q-75, full UC draft incl. UC-21/41/42, re-export scenario docx`
