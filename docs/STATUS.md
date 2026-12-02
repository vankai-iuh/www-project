# STATUS — Trạng thái dự án

> File này là "trí nhớ chung" của team. Giữ **ngắn** (≤ 80 dòng): chỉ trạng thái hiện tại.
> Lịch sử chi tiết nằm trong `docs/handoff/` (mới nhất: `2026-12-02-mai-van-khai-chuan-bi-demo.md`), quyết định nằm trong `docs/decisions/`.
> Cập nhật lần cuối: 2026-12-02, bởi: Mai Văn Khai và Claude (chuẩn bị demo 03/12: hướng dẫn từng task, dữ liệu tiền kiểm; Suất đã đặt, danh sách nhân viên đặt, thực đơn theo tuần, email gửi thay tổ chức; chưa commit trên `khai/semantic-search`)

## Giai đoạn hiện tại

**Giai đoạn 1 — Đặc tả yêu cầu** (`analysis/`, chờ nhóm review) song song **Giai đoạn 3 — Develop** (bản tham khảo `development/` đủ 26/26 UC; đợt dọn cuối xong 27/11, đóng gói hoãn tới sau demo)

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
| Tìm kiếm nhà cung cấp theo ngữ nghĩa (mở rộng UC-12, ngoài giai đoạn 1); các sửa đổi sau tự kiểm thử 01 đến 02/12 (UC-03, UC-13, UC-14, UC-32, UC-38, V29) chưa commit | Mai Văn Khai | `khai/semantic-search` (commit `bfb6a0c`, chưa push) | Mã theo bản đầy đủ `docs/dev-guides/ai-tim-kiem-ngu-nghia-qdrant.md` bước 2 đến 11 và Phần mở rộng A; backend 394/394, Vitest 153/153. Chưa chạy thật với Ollama, Qdrant. Bản gọn cho người mới: `ai-tim-kiem-ngu-nghia-qdrant-gon.md`. Còn chờ Q-95 (đề xuất) và xác nhận thiết kế giao diện UC-12 |
| Duyệt sơ đồ Activity (26), Class và ERD | Mai Văn Khai | Activity: `main` (PR #12); Class, ERD: `khai/class-diagram-review` (PR #13, chờ duyệt) | Activity đã sửa thứ tự kiểm tra, guard true/false. Class: kế thừa tài khoản và tổ chức, tên quan hệ tiếng Anh, Association Class `DefaultDish`, bảng `portion_item`, Q-83, Q-84; giải thích ở `design/class/giai-thich-class-diagram.md`. **Mai Văn Khai review và duyệt ngày 19/11** |

## Tiếp theo

- [ ] Tìm kiếm ngữ nghĩa: cài Ollama (`bge-m3`, `qwen3:8b`, khoảng 7 GB bộ nhớ khi nạp), chạy Qdrant, tạo collection; chạy thử bước 8.5, 9.4, 11.6, A.4 của hướng dẫn; chốt Q-95; cập nhật thiết kế giao diện UC-12; push `khai/semantic-search` và mở pull request; xác nhận dòng so mật khẩu giả bị comment trong `AuthService.login` (BR-03.6)
- [ ] **Demo 03/12/2026**: mỗi thành viên gửi Gmail cho người giữ máy trình chiếu; làm `docs/huong-dan-demo.md` mục 3 (dựng `demo-full.sql`, chạy `development/demo-data/pretest-demo.sql`, khởi động); chạy thử từng task theo mục 4
- [ ] Sau phiên 01 đến 02/12: `npm run gen:api` (kiểu sửa tay trong `schema.d.ts`), chạy E2E, commit theo nhóm và mở pull request `khai/semantic-search`; quyết BR-12.2 (khu vực mặc định khi tìm nhà cung cấp); đổi `app.jwt.secret`; xem các mục còn mở ở handoff 2026-12-02
- [ ] Mở pull request `thanh/ui-redesign` vào `main`; nhóm xác nhận giao diện mới (`design/ui/he-thong-giao-dien.md` mục 9); mỗi thành viên nạp dữ liệu demo theo `development/demo-data/README.md` trước buổi demo
- [ ] Commit `khai/dot-don-cuoi` (không đưa `server.port: 8089` của `application.yaml`), push, mở pull request; bật Mailpit, chạy backend với `mealplatform_demo` để V26, V27 chạy, thử luồng demo; sau demo: đóng gói (`development-plan.md` mục 11 bước 4), chuyển V26, V27 sang `enterprise-catering-platform`, bổ sung đặc tả cổng thông tin và gửi lại email kích hoạt (UC-01, UC-03)
- [ ] Backlog trước demo: đối chiếu mã BIN ngân hàng với NAPAS, giới hạn 50 dòng suất của đơn, đo NFR-04; các dòng 7b, 7c, 9b còn lại ở `docs/backlog-loi-nho.md`; hướng dẫn tự code UC-21, UC-22, UC-32, UC-34, UC-37, UC-38, UC-41; thiết kế UC-41 mục 6 chưa ghi "Đã xác nhận"
- [ ] Kiểm tra độc lập (`qa-reviewer`, `security-reviewer`) cho đợt 8 và đợt 9 nếu cần trước demo
- [ ] Vẽ lại Activity UC-22 theo Q-93, Q-94 và chạy lại `build_uc_section.py`; sinh lại ảnh Class Diagram (ERD đã sinh lại)
- [ ] Vẽ lại Activity UC-21 nếu nhóm muốn thể hiện bảng câu thông báo bổ sung 26/11 (`uc-specs.md` UC-21); chạy lại `build_uc_section.py`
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

- [x] Giao diện cho demo (28 đến 29/11/2026, `thanh/ui-redesign`): thanh bên, trang tổng quan, ngân hàng món có ảnh, `PageTitle`, sửa bố cục điện thoại; gói dữ liệu demo dùng chung `development/demo-data` (script nạp, hướng dẫn, tài khoản demo); backend 380/380, Vitest 152/152, Playwright 127 đạt cộng 1 ca sửa và chạy lại đạt
- [x] Đợt dọn cuối (27/11/2026, `khai/dot-don-cuoi`): kịch bản GĐ1 đến GĐ12 (`scenario.spec.ts`), dữ liệu demo `DEMO=1` trên `mealplatform_demo`, hiệu năng chốt đơn (p95 437 ms), sửa các dòng backlog; cổng thông tin cho khách và `/admin/portal-content` (V26, ngoài 26 UC); gửi lại email kích hoạt có thời gian chờ 60 giây, nút ở trang đăng nhập, thử lại email lỗi lâu dần (V27); backend 378/378, Vitest 152/152, Playwright 128 đạt
- [x] Đợt 9 lượt 9b, 9c (26/11/2026, PR #26, #27 đã merge): UC-21 kết thúc hợp đồng, quan hệ hợp tác (V24, PR #26 đã merge; backend 364/364, Playwright 120 đạt); UC-42 khóa, mở khóa doanh nghiệp (V25 `company.activated_at`, commit `6aa74b8`, hướng dẫn tự code viết lại; backend 373/373, Vitest 143/143, Playwright 120 đạt cộng 2 ca điều hướng sửa và chạy lại đạt); tự kiểm QA, Security PASS
- [x] Sửa đổi sau tự kiểm thử (01 đến 02/12/2026, chưa commit): tìm đúng nguyên văn, lọc theo tỉnh; API công khai trả 401 khi token hết hạn; thực đơn nhân viên theo tuần (BR-32.13), Suất đã đặt (BR-32.14), danh sách nhân viên đặt theo dòng suất (BR-38.7); email lời mời gửi thay tổ chức (V29); hướng dẫn lập bảng kê, hướng dẫn demo và dữ liệu tiền kiểm; backend 404/404, Vitest 153/153
- [x] Ba mục bảo mật backlog (PR #25, 26/11), đợt 8 (V20, V21, Q-94) và UC-41 (V22): PR #23, #24 đã merge 26/11; tự kiểm QA, Security PASS
- [x] Đợt 7 lượt 7a (25/11/2026, `19dfee4`): loại bữa nạp sẵn V17, tác vụ chuyển trạng thái, mở ca, lấp ô trống, nhắc công bố; T7-01 đến T7-12. Lượt 7b (25/11/2026): UC-32 đặt món (`/employee/menu`), UC-34 chốt đơn (tác vụ mỗi phút, mã đơn Q-92), hủy lượt đặt khi vô hiệu hóa nhân viên; T7-13, T7-20 đến T7-47, T7-70, T7-71; backend 268/268, Vitest 117/117, Playwright 108 đạt. Lượt 7c (25/11/2026): UC-37 giao hàng (`/supplier/orders`), UC-38 xác nhận nhận hàng (`/company/orders`), nhắc đơn tồn 08:00; V19 sửa lỗi mã đơn trùng giữa nhà cung cấp; T7-50 đến T7-73; backend 281/281, Vitest 127/127, Playwright 110 đạt; `qa-reviewer` APPROVED, `security-reviewer` PASS; PR #21 đã merge
- [x] Q-91 (25/11/2026, nhánh `review-identity-fields`): rà các trường định danh; mã món M00001, mã gói G00001 do hệ thống cấp theo dãy của từng nhà cung cấp, không sửa, không tái sử dụng; bỏ mã nhóm món. Sửa đặc tả, kịch bản, thiết kế, V16, backend, frontend, test
- [x] Đợt 2 đến 6 (20 đến 25/11/2026): UC-02, 06, 11, 25, 28, 12, 13, 14, 04, 16 đến 19, 26, 27, 29; thiết kế lại địa chỉ V11; chi tiết ở `docs/progress.md` và các handoff. Còn nợ sinh lại ảnh Class Diagram (`gen_vp_class.py`)
- [x] Trước 18/11: nền tảng và ADR-001 đến ADR-008, kịch bản và đặc tả 26 UC (duyệt 14/11), quy tắc viết, rà soát điểm mù 134/134, báo cáo mục 1, 3.1 đến 3.4, sơ đồ Use Case, 26 Activity, Class, ERD bản nháp; chi tiết ở `docs/handoff/` và `docs/progress.md`

## Câu hỏi nghiệp vụ còn mở

Theo dõi tại `analysis/scenario.md` mục 5. **Đã chốt** (93/94): từ Q-01 đến Q-56 và từ Q-58 đến Q-94 (Q-94 bảng kê do nhà cung cấp lập ở Nháp rồi gửi, hạn thanh toán ghi trên bảng kê và khóa khi gửi, chu kỳ Ngày tự lập, lần thu sau hạn gắn nhãn "Trễ hạn", chốt 25/11; Q-93 mã phiếu PM, số bảng kê BK theo nhà cung cấp và năm, thanh toán bằng mã VietQR, nút mô phỏng ở chế độ demo, chốt 25/11; Q-92 mã đơn bỏ loại bữa, dùng số thứ tự trong ngày, chốt 25/11; Q-91 mã món, mã gói do hệ thống cấp, bỏ mã nhóm món, chốt 25/11; Q-89 độ mạnh mật khẩu, Q-90 định dạng số điện thoại, chốt 19/11; Q-88 NCC lập bảng kê thủ công khi kỳ đã kết thúc mà chưa có bảng kê, chốt 19/11; Q-87 phương thức thanh toán do NCC khai, không ghi trong hợp đồng, chốt 19/11; Q-86 thanh toán VietQR tự động qua webhook thuộc giai đoạn 2, chốt 19/11; Q-85 lần gửi xác minh chuyển `VERIFIED` khi được duyệt, chốt 19/11; Q-83 đặt lại sau khi hủy tạo lượt mới, Q-84 gói trong phiên bản là bản chép riêng, chốt 18/11). **Q-57** (ai vận hành quầy phát suất) chuyển giai đoạn 2 cùng UC-40. Lịch sử rà soát: `analysis/scenario-review.md`, `analysis/review/`.

Nhật ký từng lần thay đổi: `docs/progress.md`.

> Thứ tự làm việc: **hoàn thiện kịch bản trước**, sau đó mới đặc tả UC.
