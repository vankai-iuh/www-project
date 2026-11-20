# Cài đặt và cấu hình thư viện theo thứ tự triển khai

> Đi kèm `docs/development-plan.md` và các hướng dẫn 0.1 đến 0.9, UC-xx trong thư mục này. Làm lần lượt từ Bước 1; mỗi bước ghi thư viện cần thêm, lệnh cài hoặc đoạn khai báo, cấu hình cụ thể và chỗ đặt mã theo cấu trúc của ADR-007 (repo `enterprise-catering-platform`). Danh sách thư viện và lý do chọn lấy từ ADR-004; tên starter của Spring Boot 4.1.2 đối chiếu với `pom.xml` do start.spring.io sinh ngày 19/11/2026.
> Lập ngày 19/11/2026, Mai Văn Khai và Claude. Đã chạy thử Bước 0 đến Bước 9 và Bước 17 trên dự án tham khảo `development/` của repo này (19/11/2026): backend 9 test, frontend 3 test, lint và build đều đạt; mã ở đó dùng để đối chiếu khi tự triển khai trong repo mã nguồn (xem `development/README.md`).

## Quy ước chung

- Lệnh backend chạy trong `backend/`, lệnh frontend chạy trong `frontend/` của repo mã nguồn.
- Backend: thêm thư viện vào khối `<dependencies>` của `pom.xml`. Starter do Spring Boot quản lý không ghi `<version>`; chỉ springdoc và openhtmltopdf ghi phiên bản. Sau khi sửa `pom.xml`, chạy `./mvnw -q dependency:resolve` để tải về, rồi `./mvnw spring-boot:run` để kiểm ứng dụng còn chạy.
- Spring Boot 4 đổi tên một số starter so với Spring Boot 3 (`spring-boot-starter-web` thành `spring-boot-starter-webmvc`, `spring-boot-starter-oauth2-resource-server` thành `spring-boot-starter-security-oauth2-resource-server`), Flyway cần `spring-boot-starter-flyway`, và mỗi starter có starter kiểm thử riêng dạng `<tên>-test`. Spring Boot 4 dùng Jackson 3 (package `tools.jackson`). Ví dụ viết cho Spring Boot 3 trên mạng thường không chạy nếu chép nguyên.
- Frontend: phiên bản do `package-lock.json` khóa, commit file này. Component shadcn/ui không phải gói npm; lệnh `npx shadcn@latest add <tên>` chép mã vào `src/components/ui` và tự cài gói phụ thuộc của component đó.
- Mỗi thư viện thêm vào đi cùng mã dùng nó trong cùng pull request. Việc làm được bằng tính năng có sẵn thì không thêm thư viện (mục cuối).

## Bước 0. Chuẩn bị máy

| Công cụ | Phiên bản | Cài (macOS dùng Homebrew; Windows tải bộ cài từ trang chính thức) | Kiểm tra |
|---|---|---|---|
| JDK | 21 | `brew install openjdk@21` | `java -version` |
| Node.js | 24 LTS | `brew install node@24` | `node -v` (từ 22.22 trở lên) |
| PostgreSQL | 17 | `brew install postgresql@17`, rồi `brew services start postgresql@17` | `psql -d postgres -c "select version()"` |
| Mailpit | mới nhất | `brew install mailpit`, rồi `brew services start mailpit` | Mở `http://localhost:8025` |

Maven không cần cài: dùng `./mvnw` có sẵn trong `backend/`.

PostgreSQL cài bằng Homebrew không nhất thiết chạy ở cổng 5432 (máy đã có bản PostgreSQL khác thì thường đổi cổng). Kiểm cổng bằng `pg_isready -h localhost -p 5432`; nếu không phản hồi, xem dòng `listening on` trong `/opt/homebrew/var/log/postgresql@17.log` rồi dùng cổng đó trong `application-local.yaml` và trong lệnh `createdb -p <cổng>`.

Tạo hai cơ sở dữ liệu, một cho chạy, một cho kiểm thử, với locale ICU tiếng Việt:

```bash
createdb --template=template0 --encoding=UTF8 --locale-provider=icu --icu-locale=vi --locale=C mealplatform
createdb --template=template0 --encoding=UTF8 --locale-provider=icu --icu-locale=vi --locale=C mealplatform_test
```

Giải thích: cơ sở dữ liệu tạo mặc định thường dùng locale `C`; khi đó `lower('TRƯA')` ra `trƯa`, nên kiểm trùng không phân biệt hoa thường (`existsByNameIgnoreCase`, chỉ mục `lower(name)`) bỏ lọt tên tiếng Việt và sắp xếp tên sai thứ tự (đã gặp khi chạy thử). Kiểm tra: `psql -d mealplatform -c "select lower('TRƯA')"` ra `trưa`. Cơ sở dữ liệu đã tạo sai locale thì xóa và tạo lại (khi chưa có dữ liệu thật).

## Bước 1. Khung chạy được (hướng dẫn 0.1)

### 1.1. Backend: actuator và tách cấu hình

`spring-boot-starter-webmvc`, `spring-boot-devtools` đã có trong `pom.xml`. Thêm actuator:

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

`src/main/resources/application.yaml` (commit, chỉ chứa giá trị chung, không chứa mật khẩu):

```yaml
spring:
  application:
    name: e-catering-platform-api
  profiles:
    default: local
management:
  endpoints:
    web:
      exposure:
        include: health
```

