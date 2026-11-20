# Quy tắc phát triển phần mềm

> Áp dụng cho mọi tính năng mới và mọi lần sửa lỗi, trong repo mã nguồn `enterprise-catering-platform` (ADR-007) và dự án tham khảo `development/`. Mục 1, 2, 5, danh sách đầu của mục 3.1 và danh sách đầu của mục 4 do Mai Văn Khai đưa ra ngày 19/11/2026. Mục 3.2 và các đoạn "Áp vào dự án" do Claude bổ sung cùng ngày theo cấu trúc và công cụ hiện có của dự án, chờ Mai Văn Khai duyệt. Bắt buộc với thành viên và với Claude (`CLAUDE.md`, mục Quy ước).

## 1. Nguyên tắc chung

Khi triển khai bất kỳ tính năng mới hoặc sửa lỗi nào:

- Tuân thủ triết lý Ponytail, ưu tiên giải pháp đơn giản nhất nhưng vẫn đảm bảo khả năng bảo trì lâu dài.
- Tận dụng lại các tiện ích (utilities), components, services và cấu trúc trừu tượng đã có trong dự án.
- Tránh tạo thêm dependency, abstraction hoặc code trùng lặp không cần thiết.
- Giữ nguyên kiến trúc và các quy ước hiện có của dự án.
- Không tự ý thay đổi kiến trúc, API contract, database schema hoặc hành vi hiện tại nếu chưa thực sự cần thiết.

Sau khi hoàn thành triển khai:

1. Chạy các bài kiểm thử (tests) có liên quan.
2. Chạy linter để kiểm tra chất lượng code.
3. Chạy TypeScript type-check nếu dự án sử dụng TypeScript.
4. Rà soát lại các thay đổi nhằm phát hiện những phần triển khai phức tạp hoặc không cần thiết.
5. Khắc phục các vấn đề được phát hiện trong quá trình kiểm tra.

Lệnh tương ứng trong dự án: backend `./mvnw test` (hoặc `./mvnw package`); frontend `npx tsc -b`, `npm run lint`, `npx vitest run`, `npm run build`, `npm run e2e` (`development/README.md`).

## 2. Backend Java Spring Boot

Khi viết mới hoặc chỉnh sửa backend sử dụng Java và Spring Boot, cần tuân thủ và kiểm tra các quy tắc sau.

### 2.1. Kiến trúc và tổ chức code

- Tuân thủ kiến trúc hiện tại của dự án (MVC nhiều tầng, mỗi tầng chia thư mục con theo module, ADR-007), phân chia rõ ràng Controller, Service, Repository và các layer liên quan.
- Controller chỉ chịu trách nhiệm tiếp nhận request, validate đầu vào và trả response. Không đặt business logic phức tạp trong Controller.
- Service chịu trách nhiệm xử lý business logic.
- Repository chỉ chịu trách nhiệm truy cập và thao tác dữ liệu.
- Sử dụng DTO để trao đổi dữ liệu giữa API và client, không trả trực tiếp Entity nếu không thực sự cần thiết.
- Tránh tạo interface, abstract class hoặc design pattern khi chưa có nhu cầu thực tế.
- Không tạo thêm layer hoặc class chỉ để chuyển tiếp dữ liệu mà không mang lại giá trị.

### 2.2. Java Coding Standards

- Tuân thủ Java Coding Conventions và các quy ước đặt tên hiện có.
- Ưu tiên sử dụng các tính năng Java phù hợp với phiên bản JDK của dự án (Java 21).
- Khai báo phạm vi truy cập (access modifier) phù hợp, hạn chế `public` không cần thiết.
- Ưu tiên sử dụng constructor injection thay vì field injection.
- Không lạm dụng Optional, Stream, Lambda hoặc các tính năng Java chỉ để làm code ngắn hơn.
- Tránh sử dụng raw types và hạn chế unchecked casts.
- Xử lý null rõ ràng, tránh NullPointerException.
- Không sử dụng magic numbers hoặc magic strings; đưa các giá trị dùng chung vào constants hoặc cấu hình phù hợp.
- Không sử dụng Lombok hoặc annotation bổ sung nếu dự án chưa sử dụng hoặc không thực sự cần thiết. Dự án đã dùng Lombok cho entity, service, controller (ADR-004); DTO dùng `record`.

