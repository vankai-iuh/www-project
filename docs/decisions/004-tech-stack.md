# ADR-004: Tech stack

- **Ngày**: 2026-11-10 (đề xuất phương án A); 2026-11-19 (chốt phương án C: backend Spring Boot, frontend React với shadcn/ui; cơ sở dữ liệu PostgreSQL; xác thực bằng JWT)
- **Người quyết định**: Nhóm 14
- **Trạng thái**: **Đã chốt** framework, cơ sở dữ liệu, cách xác thực, môi trường chạy và tên bảng `meal_order` (19/11/2026). Không còn câu hỏi mở.

## Bối cảnh

- Môn **Lập trình WWW Java**: ứng dụng web viết bằng Java.
- Kiến trúc **Multi-tenant SaaS** (ADR-001): mọi dữ liệu nghiệp vụ gắn tenant, mọi truy vấn lọc tenant (NFR-01, NFR-10).
- Phạm vi giai đoạn 1 (ADR-006): 26 UC trong tổng số 41 UC. Import Excel, báo cáo, đặt hộ và phát suất bằng mã QR thuộc giai đoạn 2, nên giai đoạn 1 không cần thư viện Excel hay QR.
- Nghiệp vụ giai đoạn 1 cần:
  - tác vụ theo giờ chạy đúng, idempotent, chạy bù (mở ca, chốt đơn, chuyển ngày lúc 00:00; NFR-06);
  - khóa đặt món theo giờ server và khóa dòng (NFR-07), khóa lạc quan khi chuyển trạng thái (NFR-14);
  - xuất PDF hợp đồng và gửi email kèm file (UC-18);
  - tải lên file PDF tối đa 5 MB (giấy phép, bản scan hợp đồng, chứng từ);
  - gửi email qua hàng đợi thông báo, thử lại tối đa 5 lần (NFR-13);
  - thu hồi phiên ngay khi khóa doanh nghiệp hoặc vô hiệu hóa tài khoản (BR-42.4, Q-64), hết phiên sau 30 phút không thao tác (NFR-01).
- Thiết kế đã có: Class Diagram 41 class (DS-04) và ERD 41 bảng (`design/database/schema.sql`, DS-02), hiện sinh DDL cho MySQL 8 và cần chuyển sang PostgreSQL (mục Hệ quả).
- Hướng mở rộng: tính năng AI sau giai đoạn 1 cần tìm kiếm theo vector (ví dụ gợi ý món, tìm nhà cung cấp theo mô tả), nên nhóm chọn PostgreSQL để dùng được extension pgvector trong cùng cơ sở dữ liệu.

## Quyết định

Hệ thống chia hai phần: **backend Spring Boot cung cấp REST API** và **frontend React dùng bộ component shadcn/ui** (phương án C). Cơ sở dữ liệu là **PostgreSQL**; người dùng xác thực bằng **JWT**. Phiên bản thư viện không ghi trong ADR: dùng bản ổn định mới nhất lúc khởi tạo project, rồi ghi cố định trong `pom.xml` và `package.json`.

### Backend: Java 21, Spring Boot 4.1, Maven

