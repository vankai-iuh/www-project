# Handoff 2026-11-16, Mai Văn Khai: vẽ Activity, Class, ERD trong Visual Paradigm và tự kiểm tra

Tiếp theo handoff `2026-11-15-mai-van-khai-diem-mu-so-do-activity.md`. Chi tiết từng bước: `docs/progress.md` (các mục ngày 15/11 và 16/11). Mọi thay đổi đã merge vào `main` (PR #8).

## Đã làm

- **Quy tắc vẽ theo Visual Paradigm:** agent dùng chung `.claude/agents/vp-rules-researcher.md` (gọi bằng "dùng agent vp-rules-researcher cho <loại sơ đồ>"); `.claude/settings.json` cho phép đọc trang visual-paradigm.com. Agent viết `design/class/drawing-rules.md` (CD, CK), `design/database/drawing-rules.md` (ER, EK), `design/sequence/drawing-rules.md` (SD, SK) và bổ sung `design/activity/drawing-rules.md` (AD-32 đến AD-58, AK-07 đến AK-09). Mọi lựa chọn của dự án ghi "đề xuất, chờ duyệt".
- **Activity (26 UC):** `design/activity/tools/gen_trace_from_specs.py` sinh bảng truy vết từ `analysis/uc/uc-specs.md` cho 25 UC (UC-13 soạn tay là mẫu thí điểm); `gen_vp_activity.py` vẽ trong VP qua XML và dòng lệnh (`design/activity/tools/vp.sh`), hỗ trợ nhiều làn tác nhân (UC-21, UC-22). Project `design/vp/activity.vpp`.
- **Class (DS-04):** mô hình miền `design/tools/domain_model.py` (36 class, 141 thuộc tính, 56 quan hệ, mỗi dòng có nguồn BR, Q, G, NFR); `design/class/tools/gen_vp_class.py` vẽ trong VP sơ đồ tổng hợp `class-0-tong-hop` và 4 sơ đồ nhóm. Project `design/vp/class.vpp`.
- **ERD (DS-02):** `design/database/tools/gen_erd.py` sinh `schema.sql` (39 bảng) và ERD crow's foot tổng hợp cùng 4 nhóm (SVG, PNG). Không xuất từ VP vì bản Community Edition không hiện cột khi xuất ảnh và chặn Reverse DDL.
- **Tự kiểm tra:** `design/tools/check_diagrams.py` ghi `design/review/2026-11-16-kiem-tra-so-do.md`; giải thích và việc cần quyết ở `design/review/2026-11-16-giai-thich.md`. Activity đạt AK-01 đến AK-09; Class chưa đạt CK-01; ERD chưa đạt EK-01, EK-09.
- `.gitignore` bỏ qua `__pycache__/`.

## File thay đổi

Đã commit và merge (PR #8): `.claude/agents/`, `.claude/settings.json`, `.gitignore`, `CLAUDE.md`, ADR-005, `design/activity/`, `design/class/`, `design/database/`, `design/sequence/drawing-rules.md`, `design/tools/`, `design/vp/`, `design/review/`, `design/class-diagram.md`, `docs/`. Phiên handoff này: file handoff, `docs/STATUS.md`.

## Quyết định mới

- ADR-005 (cập nhật 15/11): Activity do Claude vẽ trong Visual Paradigm bằng XML và dòng lệnh của VP. Class và ERD lần này cũng do script vẽ (bản nháp); ADR-002 vẫn ghi thành viên vẽ Class, ERD, Sequence, cần nhóm xác nhận có đổi không.

## Vấn đề còn mở

- Cách ghi nhánh còn lại của decision: "Ngược lại" (25 UC sinh tự động), `[else]` hay mệnh đề phủ định (UC-13). Bốn câu hỏi của UC-13.
- 10 class chưa có trong glossary (`ContractScope`, `DefaultDish`, `MealType`, `MenuCell`, `OrderLine`, `PriceListPackage`, `PriceListVersion`, `ShiftDay`, `TemplatePriceItem`, `Ward`); bảng `order` trùng từ khóa MySQL.
- Mục 8 "Câu hỏi còn mở" của các file quy tắc Class, ERD, Sequence; cột tenant (ADR-001), ràng buộc unique; ADR-004 vẫn Đề xuất.
- Ảnh từ VP Community Edition có dòng "Powered By Visual Paradigm Community Edition"; bố cục Class tổng hợp dày.
- `design/sequence/_template.md`, `design/class-diagram.md` từng trái WR-01, WR-02, WR-04 (class-diagram.md đã viết lại); chưa có Sequence Diagram.

## Bước tiếp theo (cho người kế tiếp)

1. Mai Văn Khai duyệt theo `design/review/2026-11-16-giai-thich.md` mục 4, 5; sửa quy tắc hoặc `domain_model.py`, rồi chạy lại các script và `python3 design/tools/check_diagrams.py`.
2. Ghi UC-13 là mẫu chuẩn thứ hai trong `design/activity/drawing-rules.md` khi đã duyệt.
3. Nhóm quyết ADR-002 cho Class, ERD, Sequence; sau đó vẽ Sequence theo `design/sequence/drawing-rules.md`.
4. Đưa sơ đồ đã duyệt vào báo cáo mục 3.4 đến 3.6.
