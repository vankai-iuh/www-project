# STATUS — Trạng thái dự án

> File này là "trí nhớ chung" của team. Giữ **ngắn** (≤ 80 dòng): chỉ trạng thái hiện tại.
> Lịch sử chi tiết nằm trong `docs/handoff/` (mới nhất: `2026-11-10-mai-van-khai-hoan-thien-kich-ban.md`), quyết định nằm trong `docs/decisions/`.
> Cập nhật lần cuối: 2026-11-10 (chiều) — bởi: Mai Văn Khai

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

- [ ] **Khai**: merge nhánh `khai/setup-analysis-phase` vào `main` qua PR (hiện `main` chỉ có commit "setup project"), báo nhóm `git pull`
- [ ] Team đọc lại `analysis/scenario.md` lần cuối (chú ý Q-52 → Q-56 mới chốt)
- [ ] Họp nhóm: chốt **Q-57** (quyền quầy phát suất), chốt **ADR-004** (đang Đề xuất, có 4 câu hỏi cuối file), rà **40 UC / 5 nhóm**, **phân công 5 nhóm** (điền cột "Phụ trách" trong `use-cases.md`)
- [ ] Vẽ sơ đồ Use Case tổng quát trong VP `common.vpp` theo `analysis/use-case-diagram.md`, export PNG cùng tên
- [ ] Đặc tả UC (`/elicit UC-xx` → `analysis/uc/`) — làm trên **nhánh mới** sau khi merge, mỗi người theo nhóm được phân công, ưu tiên UC Must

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
- [x] Q-55 (ô món trống lúc mở đặt món) và Q-56 (bảng chuyển trạng thái đơn hàng, hủy đột xuất chỉ cho đơn `CLOSED`)
- [x] Mô tả sơ đồ Use Case tổng quát `analysis/use-case-diagram.md` (chờ vẽ VP)
- [x] Nháp ADR-004 tech stack (trạng thái Đề xuất)

## Câu hỏi nghiệp vụ còn mở

Theo dõi tại `analysis/scenario.md` mục 5. **Đã chốt** (56/57): Q-01 → Q-56. **Còn mở**: Q-57 (ai vận hành quầy phát suất). Kịch bản đã đủ để đặc tả UC. Lịch sử rà soát: `analysis/scenario-review.md`.

Nhật ký từng lần thay đổi: `docs/progress.md`.

> Thứ tự làm việc: **hoàn thiện kịch bản trước**, sau đó mới đặc tả UC.