`src/main/resources/application-local.yaml` (không commit, mỗi người tự tạo trên máy mình; các bước sau bổ sung dần):

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/mealplatform
    username: postgres
    password: <mật khẩu PostgreSQL trên máy>
```

Thêm vào `.gitignore` ở gốc repo mã nguồn:

```gitignore
backend/src/main/resources/application-local.yaml
backend/src/main/resources/application-test.yaml
```

Đặt thêm một file mẫu `application-local.example.yaml` (commit) có cùng khóa nhưng giá trị giả, để người mới biết cần khai gì.

Kiểm tra: `./mvnw spring-boot:run`, mở `http://localhost:8080/actuator/health` thấy `{"status":"UP"}` (sau Bước 2 mới kết nối được cơ sở dữ liệu). Từ Bước 6, health còn kiểm máy chủ mail: chưa chạy Mailpit thì health báo `DOWN` dù ứng dụng vẫn chạy bình thường; xem thành phần nào hỏng bằng tham số `--management.endpoint.health.show-details=always`.

### 1.2. Frontend: Tailwind CSS, alias `@`, proxy, shadcn/ui

```bash
npm i tailwindcss @tailwindcss/vite
npm i -D @types/node
```

`vite.config.ts`:

```ts
import path from "node:path";
import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
import tailwindcss from "@tailwindcss/vite";

export default defineConfig({
  plugins: [react(), tailwindcss()],
  resolve: {
    alias: { "@": path.resolve(__dirname, "./src") },
  },
  server: {
    proxy: { "/api": "http://localhost:8080" },
  },
});
```

`src/index.css`: thay toàn bộ nội dung bằng dòng `@import "tailwindcss";` (shadcn thêm biến màu ở bước sau). Xóa `src/App.css` và phần mẫu trong `App.tsx`.

Khai báo alias cho TypeScript trong cả `tsconfig.json` và `tsconfig.app.json`, trong `compilerOptions`:

```json
"paths": { "@/*": ["./src/*"] }
```

Khởi tạo shadcn/ui (tạo `components.json`, thêm biến màu vào `src/index.css`, tạo `src/lib/utils.ts`, `src/components/ui/button.tsx`, cài `radix-ui`, `class-variance-authority`, `lucide-react`, `tw-animate-css`, phông Geist và các gói `shadcn`, `cn`):

```bash
npx shadcn@latest init -t vite -b radix -p nova -y --no-monorepo
npm i @phosphor-icons/react
npm uninstall lucide-react @fontsource-variable/geist
```

Sau `init`, đặt `"iconLibrary": "phosphor"` trong `components.json` (biểu tượng Phosphor theo `design/ui/he-thong-giao-dien.md`); component thêm về sau tự dùng Phosphor, component đã thêm thì chạy lại `npx shadcn@latest add <tên> --overwrite`. Phông Geist bỏ vì dùng phông hệ thống; biến màu, phông, bo góc ghi trong `src/index.css` theo mục 7 của tài liệu đó (bản đầy đủ ở `development/frontend/src/index.css`).

`-b radix` chọn thư viện nền Radix UI (ADR-004), `-p nova` chọn bộ giao diện mặc định; thiếu hai tùy chọn này thì CLI dừng lại hỏi. Gói `cn` do tác giả shadcn phát hành (repo `shadcn-ui/cn`), thay cho cặp `clsx` và `tailwind-merge` của bản cũ.

Thêm vào `package.json`:

```json
"engines": { "node": ">=22.22" }
```

Kiểm tra: `npm run dev`, mở `http://localhost:5173`; `fetch("/api/actuator/health")` trong console trình duyệt trả về kết quả của backend nếu controller đặt dưới `/api` (actuator nằm ngoài `/api` nên kiểm proxy bằng API đầu tiên ở Bước 3).

## Bước 2. Cơ sở dữ liệu và migration (hướng dẫn 0.2)

`spring-boot-starter-data-jpa` và driver `postgresql` đã có. Thêm Flyway:

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-flyway</artifactId>
</dependency>
<dependency>
  <groupId>org.flywaydb</groupId>
  <artifactId>flyway-database-postgresql</artifactId>
</dependency>
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-flyway-test</artifactId>
  <scope>test</scope>
</dependency>
```

Bổ sung `application.yaml`:

```yaml
spring:
  jpa:
    open-in-view: false
    hibernate:
      ddl-auto: validate
  flyway:
    locations: classpath:db/migration
