# 0.1 Khung project và môi trường chạy cục bộ

> Giai đoạn 0. Cần có trước: ADR-004 (mục Phiên bản). Mục sau dùng kết quả này: mọi mục còn lại.

## 1. Mục tiêu

Mỗi thành viên clone repo, làm theo một file README và chạy được cả backend (cổng 8080) lẫn frontend (cổng 5173) trên máy của mình, kết nối PostgreSQL và Mailpit cài cục bộ, không cần Docker.

## 2. Tổng quan

Hệ thống có hai chương trình chạy riêng:

- **Backend** (`development/backend/`): ứng dụng Spring Boot, cung cấp REST API dưới đường dẫn `/api`, đọc ghi PostgreSQL, gửi email qua SMTP.
- **Frontend** (`development/frontend/`): ứng dụng React chạy trong trình duyệt, gọi API của backend.

Khi phát triển, trình duyệt mở `http://localhost:5173` (máy chủ phát triển của Vite). Mọi yêu cầu tới `/api` được Vite chuyển tiếp sang `http://localhost:8080`. Nhờ vậy, với trình duyệt, frontend và API cùng một địa chỉ gốc (origin): cookie refresh token hoạt động và không phải cấu hình CORS.

Mục này chỉ dựng khung rỗng chạy được; chưa có nghiệp vụ.

## 3. Các vấn đề cần giải quyết

1. **Khác phiên bản giữa các máy.** Năm người cài JDK, Node, Maven khác nhau thì cùng một mã có thể chạy được trên máy này, lỗi trên máy khác.
2. **Thông tin kết nối và bí mật.** Mật khẩu PostgreSQL, khóa ký JWT không được commit, nhưng ứng dụng phải có để chạy.
3. **Hai chương trình phải nói chuyện được với nhau** khi chạy ở hai cổng khác nhau.
4. **Người mới không biết bắt đầu từ đâu.**

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết | Lý do |
|---|---|---|
| 1 | Maven Wrapper (`mvnw`) do Spring Initializr sinh; `engines.node` trong `package.json`; `package-lock.json` commit vào repo | Wrapper tự tải đúng bản Maven; lock file khóa phiên bản thư viện frontend cho cả nhóm |
| 2 | Tách cấu hình theo profile: `application.yml` (commit, không chứa bí mật) và `application-local.yml` (không commit) | Spring Boot tự gộp hai file khi chạy với profile `local` |
| 3 | Proxy của Vite chuyển `/api` sang cổng 8080 | Cùng origin nên không cần CORS, cookie `SameSite=Strict` vẫn gửi được |
| 4 | `development/README.md` ghi đủ các bước | Một nguồn duy nhất, cập nhật khi đổi môi trường |

## 5. Các bước thực hiện

### Bước 1. Tạo backend

1. Mở https://start.spring.io, chọn: Maven, Java, Spring Boot 4.1.2, Packaging Jar, Java 21. Group `www.n14` (ADR-007), Artifact `e-catering-platform-api`.
2. Thêm dependencies: Spring Web, Validation, Spring Security, OAuth2 Resource Server, Spring Data JPA, PostgreSQL Driver, Flyway Migration, Java Mail Sender, Thymeleaf, Spring Boot Actuator, Lombok.
3. Tải về, giải nén vào `backend/` của repo `enterprise-catering-platform` (đã làm, ADR-007).
4. Thêm tay vào `pom.xml` hai thư viện Initializr không có:

```xml
<dependency>
  <groupId>org.springdoc</groupId>
  <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
  <version>3.2.0</version>
</dependency>
<dependency>
  <groupId>io.github.openhtmltopdf</groupId>
  <artifactId>openhtmltopdf-pdfbox</artifactId>
  <version>1.1.114</version>
</dependency>
```

Giải thích: Spring Boot quản lý phiên bản của các starter nên không cần ghi `<version>`; hai thư viện này nằm ngoài danh sách đó nên phải ghi. Khi nâng phiên bản, cả nhóm sửa một chỗ trong `pom.xml`.