| Thư viện | Dùng cho | Lý do |
|---|---|---|
| `spring-boot-starter-web` | REST API (Spring MVC, Jackson) | Frontend React gọi API dạng JSON | Spring Boot 4 đổi tên thành `spring-boot-starter-webmvc`; tương tự `spring-boot-starter-security-oauth2-resource-server`, `spring-boot-starter-flyway` (xem `docs/dev-guides/thu-vien.md`).
| `spring-boot-starter-validation` | Kiểm tra dữ liệu vào (`@NotBlank`, `@Size`…) | Kiểm tra ở biên tin cậy; các ngoại lệ "Vui lòng nhập…" trong `analysis/uc/uc-specs.md` |
| `spring-boot-starter-security` | Phân quyền theo loại tài khoản, băm mật khẩu BCrypt | NFR-01; bốn loại tài khoản (cột `account_type` của `user_account`) |
| `spring-boot-starter-oauth2-resource-server` | Ký và kiểm tra JWT (thư viện Nimbus đi kèm, `NimbusJwtEncoder`, `NimbusJwtDecoder`) | Cách dùng JWT có sẵn của Spring Security; không cần thêm thư viện JWT riêng. Cách cấp và thu hồi token ở mục "Xác thực bằng JWT" |
| `spring-boot-starter-data-jpa` | ORM (Hibernate) | Ánh xạ các class của DS-04; `@Version` cho khóa lạc quan (NFR-14); `@Lock(PESSIMISTIC_WRITE)` cho `SELECT … FOR UPDATE` (NFR-07) |
| `org.postgresql:postgresql` | Driver PostgreSQL | Cơ sở dữ liệu đã chốt |
| `flyway-core`, `flyway-database-postgresql` | Migration cơ sở dữ liệu | Script đầu tiên lấy từ `design/database/schema.sql` (bản PostgreSQL); mọi thay đổi bảng đi qua file migration để năm thành viên dùng chung một cấu trúc. Bật pgvector sau này chỉ là một migration `CREATE EXTENSION vector` |
| `spring-boot-starter-mail` | Gửi email SMTP | Bảng sự kiện thông báo (Q-71); tác vụ đọc `notification_outbox` và thử lại tối đa 5 lần (NFR-13) |
| `spring-boot-starter-thymeleaf` | Chỉ làm mẫu email và mẫu HTML của hợp đồng, không làm giao diện | Email và PDF cần HTML có biến |
| `openhtmltopdf-pdfbox` | Chuyển HTML hợp đồng thành PDF | UC-18: gửi email kèm file PDF hợp đồng |
| `springdoc-openapi-starter-webmvc-ui` | Tự sinh đặc tả OpenAPI và trang Swagger UI | Frontend sinh kiểu TypeScript từ đặc tả này; danh sách endpoint của DS-03 lấy từ đây |
| `lombok` | Bớt getter, setter, constructor của entity | Giảm code lặp ở 41 entity. DTO viết bằng `record` của Java; chuyển entity sang DTO bằng phương thức tĩnh `from(entity)` viết tay. Không trả entity ra API, để tránh lộ dữ liệu của tenant khác và lặp vô hạn ở quan hệ hai chiều |
| `spring-boot-starter-actuator` | Endpoint `/actuator/health` | Kiểm tra ứng dụng còn chạy khi demo |
| `spring-boot-starter-test`, `spring-security-test` | Kiểm thử đơn vị và tích hợp trên PostgreSQL thật (cơ sở dữ liệu kiểm thử riêng trên máy, profile `test`) | Ràng buộc duy nhất có điều kiện và khóa dòng (NFR-07) chỉ kiểm được trên cơ sở dữ liệu thật; bộ kiểm thử chéo tenant (NFR-10); kiểm tra thu hồi token khi khóa doanh nghiệp (BR-42.4). Khi có Docker thì thêm Testcontainers (`postgresql`) để mỗi lần chạy kiểm thử có cơ sở dữ liệu sạch |

Dùng sẵn trong Spring, không thêm thư viện:

- Tác vụ theo giờ: `@Scheduled` kèm bảng nhật ký lần chạy (NFR-06). Không dùng ShedLock hay Quartz vì ứng dụng chạy một tiến trình.
- Tải file: multipart của Spring MVC. File lưu trên ổ đĩa, trong thư mục cấu hình được; cơ sở dữ liệu chỉ lưu đường dẫn.
- Lọc tenant: ở tầng service theo `company_id` hoặc `supplier_id` của người đăng nhập, kèm kiểm tra quyền sở hữu khi truy cập bằng ID trên URL (NFR-10). Không dùng `@TenantId` của Hibernate, vì các bảng `contract`, `order`, `price_list_version` thuộc cả doanh nghiệp lẫn nhà cung cấp, trong khi `@TenantId` chỉ gắn một tenant cho mỗi phiên.

Chưa thêm (khi làm tính năng AI): module `hibernate-vector` để ánh xạ cột kiểu `vector` của pgvector, hoặc Spring AI. Giai đoạn 1 không có tính năng nào cần. Cập nhật 30/11/2026: tìm kiếm nhà cung cấp theo ngữ nghĩa dùng Spring AI, Ollama và Qdrant thay cho pgvector, xem ADR-009.

### Xác thực bằng JWT

JWT là token không lưu ở server, nên tự nó không đáp ứng được hai yêu cầu: thu hồi ngay khi khóa doanh nghiệp hoặc vô hiệu hóa tài khoản (BR-42.4, Q-64), và hết phiên sau 30 phút không thao tác (NFR-01). Cách làm để đáp ứng cả hai, không thêm thư viện:

| Thành phần | Cách làm | Đáp ứng |
|---|---|---|
| Access token | JWT ký bằng khóa bí mật của server (HS256), hạn ngắn 15 phút, chứa id tài khoản và `account_type`. Frontend giữ trong bộ nhớ, gửi trong header `Authorization: Bearer`, không lưu vào `localStorage` | Giảm thiệt hại khi lộ token; không lưu ở nơi mã độc trên trang đọc được |
| Refresh token | Chuỗi ngẫu nhiên, gửi trong cookie HttpOnly, `SameSite=Strict`, chỉ áp cho đường dẫn `/api/account/auth` (làm mới token và đăng xuất). Server lưu bản băm trong bảng `refresh_token` (tài khoản, hạn, thời điểm dùng gần nhất, đã thu hồi chưa). Mỗi lần làm mới thì cấp refresh token mới và thu hồi cái cũ | Không bị CSRF vì cookie chỉ gửi tới nhóm đường dẫn xác thực và không gửi từ trang khác. Đăng xuất (UC-03) nhận được cookie nên thu hồi đúng refresh token |
| Hết phiên sau 30 phút không thao tác | Refresh token bị từ chối nếu lần dùng gần nhất đã quá 30 phút | NFR-01 |
| Làm mới token đồng thời | Refresh token xoay vòng nên hai yêu cầu làm mới cùng lúc với cùng một token thì yêu cầu sau bị từ chối và người dùng bị đăng xuất. Frontend chỉ chạy **một** yêu cầu làm mới tại một thời điểm: trong một tab, các yêu cầu gặp 401 chờ chung một Promise làm mới; giữa các tab, bọc lệnh làm mới bằng Web Locks API của trình duyệt (`navigator.locks.request`), tab chờ sau gửi cookie mới nhất. Không thêm thư viện, server không cần ngoại lệ | Trang gọi nhiều API cùng lúc, mở nhiều tab vẫn giữ phiên |
| Thu hồi ngay | Mỗi yêu cầu, sau khi kiểm chữ ký JWT, server đọc trạng thái tài khoản và tổ chức theo khóa chính (một truy vấn). Tài khoản `DISABLED` hoặc doanh nghiệp `DISABLED` thì trả 401. Khi khóa doanh nghiệp, server thu hồi mọi refresh token của các tài khoản thuộc doanh nghiệp | BR-42.4, Q-64; đăng xuất (UC-03) thu hồi refresh token hiện tại |

Bảng `refresh_token` là bảng kỹ thuật, chỉ có trên ERD, không vẽ trên Class Diagram (câu hỏi 8 của `design/class/drawing-rules.md`).

Package theo module nghiệp vụ: `account`, `supplier`, `contract`, `menu`, `order`, `payment`, `report`.

### Frontend: React, TypeScript, shadcn/ui

