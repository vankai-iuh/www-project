# Nhật ký tiến độ

> Mỗi lần thay đổi tài liệu hoặc code thì thêm **một mục ở đầu file**. File này là "ảnh chụp" tiến độ theo thời gian; trạng thái hiện tại xem `docs/STATUS.md`.
> Mẫu: `## YYYY-MM-DD HH:MM — <người> — <tóm tắt>` · Nội dung · Mã liên quan · File · Tiến độ.

## 2026-11-10 — Mai Văn Khai + Claude — Q-55, Q-56, mô tả sơ đồ Use Case, đề xuất ADR-004

- **Nội dung**:
  - **Q-55**: tới giờ mở đặt món mà còn ô món trống (sau khi cơ cấu tự cập nhật, Q-53) thì ca vẫn mở. Ô trống lấy món mặc định của thực đơn phục vụ; không có thì ẩn slot, nhóm món giảm "số món được chọn". Giá không đổi; ghi lịch sử, báo F và A.
  - **Q-56**: bảng trạng thái đơn hàng ở GĐ11 có thêm cột "Chuyển sang" và trạng thái khởi đầu. Hủy phục vụ đột xuất chỉ áp dụng cho đơn `CLOSED`; đơn bổ sung `PENDING_ACCEPTANCE` → `REJECTED`. Mốc 24 giờ khiếu nại tính từ lần đầu `COMPLETED`.
  - **Q-57 (đề xuất, chưa chốt)**: vai trò vận hành quầy phát suất chưa có trong `actors.md`.
  - Mô tả sơ đồ Use Case tổng quát cho VP: 10 actor (có actor ngoài *Bộ hẹn giờ* thay cho "Hệ thống"), 8 generalization, 5 package, 40 UC, 54 association, không dùng include/extend.
  - ADR-004 tech stack ở trạng thái **Đề xuất** (Spring Boot 3 + Thymeleaf + MySQL 8 + Maven), kèm 4 câu hỏi cho buổi họp.
- **Mã**: Q-55 ✅ · Q-56 ✅ · Q-57 · Q-37 · ADR-004 · UC-01 → UC-40
- **File**: `analysis/scenario.md` (GĐ8, GĐ10, GĐ11, mục 5), `analysis/scenario-narrative.md` (§9, §14), `analysis/use-case-diagram.md` (mới), `analysis/actors.md`, `analysis/report-outline.md`, `docs/decisions/004-tech-stack.md` (mới), `CLAUDE.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **56/57** · UC: 40 (5 nhóm), chưa phân công, chưa đặc tả

## 2026-11-10 — Mai Văn Khai + Claude — Handoff đầu tiên, sửa đường dẫn file mẫu

- **Nội dung**:
  - Các file mẫu đã chuyển sang `analysis/references/`; bản báo cáo đổi tên thành `analysis/report/DacTaHeThong - Nhom 14.docx`. Sửa các đường dẫn cũ (`analysis/templates/…`).
  - Tạo handoff đầu tiên, gộp các phiên 23/10 → 10/11.
- **Mã**: —
- **File**: `CLAUDE.md`, `.claude/skills/elicit/SKILL.md`, `.claude/skills/elicit/references/5w1h.md`, `analysis/report-outline.md`, `docs/handoff/2026-11-10-mai-van-khai-hoan-thien-kich-ban.md` (mới), `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **54/54** · UC: 40 (5 nhóm), chưa phân công

## 2026-11-10 — Mai Văn Khai + Claude — Q-54, NFR-03/04/05, gộp trạng thái hợp đồng

- **Nội dung**:
  - Bảng kê **chu kỳ Ngày** tạo khi đơn `COMPLETED` bất kể ai làm (A xác nhận hoặc F đánh dấu Hoàn thành), hoặc khi đơn `CANCELLED` có số suất tính tiền. Trước đây chỉ tạo khi A xác nhận, nên bị sót 2 trường hợp.
  - NFR-03 sửa theo Q-36 (bảng kê trễ 1 ngày) và Q-54. Điền NFR-04 (hiệu năng: đặt món ≤ 2 s với ≥ 100 người dùng, chốt đơn ≤ 1 phút, quét QR ≤ 1 s, xuất file ≤ 10 s) và NFR-05 (khả dụng 06:00–22:00, sao lưu hằng ngày, chạy bù, danh sách phát suất dự phòng).
  - Bảng trạng thái hợp đồng chỉ còn ở GĐ5, thêm cột "Chuyển sang" (gồm `TERMINATING` → `ACTIVE` khi rút lại thông báo, Q-32). Bỏ bảng lặp ở GĐ14.
