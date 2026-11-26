# STATUS — Trạng thái dự án

> File này là "trí nhớ chung" của team. Giữ **ngắn** (≤ 80 dòng): chỉ trạng thái hiện tại.
> Lịch sử chi tiết nằm trong `docs/handoff/` (mới nhất: `2026-11-25-mai-van-khai-dot-7c-giao-nhan.md`), quyết định nằm trong `docs/decisions/`.
> Cập nhật lần cuối: 2026-11-25, bởi: Mai Văn Khai và Claude (đợt 8 xong, Q-94, UC-41 xong; handoff 25/11)

## Giai đoạn hiện tại

**Giai đoạn 1 — Đặc tả yêu cầu** (`analysis/`, chờ nhóm review) song song **Giai đoạn 3 — Develop** (bản tham khảo `development/` tới hết đợt 7)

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
| Bản tham khảo `development/`: đợt 1 đến 9 phần UC-41 đã merge (PR #23, #24), ba mục bảo mật backlog (PR #25); đợt 9 còn UC-21 (lượt 9b), UC-42 (lượt 9c) | Mai Văn Khai và Claude | `khai/dot-9-ket-thuc-hop-dong` | Thiết kế `design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md` đã xác nhận 26/11. **Lượt 9b (UC-21) xong 26/11**, chưa commit: backend 364/364, Vitest 138/138, Playwright 120 đạt. Tiếp theo lượt 9c (UC-42), phiên mới. Thiết kế UC-41 mục 6 chưa ghi "Đã xác nhận" |

## Tiếp theo

- [ ] Đợt 7 còn lại: 9 dòng backlog 7c và 2 dòng 7b (`docs/backlog-loi-nho.md`), riêng chốt đơn của hợp đồng bị hủy làm cùng UC-21; hướng dẫn tự code UC-32, UC-34, UC-37, UC-38
- [ ] Mai Văn Khai review đợt 8 và UC-41, mở pull request cho `khai/dot-8-thanh-toan` rồi `khai/dot-9-tai-khoan`; chạy `qa-reviewer`, `security-reviewer` nếu cần kiểm tra độc lập
- [ ] Vẽ lại Activity UC-22 theo Q-93, Q-94 và chạy lại `build_uc_section.py`; sinh lại ảnh Class Diagram (ERD đã sinh lại)
- [ ] Đợt 9 còn lại: UC-21 kết thúc hợp đồng (kèm ngày chấm dứt làm ngày phục vụ cuối của bảng kê, backlog chốt đơn hợp đồng bị hủy), UC-42 khóa doanh nghiệp
- [ ] Q-91: vẽ lại Activity UC-25, UC-28 trong Visual Paradigm; chạy lại `build_uc_section.py` cho báo cáo 3.3.2; xuất lại bản Word kịch bản (mã mẫu M00001, G00001)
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
- [ ] Nhóm chốt: doanh nghiệp có được xem nội dung hợp đồng đã thu hồi về nháp khi nhà cung cấp đang sửa không (hiện xem được; `docs/backlog-loi-nho.md` đợt 5). Mở pull request cho nhánh `khai/bang-gia-hop-dong` (PR #16 đã merge phần trước) rồi `/orchestrate đợt 6`. Hướng dẫn tự code còn nợ thêm UC-16 đến UC-19, UC-26, UC-27, UC-29, UC-32, UC-34. Tiếp theo `/orchestrate đợt 7` (UC-32, UC-37, UC-38, kèm tác vụ mở ca, lấp ô trống, nhắc công bố của UC-29)
- [ ] Nhóm đọc `docs/development-plan.md`, ADR-008, `docs/dev-guides/` (hướng dẫn tự code từng UC) và phân công UC; bản tham khảo đã có giai đoạn 0 và đợt 1 đến 4
- [ ] Bổ sung vào `uc-specs.md` BR-32.4 vế "tính trên lượt chưa hủy" (Q-83)

## Đã xong

- [x] Đợt 9 phần UC-41 (25/11/2026, nhánh `khai/dot-9-tai-khoan`, làm trước theo yêu cầu, thiết kế `design/ui/dot-9-tai-khoan-thong-bao.md` chờ xác nhận): tài khoản cá nhân, đổi mật khẩu, quên và đặt lại mật khẩu, chuông thông báo (V22); backend 340/340, Vitest 132/132, Playwright 113 đạt, 1 chập chờn ghi backlog; tự kiểm QA, Security PASS
- [x] Đợt 8 (25/11/2026, nhánh `khai/dot-8-thanh-toan`, chế độ một phiên): Q-94 bảng kê do nhà cung cấp lập ở Nháp rồi gửi, chu kỳ Ngày tự lập; lượt 8a phương thức thanh toán, lập và gửi bảng kê (V20); lượt 8b phiếu thanh toán kèm VietQR, chế độ demo, xác nhận và hủy lần thu, quá hạn, sổ đối soát (V21); backend 330/330, Vitest 130/130, Playwright 112 đạt; tự kiểm QA, Security PASS, chưa kiểm tra độc lập
- [x] Đợt 7 lượt 7a (25/11/2026, `19dfee4`): loại bữa nạp sẵn V17, tác vụ chuyển trạng thái, mở ca, lấp ô trống, nhắc công bố; T7-01 đến T7-12. Lượt 7b (25/11/2026): UC-32 đặt món (`/employee/menu`), UC-34 chốt đơn (tác vụ mỗi phút, mã đơn Q-92), hủy lượt đặt khi vô hiệu hóa nhân viên; T7-13, T7-20 đến T7-47, T7-70, T7-71; backend 268/268, Vitest 117/117, Playwright 108 đạt. Lượt 7c (25/11/2026): UC-37 giao hàng (`/supplier/orders`), UC-38 xác nhận nhận hàng (`/company/orders`), nhắc đơn tồn 08:00; V19 sửa lỗi mã đơn trùng giữa nhà cung cấp; T7-50 đến T7-73; backend 281/281, Vitest 127/127, Playwright 110 đạt; `qa-reviewer` APPROVED, `security-reviewer` PASS; PR #21 đã merge
- [x] Q-91 (25/11/2026, nhánh `review-identity-fields`): rà các trường định danh; mã món M00001, mã gói G00001 do hệ thống cấp theo dãy của từng nhà cung cấp, không sửa, không tái sử dụng; bỏ mã nhóm món. Sửa đặc tả, kịch bản, thiết kế, V16, backend, frontend, test
- [x] `/orchestrate` đợt 6 (25/11/2026, chế độ một phiên lần đầu, `design/ui/dot-6-ca-an-thuc-don.md`, V15, nhánh `khai/dot-6-thuc-don`): UC-26, UC-27 (lượt 6a), UC-29 và nối BR-16.13, BR-17.3, BR-17.5 (lượt 6b); ma trận kiểm thử T6-01 đến T6-42 đủ; tự kiểm QA không còn lỗi nặng, Security không có lỗi cần sửa; backend 230/230, Vitest 112/112, build đạt, Playwright 104 đạt, 2 bỏ qua có chủ đích
- [x] `/orchestrate` đợt 5 (25/11/2026, `design/ui/dot-5-bang-gia-hop-dong.md`, V13, V14, nhánh `khai/bang-gia-hop-dong`): UC-16, UC-17 (lượt 5a), UC-18, UC-19 (lượt 5b, PDF, email kèm file); QA APPROVED, Security PASS cả hai lượt; sửa QA M1 (responsive trang chi tiết) và lỗi số hợp đồng trùng giữa nhà cung cấp (V14); Phần B mẫu hợp đồng Mai Văn Khai duyệt 25/11; backend 197/197, Vitest 105/105, Playwright đạt
- [x] `/orchestrate` đợt 4 (20/11/2026, `design/ui/dot-4-hop-tac-nhan-vien.md`, V12, nhánh `khai/dot-4-hop-tac-nhan-vien`): UC-12, UC-13, UC-14, UC-04; QA APPROVED, Security PASS, một vòng sửa nhỏ; backend 158/158, Vitest 90/90, Playwright 92 đạt. Còn nợ hướng dẫn tự code từ UC-28 trở đi (UC-28, UC-04, UC-12, UC-13, UC-14)
- [x] Thiết kế lại ERD địa chỉ hành chính (20/11/2026, V11, `design/database/thiet-ke-lai-dia-chi.md`): bảng `province`, `address`; QA APPROVED; backend 125/125, Vitest 78/78, Playwright 68 đạt. Còn nợ: sinh lại ảnh Class Diagram bằng Visual Paradigm (`gen_vp_class.py`)
- [x] `/orchestrate` đợt 2 (UC-02, UC-06, UC-11) và đợt 3 (UC-25 V9, UC-28 V10), 20/11/2026: QA APPROVED, Security PASS; hướng dẫn tự code UC-02, 06, 11, 25
- [x] Báo cáo và sơ đồ (15 đến 17/11): 3.3.1 sơ đồ Use Case trên trang ngang (PR #7), Chương 1, 3.1, 3.2.1, 3.3.2, 3.4 với 26 Activity đã sửa (PR #12); gom UC thành 5 nhóm, đánh số lại
- [x] Kịch bản nghiệp vụ gốc, kịch bản hoàn chỉnh `analysis/scenario.md` (15 giai đoạn, dữ liệu mẫu, trạng thái) và bản văn xuôi `analysis/scenario-narrative.md`
- [x] Nền tảng (13/11): cấu trúc thư mục, `/start`, `/handoff`, `/elicit`, ADR-001 đến ADR-008; ADR-006 giai đoạn 1 gồm 26 UC (16 UC sang giai đoạn 2); đồng bộ tài liệu chung; sơ đồ Use Case tổng quát 7 actor, 26 UC
- [x] Q-58, Q-59 (cơ cấu suất theo mô hình CaterSoft); Q-74 (số lượng chọn dùng chung cho mọi nhóm món); Q-42 cập nhật (danh mục nguyên liệu và định lượng sang giai đoạn 2); Q-60 → Q-73 (quyết định của bản rà soát điểm mù), Q-75 (mã số thuế của doanh nghiệp bị khóa); bỏ hẳn email ở nhiều tổ chức (Q-45) và đổi email (Q-72)
- [x] Bản nháp đặc tả đủ 26 UC giai đoạn 1 (B3, 13/11); **đã duyệt 14/11**: chốt G-01 → G-28, áp dụng S-02 → S-19 (giá mẫu sang UC-16, tên UC theo sơ đồ, UC-22 tách luồng, UC-03 thêm đăng xuất)
- [x] 26 Activity, Class và ERD (tổng hợp và 4 nhóm) bản nháp trong Visual Paradigm, quy tắc vẽ Class, ERD, Sequence theo VP, agent `vp-rules-researcher`, kiểm tra tự động (16/11, PR #8)
- [x] Bản rà soát điểm mù quyết đủ 134/134 (15/11): Q-76 đến Q-82, NFR-14; 14 mục chuyển giai đoạn 2 (`scenario-phase2.md` mục cuối)
- [x] Quy tắc viết WR-01 đến WR-53, KT-01 đến KT-07 (`analysis/uc/writing-rules.md`, áp dụng mọi tài liệu); rà `uc-specs.md` theo quy tắc; tên UC bỏ `&` và viết đủ "nhà cung cấp" (14/11)

## Câu hỏi nghiệp vụ còn mở

Theo dõi tại `analysis/scenario.md` mục 5. **Đã chốt** (93/94): từ Q-01 đến Q-56 và từ Q-58 đến Q-94 (Q-94 bảng kê do nhà cung cấp lập ở Nháp rồi gửi, hạn thanh toán ghi trên bảng kê và khóa khi gửi, chu kỳ Ngày tự lập, lần thu sau hạn gắn nhãn "Trễ hạn", chốt 25/11; Q-93 mã phiếu PM, số bảng kê BK theo nhà cung cấp và năm, thanh toán bằng mã VietQR, nút mô phỏng ở chế độ demo, chốt 25/11; Q-92 mã đơn bỏ loại bữa, dùng số thứ tự trong ngày, chốt 25/11; Q-91 mã món, mã gói do hệ thống cấp, bỏ mã nhóm món, chốt 25/11; Q-89 độ mạnh mật khẩu, Q-90 định dạng số điện thoại, chốt 19/11; Q-88 NCC lập bảng kê thủ công khi kỳ đã kết thúc mà chưa có bảng kê, chốt 19/11; Q-87 phương thức thanh toán do NCC khai, không ghi trong hợp đồng, chốt 19/11; Q-86 thanh toán VietQR tự động qua webhook thuộc giai đoạn 2, chốt 19/11; Q-85 lần gửi xác minh chuyển `VERIFIED` khi được duyệt, chốt 19/11; Q-83 đặt lại sau khi hủy tạo lượt mới, Q-84 gói trong phiên bản là bản chép riêng, chốt 18/11). **Q-57** (ai vận hành quầy phát suất) chuyển giai đoạn 2 cùng UC-40. Lịch sử rà soát: `analysis/scenario-review.md`, `analysis/review/`.

Nhật ký từng lần thay đổi: `docs/progress.md`.

> Thứ tự làm việc: **hoàn thiện kịch bản trước**, sau đó mới đặc tả UC.
