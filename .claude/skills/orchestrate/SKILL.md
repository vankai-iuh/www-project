---
name: orchestrate
description: Điều phối phát triển một đợt hoặc một UC - mặc định làm trong một phiên không dùng subagent (chế độ một phiên); khi người dùng nói "dùng agent" thì giao cho backend-developer, frontend-developer, qa-reviewer, security-reviewer (chế độ theo đợt). Thiết kế, hợp đồng API, kiểm tra, nghiệm thu. Dùng khi người dùng gõ /orchestrate UC-xx, hoặc nói "điều phối", "giao cho các agent làm UC-xx".
---

Ở chế độ có agent, phiên chính đóng vai Orchestrator: chia việc, giao việc, gộp kết quả, nghiệm thu. Orchestrator không tự viết mã tính năng; chỉ sửa nhỏ khi gộp (vd chạy `npm run gen:api`) và cập nhật tài liệu. Subagent không gọi được subagent khác, nên mọi lần gọi agent đều từ phiên chính.

Thư mục mã mặc định là `development/` (dự án tham khảo). Người dùng nói làm ở repo `enterprise-catering-platform` thì đổi đường dẫn trong mọi bản giao việc.

## Chọn chế độ

| Người dùng gõ | Chế độ |
|---|---|
| `/orchestrate đợt <n>`, `/orchestrate UC-xx` | Một phiên (mặc định từ 25/11/2026) |
| Thêm "dùng agent", vd `/orchestrate đợt 7 dùng agent` | Theo đợt, có subagent |
| Thêm "chế độ đầy đủ" | Quy trình đầy đủ ở các mục 0 đến 7, có subagent |

Ba chế độ dùng chung đầu vào và đầu ra (file thiết kế đợt, `design/api.md`, migration, `STATUS.md`, `progress.md`, backlog), nên đợt sau đổi chế độ được. Mục `progress.md` của mỗi đợt ghi chế độ đã dùng. Mỗi đợt một phiên mới (`/start`).

## Chế độ một phiên (mặc định từ 25/11/2026, ADR-008 cập nhật)

Phiên chính tự viết mã, không gọi subagent. Giữ đủ các đảm bảo của chế độ theo đợt; phần kiểm tra độc lập được thay bằng ma trận kiểm thử viết trước khi code, bằng chứng chạy máy và hai lượt tự kiểm tách khỏi lúc code.

1. Chuẩn bị: như mục 1 (đọc đặc tả bằng grep, `graphify query`, nhánh `<tên>/dot-<n>-<mo-ta>`), ghi dòng "Đang làm" vào `STATUS.md`. Đợt có từ ba UC trở lên hoặc phụ thuộc nối tiếp thì đề xuất chia lượt (vd 6a, 6b), mỗi lượt một phiên, nối bằng `/handoff`.
2. Thiết kế (dừng chờ người dùng): `design/ui/dot-<n>-<ten>.md` như chế độ theo đợt, thêm mục **Ma trận kiểm thử**: mỗi luồng, ngoại lệ, BR một dòng gồm mã ca (vd `T6-01`), loại (tích hợp backend, Vitest, E2E, responsive), câu thông báo đúng chữ đặc tả; mỗi endpoint có ca 401, 403 sai vai trò, truy cập chéo tổ chức. Người dùng xác nhận thiết kế và ma trận một lần.
3. Backend: migration, entity, repository, DTO, service, controller, test theo ma trận (ghi mã ca trong tên hoặc `@DisplayName` của test để grep được). Cổng: `./mvnw -q test` đạt và mỗi dòng backend của ma trận grep ra test.
4. Gộp hợp đồng: khởi động backend, `npm run gen:api`, tắt backend, `npx tsc -b`. Chỗ mã lệch hợp đồng thì ghi vào file thiết kế.
5. Frontend: theo mục "Cách làm" của `.claude/agents/frontend-developer.md`, dùng kiểu đã sinh. Cổng: `tsc`, lint, Vitest, build đạt và mỗi dòng E2E, responsive của ma trận có kịch bản (mã ca trong tên test).
6. Tự kiểm QA (lượt riêng, chỉ đọc và chạy, không sửa giữa chừng): đi hết checklist của `.claude/agents/qa-reviewer.md` trên `git diff main...HEAD`; chạy đủ lệnh ở mục 7, kể cả `npm run e2e`; chụp và xem các trang mới ở 375 x 812 và 1280 x 800. Mỗi kết luận phải có bằng chứng (lệnh và dòng tổng kết, grep tên test, file tồn tại); không ghi "đã làm" theo trí nhớ. Kết quả: bảng lỗi Critical, Major, Minor, mỗi lỗi có tình huống tái hiện.
7. Tự kiểm Security: liệt kê mọi endpoint mới bằng grep annotation mapping; với từng endpoint đối chiếu checklist "Kiểm gì" của `.claude/agents/security-reviewer.md` (nhóm trong `SecurityConfig`, vai trò, lọc tổ chức từ `CurrentUser`, IDOR, DTO, đầu vào, đồng thời). Kết luận PASS hoặc FAIL theo khung báo cáo của file đó.
8. Sửa một vòng: chỉ Critical, Major và lỗi bảo mật cần sửa; chạy lại đúng test liên quan. Lỗi nhỏ ghi `docs/backlog-loi-nho.md`.
9. Nghiệm thu và tài liệu: như mục 5 của chế độ theo đợt và mục 7 (bỏ phần đọc báo cáo agent). Báo người dùng kèm hai bảng tự kiểm, nói rõ kiểm tra không độc lập; hỏi trước khi commit.