| Thư viện | Dùng cho | Lý do |
|---|---|---|
| `vite`, `react`, `react-dom`, `typescript` | Khung dự án và build | Cách khởi tạo được shadcn/ui hướng dẫn; build nhanh, ít cấu hình |
| `tailwindcss` | CSS tiện ích | shadcn/ui viết bằng Tailwind |
| shadcn/ui (thêm component bằng CLI `shadcn`), kèm `@radix-ui/*`, `class-variance-authority`, `clsx`, `tailwind-merge` | Bộ component: Button, Dialog, Table, Form, Select, Calendar, Tabs… | Component được chép vào `src/components/ui` nên sửa được theo yêu cầu; Radix lo khả năng truy cập bằng bàn phím và trình đọc màn hình |
| `@phosphor-icons/react` | Biểu tượng trong giao diện | Bộ Phosphor (phosphoricons.com), shadcn/ui hỗ trợ qua `"iconLibrary": "phosphor"`. Thay `lucide-react` ngày 19/11/2026 theo yêu cầu của Mai Văn Khai (`design/ui/he-thong-giao-dien.md` mục 3a). Quy tắc không dùng icon chỉ áp dụng cho tài liệu |
| `react-router` | Định tuyến, chia trang theo vai trò | Năm tác nhân, mỗi tác nhân một nhóm trang; chặn trang khi chưa đăng nhập |
| `@tanstack/react-query` | Gọi API, cache, tải lại, trạng thái chờ và lỗi | Phần lớn dữ liệu nằm ở server; khi gặp lỗi 409 do xung đột phiên bản (NFR-14) thì tải lại dữ liệu và báo người dùng |
| `openapi-typescript`, `openapi-fetch` | Sinh kiểu TypeScript từ OpenAPI của backend và gọi API có kiểu | Đổi DTO ở backend thì frontend báo lỗi lúc build, không đợi tới lúc chạy. Middleware của `openapi-fetch` gắn access token vào mỗi yêu cầu, gặp 401 thì chờ lượt làm mới chung (mục "Làm mới token đồng thời") rồi gửi lại một lần |
| `react-hook-form`, `zod`, `@hookform/resolvers` | Biểu mẫu và kiểm tra dữ liệu phía client | Component Form của shadcn/ui dựng trên ba thư viện này; hệ thống có nhiều biểu mẫu dài (hợp đồng, gói suất, bảng giá) |
| `@tanstack/react-table` | Bảng dữ liệu có sắp xếp, lọc, phân trang | Component Data Table của shadcn/ui dựng trên thư viện này (danh sách nhà cung cấp, đơn hàng, bảng kê) |
| `react-day-picker`, `date-fns` | Chọn ngày, định dạng ngày giờ | Component Calendar và Date Picker của shadcn/ui dùng hai thư viện này (ngày phục vụ, thời hạn hợp đồng) |
| `sonner` | Thông báo ngắn | Component Sonner của shadcn/ui; hiển thị câu thông báo của hệ thống trong đặc tả |
| `vitest`, `@testing-library/react`, `@testing-library/user-event`, `jsdom` | Kiểm thử component và logic | Chạy chung cấu hình với Vite |
| `@playwright/test` (Chromium) | Kiểm thử End-to-End theo luồng người dùng và kiểm thử Responsive ở hai cỡ màn hình (375 x 812, 1280 x 800) | Một công cụ cho cả hai loại kiểm thử của quy tắc phát triển mục 4; tự khởi động backend và Vite khi chạy. Thêm ngày 19/11/2026 theo quyết định của Mai Văn Khai |
| `eslint`, `eslint-plugin-import` | Kiểm tra cách viết code, thống nhất giữa các thành viên; chặn import chéo giữa các feature | Mẫu `react-ts` lúc tạo repo mã nguồn sinh ESLint; quy tắc `import/no-restricted-paths` của cấu trúc frontend (ADR-007) cần `eslint-plugin-import`. Thay `oxlint` ghi trước đây (cập nhật 19/11/2026) |

Dùng sẵn, không thêm thư viện:

- Định dạng tiền: `Intl.NumberFormat('vi-VN')`.
- Không dùng thư viện đa ngôn ngữ vì giao diện chỉ có tiếng Việt.
- Không dùng Redux hay Zustand: dữ liệu từ server do TanStack Query giữ; access token và thông tin người đăng nhập đặt trong một React context.
- Không dùng thư viện giải mã JWT: frontend lấy thông tin người dùng từ API `/api/account/me`, không tự đọc nội dung token.
- Xem PDF hợp đồng bằng link tải hoặc thẻ `<iframe>`.

Thư mục `src/features/` chia theo cùng bảy module nghiệp vụ của backend.

### Cách hai phần chạy cùng nhau

- Khi phát triển: Vite chuyển tiếp các yêu cầu `/api` sang `localhost:8080`. Hai phần dùng chung origin nên cookie refresh token hoạt động mà không cần cấu hình CORS. API dùng header `Authorization` nên không cần token CSRF; riêng đường dẫn làm mới token dựa vào cookie `SameSite=Strict`.
- Môi trường chạy (chốt 19/11/2026): trước mắt chạy bằng các dịch vụ cài trực tiếp trên máy, chưa dùng Docker:
  - PostgreSQL cài cục bộ, mỗi thành viên tạo hai cơ sở dữ liệu (chạy ứng dụng và kiểm thử). Cài thêm extension pgvector khi làm tính năng AI.
  - Mailpit cài cục bộ làm máy chủ SMTP thử nghiệm, xem email gửi đi qua trình duyệt.
  - Backend chạy bằng `mvn spring-boot:run`, frontend bằng `npm run dev`. Thông tin kết nối đặt trong `application-local.yml` hoặc biến môi trường, không commit mật khẩu.
- Khi demo: build frontend rồi chép vào thư mục `static/` của backend, chạy một file jar. Không cần web server riêng.
- Docker làm sau: đóng gói ứng dụng, Docker Compose (image `pgvector/pgvector` có sẵn extension, Mailpit), thêm `spring-boot-docker-compose` và Testcontainers.
- Thư mục: `development/backend/` và `development/frontend/`; từ 19/11/2026 là `backend/`, `frontend/` của repo mã nguồn riêng (ADR-007).

## Phiên bản