```

Giải thích: `ddl-auto: validate` để Hibernate chỉ đối chiếu entity với bảng, mọi thay đổi bảng đi qua Flyway; `open-in-view: false` để không truy vấn ngầm ngoài giao dịch. Không đặt `hibernate.jdbc.time_zone`: khi chạy thử, khóa này làm cột `TIME` lưu 14:00 thành 06:00 (ứng dụng đọc lại vẫn thấy 14:00 nên test thường không phát hiện); cột `timestamptz` ánh xạ sang `Instant` vốn đã lưu đúng thời điểm.

Tạo thư mục `src/main/resources/db/migration/` và file `V1__init_schema.sql`, chép nguyên `design/database/schema.sql` của repo `project`. Quy ước tên: V1 đến V4 cho giai đoạn 0 (theo 0.2); từ đó trở đi đặt số theo thời điểm tạo, vd `V20261120_1030__add_payment_slip.sql`, để năm người làm năm nhánh không trùng số phiên bản. Không sửa file migration đã chạy.

Entity dùng các kiểu sau (không thêm thư viện):

| Cột | Kiểu Java | Khai báo |
|---|---|---|
| `jsonb` (UC-01) | `Map<String, Object>` hoặc một `record` | `@JdbcTypeCode(SqlTypes.JSON)` |
| `timestamptz` | `Instant` | Không cần khai báo thêm |
| `date` | `LocalDate` | |
| `numeric(12,0)` (tiền) | `BigDecimal` | `@Column(precision = 12, scale = 0)` |
| Cột trạng thái | `enum` | `@Enumerated(EnumType.STRING)` |
| Khóa lạc quan (NFR-14) | `Long version` | `@Version` |

Cấu hình kiểm thử `src/test/resources/application-test.yaml` (dùng cơ sở dữ liệu `mealplatform_test`), lớp kiểm thử gắn `@ActiveProfiles("test")`.

Kiểm tra: chạy backend, Flyway tạo bảng `flyway_schema_history` và các bảng của `schema.sql`; Hibernate không báo lỗi khi khởi động.

## Bước 3. Khuôn mã backend, lỗi và OpenAPI (hướng dẫn 0.3)

`spring-boot-starter-validation` và `lombok` đã có. Thêm springdoc:

```xml
<dependency>
  <groupId>org.springdoc</groupId>
  <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
  <version>3.2.0</version>
</dependency>
```

Bổ sung `application.yaml`:

```yaml
springdoc:
  api-docs:
    path: /v3/api-docs
  swagger-ui:
    path: /swagger-ui.html
```

Cách dùng từng thư viện:

- Validation: `@Valid` trên tham số `@RequestBody`; ràng buộc đặt trên `record` DTO, câu thông báo chép đúng đặc tả, vd `@NotBlank(message = "Vui lòng nhập lý do hủy lần thu.") String reason`. DTO đặt ở `dto/<module>/`.
- Lombok: entity dùng `@Getter`, `@Setter`, `@NoArgsConstructor(access = AccessLevel.PROTECTED)`; service, controller dùng `@RequiredArgsConstructor` để tiêm phụ thuộc qua constructor. Không dùng `@Data` trên entity (sinh `equals`, `hashCode` theo mọi trường, lỗi với quan hệ hai chiều). DTO dùng `record`, không dùng Lombok.
- Lỗi: `exception/BusinessException` mang mã HTTP và câu thông báo; `exception/GlobalExceptionHandler` gắn `@RestControllerAdvice`, trả `ProblemDetail`. Bắt thêm `ObjectOptimisticLockingFailureException` (xung đột `@Version`, NFR-14) và `DataIntegrityViolationException` (vi phạm ràng buộc duy nhất), cả hai trả 409.
- Kiểm trùng: service kiểm trước để có câu thông báo đúng đặc tả, và luôn có ràng buộc duy nhất trong migration làm chốt chặn cuối, vì hai yêu cầu đến cùng lúc đều vượt qua bước kiểm trước (NFR-07). Ví dụ `create unique index ux_meal_type_name on meal_type (lower(name));`.
- springdoc: controller gắn `@Tag(name = "payment")`, mỗi phương thức `@Operation(summary = "UC-22 Tạo phiếu thanh toán")`. Trang thử API ở `http://localhost:8080/swagger-ui.html`; frontend sinh kiểu từ `http://localhost:8080/v3/api-docs` (Bước 9).

Kiểm tra: một API mẫu của module `account` gọi được qua Swagger UI; gửi dữ liệu thiếu trường thì nhận `ProblemDetail` có câu thông báo đúng.

## Bước 4. Xác thực và phân quyền bằng JWT (hướng dẫn 0.4)

`spring-boot-starter-security` đã có. Thêm resource server (kèm thư viện Nimbus để ký và kiểm JWT; không thêm jjwt hay java-jwt):

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-security-oauth2-resource-server</artifactId>
</dependency>
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-security-oauth2-resource-server-test</artifactId>
  <scope>test</scope>
</dependency>
```

Bổ sung `application-local.yaml` (khóa bí mật dài ít nhất 32 ký tự, mỗi máy một khóa, không commit):

```yaml
app:
  jwt:
    secret: <chuỗi ngẫu nhiên ít nhất 32 ký tự, vd sinh bằng openssl rand -base64 48>
    access-token-minutes: 15
    refresh-idle-minutes: 30
```

`config/SecurityConfig.java`, các bean chính (đã biên dịch và chạy thử với Spring Boot 4.1.2, bản đầy đủ ở `development/backend/src/main/java/www/n14/config/SecurityConfig.java`):

```java
@Bean
SecretKey jwtKey(@Value("${app.jwt.secret}") String secret) {
    return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
}

@Bean
JwtEncoder jwtEncoder(SecretKey jwtKey) {
    return new NimbusJwtEncoder(new ImmutableSecret<>(jwtKey));
}

@Bean
JwtDecoder jwtDecoder(SecretKey jwtKey) {
    return NimbusJwtDecoder.withSecretKey(jwtKey).macAlgorithm(MacAlgorithm.HS256).build();
}

@Bean
PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}