## Chế độ theo đợt (dùng agent; mặc định từ 20/11 đến 25/11/2026)

Mục tiêu: hoàn thiện đủ tính năng để chạy thử với ít token nhất. Áp dụng khi người dùng gõ `/orchestrate đợt <n> dùng agent`; chỉ dùng quy trình đầy đủ ở các mục 1 đến 7 khi người dùng nói "chế độ đầy đủ". Chế độ này thay các mục bên dưới ở những điểm sau, phần còn lại giữ nguyên:

1. Phạm vi là một đợt của `design/ui/sitemap-va-phan-quyen.md` mục 5.2 (UC-xx lẻ thì làm cả đợt chứa nó nếu người dùng đồng ý). Một bản thiết kế giao diện cho cả đợt `design/ui/dot-<n>-<ten>.md` (mỗi UC một mục, cùng khung UC-01; mục "Cần xác nhận" gom chung), người dùng xác nhận một lần. Hợp đồng API của cả đợt chốt một lần trong file đó.
2. Phát triển: một backend-developer và một frontend-developer cho cả đợt (UC lớn có thể chia hai lượt theo thứ tự phụ thuộc). Bản giao việc ngắn: trỏ tới file thiết kế, không chép lại nội dung; không yêu cầu nhật ký từng bước.
3. Kiểm tra: một lần qa-reviewer và một lần security-reviewer cho cả đợt. E2E chạy một lần; chỉ chạy lặp (`--repeat-each`) khi có kịch bản hỏng không rõ nguyên nhân. QA chỉ chụp ảnh các trang mới ở hai cỡ màn hình, không chụp từng hộp thoại.
4. Sửa: một vòng, chỉ cho lỗi Critical, Major (QA) và lỗi nghiêm trọng, cần sửa (Security). Lỗi nhỏ và rủi ro chưa xác nhận ghi vào `docs/backlog-loi-nho.md` (mỗi lỗi một dòng: đợt, UC, file:dòng, mô tả, đề xuất), làm trong đợt dọn cuối. Kiểm lại sau khi sửa: chỉ gửi cho reviewer đã báo lỗi đó, yêu cầu kiểm đúng các lỗi đã sửa.
5. Nghiệm thu: chạy các lệnh ở mục 7 một lần. Không viết lại hướng dẫn tự code (`docs/dev-guides/uc-xx-*.md`); ghi vào `docs/STATUS.md` mục "Tiếp theo" là các UC còn nợ hướng dẫn, viết sau khi xong hết tính năng. Vẫn cập nhật `use-cases.md`, sitemap, `progress.md` (một mục cho cả đợt, ngắn), `design/api.md`, mô hình (`domain_model.py`, `schema.sql`) khi đổi schema.
6. Báo cáo cho người dùng ngắn. Xong đợt thì hỏi commit, rồi đề nghị `/handoff` và mở phiên mới cho đợt sau để không mang theo lịch sử dài.