Tra ngày 19/11/2026 từ Spring Initializr (start.spring.io), endoflife.date, Maven Central và npm registry. Spring Boot 3.5 đã hết hỗ trợ mã nguồn mở ngày 30/06/2026, nên dùng dòng 4.x.

### Backend

| Thành phần | Phiên bản | Lý do |
|---|---|---|
| Spring Boot | **4.1.2** | Bản ổn định mặc định của Spring Initializr; dòng 4.1 được hỗ trợ tới 31/07/2027. Không chọn 4.0.x (hết hỗ trợ 31/12/2026) hay 4.2.0-RC2 (chưa phát hành chính thức) |
| Java | **21** (LTS) | Đã cài sẵn; Spring Boot 4.1 hỗ trợ Java 17 tới 27 |
| Build | **Maven**, qua Maven Wrapper (`mvnw`) do Initializr sinh | Không cần cài Maven; cả nhóm dùng cùng một bản Maven |
| springdoc-openapi | **3.x** (mới nhất 3.2.0) | Dòng 3.x dành cho Spring Boot 4; dòng 2.x chỉ cho Spring Boot 3 |
| Lombok | do Spring Boot quản lý | Không ghi phiên bản riêng trong `pom.xml` |
| openhtmltopdf-pdfbox | **1.1.x** (mới nhất 1.1.114) | Spring Boot không quản lý nên ghi phiên bản trong `pom.xml` |
| PostgreSQL | **17** | pgvector hỗ trợ PostgreSQL 17 |

Tạo trên start.spring.io: Maven, Java, Spring Boot 4.1.2, Packaging Jar, Java 21. Dependencies: Spring Web, Validation, Spring Security, OAuth2 Resource Server, Spring Data JPA, PostgreSQL Driver, Flyway Migration, Java Mail Sender, Thymeleaf, Spring Boot Actuator, Lombok. springdoc và openhtmltopdf thêm tay vào `pom.xml`.

Spring Boot 4 tách starter thành nhiều module nhỏ và dùng Jackson 3 (package `tools.jackson`), nên nhiều ví dụ viết cho Spring Boot 3 không còn đúng; khi tra hướng dẫn, ưu tiên tài liệu của Spring Boot 4.

### Frontend

| Thành phần | Phiên bản | Lý do |
|---|---|---|
| Node.js | **24 LTS** | Thỏa yêu cầu của Vite 8 (`^20.19` hoặc `>=22.12`) và React Router 8 (`>=22.22`); ghi `"engines": {"node": ">=22.22"}` trong `package.json` |
| Vite | **8.x** (mới nhất 8.3.8) | Bản ổn định hiện tại |
| React, React DOM | **19.x** (mới nhất 19.3.1) | Mẫu `react-ts` của `create-vite` dùng sẵn |
| TypeScript | theo mẫu `create-vite` lúc tạo (repo mã nguồn hiện `~6.0`) | Giữ bản mẫu tạo ra (cập nhật 19/11/2026) |
| Tailwind CSS | **4.x** (mới nhất 4.3.5), cài qua `@tailwindcss/vite` | shadcn/ui hiện dùng Tailwind 4 |
| shadcn CLI | bản mới nhất lúc chạy (`npx shadcn@latest init`) | Component được chép vào project nên không phụ thuộc phiên bản CLI về sau |
| React Router | **8.x** (mới nhất 8.5.1) | Bản ổn định hiện tại |
| TanStack Query | **5.x** (mới nhất 5.108.0) | Bản ổn định hiện tại |

Tạo: trong `development/` chạy `npm create vite@latest frontend -- --template react-ts`, cài Tailwind theo hướng dẫn Vite của shadcn/ui, rồi `npx shadcn@latest init`. Phiên bản chính xác của thư viện frontend do `package-lock.json` (commit vào repo) khóa cho cả nhóm.

## Các câu hỏi đã chốt

Các câu hỏi của bản đề xuất ngày 10/11/2026, chốt ngày 19/11/2026:

- Môn học không bắt buộc Jakarta EE, nên dùng Spring Boot.
- Giao diện React với shadcn/ui; cơ sở dữ liệu PostgreSQL; xác thực bằng JWT (mục Quyết định).
- Chạy bằng dịch vụ cục bộ, Docker làm sau (mục "Cách hai phần chạy cùng nhau"); bảng `order` đổi tên thành `meal_order` vì trùng từ khóa dành riêng của SQL (EK-09), class vẫn là `Order`, khóa ngoại tới bảng này là `meal_order_id` (`TABLE_NAMES` trong `design/tools/domain_model.py`).