### Bước 2. Tách cấu hình

`src/main/resources/application.yml` (commit):

```yaml
spring:
  application:
    name: backend
  profiles:
    default: local
  jpa:
    hibernate:
      ddl-auto: validate      # chỉ kiểm tra entity khớp bảng, không tự sửa bảng (mục 0.2)
    open-in-view: false       # không giữ kết nối cơ sở dữ liệu trong lúc trả HTTP
server:
  port: 8080
```

`src/main/resources/application-local.example.yml` (commit, làm mẫu) và `application-local.yml` (không commit, mỗi người tự chép từ mẫu):

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/mealplatform
    username: <tên>
    password: <mật khẩu>
  mail:
    host: localhost
    port: 1025                # cổng SMTP của Mailpit
app:
  jwt:
    secret: <chuỗi ngẫu nhiên tối thiểu 32 byte>
  storage:
    root: ./data/uploads      # mục 0.8
```

Thêm vào `.gitignore` của repo: `development/backend/src/main/resources/application-local.yml`, `development/backend/data/`.

Giải thích `open-in-view: false`: mặc định Spring giữ phiên Hibernate tới khi trả xong HTTP, làm truy vấn lười chạy ngoài tầng service và khó thấy lỗi N+1. Tắt đi buộc mọi truy vấn nằm trong service.

### Bước 3. Tạo frontend

```bash
cd development
npm create vite@latest frontend -- --template react-ts
cd frontend
npm install
```

Sau đó cài Tailwind CSS 4 và shadcn/ui theo hướng dẫn "Vite" trên trang shadcn/ui (cài `tailwindcss`, `@tailwindcss/vite`, khai báo alias `@` trỏ tới `src`, rồi `npx shadcn@latest init`). Ghi vào `package.json`:

```json
"engines": { "node": ">=22.22" }
```

### Bước 4. Cấu hình proxy của Vite

Trong `vite.config.ts`, thêm:

```ts
server: {
  proxy: {
    "/api": "http://localhost:8080",
  },
},
```

Giải thích: trình duyệt gọi `http://localhost:5173/api/...`; Vite chuyển yêu cầu sang backend và trả kết quả về. Khi demo (mục 9), frontend build vào backend nên vẫn cùng origin, không cần sửa code gọi API.

### Bước 5. Cài dịch vụ cục bộ

- PostgreSQL 17: tạo hai cơ sở dữ liệu `mealplatform` (chạy) và `mealplatform_test` (kiểm thử), cùng một người dùng.
- Mailpit: chạy được thì SMTP ở cổng 1025, giao diện xem thư ở http://localhost:8025.

### Bước 6. Viết `development/README.md`

Nội dung tối thiểu: phiên bản cần cài (JDK 21, Node 24, PostgreSQL 17, Mailpit), lệnh tạo cơ sở dữ liệu, cách chép `application-local.example.yml`, lệnh chạy:

```bash
cd development/backend && ./mvnw spring-boot:run
cd development/frontend && npm run dev
```

### Bước 7. Kiểm tra khung chạy

- Backend: mở http://localhost:8080/actuator/health thấy `UP`. Lúc này chưa có migration nên cần làm xong mục 0.2 trước khi `ddl-auto: validate` có bảng để kiểm; nếu muốn chạy thử sớm, tạm bỏ Flyway và JPA bằng profile riêng.
- Frontend: mở http://localhost:5173 thấy trang mẫu của Vite.

## 6. Kiểm thử và điều kiện hoàn thành

- Một thành viên khác clone repo, làm theo README và chạy được cả hai phần mà không phải hỏi thêm.
- `git status` sau khi chạy không có file bí mật hay thư mục dữ liệu lạ.

## 7. Tài liệu liên quan

- `docs/decisions/004-tech-stack.md` (mục Phiên bản, Cách hai phần chạy cùng nhau)
- `docs/development-plan.md` mục 0.1
