---
name: start
description: Bắt đầu một phiên làm việc - nạp context dự án từ docs/STATUS.md và handoff mới nhất mà không đọc lại toàn bộ repo. Dùng khi người dùng gõ /start hoặc nói "tiếp tục", "làm tiếp".
---

Nạp context đầu phiên, theo đúng thứ tự, KHÔNG đọc thêm file nào khác ở bước này:

1. Chạy `git pull` (bỏ qua nếu chưa có remote) và `git branch --show-current`.
2. Đọc `docs/STATUS.md`.
3. Đọc 2 file mới nhất trong `docs/handoff/` (sắp theo tên, bỏ qua `0000-00-00-template.md`).
4. Liệt kê tên file trong `docs/decisions/` (chỉ tên, chưa cần đọc nội dung).

Sau đó trả lời ngắn gọn bằng tiếng Việt:
- Giai đoạn hiện tại và các task đang dở (ai, branch nào).
- Bước tiếp theo được đề xuất trong handoff gần nhất.
- Câu hỏi còn mở (`Q-xx`) liên quan.
- Hỏi người dùng hôm nay làm task nào (nếu họ chưa nói rõ).

Khi bắt tay vào task, chỉ đọc phần liên quan bằng cách grep theo mã truy vết (`UC-xx`, `FR-xx`, `DS-xx`, `ADR-xxx`), không quét toàn repo.