## Phương án đã loại

- **A: Spring Boot render phía server bằng Thymeleaf** (đề xuất ngày 10/11/2026): một codebase, ít cấu hình. Không chọn vì nhóm muốn giao diện React với shadcn/ui. Thymeleaf vẫn dùng cho mẫu email và mẫu PDF.
- **B: Jakarta EE (Servlet, JSP hoặc JSF) trên WildFly hay GlassFish**: môn học không bắt buộc; phải tự cấu hình nhiều hơn (bảo mật, lập lịch, migration).
- **Phiên lưu ở server (`spring-session-jdbc`)** (đề xuất trước khi chốt): thu hồi ngay đơn giản hơn, nhưng nhóm chọn JWT; yêu cầu thu hồi ngay được đáp ứng bằng access token hạn ngắn, refresh token lưu ở server và kiểm trạng thái tài khoản mỗi yêu cầu.
- **MySQL 8** (đề xuất trước khi chốt): ERD đã sinh cho MySQL, nhưng không có extension vector tương đương pgvector; nhóm chọn PostgreSQL để mở rộng tính năng AI.
- **Lưu JWT trong `localStorage`**: mã độc chạy trên trang đọc được token.
- **`@TenantId` của Hibernate**: không lọc đúng bảng thuộc cả hai bên (xem mục Backend).
- **Apache POI, ZXing**: chỉ cần cho import Excel, báo cáo và mã QR, đều thuộc giai đoạn 2.
- **Gradle thay Maven**: Maven phổ biến hơn trong môn học và dễ đọc hơn với người mới.

## Hệ quả

- `design/api.md` (DS-03) là REST API: danh sách endpoint lấy từ OpenAPI do springdoc sinh ra.
- ERD (DS-02) đã chuyển sang PostgreSQL (19/11/2026): `gen_erd.py` sinh DDL PostgreSQL (khóa chính `BIGINT GENERATED BY DEFAULT AS IDENTITY`; thời điểm dùng `TIMESTAMPTZ` để không lệch giữa giờ của JVM và phiên kết nối, còn ngày phục vụ, giờ mở ca giữ `DATE`, `TIME`; `INTEGER`; `NUMERIC(12,0)` cho tiền; chỉ mục cho mọi cột khóa ngoại vì PostgreSQL không tự tạo như MySQL), EK-09 kiểm theo từ khóa của PostgreSQL, thêm bảng kỹ thuật `refresh_token` (`TECH_TABLES` trong `design/tools/domain_model.py`). `schema.sql` đã chạy thử thành công trên PostgreSQL 17.
- Dữ liệu mẫu (migration Flyway): không chèn cột `id`, để PostgreSQL tự cấp. Nếu buộc phải chèn id cố định thì cuối migration chạy `SELECT setval(pg_get_serial_sequence('<bảng>', 'id'), (SELECT max(id) FROM <bảng>));` cho từng bảng; nếu không, bộ đếm vẫn ở 1 và lần tạo mới đầu tiên của ứng dụng bị lỗi trùng khóa chính.
- Phía Java: cột `TIMESTAMPTZ` ánh xạ sang `Instant` hoặc `OffsetDateTime`; cột `DATE`, `TIME` sang `LocalDate`, `LocalTime`.
- MapStruct chưa dùng. Khi số DTO tăng và cần thêm, khai `lombok`, `lombok-mapstruct-binding`, `mapstruct-processor` trong `annotationProcessorPaths` của `pom.xml` theo đúng thứ tự đó, để MapStruct thấy getter do Lombok sinh.
- NFR-07 mục (3): ràng buộc duy nhất cho lượt đặt chưa hủy viết bằng chỉ mục duy nhất có điều kiện của PostgreSQL (`CREATE UNIQUE INDEX … WHERE status <> 'CANCELLED'`) thay cho cột sinh ra; nội dung yêu cầu không đổi.
- `design/architecture.md` (DS-01) mô tả hai phần backend và frontend như trên.
- Cần viết Chương 2 (`analysis/theory.md`) và mục 1.5 b Phạm vi kỹ thuật của báo cáo theo quyết định này.
- `development/README.md` hướng dẫn cài JDK 21, Node.js 24, PostgreSQL 17 và Mailpit trên máy (Maven chạy qua `mvnw`, không cần cài).
- Bước kế tiếp: tạo khung `development/backend/` và `development/frontend/` sau khi chuyển ERD sang PostgreSQL.