- **Mã**: Q-54 ✅ · NFR-03, NFR-04, NFR-05 · UC-21, UC-22, UC-31, UC-37, UC-38
- **File**: `analysis/scenario.md` (GĐ5, GĐ12, GĐ14, mục 5), `analysis/nfr.md`, `analysis/scenario-narrative.md` (§13), `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **54/54** · UC: 40 (5 nhóm, có mức ưu tiên), chưa phân công

## 2026-11-10 — Mai Văn Khai + Claude — Q-53: cơ cấu suất khai một lần trong gói

- **Nội dung**:
  - Cơ cấu suất chi tiết (phần → nhóm món → slot, số món được chọn) khai **một lần trong gói suất** ở gói mẫu (UC-28), chép vào bảng giá của từng doanh nghiệp và thuộc phiên bản bảng giá. Doanh nghiệp xác nhận giá là xác nhận luôn cơ cấu.
  - Mỗi slot có **loại món** (Món chính – mặn/chay, Cơm, Canh, Xào, Tráng miệng); điền thực đơn tuần chỉ chọn được món đúng loại.
  - Thực đơn phục vụ (UC-27) chỉ còn gắn gói + ngày áp dụng + món mặc định; bỏ kiểm tra "khớp cơ cấu cam kết".
  - Phiên bản bảng giá đổi cơ cấu chỉ áp dụng cho ngày chưa mở đặt món; các tuần đã khởi tạo tự cập nhật cơ cấu.
  - Ngày đặc biệt dùng được mọi gói trong bảng giá, kể cả gói chưa gắn thực đơn phục vụ. Chép món sang khách khác (Q-38) khớp tốt hơn vì gói chép từ cùng gói mẫu.
  - UC-28 đổi thành "Thiết lập gói suất mẫu & cơ cấu suất", actor NCC Quản lý (Bếp soạn giúp), **giữ ở nhóm 4**; chuyển từ GĐ7 sang GĐ2.
- **Mã**: Q-53 ✅ (sửa Q-21) · UC-16, UC-17, UC-27, UC-28, UC-29, UC-30
- **File**: `analysis/scenario.md` (mục 3, GĐ2, GĐ4, GĐ7, GĐ8, mục 5), `analysis/use-cases.md`, `analysis/actors.md`, `analysis/glossary.md`, `analysis/scenario-narrative.md` (§3, §8, §9), `CLAUDE.md`
- **Tiến độ**: Q đã chốt **53/53**

## 2026-10-27 — Mai Văn Khai + Claude — Q-52: bỏ ngày phục vụ ở cấp ca

- **Nội dung**:
  - Ca không còn trường "ngày phục vụ trong tuần". Ngày phục vụ của ca = hợp các ngày áp dụng của các thực đơn phục vụ trong ca.
  - Chỉ còn một ràng buộc: ngày áp dụng của thực đơn phục vụ ⊆ phạm vi hợp đồng. Bỏ ràng buộc "mỗi ngày của ca phải có ít nhất 1 thực đơn phục vụ".
  - Q-41 (lồng nhau 3 cấp) được thay bằng Q-52.
- **Mã**: Q-52 ✅ (thay Q-41) · UC-26, UC-27
- **File**: `analysis/scenario.md` (GĐ7, mục 5), `analysis/use-cases.md` (UC-26), `analysis/scenario-narrative.md`, `analysis/scenario-review.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **52/52** · Đang đánh giá lại: nơi khai cơ cấu suất (Q-21)

## 2026-10-27 — Mai Văn Khai + Claude — ADR-003: MoSCoW chỉ cho development

- **Nội dung**:
  - Gán mức ưu tiên phát triển cho 40 UC: **23 Must · 7 Should · 10 Could** (cột "Ưu tiên (dev)" trong `use-cases.md`).
  - Mức ưu tiên chỉ dùng để xếp thứ tự code. Đặc tả và thiết kế vẫn đầy đủ, chi tiết cho cả 40 UC.
  - UC chưa code khi kết thúc dự án ghi vào Chương 5: tạo khung `analysis/conclusion.md` với bảng theo dõi 17 UC Should/Could và cách thay thế tạm.
  - Tech stack chuyển sang ADR-004.
