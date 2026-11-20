# 0.3 Khuôn mã backend và xử lý lỗi

> Giai đoạn 0. Cần có trước: 0.1, 0.2. Mục sau dùng kết quả này: mọi UC.

## 1. Mục tiêu

Mọi API của 26 UC có cùng cách tổ chức mã, cùng cách kiểm tra dữ liệu và cùng dạng trả lỗi, để người đọc mã của người khác hiểu ngay và frontend xử lý lỗi một cách thống nhất.

## 2. Tổng quan

Một yêu cầu HTTP đi qua các tầng:

1. **Controller**: nhận yêu cầu, kiểm tra định dạng dữ liệu vào (Bean Validation), gọi service, trả DTO. Không chứa quy tắc nghiệp vụ.
2. **Service**: chứa quy tắc nghiệp vụ (BR), kiểm quyền sở hữu tenant (mục 0.5), mở giao dịch (`@Transactional`), chuyển trạng thái.
3. **Repository**: Spring Data JPA, đọc ghi entity.

Khi có lỗi ở bất kỳ tầng nào, một bộ xử lý chung (`@RestControllerAdvice`) đổi lỗi thành phản hồi HTTP theo bảng mã lỗi của DS-03 (`design/api.md`), nội dung là câu thông báo đúng chữ trong đặc tả UC.

## 3. Các vấn đề cần giải quyết

1. **Mỗi người một kiểu.** Không có khuôn thì người đặt quy tắc ở controller, người đặt ở repository; người trả lỗi dạng chuỗi, người trả JSON khác dạng.
2. **Câu thông báo phải đúng đặc tả.** Đặc tả ghi từng câu ("Vui lòng nhập lý do từ chối."), báo cáo và kiểm thử dựa vào đó.
3. **Lỗi đến từ nhiều nguồn:** dữ liệu sai định dạng, vi phạm quy tắc nghiệp vụ, vi phạm ràng buộc cơ sở dữ liệu (đặt trùng, mục 0.2), xung đột phiên bản (NFR-14), không có quyền, không tìm thấy.
4. **Trả entity ra API** làm lộ trường không nên lộ (mật khẩu băm, dữ liệu tenant khác qua quan hệ) và gây lặp vô hạn khi chuyển sang JSON ở quan hệ hai chiều.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | MVC nhiều tầng: tầng là thư mục cấp đầu, trong mỗi tầng có thư mục con theo module nghiệp vụ (ADR-007); module `account` làm mẫu đầu tiên |
| 2 | Câu thông báo đặt trong ngoại lệ nghiệp vụ tại service, chép đúng chữ từ đặc tả; câu của Bean Validation ghi trong thuộc tính `message` |
| 3 | Một ngoại lệ nghiệp vụ dùng chung mang mã HTTP; bộ xử lý chung đổi mọi loại lỗi sang `ProblemDetail` (chuẩn RFC 9457, có sẵn trong Spring) |
| 4 | DTO là `record`; mỗi DTO có phương thức tĩnh `from(entity)` viết tay (ADR-004, không dùng MapStruct) |

## 5. Các bước thực hiện

### Bước 1. Cấu trúc package

```
www/n14/
  config/        SecurityConfig, OpenApiConfig, CorsConfig
  controller/    account/, supplier/, contract/, menu/, order/, payment/
  service/       (cùng các thư mục con theo module)
  repository/    (như trên)
  entity/        (như trên), enums/ cho các enum trạng thái
  dto/           (như trên): record request và response
  exception/     BusinessException, GlobalExceptionHandler
  security/      JWT, người dùng hiện tại, kiểm tra tenant (0.4, 0.5)
  scheduler/     tác vụ theo lịch (0.7)
  notification/  hàng đợi thông báo, email (0.6)
  storage/       lưu file (0.8)
  util/          thời gian, tiền
```

Giải thích (ADR-007): MVC nhiều tầng theo lựa chọn của nhóm; thư mục con theo module khớp cột Module của `analysis/use-cases.md`, nên tìm mã theo UC nhanh và năm người ít sửa chung một thư mục. Controller chỉ gọi service, service gọi repository; service của module này không gọi thẳng repository của module khác mà gọi qua service của module đó, để quy tắc nghiệp vụ nằm một chỗ. Service viết thẳng lớp `@Service`, không tách cặp interface và `Impl`. Package nào chưa cần thì chưa tạo; module `report` thuộc giai đoạn 2.

### Bước 2. Ngoại lệ nghiệp vụ

```java
public class BusinessException extends RuntimeException {
    private final HttpStatus status;

    public BusinessException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public static BusinessException badRequest(String message) { return new BusinessException(HttpStatus.BAD_REQUEST, message); }
    public static BusinessException notFound() { return new BusinessException(HttpStatus.NOT_FOUND, "Không tìm thấy dữ liệu."); }
    public static BusinessException conflict(String message) { return new BusinessException(HttpStatus.CONFLICT, message); }

    public HttpStatus status() { return status; }
}
```

