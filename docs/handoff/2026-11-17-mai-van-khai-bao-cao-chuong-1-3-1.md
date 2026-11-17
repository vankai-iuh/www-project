# Handoff 2026-11-17, Mai Văn Khai: báo cáo Chương 1, rút gọn 3.1, danh sách use case sang 3.2.1

Tiếp theo handoff `2026-11-16-mai-van-khai-so-do-activity-class-erd.md`. Chi tiết từng bước: `docs/progress.md` (các mục ngày 17/11). Nhánh: `khai/report-3-1-khao-sat-nghiep-vu` (tách từ `main` sau PR #9).

## Đã làm

- **Rút gọn báo cáo mục 3.1 Khảo sát nghiệp vụ:** viết lại mục 1 đến 14 của `analysis/scenario-narrative.md` thành một đoạn tóm gọn cho mỗi bước (từ 3.537 xuống 2.627 từ). Bỏ chi tiết minh họa phụ, giữ quy tắc nghiệp vụ và số liệu mẫu. Bản đầy đủ vẫn ở `analysis/scenario.md`.
- **Danh sách use case chuyển sang 3.2.1 Yêu cầu chức năng:** lời dẫn và danh sách 26 use case theo tác nhân thay nội dung giữ chỗ cũ của 3.2.1. Đề mục "3.3.2. Danh sách Use Case theo Actor" bỏ; "Đặc tả chi tiết Use Case theo Actor" thành 3.3.2.
- **Chương 1 Tổng quan đề tài:** nguồn mới `analysis/overview.md` theo bố cục 1.1 Giới thiệu đề tài, 1.2 Bối cảnh và lý do chọn đề tài, 1.3 Mục tiêu đề tài, 1.4 Đối tượng sử dụng, 1.5 Phạm vi đề tài (a. chức năng, b. kỹ thuật, c. giới hạn), 1.6 Ý nghĩa và kết quả dự kiến. Viết theo lưu ý của nhóm: đoạn văn có liên kết, vấn đề trước giải pháp, mục tiêu cụ thể, chỉ mô tả phạm vi thực sự triển khai. Mục 1.5 b để "//", bổ sung khi chốt công nghệ (ADR-004). Chú thích NCC và SaaS chuyển lên Chương 1 (WR-53).
- **Script báo cáo:** `build_uc_section.py` sinh Chương 1 (toàn bộ vùng giữa CHƯƠNG 1 và CHƯƠNG 2, kể cả đề mục 1.n), 3.1, 3.2.1, 3.3.2; hàm `replace_body` dùng chung; hàm `find_heading` chỉ nhận đoạn có style đề mục nên không vướng Mục lục (đã thử với mục lục giả lập). `insert_uc_diagram.py` dùng cùng hàm tìm đề mục và mốc 3.3.2 mới. Chạy lại hai script cho kết quả giống hệt.
- **Cấu hình:** hook graphify và plugin ponytail chuyển từ `.claude/settings.json` sang `.claude/settings.local.json` (không commit, chỉ máy Mai Văn Khai).

## File thay đổi

- `analysis/overview.md` (mới): nguồn Chương 1
- `analysis/scenario-narrative.md`: mục 1 đến 14 rút gọn; bỏ chú thích "(SaaS)" ở mục 1
- `analysis/report/tools/build_uc_section.py`, `analysis/report/tools/insert_uc_diagram.py`: như trên
- `analysis/report/DacTaHeThong - Nhom 14.docx`: sinh lại (Chương 1, 3.1, 3.2.1, 3.3.2)
- `analysis/report-outline.md`, `analysis/uc/writing-rules.md` (ghi chú WR-51, WR-53), `CLAUDE.md` (số mục báo cáo): cập nhật số mục mới
- `docs/STATUS.md`, `docs/progress.md`, file handoff này

## Quyết định mới

- Không có ADR mới. Cấu trúc báo cáo do Mai Văn Khai đổi: Chương 1 theo bố cục 1.1 đến 1.6 mới; danh sách use case ở 3.2.1; đặc tả chi tiết ở 3.3.2.
- Từ nay sửa nội dung Chương 1, 3.1, 3.2.1, 3.3.2 trong Markdown nguồn rồi chạy script; sửa trực tiếp trong Word sẽ bị ghi đè.

## Vấn đề còn mở

- 1.5 b Phạm vi kỹ thuật chờ chốt ADR-004.
- 3.2.1 hiện chỉ có danh sách use case; yêu cầu chức năng (FR) theo tác nhân chưa viết. 3.2.2 Yêu cầu phi chức năng còn trống (nguồn `analysis/nfr.md`).
- Đề mục 5.3 Hướng phát triển trong file Word dùng Heading 3, khác 5.1 và 5.2 (Heading 2).
- Chưa mở file Word bằng Word để rà trình bày Chương 1 và 3.1.

## Bước tiếp theo (cho người kế tiếp)

1. Mai Văn Khai và nhóm đọc Chương 1 và 3.1 trong bản Word; sửa trong `analysis/overview.md` hoặc `analysis/scenario-narrative.md`, rồi chạy `python3 analysis/report/tools/build_uc_section.py "analysis/report/DacTaHeThong - Nhom 14.docx"`.
2. Tạo pull request từ `khai/report-3-1-khao-sat-nghiep-vu` vào `main`.
3. Viết tiếp 3.2.2 Yêu cầu phi chức năng từ `analysis/nfr.md` (cùng cách: nguồn Markdown, script sinh).
4. Sửa đề mục 5.3 về Heading 2 trong file Word.