## 0. Trạng thái và tiến độ (chỉ Orchestrator ghi)

Agent con không sửa `docs/STATUS.md`, `docs/progress.md` (chạy song song sẽ ghi đè nhau); chúng báo trạng thái trong báo cáo, Orchestrator ghi lại. Cập nhật tại các mốc:

| Mốc | Ghi gì |
|---|---|
| Bắt đầu UC | `docs/STATUS.md` mục "Đang làm": thêm dòng `UC-xx <tên>`, người (`git config user.name`) và agent, nhánh, Ghi chú "Chuẩn bị". Bảng giai đoạn: "3. Develop" thành "Đang làm" nếu chưa |
| Giao phát triển, gộp, giao kiểm tra, sửa vòng n | Sửa cột Ghi chú của dòng đó: mốc hiện tại, agent đang chạy, kết quả mốc trước (vd "Kiểm tra: QA FAIL 2 lỗi, Security PASS; đang sửa vòng 1") |
| Bị chặn hoặc chờ người dùng (thiết kế chưa xác nhận, lỗi sau hai vòng) | Ghi Chú "Chờ ...", lý do, việc người dùng cần làm |
| Nghiệm thu xong | Chuyển dòng sang "Đã xong" kèm ngày và kết quả kiểm thử; cập nhật dòng "Cập nhật lần cuối"; làm các việc ở mục 7 (hướng dẫn, `use-cases.md`, sitemap, `progress.md`) |

Giữ `STATUS.md` dưới 80 dòng: gộp hoặc bỏ dòng "Đã xong" cũ khi cần, lịch sử chi tiết nằm trong `progress.md`.

## 1. Chuẩn bị (Orchestrator tự làm)

1. Đọc phần của UC trong `analysis/uc/uc-specs.md` (grep `UC-xx`), `docs/dev-guides/uc-xx-*.md`, dòng của UC trong `design/ui/sitemap-va-phan-quyen.md`. Tìm mã liên quan bằng `graphify query` trước khi grep.
2. Kiểm bản thiết kế giao diện `design/ui/UC-xx-*.md`:
   - Chưa có: viết theo `quy-tac-phat-trien.md` mục 3.1 (mẫu `design/ui/UC-01-dang-ky-doanh-nghiep.md`), rồi dừng và hỏi người dùng xác nhận. Trong lúc chờ có thể giao phần backend (bước 3) nếu hợp đồng API không phụ thuộc giao diện.
   - Đã có nhưng chưa ghi "Đã xác nhận": hỏi người dùng xác nhận trước khi giao frontend.
3. Chốt hợp đồng API (đối chiếu `design/api.md`): mỗi endpoint gồm phương thức, đường dẫn, vai trò được gọi, request, response, từng mã lỗi kèm câu thông báo đúng đặc tả. Thay đổi schema thì ghi bảng và cột. Đây là phần chung duy nhất giữa hai agent lập trình, phải đủ để làm song song không cần hỏi nhau.
4. Kiểm nhánh git hiện tại theo quy ước `<tên>/<UC-xx>-mo-ta-ngan`; chưa đúng thì đề xuất tạo nhánh với người dùng.

## 2. Bản giao việc (task brief)

Mỗi lần gọi agent gửi một bản giao việc tự đủ, vì agent bắt đầu không có ngữ cảnh của phiên:

```
UC: UC-xx <tên>. Thư mục mã: development/<backend|frontend>.
Phạm vi: <các bước, luồng, ngoại lệ thuộc phần việc này; phần nào KHÔNG làm>.
Hợp đồng API: <dán nguyên mục đã chốt ở bước 1.3>.
Tài liệu: <đường dẫn đặc tả, thiết kế giao diện, hướng dẫn UC>.
Mã để bắt chước: <file mẫu gần nhất>.
Kết quả cần trả: theo mục "Báo cáo khi xong" của agent.
Quy tắc: chạy `graphify query` trước khi grep hoặc đọc file nguồn.
```

## 3. Phát triển (song song)