Câu "Không tìm thấy dữ liệu." là ví dụ; dùng câu của đặc tả nếu UC có quy định.

### Bước 3. Bộ xử lý lỗi chung

```java
@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    ProblemDetail business(BusinessException e) {
        return ProblemDetail.forStatusAndDetail(e.status(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalid(MethodArgumentNotValidException e) {
        ProblemDetail p = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        p.setDetail(e.getBindingResult().getFieldErrors().getFirst().getDefaultMessage());
        p.setProperty("errors", e.getBindingResult().getFieldErrors().stream()
                .map(f -> Map.of("field", f.getField(), "message", f.getDefaultMessage())).toList());
        return p;
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    ProblemDetail stale() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Dữ liệu đã được người khác thay đổi. Vui lòng tải lại.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail duplicate(DataIntegrityViolationException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ConstraintMessages.of(e));
    }
}
```

Giải thích từng phần:

- `errors` trả danh sách lỗi theo trường để frontend tô đỏ đúng ô nhập.
- Xung đột phiên bản (NFR-14): hai người sửa cùng một bảng giá, người lưu sau nhận 409 thay vì ghi đè. Câu thông báo là ví dụ; nếu đặc tả UC có câu riêng thì service bắt lỗi và ném `BusinessException` với câu đó.
- Vi phạm ràng buộc: `ConstraintMessages.of(e)` đọc tên ràng buộc (ví dụ `ux_invitation_pending`) và trả câu thông báo nghiệp vụ tương ứng (NFR-07 mục 3: "lỗi vi phạm ràng buộc được chuyển thành thông báo nghiệp vụ tương ứng"). Bảng tên ràng buộc sang câu thông báo đặt ở một chỗ, người làm UC thêm dòng của mình.
- Không trả chi tiết lỗi hệ thống (stack trace, câu SQL) ra ngoài.

### Bước 4. DTO và kiểm tra dữ liệu vào

```java
public record CreateInvitationRequest(
        @NotBlank(message = "Vui lòng nhập tên người liên hệ.") String contactName,
        @NotBlank String contactPhone,
        @Email String contactEmail,
        boolean requestSampleMenu,
        boolean requestPriceList,
        String message) {}

public record InvitationResponse(Long id, String status, Instant sentAt) {
    static InvitationResponse from(Invitation i) {
        return new InvitationResponse(i.getId(), i.getStatus().name(), i.getSentAt());
    }
}
```

Câu thông báo ở đây là ví dụ; chép câu thật từ ngoại lệ của UC tương ứng. Kiểm tra định dạng (trống, độ dài, email) đặt ở DTO; kiểm tra cần đọc cơ sở dữ liệu (trùng, trạng thái) đặt ở service.

### Bước 5. Mẫu một API

```java
@RestController
@RequestMapping("/api/supplier/invitations")
class InvitationController {
    private final InvitationService service;

    @PostMapping
    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    InvitationResponse create(@Valid @RequestBody CreateInvitationRequest req) {
        return InvitationResponse.from(service.create(req));
    }
}
```

Service:

```java
@Service
@Transactional
class InvitationService {
    Invitation create(CreateInvitationRequest req) {
        // 1. đọc người dùng hiện tại (mục 0.5)
        // 2. kiểm quy tắc BR theo thứ tự của luồng sự kiện trong đặc tả
        // 3. ghi, chuyển trạng thái
        // 4. ghi thông báo (mục 0.6) trong cùng giao dịch
    }
}
```

Giải thích thứ tự: kiểm tra trước, ghi sau, thông báo cuối, đúng thứ tự "kiểm tra trước khi lưu" đã sửa ở sơ đồ Activity (AK-10).

### Bước 6. springdoc

Mỗi controller ghi `@Tag(name = "<module>")` và mỗi phương thức `@Operation(summary = "UC-xx ...")`. Kiểu trả về luôn là DTO cụ thể (không trả `Map` hay `Object`) để `openapi-typescript` sinh đúng kiểu cho frontend (mục 0.9).

## 6. Kiểm thử và điều kiện hoàn thành

- Kiểm thử của bộ xử lý lỗi: gửi dữ liệu sai nhận 400 có `errors`; ném `BusinessException.conflict` nhận 409 đúng câu; ràng buộc trùng nhận 409 với câu nghiệp vụ.
- Swagger UI (`/swagger-ui.html`) hiện API mẫu với đúng kiểu dữ liệu vào ra.
- Module `account` viết xong theo khuôn và được nhóm duyệt làm mẫu.

## 7. Tài liệu liên quan

- `design/api.md` (DS-03: đường dẫn, bảng mã lỗi)
- `analysis/nfr.md` NFR-07 mục 3, NFR-14
- `design/activity/drawing-rules.md` AK-10 (kiểm tra trước khi lưu)