- **Mã**: ADR-003 · UC-01 → UC-40
- **File**: `docs/decisions/003-moscow-development-scope.md` (mới), `analysis/conclusion.md` (mới), `analysis/use-cases.md`, `analysis/report-outline.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **51/51** · UC: 40 (5 nhóm, có mức ưu tiên), chưa phân công

## 2026-10-25 16:50 — Mai Văn Khai + Claude — Kịch bản dạng văn xuôi

- **Nội dung**:
  - Viết `analysis/scenario-narrative.md`: kể liền mạch 17 mục, từ đăng ký tới kết thúc hợp tác, dùng đúng dữ liệu mẫu và số liệu của `scenario.md`.
  - Sửa lỗi trong `scenario.md`: ví dụ ngày đặc biệt 20/11 rơi vào Thứ Sáu (vốn đã là Suất cải thiện), đổi thành Thứ Tư 18/11.
- **Mã**: UC-01 → UC-40 (tham chiếu ở tiêu đề từng mục)
- **File**: `analysis/scenario-narrative.md` (mới), `analysis/scenario.md` (GĐ8), `analysis/report-outline.md`, `CLAUDE.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **51/51** · UC: 40 (5 nhóm), chưa phân công

## 2026-10-25 16:31 — Mai Văn Khai + Claude — Gom 5 nhóm UC, đánh số lại UC-01 → UC-40

- **Nội dung**:
  - Chia UC thành 5 nhóm cân bằng (13–16 điểm mỗi nhóm), mỗi nhóm giao cho 1 thành viên:
    1. Tài khoản & quản trị;
    2. Kết nối & bảng giá;
    3. Hợp đồng, thanh toán & báo cáo;
    4. Thiết lập thực đơn;
    5. Đặt món & giao nhận.
  - Tách UC thực đơn tuần cũ thành UC-29 và UC-30 (điều chỉnh lịch phục vụ).
  - Tách UC nhận hàng cũ thành UC-38 và UC-39 (khiếu nại đơn).
  - Thêm UC-09 (danh mục hệ thống) và UC-20 (phụ lục hợp đồng).
  - Đánh số lại theo nhóm; bảng đối chiếu mã cũ → mới ở cuối `use-cases.md`. **Từ mục này trở đi dùng mã mới**; các mục nhật ký phía dưới dùng mã cũ.
- **Mã**: UC-01 → UC-40 (đánh số lại), UC-09 & UC-20 (mới), UC-30 & UC-39 (tách)
- **File**: `analysis/use-cases.md` (viết lại), `analysis/actors.md` (viết lại), `analysis/scenario.md` (toàn bộ mã UC, bảng mục 3), `analysis/scenario-review.md` (ghi chú mã cũ), `docs/decisions/002-visual-paradigm-diagrams.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **51/51** · UC: **40 (5 nhóm)**, chưa phân công

## 2026-10-25 16:20 — Mai Văn Khai + Claude — Chốt Q-45, Q-49: hoàn tất kịch bản

- **Nội dung**:
  - Email duy nhất **trong từng tổ chức**; cùng email có tài khoản ở nhiều tổ chức thì chọn tổ chức khi đăng nhập.
  - Giữ: hủy yêu cầu đang chờ, đặt nhiều ngày cùng lúc, hạn chót đơn bổ sung 60 phút.
  - Bỏ: chỉ số vận hành của NCC (kể cả khỏi bộ sắp xếp tìm kiếm và căn cứ xử lý vi phạm), thông tin dị ứng / đánh dấu chay của món.
  - Kịch bản không còn nhãn [ĐX] nào.
- **Mã**: Q-45 ✅, Q-49 ✅ · UC-03, UC-04, UC-05, UC-06, UC-07, UC-09, UC-30
- **File**: `analysis/scenario.md`, `analysis/scenario-review.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **51/51** ✅ · UC: 36 (nháp) · **Kịch bản hoàn tất, sẵn sàng đặc tả UC**

## 2026-10-25 16:11 — Mai Văn Khai + Claude — Chốt nhóm B (trừ Q-45)

