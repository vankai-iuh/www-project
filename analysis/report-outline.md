# Dàn ý báo cáo nộp ↔ nguồn nội dung

> Báo cáo chính thức: `analysis/report/DacTaHeThong - Nhom 14.docx` (mẫu gốc: `analysis/references/DacTaHeThong - Nhom 14 - Template.docx`).
> Mọi nội dung soạn bằng Markdown tại cột **Nguồn**, chỉ dán sang .docx khi hoàn thiện. Claude đọc file này thay vì mở .docx. Mọi sơ đồ vẽ bằng Visual Paradigm: Use Case do thành viên vẽ, Activity do Claude vẽ qua file XML nhập vào VP (ADR-005 cập nhật 15/11/2026); Sequence, Class, ERD theo ADR-002.

**Đề tài**: Website Quản Lý Suất Ăn Doanh Nghiệp & Menu NCC
**Môn**: Lập trình WWW Java · **Lớp HP**: DHKTPM19A - 420300362101 · **GVHD**: ThS. Đặng Thị Thu Hà · **Nhóm 14**

**Trạng thái**: Chưa làm · Đang viết · Chờ review · Đã đưa vào .docx

| Mục báo cáo | Nguồn (Markdown) | Phụ trách | Trạng thái |
|---|---|---|---|
| Danh mục chữ viết tắt (trước chương 1) | Sinh bằng `analysis/report/tools/build_uc_section.py` (chỉ liệt kê từ có trong file, WR-53; chú thích lần dùng đầu ở nguồn hoặc `FIRST_USE`) | Mai Văn Khai | Chờ review |
| **Chương 1: Tổng quan đề tài** | | | |
| 1.1 Giới thiệu đề tài · 1.2 Bối cảnh và lý do chọn đề tài · 1.3 Mục tiêu đề tài · 1.4 Đối tượng sử dụng · 1.5 Phạm vi đề tài · 1.6 Ý nghĩa và kết quả dự kiến | `analysis/overview.md` (nguồn: `CLAUDE.md`, `scenario.md`, `actors.md`, ADR-001, ADR-006). Xuất cùng lệnh `build_uc_section.py`, script sinh cả đề mục 1.n. Mục 1.5 b Phạm vi kỹ thuật để "//", bổ sung khi chốt công nghệ (ADR-004) | Mai Văn Khai | Chờ review |
| **Chương 2: Cơ sở lý thuyết & công nghệ** | | | |
| 2.1 Kiến trúc · 2.2 Front-end · 2.3 Back-end · 2.4 CSDL | `analysis/theory.md` _(chưa tạo, viết sau khi chốt tech stack)_ | | Chưa làm |
| **Chương 3: Phân tích & thiết kế** | | | |
| 3.1 Khảo sát nghiệp vụ (kịch bản) | `analysis/scenario-narrative.md` mục 1 đến 14 (văn xuôi giai đoạn 1; mục 15 giai đoạn 2 thuộc 5.3), mỗi mục một đề mục 3.1.n · chi tiết quy tắc: `analysis/scenario.md`. Xuất cùng lệnh `build_uc_section.py` | Mai Văn Khai | Chờ review |
| 3.2.1 Yêu cầu chức năng: lời dẫn và danh sách use case theo tác nhân chính | `analysis/use-cases.md` + `analysis/uc/uc-specs.md`. Xuất cùng lệnh `build_uc_section.py` | Mai Văn Khai | Chờ review |
| 3.2.2 Yêu cầu phi chức năng | `analysis/nfr.md` | | Chưa làm |
| 3.3.1 Sơ đồ Use Case tổng quát | `analysis/use-case-diagrams/UC-00-tong-quat-vp.png`, vẽ bằng Visual Paradigm (ADR-005, cập nhật 15/11/2026), gồm 26 UC giai đoạn 1 và một số chức năng giai đoạn sau; chênh lệch với đặc tả: `analysis/use-case-diagram.md` mục 6. Chèn vào trang A4 ngang riêng bằng `python3 analysis/report/tools/insert_uc_diagram.py "analysis/report/DacTaHeThong - Nhom 14.docx"` | Mai Văn Khai | Chờ review |
| 3.3.2 Đặc tả chi tiết UC theo actor | `analysis/use-cases.md` + `analysis/uc/uc-specs.md` (đặc tả gộp, viết theo `analysis/uc/writing-rules.md`); chỉ đặc tả 26 UC giai đoạn 1 (ADR-006, Q-61). Xuất bằng `python3 analysis/report/tools/build_uc_section.py "analysis/report/DacTaHeThong - Nhom 14.docx"` | Mai Văn Khai | Chờ review |
| 3.4 Activity Diagram | `design/activity/UC-xx-*.png` (vẽ trong Visual Paradigm, ADR-005 cập nhật 15/11/2026) + `.md` (bảng truy vết); quy tắc `design/activity/drawing-rules.md`; 26 UC giai đoạn 1, chia theo tác nhân như 3.2.1 (danh sách "1. Tác nhân", "1.1. Use case", Hình 3.2 đến 3.27). Chèn bằng `python3 analysis/report/tools/insert_activity_diagrams.py "analysis/report/DacTaHeThong - Nhom 14.docx"` | Mai Văn Khai | Đã đưa vào báo cáo, chờ duyệt |
| 3.x Sequence Diagram _(bổ sung, chưa có trong .docx)_ | `design/sequence/UC-xx-*.md` + `.png` (VP) | | Chưa làm |
| 3.5 Class Diagram | `design/class-diagram.md` + `.png` (VP) | | Chưa làm |
| 3.6 ERD | `design/database/erd.md` + `.png` (VP) | | Chưa làm |
| **Chương 4: Thực hiện & triển khai** | | | |
| 4.1 Cấu hình môi trường | `README.md` của repo `enterprise-catering-platform` _(chưa viết)_ | | Chưa làm |
| 4.2 Giao diện hệ thống | Ảnh chụp màn hình từ app | | Chưa làm |
| **Chương 5: Kết luận** | | | |
| 5.1 Kết quả · 5.2 Hạn chế · 5.3 Hướng phát triển | `analysis/conclusion.md` (khung, viết hoàn chỉnh cuối dự án). Hạn chế: UC giai đoạn 1 chưa code và hạn chế do phạm vi (ADR-006). Hướng phát triển: 16 UC giai đoạn 2, các tính năng phụ đã chuyển, và mục "Ngoài phạm vi giai đoạn 1" trong CLAUDE.md | | Đang viết |

## Ghi chú về file .docx

- Phần đặc tả UC 2–3 trong .docx hiện là **ví dụ mẫu** (quản lý doanh thu đặt phòng), cần thay bằng UC thật.
- Cấu trúc mỗi UC trong báo cáo: **Quy trình (B1…Bn) → Quy tắc nghiệp vụ → Đặc tả** (mô tả, actor, tiền/hậu điều kiện, luồng chính/thay thế/ngoại lệ, trạng thái). `analysis/uc/_template.md` theo đúng thứ tự này.
- Lỗi chính tả cần sửa trong .docx: "Guess/Gues" → "Guest", "phi chức năg" → "phi chức năng", "Visual Pradigm" → "Visual Paradigm".
