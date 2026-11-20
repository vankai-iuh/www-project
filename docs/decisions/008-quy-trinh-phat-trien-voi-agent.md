# ADR-008: Phát triển bản tham khảo bằng agent qua `/orchestrate`

- **Ngày**: 2026-11-20
- **Người quyết định**: Mai Văn Khai
- **Trạng thái**: Đã chốt

## Bối cảnh

Nhóm muốn đẩy nhanh việc dựng bản tham khảo `development/` (ADR-007) mà vẫn giữ chất lượng (`docs/dev-guides/quy-tac-phat-trien.md` mục 4) và vẫn có tài liệu để thành viên tự code lại từng UC.

## Quyết định

- Năm vai trò: Orchestrator là phiên chính (skill `.claude/skills/orchestrate/SKILL.md`, lệnh `/orchestrate UC-xx`); bốn agent trong `.claude/agents/`: `backend-developer` (opus, high), `frontend-developer` (sonnet, medium), `qa-reviewer` (opus, high), `security-reviewer` (opus, xhigh).
- Mỗi UC: Orchestrator viết thiết kế giao diện và chờ người dùng xác nhận, chốt hợp đồng API; backend và frontend làm song song (hoặc backend trước, sinh kiểu API rồi mới giao frontend khi UC nhiều endpoint); Orchestrator gộp; QA và Security kiểm độc lập song song (chỉ QA chạy test); tối đa hai vòng sửa; Orchestrator tự chạy lại toàn bộ kiểm thử, xem ảnh chụp hai cỡ màn hình, nghiệm thu.
- Chỉ Orchestrator ghi `docs/STATUS.md`, `docs/progress.md` và tài liệu thiết kế; agent lập trình báo trạng thái và nhật ký từng bước trong báo cáo.
- Khi nghiệm thu, Orchestrator viết lại mục 5 "Các bước thực hiện" của `docs/dev-guides/uc-xx-*.md` theo mã đã dựng (khung Mục đích, File, Làm, Vì sao, Kiểm tra), tự kiểm mỗi file thay đổi có trong một bước.
- Hỏi người dùng trước khi commit.

## Lý do và phương án đã loại

- Orchestrator là agent riêng: loại, vì subagent không gọi được subagent khác.
- Agent tự ghi `STATUS.md`: loại, vì hai agent chạy song song ghi đè lên nhau.
- Security cũng chạy test: loại, vì dùng chung cơ sở dữ liệu kiểm thử và cổng 8080 với QA.
- Không kiểm độc lập (tin báo cáo của agent lập trình): loại; ở UC-02 agent báo đã viết kịch bản E2E nhưng file không tồn tại, QA phát hiện.

## Hệ quả

- UC-02, UC-06, UC-11 đã dựng theo quy trình này (20/11/2026); mỗi UC tìm ra và sửa lỗi thật (lỗi 500 với mật khẩu dài, test không đi qua khóa lạc quan, xem trước thiếu thông tin).
- Phát sinh chi phí sử dụng lớn hơn làm tay; agent có thể dừng giữa chừng do giới hạn sử dụng hoặc lỗi mạng, Orchestrator gọi làm tiếp bằng SendMessage.
- Tài liệu tự code (`docs/dev-guides/uc-xx-*.md`) luôn khớp mã của bản tham khảo.
