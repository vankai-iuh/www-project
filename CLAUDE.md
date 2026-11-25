# CLAUDE.md

Hướng dẫn cho Claude Code (và cả team) khi làm việc trong repo này. Giữ file này ngắn gọn: chỉ ghi quy tắc và chỉ đường, nội dung chi tiết đặt trong `docs/` và các thư mục giai đoạn.

## Tổng quan dự án

Nền tảng kết nối **Doanh nghiệp** với **Nhà cung cấp suất ăn công nghiệp (NCC)**: tìm kiếm NCC → mời hợp tác → báo giá & xác nhận bảng giá → hợp đồng → thiết lập thực đơn/ca ăn → nhân viên đặt món → chốt đơn → giao nhận → thanh toán.

- Đề tài: **Website Quản Lý Suất Ăn Doanh Nghiệp & Menu NCC** — môn Lập trình WWW Java, Nhóm 14 (5 thành viên, danh sách trong `docs/STATUS.md`).
- Báo cáo nộp: `analysis/report/DacTaHeThong - Nhom 14.docx` (mẫu gốc ở `analysis/references/`). Dàn ý và nguồn từng mục: `analysis/report-outline.md` (đọc file này, không mở .docx).
- Kịch bản nghiệp vụ hoàn chỉnh: [analysis/scenario.md](analysis/scenario.md) (bản research gốc: `analysis/research/System specification scenario.md`)

### Tác nhân (actors) giai đoạn 1 (ADR-006)

| Tác nhân | Vai trò chính |
|---|---|
| Khách (Guest) | Tìm kiếm và xem hồ sơ nhà cung cấp công khai, đăng ký tài khoản |
| Doanh nghiệp (Admin DN) | Đăng ký tài khoản công ty, tìm NCC, gửi lời mời hợp tác, xác nhận bảng giá & hợp đồng, tạo tài khoản nhân viên (từng người), nhận món & thanh toán, chấm dứt hợp đồng |
| Nhân viên doanh nghiệp | Xem thực đơn, tự đặt suất ăn trong thời gian mở ca (phải có email) |
| Nhà cung cấp (NCC) | **Một tài khoản Admin NCC** làm mọi chức năng: hồ sơ, ngân hàng món, gói suất, bảng giá, hợp đồng (PDF + email), ca, thực đơn tuần, giao món, ghi nhận thanh toán |
| Quản trị nền tảng (Admin hệ thống) | Xác minh NCC, khóa / mở khóa doanh nghiệp (UC-42) |

Bộ hẹn giờ là actor hệ thống (chốt đơn, chuyển trạng thái bảng giá và hợp đồng, đánh dấu bảng kê quá hạn); bảng kê do NCC lập (Q-94). Vai trò giai đoạn 2: Trưởng bộ phận, nhân viên NCC có phân quyền (Bếp, Giao hàng), nhân viên quầy phát suất.

### Thuật ngữ cốt lõi (dùng thống nhất trong mọi tài liệu và code)