@Bean
SecurityFilterChain api(HttpSecurity http) throws Exception {
    return http
        .csrf(csrf -> csrf.disable())
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(a -> a
            .requestMatchers("/api/account/auth/**", "/api/public/**",
                             "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html",
                             "/actuator/health").permitAll()
            .requestMatchers("/api/admin/**").hasRole("PLATFORM_ADMIN")
            .requestMatchers("/api/**").authenticated()
            .anyRequest().permitAll())  // trang và file tĩnh của frontend khi demo (Bước 17)
        .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(accountTypeConverter())))
        .build();
}
```

- Khi ký token, đặt thuật toán trong header: `JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)`; claims gồm `sub` (id tài khoản), `account_type`, hạn 15 phút.
- `accountTypeConverter()`: `JwtAuthenticationConverter` đọc claim `account_type` thành quyền `ROLE_<giá trị>`.
- Refresh token: `SecureRandom` sinh 32 byte, mã hóa `Base64.getUrlEncoder().withoutPadding()`; lưu bản băm `MessageDigest.getInstance("SHA-256")` vào bảng `refresh_token`. Gửi bằng cookie (đặt `secure(true)` khi chạy HTTPS); mã đặt ở `security/` và `controller/account/AuthController`:

  ```java
  ResponseCookie.from("refresh_token", token)
      .httpOnly(true).secure(false).sameSite("Strict")
      .path("/api/account/auth").maxAge(Duration.ofDays(7)).build();
  ```

- Mỗi yêu cầu, sau khi kiểm chữ ký, đọc trạng thái tài khoản và tổ chức để thu hồi ngay (ADR-004, mục Xác thực bằng JWT).

Frontend dùng `openapi-fetch` (cài ở Bước 9) với middleware gắn header `Authorization: Bearer <access token>`; access token giữ trong bộ nhớ, không lưu `localStorage`. Nhiều tab cùng làm mới thì dùng `navigator.locks.request("refresh-token", fn)` (có sẵn trong trình duyệt).

Kiểm tra: gọi API cần đăng nhập không có token thì nhận 401; đăng nhập rồi gọi lại thì nhận 200.

## Bước 5. Tách dữ liệu theo tenant (hướng dẫn 0.5)

Không thêm thư viện, không thêm cấu hình. Tạo `security/CurrentUser` đọc từ `SecurityContextHolder.getContext().getAuthentication()` (kiểu `JwtAuthenticationToken`), trả id tài khoản, loại tài khoản, `companyId` hoặc `supplierId`. Mọi phương thức service đọc dữ liệu nghiệp vụ lọc theo id tổ chức của `CurrentUser`; truy cập bằng id trên URL thì kiểm quyền sở hữu trước khi trả (NFR-10). Không dùng `@TenantId` của Hibernate.

## Bước 6. Thông báo và email (hướng dẫn 0.6)

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-thymeleaf</artifactId>
</dependency>
```

Bổ sung `application-local.yaml` (Mailpit nhận mọi email trên máy, không gửi ra ngoài):

```yaml
spring:
  mail:
    host: localhost
    port: 1025
app:
  mail:
    from: no-reply@ecatering.local
```

Cách dùng:

- Mẫu email đặt ở `src/main/resources/templates/mail/`, vd `activation.html`; sinh nội dung bằng `TemplateEngine.process("mail/activation", context)` với `Context` chứa biến.
- Gửi bằng `JavaMailSender` và `MimeMessageHelper(message, true, "UTF-8")`; `helper.setText(html, true)`.
- Tác vụ đọc `notification_outbox` và thử lại tối đa 5 lần (NFR-13) dùng `@Scheduled(fixedDelay = 30000)` (bật lập lịch ở Bước 7). Mã đặt ở `notification/`.
- Start.spring.io thêm cả `thymeleaf-extras-springsecurity6`; không cần, vì Thymeleaf không làm giao diện.

Kiểm tra: kích hoạt gửi một email, thấy thư ở `http://localhost:8025`.

## Bước 7. Tác vụ theo lịch (hướng dẫn 0.7)

Không thêm thư viện. Cấu hình:

`config/SchedulingConfig.java`:

```java
@Configuration
@EnableScheduling
class SchedulingConfig {
    @Bean
    Clock clock() {
        return Clock.system(ZoneId.of("Asia/Ho_Chi_Minh"));
    }
}
```

Bổ sung `application.yaml` (hai luồng để tác vụ gửi email không phải chờ tác vụ chốt đơn):

```yaml
spring:
  task:
    scheduling:
      pool:
        size: 2
```

Cách dùng: `@Scheduled(cron = "0 0 0 * * *", zone = "Asia/Ho_Chi_Minh")` cho tác vụ 00:00; mọi chỗ lấy giờ hiện tại dùng `LocalDate.now(clock)`, `Instant.now(clock)` để kiểm thử thay được giờ. Hàm `runOnce(tên, ngày, khóa)` ghi bảng nhật ký lần chạy để chạy lại không tạo trùng và chạy bù khi khởi động lại (NFR-06). Mã tác vụ đặt ở `scheduler/`, chỉ gọi service của module. Không dùng ShedLock hay Quartz.

## Bước 8. Lưu file tải lên (hướng dẫn 0.8)

Không thêm thư viện. Bổ sung `application.yaml`:

```yaml
spring:
  servlet:
    multipart:
      max-file-size: 5MB
      max-request-size: 20MB
```

và `application-local.yaml`:

```yaml
app:
  storage:
    root: ./storage
```

