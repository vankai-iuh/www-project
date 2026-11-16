# STATUS — Trạng thái dự án

> File này là "trí nhớ chung" của team. Giữ **ngắn** (≤ 80 dòng): chỉ trạng thái hiện tại.
> Lịch sử chi tiết nằm trong `docs/handoff/` (mới nhất: `2026-11-15-mai-van-khai-diem-mu-so-do-activity.md`), quyết định nằm trong `docs/decisions/`.
> Cập nhật lần cuối: 2026-11-16, bởi: Mai Văn Khai (handoff: điểm mù, sơ đồ Use Case, Activity UC-13)

## Giai đoạn hiện tại

**Giai đoạn 1 — Đặc tả yêu cầu** (`analysis/`)

| Giai đoạn | Trạng thái |
|---|---|
| 1. Đặc tả yêu cầu | Đang làm |
| 2. Thiết kế | Chưa bắt đầu |
| 3. Develop | Chưa bắt đầu |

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
| Báo cáo: Danh mục chữ viết tắt, 3.3.1 (sơ đồ), 3.3.2, 3.3.3 | Mai Văn Khai | `main` (PR #5, #6, #7) | 3.3.2, 3.3.3 sinh bằng `build_uc_section.py`; 3.3.1 dùng sơ đồ Visual Paradigm, chèn bằng `insert_uc_diagram.py`. **Chờ nhóm review** bản Word |
| Review quyết định điểm mù Q-76 đến Q-82, NFR-14 | Cả nhóm | `main` (PR #6) | Đã đưa vào `scenario.md`, `nfr.md`, `uc-specs.md` và báo cáo (15/11). **Chờ nhóm review** |
| Thí điểm Activity UC-13 | Mai Văn Khai và Claude | `khai/activity-rules-uc13` | Quy tắc đã commit (`8ca759b`); sơ đồ vẽ trong Visual Paradigm bằng `design/activity/tools/gen_vp_activity.py` (chưa commit). **Chờ duyệt** ảnh, 4 câu hỏi mở trong file UC-13 và cột cách dùng ký hiệu ở `drawing-rules.md`; sau đó ghi làm mẫu chuẩn thứ hai |
| Sơ đồ Activity (26), Class (4), ERD (4) bản nháp | Mai Văn Khai và Claude | `khai/activity-rules-uc13` | Vẽ 16/11 bằng script, kiểm tra tự động ở `design/review/2026-11-16-kiem-tra-so-do.md`. **Chờ duyệt** theo `design/review/2026-11-16-giai-thich.md` mục 4, 5 (guard, 10 class chưa có trong glossary, bảng `order`) |

## Tiếp theo

- [ ] Team đọc lại `analysis/scenario.md` (bản chuẩn giai đoạn 1), `analysis/scenario-phase2.md` và bản Word `analysis/report/KichBanNghiepVu - Nhom 14.docx` (xuất lại 13/11, 58 trang)
- [ ] Họp nhóm: chốt **ADR-004** (đang Đề xuất, có 4 câu hỏi cuối file), rà **26 UC giai đoạn 1**, **phân công** (điền cột "Phụ trách" trong `use-cases.md`)
- [ ] Team xem chênh lệch giữa sơ đồ Use Case Visual Paradigm `analysis/use-case-diagrams/UC-00-tong-quat-vp.png` và 26 UC giai đoạn 1 (`analysis/use-case-diagram.md` mục 6), quyết có sửa sơ đồ không; thêm file `.vpp` vào `design/vp/`
- [ ] Xuất lại `KichBanNghiepVu - Nhom 14.docx` theo tên UC mới và Q-76 đến Q-82
- [ ] Review trang sơ đồ Use Case ở báo cáo mục 3.3.1 (trang ngang, sơ đồ Visual Paradigm; sửa sơ đồ thì xuất lại PNG rồi chạy `insert_uc_diagram.py`)
- [ ] Review trang Danh mục chữ viết tắt, mục 3.3.2 (danh sách use case theo tác nhân) và 3.3.3 (đặc tả chi tiết, không mã UC, BR, Q) của `analysis/report/DacTaHeThong - Nhom 14.docx` (chép từ `uc-specs.md`; sửa đặc tả thì chạy lại `analysis/report/tools/build_uc_section.py`). FR, Dữ liệu, bảng thông báo (S-09, S-10) thêm vào phần Bổ sung của từng UC
- [ ] Duyệt quy tắc vẽ theo Visual Paradigm (agent viết 15/11): `design/class/drawing-rules.md`, `design/database/drawing-rules.md`, `design/sequence/drawing-rules.md`, bổ sung ở `design/activity/drawing-rules.md`; trả lời mục 8 "Câu hỏi còn mở" của từng file trước khi vẽ. Gọi lại agent cho loại sơ đồ khác: "dùng agent vp-rules-researcher cho <loại>"
- [ ] Vẽ Activity cho các UC còn lại (Visual Paradigm, `design/activity/`) **sau khi** sơ đồ thí điểm UC-13 được duyệt làm mẫu chuẩn

## Đã xong

- [x] Kịch bản nghiệp vụ gốc, kịch bản hoàn chỉnh `analysis/scenario.md` (15 giai đoạn, dữ liệu mẫu, trạng thái) và bản văn xuôi `analysis/scenario-narrative.md`
- [x] Cấu trúc thư mục 3 giai đoạn, workflow `/start` · `/handoff` · `/elicit`, khung analysis và design
- [x] ADR-001 (Multi-tenant SaaS), ADR-002 (Visual Paradigm), ADR-003 (MoSCoW cho development), ADR-005 (PlantUML cho Use Case và Activity); nháp ADR-004 tech stack
- [x] Gom UC thành 5 nhóm, đánh số lại (bảng đối chiếu mã cũ trong `use-cases.md`)
- [x] ADR-006 (13/11): giai đoạn 1 gồm 25 UC, cập nhật thành **26 UC** khi thêm UC-42 (Q-61); 16 UC sang giai đoạn 2 (`analysis/scenario-phase2.md`); NCC dùng một tài khoản Admin NCC
- [x] Q-58, Q-59 (cơ cấu suất theo mô hình CaterSoft); Q-74 (số lượng chọn dùng chung cho mọi nhóm món); Q-42 cập nhật (danh mục nguyên liệu và định lượng sang giai đoạn 2)
- [x] Q-60 → Q-73 (quyết định của bản rà soát điểm mù), Q-75 (mã số thuế của doanh nghiệp bị khóa); bỏ hẳn email ở nhiều tổ chức (Q-45) và đổi email (Q-72)
- [x] Đồng bộ tài liệu chung cho 26 UC: `CLAUDE.md`, ADR-003/004/006, `use-cases.md`, `actors.md`, `glossary.md`, `nfr.md` (NFR-13), `conclusion.md`, `report-outline.md`
- [x] Sơ đồ Use Case tổng quát: 7 actor, 4 generalization, 26 UC, 31 association, 21 «include» Đăng nhập, 1 «extend»
- [x] Bản nháp đặc tả đủ 26 UC giai đoạn 1 (B3, 13/11); **đã duyệt 14/11**: chốt G-01 → G-28, áp dụng S-02 → S-19 (giá mẫu sang UC-16, tên UC theo sơ đồ, UC-22 tách luồng, UC-03 thêm đăng xuất)
- [x] Báo cáo 3.3.1 dùng sơ đồ Use Case Visual Paradigm trên trang ngang (PR #7); quy tắc vẽ Activity AD-01 đến AD-31, AK-01 đến AK-06; ADR-005 cập nhật (Use Case và Activity vẽ bằng Visual Paradigm) (15/11)
- [x] Bản rà soát điểm mù quyết đủ 134/134 (15/11): Q-76 đến Q-82, NFR-14; 14 mục chuyển giai đoạn 2 (`scenario-phase2.md` mục cuối)
- [x] Quy tắc viết WR-01 đến WR-53, KT-01 đến KT-07 (`analysis/uc/writing-rules.md`, áp dụng mọi tài liệu); rà `uc-specs.md` theo quy tắc; tên UC bỏ `&` và viết đủ "nhà cung cấp" (14/11)
- [x] Merge vào `main`: PR #1 đến #7 (`khai/uc-diagram-report` là PR #7)
- [x] Xuất lại `KichBanNghiepVu - Nhom 14.docx` từ `scenario.md` theo định dạng file chuẩn (13/11)

## Câu hỏi nghiệp vụ còn mở

Theo dõi tại `analysis/scenario.md` mục 5. **Đã chốt** (81/82): từ Q-01 đến Q-56 và từ Q-58 đến Q-82. **Q-57** (ai vận hành quầy phát suất) chuyển giai đoạn 2 cùng UC-40. Lịch sử rà soát: `analysis/scenario-review.md`, `analysis/review/`.

Nhật ký từng lần thay đổi: `docs/progress.md`.

> Thứ tự làm việc: **hoàn thiện kịch bản trước**, sau đó mới đặc tả UC.
