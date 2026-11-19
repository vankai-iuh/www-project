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

Bộ hẹn giờ là actor hệ thống (chốt đơn, chuyển trạng thái bảng giá và hợp đồng, tạo bảng kê). Vai trò giai đoạn 2: Trưởng bộ phận, nhân viên NCC có phân quyền (Bếp, Giao hàng), nhân viên quầy phát suất.

### Thuật ngữ cốt lõi (dùng thống nhất trong mọi tài liệu và code)

- **Ngân hàng món ăn**: danh mục món của NCC, mỗi món có mã (vd `M01`) và thuộc một hoặc nhiều **nhóm món**. Danh mục nguyên liệu và **định lượng** của món thuộc giai đoạn 2 (Q-42).
- **Nhóm món**: danh mục phân loại món do NCC quản lý (vd Món mặn, Món chay, Cơm, Canh, Xào, Tráng miệng), dùng để lọc món khi điền thực đơn tuần (Q-58). **Loại món** là vai trò của một nhóm món trong phần: **Món chính** hoặc **Món phụ**; loại món không quyết định việc chọn món, chỉ dùng để hiển thị, ghi dòng đơn theo món chính và ẩn phần khi không còn món chính (Q-74). Thuật ngữ theo mô hình tham khảo CaterSoft.
- **Ca ăn**: sáng/trưa/chiều/tối…, có giờ mở–đóng đặt món (khóa = chốt số lượng).
- **Thực đơn phục vụ**: một gói suất ăn trong ca, có giá/phần (vd Suất thường 35.000đ).
- **Cơ cấu suất** = các **Cơ cấu phần** (vd Phần mặn, Phần chay) → mỗi phần gồm các **yêu cầu nhóm món** (nhóm món + loại Món chính/Món phụ + số lượng chọn; đúng một nhóm Món chính mỗi phần) → mỗi yêu cầu gồm các **Cơ cấu món**. Cơ cấu món là mục trong **danh mục cơ cấu món** của NCC (vd "Món mặn 1"), thuộc đúng một nhóm món; mỗi cơ cấu món trong phần = 1 dòng trên thực đơn tuần, chỉ nhận món thuộc nhóm món đó (Q-58). Khai **một lần trong gói suất** (Q-53), thực đơn phục vụ chỉ dùng lại. **Số lượng chọn** n có ở mọi nhóm món, cả Món chính lẫn Món phụ, mặc định 1, với 1 ≤ n ≤ số cơ cấu món của nhóm: nhỏ hơn thì nhân viên chọn từ 1 tới n món (bắt buộc ít nhất 1), bằng thì cả nhóm đi kèm (Q-11, Q-74). Mỗi dòng nhận diện bằng cặp (mã gói, cơ cấu món), dùng khi tự cập nhật cơ cấu (Q-53) và chép thực đơn (Q-38, giai đoạn 2).
- **Thực đơn tuần**: khởi tạo bằng cách chép khung cấu trúc ca/cơ cấu sang tuần mới, sau đó điền món vào từng dòng (cơ cấu món).
- **Bảng giá (có phiên bản)**: tính theo **gói suất** = cơ cấu suất + đơn giá (Q-06, Q-21, Q-53); đổi cơ cấu = phiên bản mới. Giá gắn với cơ cấu, không gắn với món; ngày có cấu trúc khác dùng gói khác. Chỉ có hiệu lực khi Doanh nghiệp xác nhận; áp theo ngày phục vụ (Q-18); đơn đã chốt giữ giá cũ.
- **Hợp đồng**: chứa **địa chỉ giao hàng** (mặc định địa chỉ công ty, sửa được) và **chu kỳ thanh toán Ngày/Tuần/Tháng/Quý** (Q-16, Q-24); thay đổi khi đang hiệu lực đi qua phụ lục (giai đoạn 2; giai đoạn 1 lập hợp đồng mới). Chỉ chuyển sang *Hiệu lực* khi Doanh nghiệp xác nhận trên hệ thống (kèm bản scan nếu có). Khung (ca, thực đơn phục vụ) và thực đơn tuần thiết lập được từ khi Doanh nghiệp xác nhận hợp đồng (*Chờ hiệu lực*, *Hiệu lực*, *Sắp chấm dứt*); đặt món và đơn hàng chỉ phát sinh cho ngày phục vụ nằm trong thời hạn hợp đồng (Q-09, sửa bởi Q-67). Một doanh nghiệp có thể hợp tác nhiều NCC; với mỗi cặp DN–NCC, thời hạn các hợp đồng chưa kết thúc không giao nhau, nên được lập hợp đồng kế tiếp khi hợp đồng cũ còn hiệu lực (Q-10, Q-67); dữ liệu giao dịch tách theo hợp đồng.

### Ngoài phạm vi giai đoạn 1

