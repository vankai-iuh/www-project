---
name: elicit
description: Thu thập và làm rõ yêu cầu nghiệp vụ cho một use case hoặc module bằng kỹ thuật 5W+1H (theo tài liệu "Kỹ thuật thu thập yêu cầu" của nhóm), rồi ghi kết quả vào đặc tả UC. Dùng khi người dùng gõ /elicit, hoặc nói "thu thập yêu cầu", "phân tích UC-xx", "làm rõ nghiệp vụ", "đặc tả UC-xx". Skill này được ưu tiên hơn các skill BA chung khác trong repo này.
---

# Thu thập yêu cầu (5W+1H)

Nguồn: `analysis/references/Tài liệu kỹ thuật thu thập yêu cầu.pdf`. Bộ câu hỏi đầy đủ ở `references/5w1h.md`, chỉ đọc khi cần.

Đầu vào: một mã UC (vd `UC-09`) hoặc một module. Nếu người dùng chưa nói rõ, hỏi họ muốn làm UC nào.

## Bước 1 — Chuẩn bị (không hỏi người dùng ở bước này)

Chỉ đọc đúng phần liên quan, không đọc toàn repo:

- Dòng của UC trong `analysis/use-cases.md` và vai trò actor trong `analysis/actors.md`.
- Đoạn liên quan trong `analysis/research/System specification scenario.md` (grep theo thuật ngữ).
- `analysis/glossary.md`, mục của UC trong `analysis/uc/uc-specs.md` (nếu đã có), `analysis/uc/writing-rules.md`, các câu hỏi `Q-xx` liên quan trong `docs/STATUS.md`, và mục của module trong `analysis/question-bank.md`.
- Các ADR trong `docs/decisions/`. Không bàn lại những gì đã chốt.

## Bước 2 — Lập bảng 5W+1H: đã biết / còn thiếu

Với từng nhóm, ghi những gì đã biết từ tài liệu và những gì còn thiếu:

| Nhóm | Câu hỏi cốt lõi | Ánh xạ vào đặc tả UC |
|---|---|---|
| WHAT | Đầu vào, đầu ra, cần lưu gì, việc gì xảy ra trước/sau | Mô tả, Dữ liệu, Tiền/Hậu điều kiện |
| WHERE | Bắt đầu và kết thúc ở màn hình/bước nào, kết quả hiện ở đâu | Quy trình B1…Bn, Luồng chính |
| WHEN | Khi nào dùng, khi nào **thất bại** | Tiền điều kiện, Luồng ngoại lệ, Trạng thái |
| WHO | Ai dùng, ai nhập đầu vào, ai nhận kết quả, ai giám sát | Actor, phân quyền, tenant |
| WHY | Vì sao cần, vì sao liên kết với tính năng khác, vì sao lưu vết | Quy tắc nghiệp vụ, kiểm chứng tính đúng |
| HOW | Thao tác thế nào, đo "đúng / xong" bằng gì | Luồng chính/thay thế, NFR |

Câu hỏi riêng của dự án, luôn phải kiểm tra:

- Có phải giao dịch không? Nếu có, cần điều kiện hợp đồng nào (đã xác nhận, hay ngày phục vụ trong thời hạn; Q-09, Q-67)?
- Dữ liệu thuộc tenant nào (`company` hay `supplier`)? (ADR-001)
- Có phụ thuộc giờ mở/đóng ca không? Có phụ thuộc phiên bản bảng giá không?
- Có thuộc phạm vi giai đoạn 1 không? (xem "Ngoài phạm vi" trong CLAUDE.md)

## Bước 3 — Hỏi người dùng

Áp dụng nguyên tắc 5.2 và 6.2 của tài liệu:

- Chỉ hỏi khoảng **1/3** số câu còn thiếu: chọn những câu ảnh hưởng nhiều nhất tới luồng, quy tắc và dữ liệu. Phần còn lại tự đề xuất giả định hợp lý và ghi rõ đó là giả định.
- Mỗi lượt hỏi **tối đa 5 câu**, dùng câu hỏi mở, nhóm theo chủ đề. Không hỏi lần lượt cứng nhắc từ WHAT tới HOW.
- Khi có phương án rõ ràng, đưa luôn phương án đề xuất để người dùng chỉ cần xác nhận hoặc sửa.
- Dùng câu WHY để kiểm chứng các yêu cầu nghe có vẻ hiển nhiên.
- Nếu người dùng cũng không biết câu trả lời, ghi thành `Q-xx` rồi đi tiếp, không chặn cả UC chỉ vì một câu.

## Bước 4 — Ghi lại ngay

- Thêm hoặc cập nhật mục của UC trong `analysis/uc/uc-specs.md` (UC mới thì chép khung `analysis/uc/_template.md` vào đúng nhóm), theo `docs/quy-uoc-tai-lieu.md` mục 3 (Khung đặc tả Use Case) và `analysis/uc/writing-rules.md` (thứ tự báo cáo: Quy trình → Quy tắc nghiệp vụ → Đặc tả use case → Các trạng thái; đánh số luồng chính, thay thế `3a.1`, ngoại lệ `4.1`).
- Phân loại yêu cầu thu được (mục 4 của tài liệu):
  - Business → `analysis/overview.md` (Chương 1: mục tiêu, vấn đề cần giải quyết).
  - Stakeholder → `analysis/actors.md`.
  - Solution: FR vào file UC (`FR-xx.y`), NFR vào `analysis/nfr.md`, ràng buộc kỹ thuật vào ADR.
  - Transition (đào tạo, chuyển dữ liệu như import Excel nhân viên, triển khai) → ghi chú trong file UC hoặc Chương 4.
- Câu hỏi chưa có lời giải → thêm `Q-xx` vào `docs/STATUS.md` và ghi mã đó trong file UC.
- Câu hỏi hay, dùng lại được → bổ sung vào `analysis/question-bank.md` (mục 6.3).
- Cập nhật cột Đặc tả trong `analysis/use-cases.md` (Đang đặc tả / Chờ review).

## Bước 5 — Xác nhận

Tóm tắt cho người dùng: những gì đã chốt, các giả định cần xác nhận, các `Q-xx` mới. Nếu thấy hữu ích, gợi ý kỹ thuật hỗ trợ:

- **Prototype**: phác wireframe vào `design/ui/` cho màn hình phức tạp (vd điền thực đơn tuần).
- **Gap analysis**: so sánh với quy trình thực tế (vd CaterSoft trong kịch bản).
- **JAD**: buổi họp nhóm khi UC liên quan nhiều module hoặc nhiều thành viên.
