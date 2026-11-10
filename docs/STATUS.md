# STATUS — Trạng thái dự án

> File này là "trí nhớ chung" của team. Giữ **ngắn** (≤ 80 dòng): chỉ trạng thái hiện tại.
> Lịch sử chi tiết nằm trong `docs/handoff/` (mới nhất: `2026-11-10-mai-van-khai-hoan-thien-kich-ban.md`), quyết định nằm trong `docs/decisions/`.
> Cập nhật lần cuối: 2026-11-10 — bởi: Mai Văn Khai

## Giai đoạn hiện tại

**Giai đoạn 1 — Đặc tả yêu cầu** (`analysis/`)

| Giai đoạn | Trạng thái |
|---|---|
| 1. Đặc tả yêu cầu | 🟡 Đang làm |
| 2. Thiết kế | ⚪ Chưa bắt đầu |
| 3. Develop | ⚪ Chưa bắt đầu |

## Thành viên & phân công

| Thành viên | Phụ trách |
|---|---|
| Mai Văn Khai (23727341) | |
| Lê Chuẩn (23695731) | |
| Hà Chí Thanh (23702221) | |
| Đặng Hoàng Ngọc Huệ (23681361) | |
| Lê Hồng Nhung (23652131) | |

## Đang làm

| Task | Người | Branch | Ghi chú |
|---|---|---|---|
| — | | | |

## Tiếp theo

- [ ] Team đọc lại `analysis/scenario.md` lần cuối (đã chốt 54/54 Q; chú ý Q-52 → Q-54 mới chốt)
- [ ] Team rà soát danh sách **40 UC / 5 nhóm** trong `analysis/use-cases.md`
- [ ] Phân công **5 nhóm UC** cho 5 thành viên (điền cột "Phụ trách" ở bảng Phân nhóm)
- [ ] Chốt tech stack → `docs/decisions/004-tech-stack.md`
- [ ] Chốt đề xuất Q-55 (ô món trống sau khi cơ cấu tự cập nhật) và bảng chuyển trạng thái đơn hàng — xem handoff 2026-11-10
- [ ] Soạn mô tả sơ đồ Use Case tổng quát (để vẽ VP)
- [ ] Mỗi người đặc tả UC của mình trong `analysis/uc/` (từ `_template.md`)

## Đã xong

- [x] Kịch bản nghiệp vụ gốc (`analysis/research/System specification scenario.md`)
- [x] Kịch bản hoàn chỉnh `analysis/scenario.md` (15 giai đoạn, dữ liệu mẫu, trạng thái); đã chốt Q-01 → Q-54
- [x] Cấu trúc thư mục 3 giai đoạn + workflow `/start` · `/handoff`
- [x] Khung analysis: use-cases (40 UC, 7 module), glossary, actors, nfr, template UC
- [x] Khung design: architecture, erd, class diagram, api, activity/, sequence/ (có template)
- [x] Skill `/elicit` (5W+1H) + `analysis/question-bank.md`
- [x] ADR-002: mọi sơ đồ vẽ bằng Visual Paradigm (`design/vp/`)
- [x] Kịch bản dạng văn xuôi `analysis/scenario-narrative.md` (cho báo cáo 3.1)
- [x] Gom 40 UC thành 5 nhóm, đánh số lại UC-01 → UC-40 (bảng đối chiếu mã cũ trong `use-cases.md`)
- [x] Đánh giá kịch bản (vai trò chuyên gia) và áp dụng: Q-52 bỏ ngày ở cấp ca, Q-53 cơ cấu suất khai trong gói (slot có loại món), Q-54 bảng kê chu kỳ Ngày; gộp bảng trạng thái hợp đồng về GĐ5; điền NFR-03/04/05
- [x] ADR-003: phân mức MoSCoW chỉ cho development (23 Must · 7 Should · 10 Could); UC chưa code ghi vào Chương 5 (`analysis/conclusion.md`)
- [x] Đồng bộ mẫu báo cáo .docx → `analysis/report-outline.md`, ADR-001 Multi-tenant SaaS

## Câu hỏi nghiệp vụ còn mở

Theo dõi tại `analysis/scenario.md` mục 5. **Đã chốt** (54/54): Q-01 → Q-54. Kịch bản đã đủ để đặc tả UC. Lịch sử rà soát: `analysis/scenario-review.md`.

Nhật ký từng lần thay đổi: `docs/progress.md`.

> Thứ tự làm việc: **hoàn thiện kịch bản trước**, sau đó mới đặc tả UC.