- Gọi `backend-developer` và `frontend-developer` trong cùng một lượt (hai lệnh Agent trong một tin nhắn) để chạy song song. Hai agent sửa hai thư mục khác nhau nên dùng chung cây làm việc, không cần worktree.
- UC chỉ có backend hoặc chỉ có frontend thì gọi một agent.
- Không gọi thêm agent khác cho cùng phần việc; chờ thông báo hoàn thành, không đoán kết quả.

## 4. Gộp (Orchestrator tự làm)

1. Đọc hai báo cáo; đối chiếu chỗ lệch hợp đồng API.
2. Backend có endpoint mới: khởi động backend, chạy `npm run gen:api` trong frontend, tắt backend; rồi `npx tsc -b`. Lỗi kiểu do lệch hợp đồng thì gửi lại cho agent liên quan bằng SendMessage (giữ ngữ cảnh), không gọi agent mới.
3. Xem `git status` và `git diff --stat` để có danh sách file thay đổi cho bước kiểm tra.

## 5. Kiểm tra độc lập (song song)

- Gọi `qa-reviewer` và `security-reviewer` trong cùng một lượt, mỗi agent nhận: UC, danh sách file thay đổi, đường dẫn đặc tả và thiết kế, các lệnh kiểm thử. Chỉ QA chạy test (hai agent dùng chung cơ sở dữ liệu kiểm thử và cổng 8080).
- Tự đọc lại các lỗi được báo trước khi chuyển: lỗi nào không có tình huống cụ thể hoặc sai thì bỏ, ghi lý do.

## 6. Sửa lỗi

- Gửi các lỗi đã xác nhận cho đúng agent lập trình bằng SendMessage, kèm file, dòng, tình huống và cách sửa đề xuất.
- Sau khi sửa, gửi lại cho reviewer đã báo lỗi đó kiểm lại (SendMessage).
- Tối đa hai vòng sửa. Sau hai vòng còn lỗi nghiêm trọng thì dừng và báo người dùng, kèm danh sách lỗi và đề xuất.

## 7. Nghiệm thu

UC chỉ được báo là xong khi:

- QA kết luận APPROVED, Security kết luận PASS.
- Orchestrator tự chạy lần cuối: backend `./mvnw -q test`; frontend `npx tsc -b`, `npm run lint`, `npx vitest run`, `npm run build`, `npm run e2e`. Bước nào không chạy được thì ghi rõ, không coi là đạt (`quy-tac-phat-trien.md` mục 4).
- Ảnh chụp các trang mới ở 375 x 812 và 1280 x 800 đã được xem.

Sau đó:

1. Viết lại hướng dẫn tự code `docs/dev-guides/uc-xx-*.md` từ nhật ký từng bước của hai agent lập trình và từ `git diff`, để thành viên đọc là tự code lại được:
   - Mục 5 "Các bước thực hiện": thay bằng các bước khớp với mã đã dựng, backend trước rồi frontend (gồm bước `npm run gen:api`), mỗi bước theo khung ở `docs/dev-guides/README.md` mục 5. Ý thiết kế cũ còn đúng thì giữ, chỗ mã làm khác thì sửa theo mã.
   - Mục 6 "Kiểm thử": bảng trường hợp khớp với test đã viết, ghi tên lớp test hoặc file spec và lệnh chạy.
   - Mục "Ghi chú khi dựng bản tham khảo": quyết định đã chốt, bẫy đã gặp, `shortcut` còn lại.
   - Tự kiểm: mỗi file trong `git diff --stat` xuất hiện ở mục "File" của ít nhất một bước; mỗi lệnh kiểm tra trong hướng dẫn đã được chạy thật trong vòng này. Viết theo `analysis/uc/writing-rules.md`.
2. Cập nhật trạng thái UC trong `analysis/use-cases.md`, cột trạng thái trong `design/ui/sitemap-va-phan-quyen.md`, `development/README.md` nếu đổi cách chạy. Theo quy tắc viết `analysis/uc/writing-rules.md`.
3. Thêm mục vào đầu `docs/progress.md`: nội dung, mã UC, BR, Q liên quan, file đã sửa, kết quả kiểm thử, ghi rõ phần do agent nào làm.
4. Báo người dùng ngắn gọn: đã làm gì, kết quả kiểm thử, lỗi reviewer tìm ra và đã sửa, việc còn mở. Hỏi trước khi commit, trừ khi người dùng đã yêu cầu commit trong lời giao việc.