- **Nội dung**:
  - Vòng đời đơn mới: `CLOSED` → `DELIVERING` → `DELIVERED` (ghi giờ giao thực tế) → `COMPLETED`; bỏ `RECEIVED`.
  - Ngày phục vụ lồng nhau: thực đơn phục vụ ⊆ ca ⊆ hợp đồng.
  - NCC tự quản lý danh mục nguyên liệu; phiếu tổng hợp tự quy đổi đơn vị.
  - Thông báo qua 2 kênh: email và trong hệ thống.
  - Mã số thuế duy nhất.
  - Nhân viên luôn không thấy giá.
  - Ca 0 suất: chỉ thông báo, không tạo đơn.
  - Khiếu nại treo: không xử lý ở giai đoạn 1.
- **Mã**: Q-40 → Q-44 ✅, Q-46 → Q-48 ✅ · UC-01, UC-02, UC-09, UC-15, UC-16, UC-19 → UC-22, UC-24
- **File**: `analysis/scenario.md` (mục 4, GĐ1, GĐ2, GĐ4, GĐ7, GĐ10, GĐ11, mục 5), `analysis/glossary.md`, `analysis/scenario-review.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **49/51** · Còn: Q-45, Q-49

## 2026-10-25 15:52 — Mai Văn Khai + Claude — Chốt Q-39: báo cáo

- **Nội dung**:
  - Thêm **GĐ15 Báo cáo & thống kê**:
    - NCC: doanh thu, công nợ, thống kê món;
    - doanh nghiệp: chi phí, chi phí theo phòng ban / nhân viên, công nợ với NCC;
    - quản trị: dashboard tổng quan.
  - Báo cáo xem trên màn hình và xuất Excel.
  - Quy tắc: số liệu báo cáo khớp với bảng kê. Báo cáo chi phí theo nhân viên có thêm các dòng chênh lệch (suất bổ sung, giao nhận, hủy đột xuất).
  - Thêm module `report`.
- **Mã**: Q-39 ✅ · UC-34, UC-35, UC-36 (mới)
- **File**: `analysis/scenario.md` (GĐ15, mục 3, mục 5), `analysis/use-cases.md`, `analysis/scenario-review.md`, `CLAUDE.md`, `design/architecture.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **41/51** · Còn: Q-40 → Q-49 · UC: 36 (nháp)

## 2026-10-25 15:42 — Mai Văn Khai + Claude — Chốt Q-35 → Q-38

- **Nội dung**:
  - Số suất min–max trong hợp đồng chỉ là thông tin tham khảo.
  - Thêm **khoản điều chỉnh** sang kỳ sau. Bảng kê Tuần/Tháng/Quý tạo trễ 1 ngày để chỉ gom các đơn đã qua hạn khiếu nại.
  - Thêm **hủy phục vụ đột xuất** (UC-33): đơn `CANCELLED` kèm số suất vẫn tính tiền.
  - Thêm chức năng **chép thực đơn tuần** sang hợp đồng khác.
  - Sửa số liệu bảng kê tháng 10 theo kết quả khiếu nại ngày 28/10 (48 → 45 suất), tổng mới **49.942.000đ**.
- **Mã**: Q-35 ✅, Q-36 ✅, Q-37 ✅, Q-38 ✅ · UC-12, UC-18, UC-23, UC-33 (mới)
- **File**: `analysis/scenario.md` (GĐ5, GĐ8, GĐ10, GĐ11, GĐ12, mục 3, mục 5), `analysis/use-cases.md`, `analysis/glossary.md`, `analysis/scenario-review.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **40/51** · Còn: Q-39 → Q-49 · UC: 33 (nháp)

## 2026-10-25 15:36 — Mai Văn Khai + Claude — Chốt Q-50, Q-51

- **Nội dung**:
  - Chốt vai trò Trưởng bộ phận: đặt hộ và xem danh sách phát suất cho phòng ban mình phụ trách.
  - Chốt quy tắc chống nhận hộ.
- **Mã**: Q-50 ✅, Q-51 ✅ · UC-31, UC-32
- **File**: `analysis/scenario.md` (GĐ9, GĐ11, mục 5), `analysis/actors.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **36/51** · Còn: Q-35 → Q-49

## 2026-10-25 15:34 — Mai Văn Khai + Claude — Bỏ bước đối chiếu người nhận tại quầy

- **Nội dung**: bỏ quy tắc "màn hình quầy hiện họ tên, mã NV, phòng ban để nhà ăn đối chiếu với người nhận", gồm cả đề xuất kèm ảnh đại diện. Bỏ bước đối chiếu trong luồng tra cứu và tick.
- **Mã**: Q-51 (sửa) · UC-32
- **File**: `analysis/scenario.md` (GĐ11, mục 5)
- **Tiến độ**: Q đã chốt **34/51** · Còn: Q-35 → Q-51