(`storage/` đã có trong `.gitignore` của repo mã nguồn.) Controller nhận `MultipartFile`; `storage/FileStorage` ghi bằng `Files.copy(file.getInputStream(), path)`, cơ sở dữ liệu chỉ lưu khóa của file; chỉ nhận PDF, JPG, PNG, kiểm cả phần mở rộng và vài byte đầu của file. Câu lỗi theo đặc tả: "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB."

## Bước 9. Khung frontend (hướng dẫn 0.9)

### 9.1. Cài thư viện

```bash
npm i react-router @tanstack/react-query openapi-fetch react-hook-form zod @hookform/resolvers
npm pkg set 'overrides.openapi-typescript.typescript=$typescript'
npm i -D openapi-typescript vitest @testing-library/react @testing-library/user-event jsdom
npx shadcn@latest add input label field dialog select tabs card badge sonner -y
```

- Dòng `overrides`: `openapi-typescript` 7.13 khai phụ thuộc ngang hàng TypeScript 5, còn repo dùng TypeScript ~6.0, nên npm báo `ERESOLVE`. Khai `overrides` cho công cụ dùng chung bản TypeScript của dự án; đã chạy thử sinh kiểu được. Không dùng `--legacy-peer-deps` vì cờ đó áp cho mọi gói.
- Biểu mẫu dùng component `field` (Field, FieldLabel, FieldError) với `Controller` của `react-hook-form`; component `form` của bản shadcn cũ không còn trong bộ giao diện `radix-nova`.
- `add sonner` tự cài gói `sonner`. Nếu `npx shadcn add` báo `Cannot find module 'tslib'` thì cây `node_modules` bị hỏng sau một lần cài lỗi: xóa `node_modules` và `package-lock.json`, chạy lại `npm i`.

### 9.2. Sinh kiểu API từ backend

Thêm vào `scripts` của `package.json`:

```json
"gen:api": "openapi-typescript http://localhost:8080/v3/api-docs -o src/lib/api/schema.d.ts",
"test": "vitest"
```

Chạy `npm run gen:api` khi backend đang chạy, mỗi lần backend đổi API; commit `schema.d.ts` cùng pull request.

`src/lib/api/client.ts`:

```ts
import createClient, { type Middleware } from "openapi-fetch";
import type { paths } from "./schema";
import { getAccessToken } from "@/lib/auth/token";

const auth: Middleware = {
  onRequest({ request }) {
    const token = getAccessToken();
    if (token) request.headers.set("Authorization", `Bearer ${token}`);
    return request;
  },
};

// Đường dẫn trong OpenAPI đã có tiền tố /api, nên baseUrl là origin hiện tại (qua proxy của Vite khi phát triển).
export const api = createClient<paths>({ baseUrl: globalThis.location?.origin ?? "" });
api.use(auth);
```

Xử lý 401 (làm mới token một lần, `navigator.locks`) thêm vào `onResponse` của middleware theo 0.4.

### 9.3. Provider và router

`src/app/provider.tsx`:

```tsx
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { Toaster } from "@/components/ui/sonner";

const queryClient = new QueryClient({
  defaultOptions: { queries: { retry: 1, refetchOnWindowFocus: false } },
});

export function AppProvider({ children }: { children: React.ReactNode }) {
  return (
    <QueryClientProvider client={queryClient}>
      {children}
      <Toaster richColors />
    </QueryClientProvider>
  );
}
```

`src/app/router.tsx` dùng `createBrowserRouter` và `RouterProvider` của `react-router`; route chia theo vai trò trong `src/app/routes/` (`public`, `company`, `employee`, `supplier`, `admin`), mỗi nhóm bọc bởi component kiểm vai trò.

Gọi API trong feature, vd `src/features/payment/api/use-statement.ts`:

```ts
export function useStatement(id: number) {
  return useQuery({
    queryKey: ["statement", id],
    queryFn: async () => {
      const { data, error } = await api.GET("/api/payment/statements/{id}", { params: { path: { id } } });
      if (error) throw error;
      return data;
    },
  });
}
```

Biểu mẫu: `useForm({ resolver: zodResolver(schema) })` với component `Form` của shadcn/ui. Tiền hiển thị bằng `new Intl.NumberFormat("vi-VN").format(value) + "đ"`.

### 9.4. Kiểm thử

Thêm vào `vite.config.ts`: dòng đầu file `/// <reference types="vitest/config" />` và khóa

```ts
test: { environment: "jsdom", setupFiles: ["./src/testing/setup.ts"] },
```

`src/testing/setup.ts`, bắt buộc vì Vitest không bật `globals` nên Testing Library không tự dọn DOM giữa các test (thiếu thì test sau thấy phần tử của test trước):

```ts
import { cleanup } from "@testing-library/react";
import { afterEach } from "vitest";

afterEach(cleanup);
```

File kiểm thử đặt cạnh mã, tên `*.test.ts` hoặc `*.test.tsx`. Chạy `npm test` (theo dõi) hoặc `npx vitest run` (chạy một lần).

### 9.5. Chặn import chéo giữa các feature

`eslint-plugin-import` (2.32) chưa hỗ trợ ESLint 10 nên npm báo `ERESOLVE`. Dùng bản thay thế `eslint-plugin-import-x` (cùng quy tắc, tiền tố `import-x/`) kèm bộ phân giải TypeScript; thiếu bộ phân giải thì quy tắc không nhận ra import qua alias `@` và không báo lỗi nào (đã thử).