- **Giai đoạn 2** (ADR-006): 16 UC (UC-05, 07, 08, 09, 10, 15, 20, 23, 24, 30, 31, 33, 35, 36, 39, 40) và các phần phụ: sao chép (chép thực đơn tuần, nhân bản gói suất, mẫu hợp đồng riêng), import Excel nhân viên, đặt nhiều ngày một lần, khoản điều chỉnh bảng kê, danh mục nguyên liệu và định lượng của món, nhiều bếp của một NCC, chép khung từ hợp đồng cũ, khóa doanh nghiệp đang có hợp đồng, thanh toán bằng mã VietQR tự động ghi nhận qua webhook (Q-86). Báo cáo chỉ liệt kê ở Hướng phát triển; nội dung nghiệp vụ lưu ở `analysis/scenario-phase2.md`.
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
6. Lệnh tắt: `/start` (bước 1), `/handoff` (bước 3), `/elicit` (thu thập & làm rõ yêu cầu cho một UC bằng 5W+1H, ghi vào `analysis/uc/uc-specs.md`). Định nghĩa trong `.claude/skills/` `/orchestrate UC-xx` (điều phối bốn agent trong `.claude/agents/`: backend-developer, frontend-developer, qa-reviewer, security-reviewer).

## Quy ước

- **Ngôn ngữ**: tài liệu viết bằng tiếng Việt; code, tên biến, tên bảng, commit message bằng tiếng Anh.
- **Module nghiệp vụ** (dùng cho UC, thiết kế và package code): `account`, `supplier`, `contract`, `menu`, `order`, `payment`, `report`.
- **Diagram**: mỗi sơ đồ = ảnh + file `.md` cùng tên mô tả bằng chữ.
  - **Activity** (ADR-005, cập nhật 15/11/2026): **Claude vẽ** trong **Visual Paradigm** bằng `python3 design/activity/tools/gen_vp_activity.py [UC-xx]` (đọc bảng truy vết, sinh XML, nhập vào VP và xuất ảnh qua dòng lệnh của VP), theo ký hiệu UML của VP. **Bắt buộc đọc `design/activity/drawing-rules.md` và ảnh mẫu `analysis/references/Activity Diagram - Them Sach.png` trước khi vẽ.** Mỗi sơ đồ có file `design/activity/UC-xx-*.md` với bảng truy vết: mọi phần tử ghi nguồn trong đặc tả (bước, ngoại lệ); ảnh `.png` đặt cạnh, file `.vpp` trong `design/vp/`. Chỉ vẽ khi UC đã có đặc tả; vẽ hàng loạt sau khi sơ đồ thí điểm UC-13 được duyệt làm mẫu chuẩn. Chèn 26 ảnh vào báo cáo mục 3.4 (chia theo tác nhân): `python3 analysis/report/tools/insert_activity_diagrams.py "analysis/report/DacTaHeThong - Nhom 14.docx"`.
  - **Use Case tổng quát** (ADR-005, cập nhật 15/11/2026): **thành viên vẽ bằng Visual Paradigm**. Ảnh dùng cho báo cáo: `analysis/use-case-diagrams/UC-00-tong-quat-vp.png` (chèn vào mục 3.3.1 bằng `python3 analysis/report/tools/insert_uc_diagram.py "analysis/report/DacTaHeThong - Nhom 14.docx"`), file `.vpp` trong `design/vp/`. Chênh lệch giữa sơ đồ và đặc tả ghi ở `analysis/use-case-diagram.md` mục 6. Quy ước mô hình giữ nguyên: mọi UC của người dùng đã đăng nhập «include» **UC-03 Đăng nhập** (trừ UC-01, 02, 12, 34). Bản sinh bằng `gen_uc_overview.py` (`UC-00-tong-quat.*`) chỉ còn để tham khảo, ngừng cập nhật.
  - **Sơ đồ Use Case**: trước khi viết hay sửa, **bắt buộc đọc** `analysis/references/Common-mistakes-draw-UseCase-diagrams.md` và rà ảnh theo đó (tên UC là cụm động từ; actor là vai trò, nằm ngoài boundary; không lấy nút bấm/CRUD nhỏ làm UC; chiều mũi tên «include» base → included, «extend» extending → base; không association giữa hai UC; có boundary đặt tên; không dồn mọi thứ vào một bản vẽ).
  - **Sequence, Class, ERD, kiến trúc** (ADR-002): vẽ bằng **Visual Paradigm**. File `.vpp` trong `design/vp/` tách theo module (không merge được, báo nhóm trước khi sửa `common.vpp`). **Claude soạn mô tả** (dùng tên phần tử VP, đủ chi tiết để vẽ không cần đoán), **thành viên vẽ** trong VP theo mô tả đó.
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
- **Định dạng trình bày** khi xuất `.docx`/`.pdf` (Markdown không định dạng được phông chữ). **File chuẩn: `analysis/report/DacTaHeThong - Nhom 14.docx`** (báo cáo chính). Mọi report khác dùng đúng định dạng của file này; khi có chỗ chưa rõ thì mở file chuẩn ra đối chiếu. Các thông số của file chuẩn:
  - Trang: A4. Lề trên 2.5 cm, dưới 2.5 cm, trái 3 cm, phải 2 cm. Header/footer cách mép 1.5 cm.
  - Phông chữ: chỉ dùng **Times New Roman** cho toàn bộ văn bản.
  - Đoạn văn (style Normal): cỡ **13**, căn đều hai bên; First line **1.2 cm**; Spacing before **6 pt**; after **0 pt**; Line spacing **Multiple 1.3**.
  - Đề mục: Heading 1 cỡ **14** in đậm, before 24 pt, dạng "CHƯƠNG 1: TÊN CHƯƠNG" (chữ in hoa). Heading 2 và Heading 3 cỡ 13 in đậm, before 10 pt, dạng "1.1. Tên mục" và "1.1.1. Tên mục". Đề mục thụt dòng đầu 1.2 cm như đoạn văn.
  - Danh sách (style List Paragraph): đánh số "1." hoặc gạch đầu dòng, treo 0.635 cm, không thụt dòng đầu; các mục liên tiếp không có khoảng cách (contextual spacing).
  - Bảng (Table Grid): viền đơn màu đen. Chữ trong ô cỡ 13, không thụt dòng đầu, before 6 pt, Multiple 1.3 (style No Spacing). Dòng tiêu đề nhóm tô xám `B7B7B7`. Nới cột khi chữ cỡ 13 bị ngắt giữa từ.
  - Không có header. Footer chỉ có số trang, căn giữa, cỡ 13.
  - Trang bìa: mẫu bìa trường (Bộ Công Thương, trường, khoa, logo, tên báo cáo, môn, đề tài, giảng viên, lớp, bảng thành viên STT / Họ và tên / MSSV, địa điểm và ngày). Chữ trên bìa cỡ 13 in đậm.