### 2.3. Spring Boot và Dependency Injection

- Sử dụng đúng các annotation và cơ chế Dependency Injection của Spring.
- Không lạm dụng `@Component`, `@Service`, `@Repository` hoặc `@Autowired`.
- Sử dụng `@ConfigurationProperties` cho các nhóm cấu hình có cấu trúc.
- Không hardcode thông tin môi trường, URL, credentials hoặc secrets trong source code.
- Phân biệt rõ cấu hình giữa các môi trường development, staging và production.
- Kiểm tra vòng đời Bean và tránh circular dependencies.
- Không sử dụng `@Lazy` hoặc các giải pháp workaround để che giấu vấn đề thiết kế dependency.

### 2.4. REST API và Validation

- Thiết kế REST API nhất quán với các endpoint hiện có (`design/api.md`).
- Sử dụng đúng HTTP methods và HTTP status codes.
- Validate dữ liệu đầu vào bằng Jakarta Bean Validation như `@Valid`, `@NotNull`, `@NotBlank`, `@Size` và các annotation phù hợp.
- Không chỉ dựa vào validation ở frontend.
- Chuẩn hóa response và error response theo quy ước hiện tại của dự án (`ProblemDetail`, hướng dẫn 0.3).
- Sử dụng `@RestControllerAdvice` và `@ExceptionHandler` để xử lý exception tập trung khi phù hợp.
- Không trả về stack trace, thông tin nội bộ hoặc dữ liệu nhạy cảm trong API response.
- Kiểm tra các trường hợp request thiếu dữ liệu, dữ liệu không hợp lệ và tài nguyên không tồn tại.

### 2.5. Database và JPA/Hibernate

- Tuân thủ database schema và quy ước hiện tại (DS-02, `design/tools/domain_model.py` là nguồn của cấu trúc bảng).
- Kiểm tra quan hệ Entity, fetch type và cascade type phù hợp.
- Tránh N+1 query problem.
- Không sử dụng `FetchType.EAGER` một cách tùy tiện.
- Chỉ truy vấn những dữ liệu thực sự cần thiết.
- Kiểm tra pagination và sorting đối với API trả về danh sách lớn.
- Sử dụng database migration tool hiện có (Flyway).
- Không tự ý thay đổi hoặc xóa dữ liệu production.
- Kiểm tra index và constraint đối với các truy vấn hoặc nghiệp vụ quan trọng.
- Tránh thực hiện các truy vấn database không cần thiết trong vòng lặp.

### 2.6. Transaction và xử lý đồng thời

- Sử dụng `@Transactional` đúng phạm vi nghiệp vụ.
- Không đặt transaction quá rộng hoặc kéo dài không cần thiết.
- Kiểm tra transaction propagation và isolation level khi có yêu cầu đặc biệt.
- Lưu ý cơ chế rollback và các trường hợp exception.
- Không mặc định cho rằng mọi exception đều kích hoạt rollback trong Spring.
- Kiểm tra race condition và xử lý concurrent updates đối với dữ liệu có khả năng được cập nhật đồng thời.
- Không thực hiện các tác vụ bên ngoài transaction kéo dài nếu không cần thiết.

### 2.7. Security