```bash
npm i -D eslint-plugin-import-x eslint-import-resolver-typescript
```

`eslint.config.js` (giữ các khối mẫu Vite tạo ra, thêm phần sau):

```js
import importX from "eslint-plugin-import-x";
import { createTypeScriptImportResolver } from "eslint-import-resolver-typescript";

const features = ["account", "supplier", "contract", "menu", "order", "payment"];

// thêm vào mảng của defineConfig([...]):
{
  files: ["src/**/*.{ts,tsx}"],
  plugins: { "import-x": importX },
  settings: { "import-x/resolver-next": [createTypeScriptImportResolver()] },
  rules: {
    "import-x/no-restricted-paths": ["error", {
      zones: [
        ...features.map((f) => ({ target: `./src/features/${f}`, from: "./src/features", except: [`./${f}`] })),
        { target: "./src/features", from: "./src/app" },
        { target: ["./src/components", "./src/hooks", "./src/lib", "./src/types", "./src/utils"],
          from: ["./src/features", "./src/app"] },
      ],
    }],
  },
},
{
  // Component của shadcn/ui xuất cả component lẫn biến thể, không phải lỗi.
  files: ["src/components/ui/**/*.tsx"],
  rules: { "react-refresh/only-export-components": "off" },
},
```

Thêm `"src/lib/api/schema.d.ts"` vào `globalIgnores` vì file sinh tự động.

Kiểm tra: tạo tạm một file trong `src/features/payment` import từ `@/features/menu/...`, chạy `npx eslint <file>` thấy lỗi `Unexpected path … imported in restricted zone`; xóa file tạm.

### 9.6. Kiểm thử End-to-End và Responsive bằng Playwright

```bash
npm i -D @playwright/test
npx playwright install chromium
npm pkg set scripts.e2e="playwright test"
```

`playwright.config.ts` (đã chạy thử, bản đầy đủ ở `development/frontend/playwright.config.ts`):

```ts
import { defineConfig } from "@playwright/test";

export default defineConfig({
  testDir: "./e2e",
  workers: 1,
  use: { baseURL: "http://localhost:5173", trace: "retain-on-failure" },
  projects: [
    { name: "desktop", use: { browserName: "chromium", viewport: { width: 1280, height: 800 } } },
    { name: "mobile", use: { browserName: "chromium", viewport: { width: 375, height: 812 }, isMobile: true, hasTouch: true } },
  ],
  webServer: [
    { command: "./mvnw -q spring-boot:run", cwd: "../backend",
      url: "http://localhost:8080/actuator/health/liveness", reuseExistingServer: true, timeout: 180_000 },
    { command: "npm run dev -- --port 5173 --strictPort", url: "http://localhost:5173", reuseExistingServer: true },
  ],
});
```

Đi kèm (đã gặp khi chạy thử):

- Vitest mặc định cũng nhận file `*.spec.ts` trong `e2e/`: thêm `include: ["src/**/*.test.{ts,tsx}"]` vào khóa `test` của `vite.config.ts`.
- Kiểm tra kiểu cho `e2e/`: thêm `"playwright.config.ts", "e2e"` vào `include` và `"DOM"` vào `lib` của `tsconfig.node.json` (mã trong `page.evaluate` chạy ở trình duyệt); import giữa các file trong `e2e/` ghi đuôi `.ts`.
- Thêm `/test-results/`, `/playwright-report/` vào `.gitignore` của frontend.
- Không dùng `waitForLoadState("networkidle")` với Vite dev (kết nối HMR không bao giờ đóng); chờ một phần tử cụ thể, vd tiêu đề trang. Sau khi bấm "Đăng nhập" phải chờ URL đổi rồi mới `goto` trang khác.
- `workers: 1` vì các kịch bản dùng chung tài khoản quản trị; chạy song song thì bộ đếm sai mật khẩu bị cộng chéo.
- Tài khoản dùng trong kịch bản đọc từ biến môi trường `E2E_ADMIN_EMAIL`, `E2E_ADMIN_PASSWORD` (mặc định trùng `application-local.example.yaml`).

Kiểm tra: `npm run e2e` chạy mỗi kịch bản ở hai project `desktop` và `mobile`.

## Bước 10. Giai đoạn 1: tài khoản và tổ chức (UC-03, UC-01, UC-02, UC-06, UC-04)

Backend không thêm thư viện; dùng các bước 2 đến 8:

- UC-03: đếm lần đăng nhập sai bằng truy vấn cập nhật trực tiếp, `@Modifying @Query("update UserAccount u set u.failedLogins = u.failedLogins + 1 where u.id = :id")`.
- UC-01, UC-02: cột `jsonb` theo Bước 2; token kích hoạt theo cách sinh và băm của refresh token (Bước 4); email theo Bước 6; file giấy tờ theo Bước 8. Mã số thuế kiểm bằng biểu thức `^\d{10}(\d{3})?$` sau khi bỏ khoảng trắng và dấu gạch.
- UC-06: `@Version` trên `verification_submission`; API dưới `/api/admin/**` đã giới hạn quyền ở Bước 4.
- UC-04: khóa bản ghi công ty khi đếm Admin, trong repository: `@Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select c from Company c where c.id = :id") Optional<Company> lockById(Long id);`.

Frontend:

```bash
npx shadcn@latest add table dropdown-menu checkbox
npm i @tanstack/react-table
```

