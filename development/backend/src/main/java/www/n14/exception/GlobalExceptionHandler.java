package www.n14.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import www.n14.dto.supplier.InvitationRequest;
import www.n14.dto.supplier.SupplierProfileRequest;
import www.n14.service.menu.DishService;
import www.n14.service.supplier.SupplierProfileService;

/**
 * Mọi lỗi trả về dạng ProblemDetail (RFC 9457).
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    /**
     * Câu chung khi có trường sai (UC-01 ngoại lệ 4.1); câu của từng trường nằm trong thuộc tính errors.
     */
    public static final String INVALID_FIELDS = "Vui lòng kiểm tra lại các trường được đánh dấu.";
    /**
     * Câu khi giá trị không chuyển được sang kiểu cần (UC-02, đường dẫn /abc thay cho id số).
     */
    public static final String INVALID_VALUE = "Giá trị không hợp lệ.";

    @ExceptionHandler(BusinessException.class)
    ProblemDetail business(BusinessException e) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(e.getStatus(), e.getMessage());
        e.getProperties().forEach(body::setProperty);
        return body;
    }

    /**
     * Hai người sửa cùng lúc (NFR-14): người sau nhận 409 và tải lại dữ liệu.
     */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    ProblemDetail conflict() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Trạng thái đã thay đổi, vui lòng tải lại.");
    }

    /**
     * Ràng buộc duy nhất của cơ sở dữ liệu chặn bản ghi trùng khi hai yêu cầu đến cùng lúc (NFR-07).
     * Service vẫn kiểm trước để có câu thông báo đúng đặc tả; đây là chốt chặn cuối.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail duplicate() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Dữ liệu đã tồn tại hoặc vừa được người khác cập nhật. Vui lòng tải lại.");
    }

    /**
     * Request vượt giới hạn multipart (spring.servlet.multipart) bị chặn trước khi tới controller: trả 400 với câu
     * của UC-02 ngoại lệ 4.3 thay vì 413 mặc định; các API file của UC-11, ảnh món UC-25 dùng câu và trường lỗi riêng.
     */
    @Override
    protected ResponseEntity<Object> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException e,
                                                                          HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String path = request instanceof ServletWebRequest r ? r.getRequest().getRequestURI() : "";
        String fileInvalid = SupplierProfileService.FILE_INVALID;
        ProblemDetail body;
        if (path.startsWith("/api/supplier/profile/avatar") || path.startsWith("/api/supplier/profile/menu-photos")) {
            body = withErrors(SupplierProfileService.IMAGE_INVALID, Map.of("file", SupplierProfileService.IMAGE_INVALID));
        } else if (path.startsWith("/api/menu/dishes/") && path.endsWith("/image")) {
            body = withErrors(DishService.IMAGE_INVALID, Map.of("file", DishService.IMAGE_INVALID));
        } else if (path.startsWith("/api/supplier/profile/food-safety-cert")) {
            body = withErrors(fileInvalid, Map.of("file", fileInvalid));
        } else if (path.startsWith("/api/supplier/verification/resubmit")) {
            body = withErrors(INVALID_FIELDS, Map.of("businessLicense", fileInvalid));
        } else {
            body = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, fileInvalid);
        }
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Biến đường dẫn hay tham số sai kiểu (vd /supplier-verifications/abc): không trả câu tiếng Anh kèm tên kiểu Java.
     */
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException e, HttpHeaders headers,
                                                        HttpStatusCode status, WebRequest request) {
        return ResponseEntity.badRequest().body(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, INVALID_VALUE));
    }

    /**
     * Lỗi kiểm dữ liệu: thêm thuộc tính errors (trường, câu thông báo) để frontend tô đỏ ô nhập.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> errors.putIfAbsent(f.getField(), message(f)));
        // UC-11 ngoại lệ 6.1: thiếu trường bắt buộc của thẻ kết quả có câu chung riêng.
        String detail = INVALID_FIELDS;
        if (e.getTarget() instanceof SupplierProfileRequest r && r.requiredFieldMissing()) {
            detail = SupplierProfileRequest.REQUIRED_MISSING;
        } else if (e.getTarget() instanceof InvitationRequest r) {
            // UC-13 ngoại lệ 4.1; chỉ sai lời nhắn thì câu chung là câu của lời nhắn.
            detail = r.contactMissing() ? InvitationRequest.CONTACT_REQUIRED
                    : errors.size() == 1 && errors.containsKey("message") ? InvitationRequest.MESSAGE_TOO_LONG
                    : INVALID_FIELDS;
        }
        return ResponseEntity.badRequest().body(withErrors(detail, errors));
    }

    private static ProblemDetail withErrors(String detail, Map<String, String> errors) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        body.setProperty("errors", errors);
        return body;
    }

    /**
     * Lỗi chuyển kiểu (vd wardId=abc) mang câu tiếng Anh kèm tên lớp Java: thay bằng câu tiếng Việt.
     */
    private static String message(FieldError f) {
        if (!f.isBindingFailure()) {
            return f.getDefaultMessage();
        }
        return switch (f.getField()) {
            case "wardId" -> "Vui lòng chọn Phường/Xã.";
            case "foodSafetyIssuedOn", "foodSafetyExpiresOn", "issuedOn", "expiresOn" -> "Ngày không đúng định dạng.";
            default -> INVALID_VALUE;
        };
    }
}