## 2026-10-25 15:30 — Mai Văn Khai + Claude — Nhân viên không có tài khoản: tra cứu và tick

- **Nội dung**:
  - Làm rõ khác biệt giữa hồ sơ nhân viên và tài khoản đăng nhập: lượt đặt luôn gắn với hồ sơ.
  - Chỉ nhân viên có tài khoản mới có mã QR của lượt đặt.
  - Nhân viên không có tài khoản (đặt hộ, thử việc) xác nhận nhận suất bằng tra cứu mã NV / họ tên và tick tại quầy. Hệ thống ghi người tick.
  - Bỏ phương án phiếu in và QR trên thẻ nhân viên.
- **Mã**: Q-34 ✅ (sửa), Q-51 (sửa) · UC-32
- **File**: `analysis/scenario.md` (GĐ11, mục 5), `analysis/actors.md`, `analysis/glossary.md`, `analysis/use-cases.md`, `analysis/scenario-review.md`
- **Tiến độ**: Q đã chốt **34/51** · Còn: Q-35 → Q-51

## 2026-10-25 15:16 — Mai Văn Khai + Claude — Đảo chiều QR: quầy quét mã của lượt đặt

- **Nội dung**:
  - Mỗi lượt đặt món có một mã QR riêng. Nhân viên hiện mã trên điện thoại; người không có tài khoản dùng phiếu in.
  - Quầy phát quét mã thì hệ thống tự đánh dấu đã nhận (xanh / đỏ / vàng).
  - Bỏ phương án QR cố định tại quầy.
  - Cập nhật quy tắc chống nhận hộ (Q-51): mã ngẫu nhiên có ký số, chỉ hợp lệ đúng ngày và ca, quét một lần, đối chiếu họ tên và mã NV.
- **Mã**: Q-34 ✅ (sửa), Q-51 (sửa, chờ xác nhận) · UC-32
- **File**: `analysis/scenario.md` (GĐ11, mục 5), `analysis/use-cases.md`, `analysis/actors.md`, `analysis/glossary.md`, `analysis/scenario-review.md`
- **Tiến độ**: Q đã chốt **34/51** · Còn: Q-35 → Q-51

## 2026-10-25 14:58 — Mai Văn Khai + Claude — Nhận suất bằng QR, mở rộng đặt hộ

- **Nội dung**:
  - Đặt hộ cho nhân viên thử việc chưa có hồ sơ: tạo nhanh hồ sơ với mã NV tạm.
  - Đặt hộ khi nhân viên bận; đề xuất thêm vai trò Trưởng bộ phận (Q-50).
  - Nhân viên tự quét QR tại quầy để nhận suất: màn hình xanh / đỏ / vàng; người không có tài khoản thì được tick.
  - NCC xem danh sách phát suất để dán nhãn tên lên từng suất.
  - Đề xuất quy tắc chống nhận hộ (Q-51).
- **Mã**: Q-34 ✅ (mở rộng), Q-50, Q-51 (mới, chờ xác nhận) · UC-31, UC-32
- **File**: `analysis/scenario.md` (GĐ6, GĐ9, GĐ11, mục 5), `analysis/use-cases.md`, `analysis/actors.md`, `analysis/glossary.md`, `analysis/scenario-review.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **34/51** · Còn: Q-35 → Q-51

## 2026-10-25 14:47 — Mai Văn Khai + Claude — Chốt vai trò, đặt hộ và phát suất

- **Nội dung**:
  - Doanh nghiệp có nhiều Admin, và Admin cũng đặt món được.
  - NCC có tài khoản nhân viên với 3 vai trò Quản lý / Bếp / Giao hàng, kèm ma trận quyền.
  - Email nhân viên không bắt buộc: công nhân không có email vẫn có hồ sơ để được đặt hộ.
  - Admin đặt hộ theo từng người (trên màn hình hoặc import Excel), hệ thống ghi người đặt.
  - Danh sách phát suất kèm xác nhận từng người đã nhận (tick, đề xuất thêm quét QR). Việc này không ảnh hưởng tiền phải trả.
- **Mã**: Q-33 ✅, Q-34 ✅ · UC-04 (mở rộng), UC-30, UC-31, UC-32 (mới)
- **File**: `analysis/scenario.md` (GĐ1, GĐ6, GĐ9, GĐ11, mục 3, mục 5), `analysis/use-cases.md`, `analysis/actors.md`, `analysis/glossary.md`, `analysis/scenario-review.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **34/49** · Còn: Q-35 → Q-49 · UC: 32 (nháp)