## Khung đặc tả Use Case

Theo mẫu `analysis/references/Mẫu Phân Tích Đặc Tả UseCase.docx` (ví dụ trong mẫu: "Quản lý doanh thu và báo cáo đặt phòng"). Mọi đặc tả UC, cả file `analysis/uc/uc-specs.md` lẫn báo cáo mục 3.3.2, viết **đúng thứ tự và tên mục** sau. Bản chép sẵn: `analysis/uc/_template.md`. Sửa khung thì sửa cả hai nơi.

1. **Tiêu đề**: `UC-xx <Tên use case>`, tên là cụm động từ. Trong báo cáo: mục đánh số dưới tác nhân ở 3.3.2, chỉ ghi tên, không mã (WR-51).
2. **Quy trình \<tên nghiệp vụ\>**: các bước `B1: …`, `B2: …` ở mức nghiệp vụ, gồm cả việc người dùng làm lẫn việc hệ thống làm.
3. **Quy tắc nghiệp vụ**: gạch đầu dòng, mỗi ý một quy tắc, dạng `BR-xx.n: <quy tắc>. Giúp <lý do>` (lý do nếu cần; ghi nguồn `Q-xx` nếu có). Báo cáo nộp bỏ mã `BR-xx.n`, `Q-xx`, `UC-xx` (WR-51).
4. **Đặc tả use case:** một bảng 2 cột:

| Use case: UC-xx \<Tên use case\> | |
|---|---|
| Mô tả: | Chức năng "\<Tên\>" cho phép \<actor\> \<làm gì\>… |
| Actor: | \<vai trò trong `analysis/actors.md`\> |
| Tiền điều kiện: | \<mỗi điều kiện một dòng\> |
| Hậu điều kiện: | \<kết quả khi thành công\> |
| **Luồng sự kiện chính (Basic flows)** | |
| **\<Actor\>** | **Hệ thống** |
| 1. \<Actor\> chọn "…" | 2. Hệ thống … |
| 3. \<Actor\> … | 4. Hệ thống … |
| | 5. Hệ thống … |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **\<Actor\>** | **Hệ thống** |
| 3a.1 \<Actor\> … | 3a.2 Hệ thống …, quay lại bước 4. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 4.1 Nếu \<điều kiện\>. Hệ thống thông báo: "…" và kết thúc use case. |

5. **Các trạng thái:** bảng `Trạng thái | Ý nghĩa`. Mã tiếng Anh viết hoa, dùng đúng mã trong `analysis/scenario.md`. Bỏ mục này nếu UC không đổi trạng thái đối tượng nào.

Quy tắc viết (đánh số luồng, thay thế/ngoại lệ, câu thông báo, câu tiền điều kiện, phần Bổ sung và các quy tắc bổ sung `WR-xx`): **bắt buộc đọc** `analysis/uc/writing-rules.md` trước khi viết hay sửa đặc tả.

## graphify

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

Rules:
- When graphify-out/graph.json exists, run `graphify query "<question>"` before your first grep, search or source-file read for a codebase question, and put this rule in every subagent prompt that explores code. Read raw files only for lines the graph or an earlier read already located. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. When the answer is under a Markdown heading, `graphify section "<heading>"` prints that section's text, so the .md need not be opened. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).
- A committed graphify-out/graph.json is rewritten whole on every build, so a large diff to it in a pull request is expected. Do not flag it as churn or suggest skipping the graph rebuild or its hooks.