Bảng nhân viên (UC-04) và danh sách chờ xác minh (UC-06) dựng theo mục "Data Table" của shadcn/ui trên `@tanstack/react-table` (phân trang, lọc phòng ban).

## Bước 11. Giai đoạn 2 và 3: nhà cung cấp, kết nối, món, gói suất (UC-11, UC-12, UC-13, UC-14, UC-25, UC-28)

Backend không thêm thư viện:

- UC-12: tìm kiếm có nhiều bộ lọc dùng `Specification` của Spring Data JPA; repository kế thừa thêm `JpaSpecificationExecutor<Supplier>`. Cột tìm kiếm không dấu tạo bằng `Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "")`, đổi riêng `đ` thành `d`. Sắp theo giá thấp nhất với `NULLS LAST` trong truy vấn.
- UC-13, UC-14: chỉ mục duy nhất có điều kiện viết trong migration, vd `create unique index ux_invitation_pending on invitation (company_id, supplier_id) where status in ('SENT','VIEWED');`; `@Version` trên `invitation`.
- UC-25: ảnh món theo Bước 8.
- UC-28: DTO lồng nhau, gắn `@Valid` ở từng cấp danh sách (`List<@Valid PortionRequest> portions`).

Frontend:

```bash
npx shadcn@latest add textarea pagination alert-dialog
```

UC-28 dùng `useFieldArray` của `react-hook-form` (đã cài) cho phần, nhóm món, cơ cấu món; không thêm thư viện.

## Bước 12. Giai đoạn 4: bảng giá và hợp đồng (UC-16, UC-17, UC-18, UC-19)

Frontend thêm bộ chọn ngày (ngày hiệu lực bảng giá, thời hạn hợp đồng):

```bash
npx shadcn@latest add calendar popover
```

Lệnh này tự cài `react-day-picker` và `date-fns`. Định dạng ngày tiếng Việt: `format(date, "dd/MM/yyyy", { locale: vi })` với `import { vi } from "date-fns/locale"`.

Backend, UC-18 thêm thư viện sinh PDF:

```xml
<dependency>
  <groupId>io.github.openhtmltopdf</groupId>
  <artifactId>openhtmltopdf-pdfbox</artifactId>
  <version>1.1.114</version>
</dependency>
```

Cấu hình và cách dùng:

1. Tải phông có dấu tiếng Việt, vd Noto Sans (giấy phép SIL Open Font License) từ Google Fonts, đặt `NotoSans-Regular.ttf` và `NotoSans-Bold.ttf` vào `src/main/resources/fonts/`. Thiếu bước này thì chữ có dấu bị mất trong PDF.
2. Mẫu hợp đồng `src/main/resources/templates/contract/contract.html` viết dạng XHTML hợp lệ (thẻ đóng đầy đủ), CSS khai `font-family: "Noto Sans";`. Thymeleaf điền biến (Bước 6).
3. Sinh PDF (đăng ký cả phông thường và phông đậm):

   ```java
   String html = templateEngine.process("contract/contract", context);
   try (var out = new ByteArrayOutputStream()) {
       var builder = new PdfRendererBuilder();
       builder.useFastMode();
       builder.useFont(() -> getClass().getResourceAsStream("/fonts/NotoSans-Regular.ttf"), "Noto Sans");
       builder.useFont(() -> getClass().getResourceAsStream("/fonts/NotoSans-Bold.ttf"), "Noto Sans",
               700, BaseRendererBuilder.FontStyle.NORMAL, true);
       builder.withHtmlContent(html, null);
       builder.toStream(out);
       builder.run();
       return out.toByteArray();
   }
   ```

4. Đính kèm vào email: `helper.addAttachment("HD-2026-0015.pdf", new ByteArrayResource(pdf))`; lưu file theo Bước 8.

Các UC còn lại không thêm thư viện: UC-16 khóa bản ghi `partnership` khi cấp số phiên bản (`@Lock` như UC-04); UC-17, UC-19 dùng `@Version` và tác vụ chuyển ngày (Bước 7); UC-18 cấp số hợp đồng bằng câu `update … returning last_no` qua `@Query(nativeQuery = true)`.

## Bước 13. Giai đoạn 5: khung thực đơn và thực đơn tuần (UC-26, UC-27, UC-29)

Không thêm thư viện backend. Giờ mở, đóng, giao của ngày D tính bằng `LocalDate`, `LocalTime`, `ZonedDateTime.of(date, time, ZoneId.of("Asia/Ho_Chi_Minh")).toInstant()`, lưu vào cột `timestamptz` (UC-26, UC-29).

Frontend:

```bash
npx shadcn@latest add toggle-group
```

Chọn giờ dùng `<Input type="time" />`, không thêm thư viện chọn giờ. Lưới thực đơn tuần (UC-29) dựng bằng bảng HTML với lớp Tailwind, mỗi ô một `Select`; không thêm thư viện lưới.

## Bước 14. Giai đoạn 6: đặt món, chốt đơn, giao nhận (UC-32, UC-34, UC-37, UC-38)

Không thêm thư viện backend:

- UC-32, UC-34: khóa dòng `shift_day` trong giao dịch đặt và chốt, `@Lock(LockModeType.PESSIMISTIC_WRITE)` trên phương thức đọc của repository (NFR-07); chỉ mục duy nhất có điều kiện `ux_meal_registration_active` viết trong migration là chốt chặn cuối.
- UC-37, UC-38: `@Version` trên `meal_order`; tiền dùng `BigDecimal`.
- Chỉ mục phục vụ hiệu năng (NFR-04) viết trong migration, vd `create index ix_shift_day_close_at on shift_day (close_at);`.