- Không hardcode password, API keys, tokens hoặc secrets.
- Không ghi thông tin nhạy cảm vào log.
- Kiểm tra authentication và authorization cho các endpoint cần bảo vệ.
- Sử dụng Spring Security đúng cách nếu dự án có tích hợp.
- Không chỉ ẩn chức năng ở frontend mà phải kiểm tra quyền truy cập tại backend.
- Kiểm tra quyền truy cập tài nguyên theo từng user để tránh IDOR.
- Validate và sanitize dữ liệu đầu vào phù hợp.
- Chống SQL Injection bằng parameterized queries hoặc cơ chế truy vấn an toàn của framework.
- Không lưu password dưới dạng plain text.
- Kiểm tra CORS và CSRF theo mô hình xác thực của ứng dụng.
- Không vô hiệu hóa các cơ chế bảo mật chỉ để làm cho chức năng hoạt động.

### 2.8. Exception Handling và Logging

- Chỉ catch exception khi thực sự cần xử lý.
- Không nuốt exception hoặc sử dụng catch block rỗng.
- Không sử dụng exception làm luồng điều khiển thông thường.
- Tạo custom exception khi mang lại giá trị rõ ràng cho nghiệp vụ.
- Sử dụng logging phù hợp, ưu tiên SLF4J.
- Sử dụng đúng log levels: ERROR, WARN, INFO và DEBUG.
- Không log password, access token, refresh token hoặc thông tin cá nhân nhạy cảm.
- Đảm bảo log có đủ ngữ cảnh để hỗ trợ debugging nhưng không làm lộ thông tin nội bộ.

### 2.9. Testing

Sau khi triển khai hoặc chỉnh sửa backend, cần kiểm tra:

- Unit test cho business logic quan trọng.
- Service test cho các nghiệp vụ chính.
- Controller test cho HTTP status, request validation và response.
- Repository test cho các truy vấn database phức tạp.
- Integration test cho các luồng nghiệp vụ quan trọng.
- Kiểm tra các trường hợp thành công, thất bại, dữ liệu không hợp lệ và edge cases.
- Kiểm tra authorization và các tình huống truy cập trái phép.
- Không sửa hoặc xóa test chỉ để làm cho build thành công.
- Không mock quá mức khiến test không còn kiểm tra được hành vi thực tế.

### 2.10. Build và kiểm tra chất lượng

Sau khi hoàn thành backend, thực hiện các bước phù hợp với cấu hình dự án:

- Chạy Maven build.
- Chạy toàn bộ test hoặc các test liên quan.
- Kiểm tra compilation và dependency conflicts.
- Chạy các công cụ static analysis hiện có như Checkstyle, SpotBugs, PMD hoặc SonarQube nếu dự án sử dụng (hiện chưa cấu hình công cụ nào).
- Kiểm tra các warning mới phát sinh.
- Kiểm tra cấu hình application và các profile môi trường.
- Đảm bảo ứng dụng có thể khởi động thành công nếu môi trường cho phép.
- Rà soát lại toàn bộ diff trước khi kết thúc.

### 2.11. Nguyên tắc tối ưu và bảo trì

- Ưu tiên code dễ đọc, dễ hiểu và dễ kiểm thử.
- Không tối ưu hóa quá sớm khi chưa có bằng chứng về vấn đề hiệu năng.
- Không tạo abstraction chỉ để tái sử dụng một đoạn code nhỏ trong một trường hợp duy nhất.
- Tránh các method quá dài hoặc class đảm nhiệm quá nhiều trách nhiệm.
- Loại bỏ code chết, import không sử dụng và logic trùng lặp.
- Không thay đổi những phần code không liên quan đến yêu cầu hiện tại.
- Luôn cân nhắc backward compatibility khi thay đổi API hoặc database.

## 3. Giao diện (frontend)

### 3.1. Trước khi lập trình giao diện

- Xác định các trang cần có.
- Xây dựng luồng thao tác của người dùng.
- Thiết kế bố cục.
- Thiết kế responsive cho điện thoại và máy tính.
- Xác định màu sắc, font chữ và các thành phần dùng chung.
- Thiết kế trạng thái loading, lỗi, dữ liệu trống.

Đầu ra: sơ đồ màn hình, luồng người dùng và bản thiết kế giao diện được xác nhận.

Áp vào dự án:

- Đầu ra đặt trong `design/ui/`, mỗi UC một file `UC-xx-<tên>.md` gồm: danh sách trang và đường dẫn (route), vai trò được vào, luồng thao tác theo các bước của đặc tả UC, bố cục từng trang ở hai cỡ màn hình, các trạng thái loading, lỗi, dữ liệu trống, và câu thông báo lấy đúng từ đặc tả. Có thể kèm ảnh wireframe cùng tên.
- Luồng thao tác lấy từ luồng chính, luồng thay thế và ngoại lệ của UC trong `analysis/uc/uc-specs.md`; không thêm bước mà đặc tả không có.
- Màu, font và thành phần dùng chung xác định một lần cho cả dự án (bộ giao diện shadcn/ui `radix-nova`, phông Geist, biến màu trong `src/index.css`), ghi ở `design/ui/README.md`; từng UC chỉ ghi phần khác biệt.
- Bản thiết kế của một UC được Mai Văn Khai hoặc người phụ trách UC xác nhận trước khi viết mã giao diện của UC đó.

### 3.2. Khi lập trình giao diện

- Theo cấu trúc `docs/architecture/frontend/project-structure.md` của repo mã nguồn: `app/` (route theo vai trò), `features/<module>/` (api, components), `lib/`, `components/`. Feature không import lẫn nhau; phụ thuộc một chiều từ phần dùng chung, tới `features`, tới `app` (ESLint đã chặn, hướng dẫn `thu-vien.md` Bước 9.5).
- Dùng component trong `src/components/ui` (shadcn/ui) và `src/components`; không tự viết lại nút, ô nhập, hộp thoại, không thêm thư viện giao diện khác. Cần component chưa có thì thêm bằng `npx shadcn@latest add <tên>`.
- Màu và font lấy từ biến của theme (lớp Tailwind như `text-destructive`, `bg-primary`); không ghi mã màu cứng.
- Gọi API qua `api` trong `src/lib/api/client.ts` với kiểu sinh từ `schema.d.ts`; không gọi `fetch` tay, không tự khai kiểu cho dữ liệu của backend. Backend đổi API thì chạy `npm run gen:api` và commit `schema.d.ts` cùng pull request.
- Dữ liệu từ server qua TanStack Query (`useQuery`, `useMutation`); sau khi ghi thì làm mới truy vấn liên quan; gặp 409 (NFR-14) thì tải lại dữ liệu và báo người dùng.
- Biểu mẫu dùng `react-hook-form`, `zod` và component `Field`; câu thông báo chép đúng đặc tả và trùng với câu của backend. Kiểm ở frontend chỉ để báo sớm; backend luôn kiểm lại.
- Mỗi màn hình có đủ ba trạng thái: đang tải, lỗi (hiện câu `detail` của `ProblemDetail`), dữ liệu trống (câu nói rõ chưa có gì và việc người dùng có thể làm).
- Ẩn nút hay chặn trang theo vai trò (`RequireRole`) chỉ để điều hướng; quyền thật kiểm ở backend.
- Không lưu token vào `localStorage`, không ghi token hay dữ liệu cá nhân ra `console`.
- Responsive theo hướng điện thoại trước (lớp Tailwind không tiền tố cho điện thoại, `sm:`, `md:`, `lg:` cho màn hình lớn hơn); trang của người giao hàng (UC-37) và trang đặt món (UC-32) phải dùng tốt trên điện thoại.
- Khả năng tiếp cận: ô nhập có nhãn gắn `htmlFor`, ô lỗi có `aria-invalid`, câu lỗi chung có `role="alert"`, nút có chữ hoặc `aria-label`.
- Chữ trên giao diện bằng tiếng Việt; ngày `dd/mm/yyyy`, giờ `hh:mm`, tiền dạng `35.000đ` (WR-41, `formatMoney` trong `src/lib/format.ts`).
- Sau khi làm: `npx tsc -b`, `npm run lint`, `npx vitest run`, `npm run build`, `npm run e2e` (End-to-End và Responsive ở hai cỡ màn hình, mục 4).