## 2026-10-25 14:28 — Mai Văn Khai + Claude — Chốt Q-30 → Q-32, rà soát toàn bộ kịch bản

- **Nội dung**:
  - Chốt Q-30, Q-31, Q-32.
  - Rà soát toàn bộ `scenario.md`, kết quả ở `analysis/scenario-review.md`:
    - 7 tính năng/quy trình còn thiếu (Q-33 → Q-39);
    - 9 quy tắc chưa rõ, đã có đề xuất (Q-40 → Q-48);
    - 5 giả định nhỏ (Q-49).
  - Thêm 7 NFR về rủi ro kỹ thuật (NFR-06 → NFR-12).
  - Dọn tài liệu: nhãn [ĐX] trên các mục đã chốt, tiêu đề GĐ3, thực đơn tuần chọn theo hợp đồng thay vì theo bếp.
- **Mã**: Q-30 ✅, Q-31 ✅, Q-32 ✅, Q-33 → Q-49 (mới, mở) · NFR-06 → NFR-12
- **File**: `analysis/scenario.md`, `analysis/scenario-review.md` (mới), `analysis/nfr.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **32/49** · Còn: Q-33 → Q-49

## 2026-10-25 14:19 — Mai Văn Khai + Claude — Chốt nhóm Thanh toán & vi phạm

- **Nội dung**:
  - Bảng kê chỉ là bản tổng hợp, không cần A xác nhận lại. Trạng thái bảng kê còn `UNPAID`, `PARTIALLY_PAID`, `PAID`, `OVERDUE`.
  - Khiếu nại đơn: hai bên tự thống nhất số suất chấp nhận; nền tảng không phân xử tiền.
  - Thêm **yêu cầu hỗ trợ** (UC-29), trao đổi theo luồng tin nhắn với quản trị.
  - Xử lý vi phạm 3 mức do quản trị quyết định thủ công, gỡ được. Khi tạm khóa, hợp đồng đang hiệu lực vẫn vận hành.
  - Đưa 3 giả định nhỏ thành Q-30, Q-31, Q-32.
- **Mã**: Q-03 ✅, Q-15 ✅, Q-28 ✅, Q-29 ✅, Q-30 → Q-32 (giả định) · UC-06, UC-22, UC-23, UC-29 (mới)
- **File**: `analysis/scenario.md` (GĐ11–GĐ13, mục 3, mục 5), `analysis/use-cases.md`, `analysis/actors.md`, `analysis/glossary.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **29/32** · Còn: Q-30, Q-31, Q-32 · UC: 29 (nháp)

## 2026-10-24 17:35 — Mai Văn Khai + Claude — Chốt nhóm Hợp đồng

- **Nội dung**:
  - Hợp đồng tạo từ mẫu: Phần A dữ liệu có cấu trúc, gồm thêm người đại diện, loại bữa, số ngày báo trước khi chấm dứt; Phần B là 10 điều khoản văn bản sửa được. PDF không in bảng giá.
  - Gia hạn thủ công bằng phụ lục. Hết hạn thì quan hệ hợp tác vẫn còn, có thể lập hợp đồng mới.
  - Chấm dứt trước hạn: thỏa thuận hoặc đơn phương có báo trước; thêm trạng thái `TERMINATING`.
- **Mã**: Q-02 ✅, Q-04 ✅ · UC-12, UC-13, UC-14
- **File**: `analysis/scenario.md` (GĐ5, GĐ14, mục 5), `analysis/glossary.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **25/27** · Còn: Q-03, Q-15

## 2026-10-24 17:20 — Mai Văn Khai + Claude — Chốt kết nối hai chiều, bỏ thời hạn

- **Nội dung**:
  - Chốt phương án kết nối hai chiều.
  - Bỏ mọi mốc thời hạn của lời mời, yêu cầu kết nối và link đăng ký (trước đây 7 ngày, 14 ngày, 30 ngày). Thay trạng thái `EXPIRED` bằng `CANCELLED`: bên gửi được hủy yêu cầu đang chờ.
- **Mã**: Q-27 ✅ · UC-08, UC-25, UC-28
- **File**: `analysis/scenario.md` (GĐ3, mục 5), `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **23/27** · Còn: Q-02, Q-03, Q-04, Q-15