Frontend:

```bash
npx shadcn@latest add radio-group
```

Trang giao hàng (UC-37) bố cục một cột cho điện thoại, chỉ dùng lớp Tailwind.

## Bước 15. Giai đoạn 7: bảng kê và thanh toán (UC-22)

Không thêm thư viện. Ràng buộc trong migration:

```sql
create unique index ux_statement_period
  on statement (contract_id, period_start, period_end, late_supplement);
create unique index ux_payment_pending
  on payment (statement_id) where status = 'PENDING';
```

Khóa bảng kê khi tạo và xác nhận phiếu bằng `@Lock(LockModeType.PESSIMISTIC_WRITE)`; tác vụ tạo bảng kê và nhắc quá hạn theo Bước 7. Frontend hiển thị số tiền theo Bước 9.3.

## Bước 16. Giai đoạn 8: các UC mức Should (UC-41, UC-21, UC-42)

Không thêm thư viện. UC-41 dùng `popover` (đã thêm ở Bước 12) cho chuông thông báo, token đặt lại mật khẩu sinh và băm như Bước 4; UC-21 dùng chỉ mục duy nhất có điều kiện và tác vụ chuyển ngày; UC-42 thu hồi refresh token theo Bước 4.

## Bước 17. Giai đoạn 9: hoàn thiện và demo

Không thêm thư viện. Build frontend vào backend để chạy một origin:

```bash
cd frontend && npm run build
rm -rf ../backend/src/main/resources/static && cp -r dist ../backend/src/main/resources/static
cd ../backend && ./mvnw -q package -DskipTests
java -jar target/e-catering-platform-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=local
```

Thêm một controller trả `forward:/index.html` cho mọi đường dẫn không bắt đầu bằng `/api`, `/v3`, `/swagger-ui`, `/actuator` và không có dấu chấm, để làm mới trang ở route của React không bị 404 (đã chạy thử với Spring Boot 4.1.2):

```java
@Controller
public class SpaController {
    @GetMapping({"/{path:^(?!api|v3|swagger-ui|actuator)[^.]*}",
                 "/{path:^(?!api|v3|swagger-ui|actuator)[^.]*}/**"})
    public String forward() {
        return "forward:/index.html";
    }
}
```

Thêm `backend/src/main/resources/static/` vào `.gitignore`. `npm run build` có cảnh báo gói lớn hơn 500 kB; chưa cần xử lý, khi số trang tăng thì tách route bằng `lazy` của React Router.

## Sau giai đoạn 1 (chưa cài)

| Khi nào | Thư viện | Cài |
|---|---|---|
| Chạy bằng Docker (ADR-004 làm sau) | Docker Compose của Spring Boot; Testcontainers cho kiểm thử | `spring-boot-docker-compose` (scope `runtime`, `optional`); `org.testcontainers:postgresql` (scope `test`); file `compose.yaml` dùng image `pgvector/pgvector` và `axllent/mailpit` |
| Import Excel nhân viên, báo cáo xuất Excel (giai đoạn 2) | Apache POI | `org.apache.poi:poi-ooxml` (ghi phiên bản, Spring Boot không quản lý) |
| Mã QR nhận suất (UC-40) | ZXing | `com.google.zxing:core`, `com.google.zxing:javase` |
| Thanh toán VietQR, webhook (Q-86) | Không thêm | Kiểm chữ ký webhook bằng `javax.crypto.Mac.getInstance("HmacSHA256")`; chuỗi VietQR ghép theo chuẩn EMVCo hoặc lấy từ API của dịch vụ báo số dư |
| Tính năng AI với pgvector | `hibernate-vector` hoặc Spring AI | `create extension vector;` trong một migration |

## Không thêm thư viện cho các việc sau

| Việc | Dùng thay | Lý do |
|---|---|---|
| Chuyển entity sang DTO (MapStruct) | Phương thức `from(entity)` trong `record` | Ít DTO mỗi module, viết tay dễ đọc (ADR-004) |
| Ký, kiểm JWT (jjwt, java-jwt) | Nimbus trong starter resource server (Bước 4) | Đã có sẵn |
| Khóa tác vụ giữa nhiều máy (ShedLock, Quartz) | `@Scheduled` và bảng nhật ký lần chạy (Bước 7) | Ứng dụng chạy một tiến trình |
| Lọc tenant tự động (`@TenantId`) | Lọc ở service (Bước 5) | Bảng thuộc cả doanh nghiệp và nhà cung cấp |
| Kho trạng thái toàn cục (Redux, Zustand) | TanStack Query và một React context | Dữ liệu chủ yếu ở server |
| Giải mã JWT ở frontend | API `/api/account/me` | Frontend không tự đọc token |
| Đa ngôn ngữ (i18next) | Chuỗi tiếng Việt viết thẳng | Giao diện chỉ có tiếng Việt |
| Định dạng tiền | `Intl.NumberFormat("vi-VN")` | Có sẵn trong trình duyệt |
| Xem PDF | Link tải hoặc `<iframe>` | Đủ cho xem hợp đồng |
| `thymeleaf-extras-springsecurity6` | Không cần | Thymeleaf không làm giao diện |