## 4. Kiểm thử toàn hệ thống

Không được coi code chạy thành công là phần mềm đã hoàn thiện. Cần kiểm tra:

- Unit Test: kiểm tra logic riêng lẻ.
- Integration Test: kiểm tra các thành phần kết nối.
- End-to-End Test: kiểm tra quy trình người dùng.
- Permission Test: kiểm tra phân quyền.
- Responsive Test: kiểm tra giao diện trên các thiết bị.
- Error Handling: kiểm tra khi xảy ra lỗi.
- Performance Test: kiểm tra hiệu năng phù hợp quy mô.

Áp vào dự án:

| Loại | Kiểm gì trong dự án này | Công cụ | Hiện trạng |
|---|---|---|---|
| Unit Test | Hàm thuần có nhánh: tính kỳ thanh toán, kiểm cơ cấu suất, định dạng tiền, chọn trang chủ theo vai trò | JUnit 5 (backend), Vitest (frontend) | Có; mẫu `src/lib/format.test.ts`, `src/lib/auth/token.test.ts` |
| Integration Test | API gọi qua HTTP trên PostgreSQL thật: migration, ràng buộc, giao dịch, khóa dòng | `@SpringBootTest` với MockMvc, lớp nền `support/IntegrationTest`, profile `test` | Có; mẫu `account/AuthTests` |
| End-to-End Test | Luồng của người dùng trên trình duyệt, theo kịch bản `analysis/scenario.md` và bản thiết kế `design/ui/UC-xx-*.md` (vd đăng nhập, đặt món, chốt đơn, nhận hàng) | Playwright (`e2e/*.spec.ts`, `npm run e2e`; tự khởi động backend và Vite) | Có; mẫu `e2e/login.spec.ts` (UC-03) |
| Permission Test | Mỗi API mới: không token trả 401, sai vai trò trả 403, đọc hoặc sửa đối tượng của tổ chức khác bị chặn (IDOR, NFR-10) | Integration Test | Có cho 401, 403; kiểm tổ chức khác bắt đầu từ UC đầu tiên có dữ liệu theo tổ chức |
| Responsive Test | Mỗi trang ở cỡ điện thoại 375 x 812 và máy tính 1280 x 800: không tràn ngang, nút bấm được, bảng cuộn được | Playwright, hai project `mobile` và `desktop`; mọi kịch bản E2E chạy ở cả hai cỡ | Có; mẫu `e2e/responsive.spec.ts`. Trang mới thêm đường dẫn vào kịch bản này |
| Error Handling | Mỗi ngoại lệ trong đặc tả có test kiểm mã HTTP và đúng câu thông báo; frontend hiện câu đó; backend tắt hoặc mất mạng thì giao diện báo lỗi, không trắng trang | Integration Test, Vitest | Có cho UC-03 |
| Performance Test | NFR-04: màn hình thực đơn và đặt món phản hồi trong 2 giây với 100 người dùng đồng thời; chốt đơn xong trong 1 phút với 300 lượt đặt | Chưa chọn công cụ; nhóm quyết khi làm UC-32, UC-34 | Chưa có |

Một chức năng chỉ được báo là xong khi các loại kiểm thử áp dụng cho nó đã chạy và đạt; loại nào chưa chạy được thì ghi rõ trong pull request và trong `docs/progress.md`.

## 5. Nguyên tắc cuối cùng

- Không được hy sinh tính dễ đọc, bảo mật, tính chính xác, tính ổn định hoặc khả năng bảo trì chỉ nhằm mục đích giảm số lượng dòng code.
- Không được tự ý bỏ qua bước kiểm tra hoặc tuyên bố một chức năng đã hoạt động thành công khi chưa thực sự kiểm chứng.
- Nếu không thể thực hiện một bước kiểm tra do thiếu môi trường, dependency hoặc quyền truy cập, phải thông báo rõ ràng thay vì giả định rằng bước đó đã thành công.
