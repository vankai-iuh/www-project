---
name: handoff
description: Kết thúc phiên làm việc - cập nhật docs/STATUS.md và tạo file tóm tắt trong docs/handoff/ để người kế tiếp (hoặc phiên sau) tiếp tục mà không mất context. Dùng khi người dùng gõ /handoff hoặc nói "kết thúc phiên", "handoff".
---

1. Xác định tên người đang làm: lấy từ `git config user.name`; nếu trống thì hỏi người dùng.
2. Xem lại những gì đã làm trong phiên này (dựa trên cuộc hội thoại và `git status` / `git diff --stat`).
3. Tạo file `docs/handoff/YYYY-MM-DD-<ten>-<chu-de>.md` (tên viết không dấu, kebab-case) theo mẫu `docs/handoff/0000-00-00-template.md`. Ghi cụ thể, kèm mã truy vết (`UC-xx`, `FR-xx`…), để người khác đọc là làm tiếp được.
4. Cập nhật `docs/STATUS.md`:
   - Dòng "Cập nhật lần cuối".
   - Chuyển task xong sang "Đã xong", cập nhật "Đang làm" và "Tiếp theo".
   - Thêm câu hỏi mới vào bảng `Q-xx`.
   - Giữ file ≤ 80 dòng: nếu dài quá, rút gọn mục "Đã xong" (lịch sử đã có trong handoff).
4b. Kiểm tra `docs/progress.md` đã có mục cho mọi thay đổi trong phiên; thiếu thì bổ sung.
5. Nếu trong phiên có quyết định quan trọng (công nghệ, kiến trúc, quy tắc nghiệp vụ), tạo `docs/decisions/NNN-ten.md` theo mẫu `000-template.md`.
6. Nếu phát hiện quy tắc / thuật ngữ chung mới mà mọi phiên đều cần biết, đề xuất (không tự ý) bổ sung vào `CLAUDE.md`.
7. Báo lại danh sách file đã cập nhật và gợi ý commit message (tiếng Anh), ví dụ: `docs: handoff UC-03 menu setup`. Không tự commit trừ khi người dùng yêu cầu.