- **Ngân hàng món ăn**: danh mục món của NCC, mỗi món có mã do hệ thống cấp (vd `M00001`, Q-91) và thuộc một hoặc nhiều **nhóm món**. Danh mục nguyên liệu và **định lượng** của món thuộc giai đoạn 2 (Q-42).
- **Nhóm món**: danh mục phân loại món do NCC quản lý (vd Món mặn, Món chay, Cơm, Canh, Xào, Tráng miệng), dùng để lọc món khi điền thực đơn tuần (Q-58). **Loại món** là vai trò của một nhóm món trong phần: **Món chính** hoặc **Món phụ**; loại món không quyết định việc chọn món, chỉ dùng để hiển thị, ghi dòng đơn theo món chính và ẩn phần khi không còn món chính (Q-74). Thuật ngữ theo mô hình tham khảo CaterSoft.
- **Ca ăn**: sáng/trưa/chiều/tối…, có giờ mở–đóng đặt món (khóa = chốt số lượng).
- **Thực đơn phục vụ**: một gói suất ăn trong ca, có giá/phần (vd Suất thường 35.000đ).
- **Cơ cấu suất** = các **Cơ cấu phần** (vd Phần mặn, Phần chay) → mỗi phần gồm các **yêu cầu nhóm món** (nhóm món + loại Món chính/Món phụ + số lượng chọn; đúng một nhóm Món chính mỗi phần) → mỗi yêu cầu gồm các **Cơ cấu món**. Cơ cấu món là mục trong **danh mục cơ cấu món** của NCC (vd "Món mặn 1"), thuộc đúng một nhóm món; mỗi cơ cấu món trong phần = 1 dòng trên thực đơn tuần, chỉ nhận món thuộc nhóm món đó (Q-58). Khai **một lần trong gói suất** (Q-53), thực đơn phục vụ chỉ dùng lại. **Số lượng chọn** n có ở mọi nhóm món, cả Món chính lẫn Món phụ, mặc định 1, với 1 ≤ n ≤ số cơ cấu món của nhóm: nhỏ hơn thì nhân viên chọn từ 1 tới n món (bắt buộc ít nhất 1), bằng thì cả nhóm đi kèm (Q-11, Q-74). Mỗi dòng nhận diện bằng cặp (mã gói, cơ cấu món), dùng khi tự cập nhật cơ cấu (Q-53) và chép thực đơn (Q-38, giai đoạn 2).
- **Thực đơn tuần**: khởi tạo bằng cách chép khung cấu trúc ca/cơ cấu sang tuần mới, sau đó điền món vào từng dòng (cơ cấu món).
- **Bảng giá (có phiên bản)**: tính theo **gói suất** = cơ cấu suất + đơn giá (Q-06, Q-21, Q-53); đổi cơ cấu = phiên bản mới. Giá gắn với cơ cấu, không gắn với món; ngày có cấu trúc khác dùng gói khác. Chỉ có hiệu lực khi Doanh nghiệp xác nhận; áp theo ngày phục vụ (Q-18); đơn đã chốt giữ giá cũ.
- **Hợp đồng**: chứa **địa chỉ giao hàng** (mặc định địa chỉ công ty, sửa được) và **chu kỳ thanh toán Ngày/Tuần/Tháng/Quý** (Q-16, Q-24); thay đổi khi đang hiệu lực đi qua phụ lục (giai đoạn 2; giai đoạn 1 lập hợp đồng mới). Chỉ chuyển sang *Hiệu lực* khi Doanh nghiệp xác nhận trên hệ thống (kèm bản scan nếu có). Khung (ca, thực đơn phục vụ) và thực đơn tuần thiết lập được từ khi Doanh nghiệp xác nhận hợp đồng (*Chờ hiệu lực*, *Hiệu lực*, *Sắp chấm dứt*); đặt món và đơn hàng chỉ phát sinh cho ngày phục vụ nằm trong thời hạn hợp đồng (Q-09, sửa bởi Q-67). Một doanh nghiệp có thể hợp tác nhiều NCC; với mỗi cặp DN–NCC, thời hạn các hợp đồng chưa kết thúc không giao nhau, nên được lập hợp đồng kế tiếp khi hợp đồng cũ còn hiệu lực (Q-10, Q-67); dữ liệu giao dịch tách theo hợp đồng.

### Ngoài phạm vi giai đoạn 1

- **Giai đoạn 2** (ADR-006): 16 UC (UC-05, 07, 08, 09, 10, 15, 20, 23, 24, 30, 31, 33, 35, 36, 39, 40) và các phần phụ: sao chép (chép thực đơn tuần, nhân bản gói suất, mẫu hợp đồng riêng), import Excel nhân viên, đặt nhiều ngày một lần, khoản điều chỉnh bảng kê, danh mục nguyên liệu và định lượng của món, nhiều bếp của một NCC, chép khung từ hợp đồng cũ, khóa doanh nghiệp đang có hợp đồng, tự động ghi nhận thanh toán chuyển khoản qua webhook (Q-86; mã VietQR và nút mô phỏng ở chế độ demo có từ giai đoạn 1, Q-93). Báo cáo chỉ liệt kê ở Hướng phát triển; nội dung nghiệp vụ lưu ở `analysis/scenario-phase2.md`.
- Không làm: hóa đơn điện tử VAT, thanh toán trực tuyến qua cổng thanh toán, chữ ký số, giao hàng qua bên thứ ba, một email có tài khoản ở nhiều tổ chức (Q-45 bỏ hẳn: một email chỉ có một tài khoản trên toàn nền tảng), đổi email (Q-72).