## 2026-10-24 17:10 — Mai Văn Khai + Claude — Đề xuất kết nối hai chiều (Q-27)

- **Nội dung**:
  - Thay phương án "NCC gửi bảng giá trực tiếp" bằng **kết nối hai chiều**: NCC được mời doanh nghiệp kết nối (nhập MST và email, có thể kèm bảng giá).
  - Doanh nghiệp chưa có tài khoản thì nhận link đăng ký. Luôn cần bên kia chấp nhận; có quy tắc chống spam.
  - Thêm UC-28.
- **Mã**: Q-27 (đề xuất, chờ xác nhận) · UC-28 (mới), UC-25, UC-01, UC-10
- **File**: `analysis/scenario.md` (GĐ3, mục 3, mục 5), `analysis/use-cases.md`, `analysis/actors.md`, `analysis/glossary.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **22/27** · UC: 28 (nháp)

## 2026-10-24 16:55 — Mai Văn Khai + Claude — Rút gọn lời mời, ATTP tùy chọn

- **Nội dung**:
  - Lời mời hợp tác chỉ còn là form liên hệ ngắn (thông tin DN, người liên hệ, yêu cầu kèm theo, lời nhắn). Bỏ các trường địa chỉ giao, số suất, ca, ngân sách, ngày bắt đầu. Doanh nghiệp cũng có thể gọi điện trực tiếp.
  - Giấy ATTP là file đính kèm tùy chọn, chỉ tăng uy tín. Bỏ quy tắc tự ẩn NCC khi giấy hết hạn. Xác minh NCC dựa trên MST và đăng ký kinh doanh.
  - Đề xuất mới: NCC gửi bảng giá trực tiếp cho doanh nghiệp khi không có lời mời (Q-27).
  - Gỡ dòng tham chiếu tới file UC-10/UC-11 chưa tồn tại.
- **Mã**: Q-05 ✅, Q-07 ✅ (sửa), Q-16 ✅ (sửa), Q-26 ✅ (mới), Q-27 (mới) · UC-02, UC-05, UC-08, UC-10, UC-25
- **File**: `analysis/scenario.md` (GĐ1–GĐ3, GĐ5, GĐ13, mục 5), `analysis/question-bank.md`, `docs/STATUS.md`
- **Tiến độ**: Q đã chốt **22/27** · Còn: Q-02, Q-03, Q-04, Q-15, Q-27

## 2026-10-24 16:39 — Mai Văn Khai + Claude — Chốt nhóm Đăng ký & tìm kiếm

- **Nội dung**:
  - Hồ sơ NCC công khai có 2 mức (thẻ kết quả, hồ sơ chi tiết), công khai gói mẫu kèm giá tham khảo.
  - NCC phải được xác minh mới hiện trên trang tìm kiếm; bổ sung bộ lọc tìm kiếm.
  - NCC chấp nhận hoặc từ chối lời mời trên hệ thống.
  - Thêm quy tắc ghi nhật ký tiến độ.
- **Mã**: Q-01 ✅, Q-07 ✅, Q-08 ✅ · UC-02, UC-05, UC-07, UC-25, UC-26
- **File**: `analysis/scenario.md` (GĐ1–GĐ3, mục 5), `docs/STATUS.md`, `CLAUDE.md`, `docs/progress.md`
- **Tiến độ**: Q đã chốt **20/25** · Còn: Q-02, Q-03, Q-04, Q-05, Q-15 · UC: 27 (nháp, chưa đặc tả)

## 2026-10-24 16:00 — Mai Văn Khai + Claude — Mốc ban đầu (tổng hợp các phiên trước)

- **Nội dung**:
  - Dựng cấu trúc repo 3 giai đoạn, workflow `/start` · `/handoff` · `/elicit`.
  - ADR-001 Multi-tenant SaaS, ADR-002 Visual Paradigm.
  - Kịch bản hoàn chỉnh `analysis/scenario.md` (14 giai đoạn).
  - Đã chốt: bảng giá theo gói và cơ cấu cam kết; địa chỉ giao và chu kỳ thanh toán nằm trong hợp đồng; phụ lục hợp đồng; đơn bổ sung suất ăn; ngày không phục vụ.
- **Mã**: Q-06, Q-09 → Q-14, Q-16 → Q-25 ✅
- **Tiến độ**: Q đã chốt **17/25** · UC: 27 (nháp)
