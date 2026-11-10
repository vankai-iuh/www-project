# Dàn ý báo cáo nộp ↔ nguồn nội dung

> Báo cáo chính thức: `analysis/report/DacTaHeThong - Nhom 14.docx` (mẫu gốc: `analysis/references/DacTaHeThong - Nhom 14 - Template.docx`).
> Mọi nội dung soạn bằng Markdown tại cột **Nguồn**, chỉ dán sang .docx khi hoàn thiện. Claude đọc file này thay vì mở .docx. Mọi sơ đồ vẽ bằng Visual Paradigm (ADR-002).

**Đề tài**: Website Quản Lý Suất Ăn Doanh Nghiệp & Menu NCC
**Môn**: Lập trình WWW Java · **Lớp HP**: DHKTPM19A - 420300362101 · **GVHD**: ThS. Đặng Thị Thu Hà · **Nhóm 14**

**Trạng thái**: ⚪ Chưa làm · 🟡 Đang viết · 🔵 Chờ review · 🟢 Đã đưa vào .docx

| Mục báo cáo | Nguồn (Markdown) | Phụ trách | Trạng thái |
|---|---|---|---|
| **Chương 1: Giới thiệu đề tài** | | | |
| 1.1 Tổng quan · 1.2 Mục tiêu · 1.3 Phạm vi · 1.6 Ý nghĩa thực tiễn | `analysis/overview.md` _(chưa tạo)_ | | ⚪ |
| 1.4 Đối tượng sử dụng | `analysis/actors.md` | | 🟡 |
| 1.5 Công nghệ sử dụng | `docs/decisions/` (ADR-001 Multi-tenant SaaS, ADR-004 tech stack — đang đề xuất) | | 🟡 |
| **Chương 2: Cơ sở lý thuyết & công nghệ** | | | |
| 2.1 Kiến trúc · 2.2 Front-end · 2.3 Back-end · 2.4 CSDL | `analysis/theory.md` _(chưa tạo, viết sau khi chốt tech stack)_ | | ⚪ |
| **Chương 3: Phân tích & thiết kế** | | | |
| 3.1 Khảo sát nghiệp vụ (kịch bản) | `analysis/scenario-narrative.md` (văn xuôi, dán vào báo cáo) · chi tiết quy tắc: `analysis/scenario.md` | | 🔵 |
| 3.2.1 Yêu cầu chức năng (theo actor) | `analysis/actors.md` + FR trong `analysis/uc/` | | ⚪ |
| 3.2.2 Yêu cầu phi chức năng | `analysis/nfr.md` | | ⚪ |
| 3.3.1 Sơ đồ Use Case tổng quát | `analysis/use-case-diagram.md` (mô tả để vẽ) → `analysis/use-case-diagram.png` (VP: `design/vp/common.vpp`) | | 🟡 |
| 3.3.2 Danh sách & đặc tả UC theo actor | `analysis/use-cases.md` + `analysis/uc/UC-xx-*.md` | | ⚪ |
| 3.4 Activity Diagram | `design/activity/UC-xx-*.md` + `.png` (VP) | | ⚪ |
| 3.x Sequence Diagram _(bổ sung, chưa có trong .docx)_ | `design/sequence/UC-xx-*.md` + `.png` (VP) | | ⚪ |
| 3.5 Class Diagram | `design/class-diagram.md` + `.png` (VP) | | ⚪ |
| 3.6 ERD | `design/database/erd.md` + `.png` (VP) | | ⚪ |
| **Chương 4: Thực hiện & triển khai** | | | |
| 4.1 Cấu hình môi trường | `development/README.md` _(chưa tạo)_ | | ⚪ |
| 4.2 Giao diện hệ thống | Ảnh chụp màn hình từ app | | ⚪ |
| **Chương 5: Kết luận** | | | |
| 5.1 Kết quả · 5.2 Hạn chế · 5.3 Hướng phát triển | `analysis/conclusion.md` (khung, viết hoàn chỉnh cuối dự án). Hạn chế: các UC chưa code theo mức MoSCoW (ADR-003). Hướng phát triển: các UC đó và mục "Ngoài phạm vi giai đoạn 1" trong CLAUDE.md | | 🟡 |

## Ghi chú về file .docx

- Phần đặc tả UC 2–3 trong .docx hiện là **ví dụ mẫu** (quản lý doanh thu đặt phòng), cần thay bằng UC thật.
- Cấu trúc mỗi UC trong báo cáo: **Quy trình (B1…Bn) → Quy tắc nghiệp vụ → Đặc tả** (mô tả, actor, tiền/hậu điều kiện, luồng chính/thay thế/ngoại lệ, trạng thái). `analysis/uc/_template.md` theo đúng thứ tự này.
- Lỗi chính tả cần sửa trong .docx: "Guess/Gues" → "Guest", "phi chức năg" → "phi chức năng", "Visual Pradigm" → "Visual Paradigm".
