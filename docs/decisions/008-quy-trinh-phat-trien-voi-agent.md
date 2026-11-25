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

## Cập nhật 2026-11-20: chế độ theo đợt

- Bối cảnh: UC-25 theo quy trình trên tốn gần 900 nghìn token (phiên chính khoảng 220 nghìn, bốn agent khoảng 640 nghìn) cho một UC; còn 20 UC giai đoạn 1. Mai Văn Khai muốn hoàn thiện đủ tính năng trước để chạy thử giao diện và tính năng.
- Quyết định (Mai Văn Khai, 20/11/2026), áp dụng từ đợt 3 (UC-28), mô tả ở mục "Chế độ theo đợt" của `.claude/skills/orchestrate/SKILL.md`:
  1. Gom theo đợt của sitemap mục 5.2: một bản thiết kế giao diện, một lần xác nhận, một lần QA và Security cho cả đợt.
  2. Một vòng sửa, chỉ cho lỗi nặng; lỗi nhỏ ghi vào `docs/backlog-loi-nho.md`, làm trong đợt dọn cuối.
  3. Hoãn viết hướng dẫn tự code tới khi xong hết tính năng; agent lập trình không ghi nhật ký từng bước trừ khi được yêu cầu.
  4. Model: `qa-reviewer` sonnet, medium; `security-reviewer` opus, medium; `backend-developer` opus, medium; `frontend-developer` giữ sonnet, medium.
  5. Mỗi đợt một phiên mới (`/handoff` cuối đợt); rút gọn `CLAUDE.md` vì file được nạp vào mọi phiên và mọi agent.
  6. Báo cáo của agent ngắn; E2E chạy một lần, chỉ chạy lặp khi có kịch bản hỏng không rõ nguyên nhân.
- Hệ quả: kiểm tra từng UC ít kỹ hơn, lỗi nhỏ tồn lại tới đợt dọn; `docs/dev-guides/uc-xx-*.md` của các UC từ UC-28 trở đi tạm chưa khớp mã. Quy trình đầy đủ ở trên vẫn dùng được khi người dùng nói "chế độ đầy đủ".

## Cập nhật 2026-11-25: chế độ một phiên làm mặc định

- Bối cảnh: Mai Văn Khai không muốn dùng subagent cho các đợt tới, nhưng vẫn cần giữ chất lượng như khi làm với agent.
- Quyết định (Mai Văn Khai, 25/11/2026): giữ hai chế độ, mặc định là chế độ một phiên; mô tả ở mục "Chọn chế độ" và "Chế độ một phiên" của `.claude/skills/orchestrate/SKILL.md`.
  1. Phiên chính tự làm thiết kế, backend, frontend, kiểm tra và nghiệm thu, không gọi subagent. Backend làm trước, sinh kiểu API rồi mới làm frontend.
  2. Thay kiểm tra độc lập bằng: ma trận kiểm thử viết từ đặc tả trong file thiết kế đợt, được người dùng xác nhận trước khi code; mỗi kết luận có bằng chứng chạy máy; hai lượt tự kiểm QA và Security tách khỏi lúc code, theo checklist của `qa-reviewer.md` và `security-reviewer.md`.
  3. Chế độ theo đợt có agent vẫn dùng được khi người dùng nói "dùng agent"; bốn file agent giữ nguyên. Các đợt đổi chế độ qua lại được vì dùng chung file thiết kế, hợp đồng API và tài liệu trạng thái.
- Hệ quả: tốn ít token hơn, không có bản giao việc; chậm hơn vì không chạy song song; kiểm tra không còn độc lập thật, người dùng nên tự xem diff trước khi merge. Đợt lớn chia lượt, mỗi lượt một phiên để ngữ cảnh không quá dài.
