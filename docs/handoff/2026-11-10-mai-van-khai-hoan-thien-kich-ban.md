# Handoff 2026-11-10 — Mai Văn Khai — Hoàn thiện kịch bản & danh sách UC

Gộp các phiên từ 23/10 tới 10/11/2026. Đây là handoff đầu tiên của dự án: đọc file này cùng `docs/STATUS.md` là đủ để bắt đầu.

## Đã làm

- **Cấu trúc & quy trình**: chia repo theo 3 giai đoạn (`analysis/` → `design/` → `development/`); workflow `/start`, `/handoff`, `/elicit` (5W+1H) trong `.claude/skills/`; nhật ký `docs/progress.md` sau mỗi lần thay đổi.
- **Kịch bản nghiệp vụ** `analysis/scenario.md`: 15 giai đoạn (GĐ1 → GĐ15), dữ liệu mẫu thống nhất (An Phát – Phúc Lộc, HĐ-2026-0015, đơn 26/10 = 250 suất, bảng kê tháng 10 = 49.942.000đ), bảng trạng thái các đối tượng. **Đã chốt Q-01 → Q-54.** Bản văn xuôi cho báo cáo 3.1: `analysis/scenario-narrative.md`.
- **Use case** `analysis/use-cases.md`: 40 UC chia 5 nhóm (mỗi nhóm 1 người), cột độ lớn và **Ưu tiên (dev)** Must/Should/Could.
- **Đánh giá kịch bản** (vai trò chuyên gia phân tích thiết kế) và áp dụng:
  - Q-52: ca không khai ngày phục vụ; ngày của ca = hợp ngày áp dụng của các thực đơn phục vụ.
  - Q-53: cơ cấu suất chi tiết (phần → nhóm món → slot, **loại món**) khai một lần trong gói suất (UC-28), thuộc phiên bản bảng giá; thực đơn phục vụ chỉ gắn gói + ngày + món mặc định.
  - Q-54: bảng kê chu kỳ Ngày tạo khi đơn `COMPLETED` bất kể ai làm, hoặc `CANCELLED` có số suất tính tiền.
  - Gộp bảng trạng thái hợp đồng về GĐ5 (thêm cột "Chuyển sang"); điền NFR-03/04/05.
- **Tài liệu phụ trợ**: `actors.md`, `glossary.md`, `nfr.md`, `question-bank.md`, `report-outline.md` (dàn ý báo cáo ↔ nguồn), khung Chương 5 `conclusion.md`.
- Sửa đường dẫn tới các file mẫu đã chuyển sang `analysis/references/`.

## File thay đổi

- `analysis/` — `scenario.md`, `scenario-narrative.md`, `scenario-review.md`, `use-cases.md`, `actors.md`, `glossary.md`, `nfr.md`, `question-bank.md`, `report-outline.md`, `conclusion.md`, `uc/_template.md`, `references/` (mẫu báo cáo, mẫu đặc tả UC, tài liệu thu thập yêu cầu)
- `design/` — khung `architecture.md`, `database/erd.md`, `class-diagram.md`, `api.md`, template `activity/`, `sequence/`
- `docs/` — `STATUS.md`, `progress.md`, `decisions/001` → `003`, handoff này
- `.claude/skills/` — `start`, `handoff`, `elicit`; `CLAUDE.md`

## Quyết định mới

- ADR-001: Multi-tenant SaaS.
- ADR-002: mọi sơ đồ vẽ bằng Visual Paradigm (Claude viết mô tả `.md`, thành viên vẽ, export PNG cùng tên).
- ADR-003: MoSCoW chỉ dùng xếp thứ tự code (23 Must · 7 Should · 10 Could); đặc tả và thiết kế đầy đủ cả 40 UC; UC chưa code ghi vào Chương 5.
- Quy tắc nghiệp vụ mới: Q-52, Q-53, Q-54 (`scenario.md` mục 5).

## Vấn đề còn mở

- **Đề xuất Q-55**: sau khi cơ cấu suất tự cập nhật (Q-53), nếu tới giờ mở đặt món vẫn còn ô món trống thì ca có mở đặt món không? Hiện chỉ nhắc NCC và báo doanh nghiệp.
- Trạng thái **đơn hàng** chưa có bảng "Chuyển sang" như hợp đồng; cần trước khi vẽ State Machine.
- Tech stack chưa chốt (ADR-004).
- Cột "Phụ trách" của 5 nhóm UC còn trống.

## Bước tiếp theo (cho người kế tiếp)

1. `git pull`, đọc `docs/STATUS.md` → `analysis/scenario-narrative.md` (nhanh) → `analysis/scenario.md` (chi tiết).
2. Họp nhóm: rà 40 UC, **phân công 5 nhóm** (điền cột Phụ trách trong `use-cases.md` và `STATUS.md`), chốt tech stack → `docs/decisions/004-tech-stack.md`.
3. Soạn mô tả sơ đồ Use Case tổng quát cho VP (`design/vp/common.vpp`).
4. Mỗi người đặc tả UC của mình bằng `/elicit UC-xx` → `analysis/uc/UC-xx-*.md`, trên nhánh `<tên>/<UC-xx>-mo-ta-ngan`.
