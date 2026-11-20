# STATUS — Trạng thái dự án

> File này là "trí nhớ chung" của team. Giữ **ngắn** (≤ 80 dòng): chỉ trạng thái hiện tại.
> Lịch sử chi tiết nằm trong `docs/handoff/` (mới nhất: `2026-11-20-mai-van-khai-uc-28-goi-suat-mau.md`), quyết định nằm trong `docs/decisions/`.
> Cập nhật lần cuối: 2026-11-20, bởi: Mai Văn Khai và Claude (đợt 4 xong, refactor địa chỉ V11)

## Giai đoạn hiện tại

**Giai đoạn 1 — Đặc tả yêu cầu** (`analysis/`, chờ nhóm review) song song **Giai đoạn 3 — Develop** (bản tham khảo `development/` tới hết đợt 2)

| Giai đoạn | Trạng thái |
|---|---|
| 1. Đặc tả yêu cầu | Đang làm |
| 2. Thiết kế | Đang làm (Class, ERD chờ duyệt; thiết kế giao diện theo từng UC) |
| 3. Develop | Đang làm (bản tham khảo `development/`, cập nhật qua `/orchestrate`) |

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
| Báo cáo: Danh mục chữ viết tắt, Chương 1, 3.1, 3.2.1, 3.3.1 (sơ đồ), 3.3.2, 3.4 (26 sơ đồ Activity theo tác nhân) | Mai Văn Khai | `main` (PR #10, #12 đã merge) | Sinh bằng `build_uc_section.py`, `insert_uc_diagram.py`, `insert_activity_diagrams.py`. **Chờ nhóm review bản Word** |
| Review quyết định điểm mù Q-76 đến Q-82, NFR-14 | Cả nhóm | `main` (PR #6) | Đã đưa vào `scenario.md`, `nfr.md`, `uc-specs.md` và báo cáo (15/11). **Chờ nhóm review** |
| Duyệt sơ đồ Activity (26), Class và ERD | Mai Văn Khai | Activity: `main` (PR #12); Class, ERD: `khai/class-diagram-review` (PR #13, chờ duyệt) | Activity đã sửa thứ tự kiểm tra, guard true/false. Class: kế thừa tài khoản và tổ chức, tên quan hệ tiếng Anh, Association Class `DefaultDish`, bảng `portion_item`, Q-83, Q-84; giải thích ở `design/class/giai-thich-class-diagram.md`. **Mai Văn Khai review và duyệt ngày 19/11** |
| Bản tham khảo `development/`: giai đoạn 0, UC-03, UC-01, UC-02, UC-06, UC-11 (đợt 2, PR #15 đã merge), đợt 3 xong (UC-25, UC-28) | Mai Văn Khai và Claude với agent | `khai/UC-25-ngan-hang-mon` (đã commit, chưa push) | Backend 123/123, Vitest 78/78, Playwright 68 đạt (2 bỏ qua có chủ đích). Giới hạn tần suất API công khai và thời gian chờ gửi lại link để tới giai đoạn 9 (quyết 20/11) |

## Tiếp theo

- [ ] Team đọc lại `analysis/scenario.md` (bản chuẩn giai đoạn 1), `analysis/scenario-phase2.md` và bản Word `analysis/report/KichBanNghiepVu - Nhom 14.docx` (xuất lại 13/11, 58 trang)
- [ ] Họp nhóm: **ADR-004** đã chốt hết (19/11: backend Spring Boot, frontend React với shadcn/ui, PostgreSQL, JWT, chạy dịch vụ cục bộ, bảng `meal_order`); ERD đã chuyển sang PostgreSQL, rà **26 UC giai đoạn 1**, **phân công** (điền cột "Phụ trách" trong `use-cases.md`)
- [ ] Team xem chênh lệch giữa sơ đồ Use Case Visual Paradigm `analysis/use-case-diagrams/UC-00-tong-quat-vp.png` và 26 UC giai đoạn 1 (`analysis/use-case-diagram.md` mục 6), quyết có sửa sơ đồ không; thêm file `.vpp` vào `design/vp/`
- [ ] Xuất lại `KichBanNghiepVu - Nhom 14.docx` theo tên UC mới và Q-76 đến Q-82
- [ ] Review trang sơ đồ Use Case ở báo cáo mục 3.3.1 (trang ngang, sơ đồ Visual Paradigm; sửa sơ đồ thì xuất lại PNG rồi chạy `insert_uc_diagram.py`)
- [ ] Review Chương 1 (`analysis/overview.md`) và 3.1 rút gọn trong bản Word; bổ sung 1.5 b Phạm vi kỹ thuật theo ADR-004 (đã chốt); viết 3.2.2 Yêu cầu phi chức năng từ `analysis/nfr.md`; sửa đề mục 5.3 về Heading 2
- [ ] Review trang Danh mục chữ viết tắt, mục 3.2.1 (danh sách use case theo tác nhân) và 3.3.2 (đặc tả chi tiết, không mã UC, BR, Q) của `analysis/report/DacTaHeThong - Nhom 14.docx` (chép từ `uc-specs.md`; sửa đặc tả thì chạy lại `analysis/report/tools/build_uc_section.py`). FR, Dữ liệu, bảng thông báo (S-09, S-10) thêm vào phần Bổ sung của từng UC
- [ ] Duyệt quy tắc vẽ theo Visual Paradigm (agent viết 15/11): `design/class/drawing-rules.md`, `design/database/drawing-rules.md`, `design/sequence/drawing-rules.md`, bổ sung ở `design/activity/drawing-rules.md`; trả lời mục 8 "Câu hỏi còn mở" của từng file trước khi vẽ. Gọi lại agent cho loại sơ đồ khác: "dùng agent vp-rules-researcher cho <loại>"
- [ ] Quyết ADR-002 cho Class, ERD, Sequence (thành viên vẽ hay Claude vẽ bằng script); vẽ Sequence theo `design/sequence/drawing-rules.md`; đưa sơ đồ đã duyệt vào báo cáo mục 3.4 đến 3.6
- [ ] Mai Văn Khai review và duyệt PR #13 (Class, ERD): đọc `design/class/giai-thich-class-diagram.md`, 5 ảnh `design/class/class-*.png`; sau đó đưa Class vào báo cáo 3.5, ERD vào 3.6
- [ ] Kế hoạch đã xác nhận 20/11: xong đợt 4 (QA, Security, nghiệm thu, commit, `/handoff`) rồi `/orchestrate đợt 5` trên nhánh `khai/dot-5-bang-gia-hop-dong`: một file thiết kế `design/ui/dot-5-bang-gia-hop-dong.md`, hai lượt (5a bảng giá mẫu, trang đối tác, phiên bản bảng giá UC-16, UC-17; 5b hợp đồng UC-18, UC-19 có PDF, email kèm file). Đã chốt: phần phụ thuộc đợt 6 (BR-16.13, BR-17.3, BR-17.5) để hàm rỗng `shortcut:`; gói trong phiên bản là bản chép (Q-84) sửa bằng `PackageEditor`; Claude soạn Phần B mẫu hợp đồng để nhóm duyệt; outbox lưu file đính kèm; chỉ gửi email. Tác vụ 00:00 (BR-17.4, BR-19.3) dời lại, thay bằng nút xác nhận thủ công chuyển `CONFIRMED` sang `ACTIVE` (vai trò và điều kiện bấm chốt trong thiết kế đợt 5)
- [ ] Nhóm đọc `docs/development-plan.md`, ADR-008, `docs/dev-guides/` (hướng dẫn tự code từng UC) và phân công UC; bản tham khảo đã có giai đoạn 0, UC-03, UC-01, UC-02, UC-06, UC-11, UC-25
- [ ] Bổ sung vào `uc-specs.md` BR-32.4 vế "tính trên lượt chưa hủy" (Q-83)

## Đã xong

- [x] `/orchestrate` đợt 4 (20/11/2026, `design/ui/dot-4-hop-tac-nhan-vien.md`, V12, nhánh `khai/dot-4-hop-tac-nhan-vien`): UC-12, UC-13, UC-14, UC-04; QA APPROVED, Security PASS, một vòng sửa nhỏ; backend 158/158, Vitest 90/90, Playwright 92 đạt. Còn nợ hướng dẫn tự code từ UC-28 trở đi (UC-28, UC-04, UC-12, UC-13, UC-14)
- [x] Thiết kế lại ERD địa chỉ hành chính (20/11/2026, V11, `design/database/thiet-ke-lai-dia-chi.md`): bảng `province`, `address`; QA APPROVED; backend 125/125, Vitest 78/78, Playwright 68 đạt. Còn nợ: sinh lại ảnh Class Diagram bằng Visual Paradigm (`gen_vp_class.py`)
- [x] `/orchestrate` UC-28 Gói suất mẫu và cơ cấu suất (20/11/2026, chế độ theo đợt, V10, `/supplier/packages`, thẻ Cơ cấu món): QA APPROVED, Security PASS, không vòng sửa; backend 123/123, Vitest 78/78, Playwright 68 đạt
- [x] `/orchestrate` (20/11/2026), QA APPROVED, Security PASS: đợt 2 UC-02 Đăng ký, UC-06 Xác minh, UC-11 Hồ sơ công khai nhà cung cấp; đợt 3 UC-25 Ngân hàng món và nhóm món (V9, `/supplier/dishes`, hai vòng sửa). Hướng dẫn tự code `docs/dev-guides/uc-02-*.md`, `uc-06-*.md`, `uc-11-*.md`, `uc-25-*.md`
- [x] Kịch bản nghiệp vụ gốc, kịch bản hoàn chỉnh `analysis/scenario.md` (15 giai đoạn, dữ liệu mẫu, trạng thái) và bản văn xuôi `analysis/scenario-narrative.md`
- [x] Cấu trúc thư mục 3 giai đoạn, workflow `/start` · `/handoff` · `/elicit`, khung analysis và design
- [x] ADR-007 (19/11): repo mã nguồn riêng, MVC nhiều tầng chia module, gói `www.n14`; ADR-008 (20/11): phát triển bằng agent qua `/orchestrate`
- [x] ADR-001 (Multi-tenant SaaS), ADR-002 (Visual Paradigm), ADR-003 (MoSCoW cho development), ADR-005 (PlantUML cho Use Case và Activity); ADR-004 tech stack (chốt 19/11: Spring Boot, React với shadcn/ui, PostgreSQL, JWT)
- [x] Gom UC thành 5 nhóm, đánh số lại (bảng đối chiếu mã cũ trong `use-cases.md`)
- [x] ADR-006 (13/11): giai đoạn 1 gồm 25 UC, cập nhật thành **26 UC** khi thêm UC-42 (Q-61); 16 UC sang giai đoạn 2 (`analysis/scenario-phase2.md`); NCC dùng một tài khoản Admin NCC
- [x] Q-58, Q-59 (cơ cấu suất theo mô hình CaterSoft); Q-74 (số lượng chọn dùng chung cho mọi nhóm món); Q-42 cập nhật (danh mục nguyên liệu và định lượng sang giai đoạn 2)
- [x] Q-60 → Q-73 (quyết định của bản rà soát điểm mù), Q-75 (mã số thuế của doanh nghiệp bị khóa); bỏ hẳn email ở nhiều tổ chức (Q-45) và đổi email (Q-72)
- [x] Đồng bộ tài liệu chung cho 26 UC: `CLAUDE.md`, ADR-003/004/006, `use-cases.md`, `actors.md`, `glossary.md`, `nfr.md` (NFR-13), `conclusion.md`, `report-outline.md`
- [x] Sơ đồ Use Case tổng quát: 7 actor, 4 generalization, 26 UC, 31 association, 21 «include» Đăng nhập, 1 «extend»
- [x] Bản nháp đặc tả đủ 26 UC giai đoạn 1 (B3, 13/11); **đã duyệt 14/11**: chốt G-01 → G-28, áp dụng S-02 → S-19 (giá mẫu sang UC-16, tên UC theo sơ đồ, UC-22 tách luồng, UC-03 thêm đăng xuất)
- [x] Báo cáo 3.3.1 dùng sơ đồ Use Case Visual Paradigm trên trang ngang (PR #7); quy tắc vẽ Activity AD-01 đến AD-31, AK-01 đến AK-06; ADR-005 cập nhật (Use Case và Activity vẽ bằng Visual Paradigm) (15/11)
- [x] 26 Activity, Class và ERD (tổng hợp và 4 nhóm) bản nháp trong Visual Paradigm, quy tắc vẽ Class, ERD, Sequence theo VP, agent `vp-rules-researcher`, kiểm tra tự động (16/11, PR #8)
- [x] Bản rà soát điểm mù quyết đủ 134/134 (15/11): Q-76 đến Q-82, NFR-14; 14 mục chuyển giai đoạn 2 (`scenario-phase2.md` mục cuối)
- [x] Quy tắc viết WR-01 đến WR-53, KT-01 đến KT-07 (`analysis/uc/writing-rules.md`, áp dụng mọi tài liệu); rà `uc-specs.md` theo quy tắc; tên UC bỏ `&` và viết đủ "nhà cung cấp" (14/11)
- [x] Báo cáo (17/11): Chương 1 Tổng quan đề tài, 3.1 rút gọn, danh sách use case ở 3.2.1, đặc tả chi tiết ở 3.3.2; script tìm đề mục bỏ qua Mục lục
- [x] Sơ đồ Activity: sửa thứ tự kiểm tra, guard true/false, vòng lặp UC-22, đầu mũi tên; báo cáo 3.4 có 26 sơ đồ theo tác nhân (17/11, PR #12)

## Câu hỏi nghiệp vụ còn mở

Theo dõi tại `analysis/scenario.md` mục 5. **Đã chốt** (89/90): từ Q-01 đến Q-56 và từ Q-58 đến Q-90 (Q-89 độ mạnh mật khẩu, Q-90 định dạng số điện thoại, chốt 19/11; Q-88 NCC lập bảng kê thủ công khi kỳ đã kết thúc mà chưa có bảng kê, chốt 19/11; Q-87 phương thức thanh toán do NCC khai, không ghi trong hợp đồng, chốt 19/11; Q-86 thanh toán VietQR tự động qua webhook thuộc giai đoạn 2, chốt 19/11; Q-85 lần gửi xác minh chuyển `VERIFIED` khi được duyệt, chốt 19/11; Q-83 đặt lại sau khi hủy tạo lượt mới, Q-84 gói trong phiên bản là bản chép riêng, chốt 18/11). **Q-57** (ai vận hành quầy phát suất) chuyển giai đoạn 2 cùng UC-40. Lịch sử rà soát: `analysis/scenario-review.md`, `analysis/review/`.

Nhật ký từng lần thay đổi: `docs/progress.md`.

> Thứ tự làm việc: **hoàn thiện kịch bản trước**, sau đó mới đặc tả UC.