## Tech stack

> **Đã chốt** (ADR-004, 19/11/2026). Danh sách thư viện kèm lý do ở `docs/decisions/004-tech-stack.md`. Trước mắt chạy bằng PostgreSQL và Mailpit cài trên máy; Docker làm sau.

- Kiến trúc: **Multi-tenant SaaS** (ADR-001), mọi dữ liệu nghiệp vụ gắn tenant; lọc ở tầng service theo `company_id` hoặc `supplier_id`, không dùng `@TenantId`.
- **Mã nguồn** ở repo riêng `enterprise-catering-platform` (ADR-007); repo này giữ đặc tả, thiết kế, kế hoạch. Đường dẫn `development/backend/`, `development/frontend/` trong tài liệu cũ là `backend/`, `frontend/` của repo đó.
- **Backend** (`backend/`, MVC nhiều tầng, mỗi tầng chia thư mục con theo module, gói gốc `www.n14`): Java 21, Spring Boot 4.1 (REST API, Spring Security xác thực bằng JWT: access token hạn ngắn và refresh token lưu ở server, Spring Data JPA), Flyway, springdoc OpenAPI, Maven.
- **Cơ sở dữ liệu**: PostgreSQL 17 (để sau này dùng pgvector cho tính năng AI).
- **Frontend** (`frontend/`, cấu trúc theo `docs/architecture/frontend/project-structure.md` của repo mã nguồn): Node 24, React 19, TypeScript, Vite 8, shadcn/ui (Tailwind CSS), TanStack Query, React Hook Form với Zod, kiểu API sinh từ OpenAPI.

## Cấu trúc thư mục

```
analysis/            Giai đoạn 1: thu thập & đặc tả yêu cầu
  report-outline.md  [chính] Dàn ý báo cáo .docx ↔ file nguồn Markdown ↔ phụ trách
  scenario.md        [chính] Kịch bản nghiệp vụ hoàn chỉnh theo 15 giai đoạn, dữ liệu mẫu, trạng thái (bản chuẩn giai đoạn 1)
  scenario-phase2.md Nội dung nghiệp vụ của các tính năng giai đoạn 2 (ADR-006), chưa triển khai
  scenario-narrative.md  Cùng kịch bản viết dạng văn xuôi liền mạch (cho báo cáo 3.1, người mới)
  use-cases.md       [chính] Danh sách UC + module + phụ trách + trạng thái (ma trận truy vết)
  uc/uc-specs.md     [chính] Đặc tả gộp 26 UC giai đoạn 1 (nguồn báo cáo 3.2.1 và 3.3.2); khung từng UC: uc/_template.md
  uc/writing-rules.md  Quy tắc viết cho mọi tài liệu (WR-xx, KT-xx) và riêng đặc tả UC (bắt buộc đọc trước khi viết)
  use-case-diagram.md  Mô tả sơ đồ Use Case, chênh lệch sơ đồ VP với đặc tả; ảnh trong use-case-diagrams/
  glossary.md        Thuật ngữ ↔ tên trong code (entity/bảng)
  actors.md, nfr.md  Tác nhân & vai trò; yêu cầu phi chức năng
  question-bank.md   Ngân hàng câu hỏi 5W+1H theo module (dùng với /elicit)
  research/          Kịch bản nghiệp vụ, tài liệu tham khảo
  references/        Mẫu báo cáo, mẫu đặc tả UC, tài liệu kỹ thuật thu thập yêu cầu, lỗi thường gặp khi vẽ UC — chỉ tham chiếu
  report/            Tài liệu đặc tả hoàn chỉnh để nộp
design/              Giai đoạn 2: thiết kế
  architecture.md    DS-01 kiến trúc · database/erd.md DS-02 · api.md DS-03 · class-diagram.md DS-04
  activity/drawing-rules.md  Quy tắc vẽ Activity (AD-xx, AK-xx), ký hiệu theo Visual Paradigm
  activity/UC-xx-*.md/.png  Activity diagram theo UC, vẽ bằng Visual Paradigm, kèm bảng truy vết (báo cáo mục 3.4)
  sequence/UC-xx-*.md  Sequence diagram theo UC, tạo từ sequence/_template.md · ui/ wireframe
  vp/                Project Visual Paradigm (.vpp) cho Sequence/Class/ERD, mỗi module một file + common.vpp
(mã nguồn)           Giai đoạn 3: ở repo riêng enterprise-catering-platform (ADR-007)
docs/           Context dùng chung cho team & Claude
  progress.md   Nhật ký tiến độ: mỗi lần thay đổi một mục, mới nhất ở trên
  STATUS.md     [chính] Trạng thái hiện tại: giai đoạn, task đã xong/đang làm/tiếp theo, ai phụ trách
  decisions/    Quyết định đã chốt (ADR): NNN-ten-quyet-dinh.md
  handoff/      Tóm tắt cuối mỗi phiên: YYYY-MM-DD-<tên>-<chủ-đề>.md
```

