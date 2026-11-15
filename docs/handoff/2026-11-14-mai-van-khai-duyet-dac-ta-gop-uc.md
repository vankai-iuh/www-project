# Handoff 2026-11-14 — Mai Văn Khai — Duyệt đặc tả 26 UC, gộp một file, tách quy tắc viết

Tiếp theo handoff `2026-11-13-mai-van-khai-adr006-dac-ta-26-uc.md`. Chi tiết từng bước: `docs/progress.md` (các mục ngày 14/11).

## Đã làm

- **Duyệt bản nháp đặc tả 26 UC** (nhánh `khai/uc-spec-review`, đã merge vào `main` qua PR #4):
  - Chốt mọi giả định: G-01 → G-03, G-06, G-07, G-09, G-11 → G-17, G-25, G-26, G-28; thêm và chốt G-18, G-21 → G-24 (đề xuất S-03); G-19, G-20 không còn áp dụng.
  - Áp dụng S-02 → S-19 của bản rà soát đặc tả (đã quyết 20/20). Chính: giá mẫu chuyển sang bảng giá mẫu ở UC-16 (S-02); bỏ Bộ hẹn giờ khỏi dòng Actor của UC-17, 19, 29 (S-04); tên UC theo sơ đồ (S-05); "Gửi xác minh lại" chuyển sang UC-11 (S-07); UC-22 tách luồng (S-08); UC-03 thêm Đăng xuất (S-15); thông báo dùng chỗ giữ chỗ `<…>` (S-16).
  - Đồng bộ `use-cases.md` (tên UC, cột Đặc tả "Đã chốt"), `glossary.md` (Bảng giá mẫu), dòng Q-65 trong `scenario.md`.
- **Gộp đặc tả một file** (nhánh `khai/uc-spec-merge`, CHƯA merge):
  - `git mv analysis/uc/_draft-uc-must.md analysis/uc/uc-specs.md`.
  - Tạo `analysis/uc/writing-rules.md`: mục 1 là quy tắc viết cũ chuyển từ `CLAUDE.md`; mục 2 "Quy tắc bổ sung" (`WR-xx`) để trống.
  - Bỏ quy ước "mỗi UC một file" ở `CLAUDE.md`, `_template.md`, skill `elicit`, `report-outline.md`; ADR-006 và hai bản rà soát ghi "nay là `uc-specs.md`".

## File thay đổi (nhánh `khai/uc-spec-merge`)

`analysis/uc/uc-specs.md` (đổi tên), `analysis/uc/writing-rules.md` (mới), `CLAUDE.md`, `analysis/uc/_template.md`, `.claude/skills/elicit/SKILL.md`, `analysis/report-outline.md`, `docs/decisions/006-pham-vi-giai-doan-1.md`, `analysis/review/2026-11-12-uc-spec-review.md`, `analysis/review/2026-11-12-blind-spot-review.md`, `docs/STATUS.md`, `docs/progress.md`.

## Vấn đề còn mở

- **Chưa chốt hẳn gộp hay tách đặc tả UC.** Nhánh `khai/uc-spec-merge` đang theo hướng gộp một file. Lý do nên tách: phần Bổ sung (FR, Dữ liệu, Thông báo) làm file gộp rất dài; 5 người cùng sửa một file dễ xung đột Git; truy vết theo mã UC với activity, sequence và code. Nếu chọn tách thì phải đảo lại các thay đổi quy ước trên nhánh này.
- `writing-rules.md` mục 2 chưa có quy tắc nào; đang chờ Khai đưa danh sách.
- S-09 (bảng thông báo), S-10 (FR, Dữ liệu) chưa làm.
- Bản rà soát điểm mù: 57/134 mục chờ quyết.
- ADR-004 (tech stack) vẫn ở trạng thái Đề xuất.

## Bước tiếp theo

1. Chốt gộp hay tách đặc tả UC.
2. Khai gửi danh sách quy tắc viết; ghi vào `writing-rules.md` mục 2 với mã `WR-01`…
3. Rà `uc-specs.md` theo quy tắc mới; chỗ nào phải đổi nghiệp vụ thì liệt kê để duyệt.
4. Chép đặc tả vào `analysis/report/DacTaHeThong - Nhom 14.docx` mục 3.3.2 (lưu script xuất Word vào repo).
5. Bổ sung FR, Dữ liệu, Thông báo cho từng UC.
