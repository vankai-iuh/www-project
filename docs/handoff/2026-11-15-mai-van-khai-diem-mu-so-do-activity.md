# Handoff 2026-11-15, Mai Văn Khai: quyết điểm mù, sơ đồ Use Case báo cáo, quy tắc và thí điểm Activity UC-13

Tiếp theo handoff `2026-11-14-mai-van-khai-quy-tac-viet-bao-cao-3-3.md`. Chi tiết từng bước: `docs/progress.md` (các mục ngày 15/11). Nhánh hiện tại: `khai/activity-rules-uc13` (một commit `8ca759b` đã có; phần vẽ sơ đồ chưa commit).

## Đã làm

- **Bản rà soát điểm mù quyết đủ 134/134** (PR #6, đã merge): 57 mục còn chờ được phân loại. 5 mục đã giải quyết bởi đặc tả duyệt 14/11; 14 mục hoặc phần mục chuyển giai đoạn 2 (`analysis/scenario-phase2.md` mục cuối); phần còn lại ghi thành Q-76 đến Q-82 trong `analysis/scenario.md` và NFR-06, NFR-07, NFR-14 trong `analysis/nfr.md`, rồi đưa vào `analysis/uc/uc-specs.md` (18 UC; G-11, G-12 sửa). Người dùng chọn: R-36 tối đa một phiên bản bảng giá đang chờ; R-45 phạm vi hợp đồng theo từng loại bữa; R-79 doanh nghiệp xác nhận nhận hàng được khi đơn còn `DELIVERING`; R-30 tìm nhà cung cấp theo tên. Báo cáo Word sinh lại; sửa lỗi dòng tiêu đề "Use case: <tên>" của bảng đặc tả bị trống từ khi file lưu bằng WPS.
- **Sơ đồ Use Case trong báo cáo mục 3.3.1** (PR #7, đã merge): dùng ảnh Visual Paradigm do Mai Văn Khai vẽ (`analysis/use-case-diagrams/UC-00-tong-quat-vp.png`, bản đã sửa chính tả), chèn trên một trang A4 ngang riêng bằng `analysis/report/tools/insert_uc_diagram.py`. ADR-005 cập nhật: sơ đồ Use Case do thành viên vẽ bằng VP; `gen_uc_overview.py` chỉ còn để tham khảo. Chênh lệch giữa sơ đồ và đặc tả ghi ở `analysis/use-case-diagram.md` mục 6.
- **Quy tắc vẽ Activity** (commit `8ca759b`): `design/activity/drawing-rules.md` (nội dung gốc của Mai Văn Khai) trình bày lại thành AD-01 đến AD-31 và AK-01 đến AK-06; thêm 12 ký hiệu theo trang "What is Activity Diagram?" của Visual Paradigm; chốt luồng thay thế không vẽ; bảng truy vết bắt buộc (mỗi phần tử ghi nguồn trong đặc tả). `design/activity/_template.md` khung mới. `CLAUDE.md`: bắt buộc đọc quy tắc và ảnh mẫu `analysis/references/Activity Diagram - Them Sach.png` trước khi vẽ.
- **Thí điểm Activity UC-13 vẽ trong Visual Paradigm** (chưa commit): Claude là người vẽ. `design/activity/tools/gen_vp_activity.py` đọc bảng truy vết trong `design/activity/UC-13-gui-loi-moi-hop-tac.md`, đặt toạ độ, ghi XML theo định dạng nhập và xuất XML của VP (`design/vp/activity.xml`), gọi dòng lệnh của VP 18.1 (`ImportXML`, `ExportDiagramImage` qua `design/activity/tools/vp.sh`) để tạo `design/vp/activity.vpp` và xuất `design/activity/UC-13-gui-loi-moi-hop-tac.png`. Ảnh có 15 phần tử và 15 control flow khớp bảng; rà AK-01 đến AK-06 ghi ở mục 6 của file UC-13.

## File thay đổi (chưa commit, nhánh `khai/activity-rules-uc13`)

- `design/activity/tools/gen_vp_activity.py`, `design/activity/tools/vp.sh` (mới)
- `design/vp/activity.xml`, `design/vp/activity.vpp`, `design/activity/UC-13-gui-loi-moi-hop-tac.png` (mới, sinh bằng script)
- `design/activity/UC-13-gui-loi-moi-hop-tac.md` (ảnh, kết quả rà, câu hỏi 4), `design/activity/drawing-rules.md` (mục 6, 7)
- `CLAUDE.md`, `docs/decisions/005-plantuml-use-case-activity.md` (lệnh vẽ Activity)
- `docs/STATUS.md`, `docs/progress.md`, file handoff này

## Quyết định mới

- ADR-005 cập nhật hai lần ngày 15/11: sơ đồ Use Case do thành viên vẽ bằng VP; Activity do Claude vẽ trong VP qua XML và dòng lệnh của VP (thay PlantUML).
- Q-76 đến Q-82 (đã chốt), NFR-14 (mới), quy tắc AD-xx và AK-xx (đang thí điểm).

## Vấn đề còn mở

- Bốn câu hỏi của sơ đồ UC-13 (mục 5 file UC-13): tách bước 2 thành hai action; final node ở làn HỆ THỐNG; mỗi nhánh một final node hay dùng chung; dòng "Powered By Visual Paradigm Community Edition" trên ảnh (cần bản VP có giấy phép hoặc cắt ảnh).
- Cột "Cách dùng trong dự án" của 12 ký hiệu VP (`drawing-rules.md` mục 2) là đề xuất, chờ duyệt.
- Sơ đồ Use Case VP còn lệch đặc tả: tên dùng `&` hoặc viết tắt; thiếu Giao hàng, Xác nhận nhận hàng, Khóa / mở khóa doanh nghiệp. File `.vpp` của sơ đồ này chưa có trong `design/vp/`.
- `KichBanNghiepVu - Nhom 14.docx` chưa xuất lại theo tên UC mới và Q-76 đến Q-82. S-09, S-10 (FR, Dữ liệu, bảng thông báo) chưa làm. ADR-004 vẫn Đề xuất.
- `analysis/report/tools/__pycache__/build_uc_section.cpython-311.pyc` đang nằm trong Git; nên gỡ và thêm `__pycache__/` vào `.gitignore`.

## Bước tiếp theo (cho người kế tiếp)

1. Commit phần vẽ Activity UC-13 trên `khai/activity-rules-uc13`, tạo pull request.
2. Mai Văn Khai duyệt ảnh UC-13, trả lời bốn câu hỏi mở và duyệt cột "Cách dùng trong dự án"; sửa `drawing-rules.md` theo ý kiến, rồi ghi UC-13 là mẫu chuẩn thứ hai (mục 7).
3. Soạn bảng truy vết (file `.md` theo `_template.md`) cho các UC còn lại, chạy `python3 design/activity/tools/gen_vp_activity.py`, rà ảnh theo AK-01 đến AK-06. Máy chạy cần cài Visual Paradigm.
4. Nhóm review báo cáo Word (Danh mục chữ viết tắt, 3.3.1, 3.3.2, 3.3.3) và Q-76 đến Q-82.