## Quy trình làm việc (bắt buộc với Claude)

1. **Đầu phiên**: đọc `docs/STATUS.md` và 1–2 file mới nhất trong `docs/handoff/` trước khi làm. **Không** đọc lại toàn bộ dự án; dùng grep theo mã truy vết (bên dưới) để tìm đúng phần liên quan.
2. **Không bàn lại** những gì đã có trong `docs/decisions/` trừ khi người dùng yêu cầu.
3. **Cuối phiên** (hoặc khi người dùng gõ "handoff"): cập nhật `docs/STATUS.md` và tạo một file trong `docs/handoff/` ghi: đã làm gì, file nào thay đổi, vấn đề còn mở, bước tiếp theo.
4. Nếu `docs/STATUS.md` hoặc các thư mục trong `docs/` chưa tồn tại, hãy đề xuất tạo trước khi tiếp tục.
5. **Sau mỗi lần thay đổi tài liệu/code**: thêm 1 mục vào đầu `docs/progress.md` (thời điểm, nội dung, Q-xx/UC-xx liên quan, file đã sửa, tiến độ Q-xx đã chốt). Đây là "ảnh chụp" tiến độ theo yêu cầu của nhóm.
6. Lệnh tắt: `/start` (bước 1), `/handoff` (bước 3), `/elicit` (thu thập & làm rõ yêu cầu cho một UC bằng 5W+1H, ghi vào `analysis/uc/uc-specs.md`). Định nghĩa trong `.claude/skills/` `/orchestrate đợt <n>` (mặc định làm trong một phiên, không dùng subagent; thêm "dùng agent" để giao cho bốn agent trong `.claude/agents/`, ADR-008).

## Quy ước

- **Ngôn ngữ**: tài liệu viết bằng tiếng Việt; code, tên biến, tên bảng, commit message bằng tiếng Anh.
- **Module nghiệp vụ** (dùng cho UC, thiết kế và package code): `account`, `supplier`, `contract`, `menu`, `order`, `payment`, `report`.
- **Diagram**: mỗi sơ đồ = ảnh + file `.md` cùng tên mô tả bằng chữ. Activity và Use Case vẽ bằng Visual Paradigm (ADR-005), Sequence, Class, ERD, kiến trúc do Claude soạn mô tả và thành viên vẽ (ADR-002). Quy tắc chi tiết, lệnh sinh và chèn ảnh: **bắt buộc đọc** `docs/quy-uoc-tai-lieu.md` mục 1 trước khi vẽ. Quy ước mô hình: mọi UC của người dùng đã đăng nhập «include» UC-03 Đăng nhập (trừ UC-01, 02, 12, 34).
- **Định dạng tài liệu làm việc**: Markdown. Chỉ xuất `.docx`/`.pdf` khi nộp báo cáo (đặt trong `analysis/report/`).
- **Mã truy vết** (ghi trong tài liệu, thiết kế, code và test để grep được):
  - Use case: `UC-01`, `UC-02`… · Yêu cầu chức năng: `FR-01.1` · Phi chức năng: `NFR-01`
  - Thiết kế: `DS-01` · Quyết định: `ADR-001` · Câu hỏi nghiệp vụ còn mở: `Q-01`
- **Phát triển code** (bắt buộc, 19/11/2026): theo `docs/dev-guides/quy-tac-phat-trien.md` (nguyên tắc chung, 11 nhóm quy tắc backend Java Spring Boot, giao diện: thiết kế trong `design/ui/` được xác nhận trước khi code, kiểm thử toàn hệ thống bảy loại). Bước kiểm tra nào không chạy được thì nói rõ, không coi là đã đạt.
- **Git**: mỗi người làm trên branch riêng (`<tên>/<UC-xx>-mo-ta-ngan`), merge vào `main` qua pull request. Luôn `git pull` trước khi bắt đầu phiên.

## Văn phong và định dạng tài liệu

Áp dụng cho mọi tài liệu của dự án: Markdown trong `analysis/`, `design/`, `docs/` và bản `.docx`/`.pdf` nộp trong `analysis/report/`.

- **Văn phong**: trang trọng, chuyên nghiệp. Viết câu đầy đủ, không dùng văn nói, tiếng lóng hay từ cảm thán. Dùng thuật ngữ thống nhất theo mục *Thuật ngữ cốt lõi* và `analysis/glossary.md`.
- **Không dùng icon hay emoji**, kể cả ký hiệu trạng thái như dấu tích, ngôi sao hay chấm tròn màu. Thay bằng chữ, ví dụ "Đã chốt", "Đang làm", "Chưa bắt đầu".
- **Quy tắc viết chung** (bắt buộc): `analysis/uc/writing-rules.md` mục 2 (WR-01 đến WR-50: không mũi tên, không gạch ngang nối ý, không `&`, hạn chế in đậm, không bịa thông tin…), mục 3 (KT-01 đến KT-07: tự kiểm tra trước khi xuất) và mục 4 (WR-51 đến WR-53: báo cáo nộp không chứa mã nội bộ như `BR-xx.n`, `Q-xx`, `UC-xx`; đi thẳng vào nội dung; hạn chế viết tắt, từ viết tắt như NCC phải chú thích ở lần dùng đầu và có trong Danh mục chữ viết tắt). Tài liệu viết trước 14/11/2026 sửa dần khi chỉnh tới.
- **Định dạng trình bày** khi xuất `.docx`/`.pdf`: theo file chuẩn `analysis/report/DacTaHeThong - Nhom 14.docx` (Times New Roman, A4); thông số chi tiết ở `docs/quy-uoc-tai-lieu.md` mục 2.

## Khung đặc tả Use Case

Theo mẫu `analysis/references/Mẫu Phân Tích Đặc Tả UseCase.docx`; thứ tự và tên mục (Tiêu đề, Quy trình, Quy tắc nghiệp vụ, Đặc tả use case, Các trạng thái) ở `docs/quy-uoc-tai-lieu.md` mục 3, bản chép sẵn `analysis/uc/_template.md` (sửa khung thì sửa cả hai nơi). **Bắt buộc đọc** `analysis/uc/writing-rules.md` trước khi viết hay sửa đặc tả.

## graphify

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

Rules:
- When graphify-out/graph.json exists, run `graphify query "<question>"` before your first grep, search or source-file read for a codebase question, and put this rule in every subagent prompt that explores code. Read raw files only for lines the graph or an earlier read already located. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. When the answer is under a Markdown heading, `graphify section "<heading>"` prints that section's text, so the .md need not be opened. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).
- A committed graphify-out/graph.json is rewritten whole on every build, so a large diff to it in a pull request is expected. Do not flag it as churn or suggest skipping the graph rebuild or its hooks.
