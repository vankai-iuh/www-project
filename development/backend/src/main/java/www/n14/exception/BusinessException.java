package www.n14.exception;

import java.util.Map;
import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Lỗi nghiệp vụ; message là câu thông báo chép đúng đặc tả (hướng dẫn 0.3). properties thêm vào
 * ProblemDetail dữ liệu frontend cần để xử lý tiếp (vd id bản đăng ký để hiện nút "Gửi lại link").
 */
@Getter
public class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final Map<String, Object> properties;

    public BusinessException(HttpStatus status, String message) {
        this(status, message, Map.of());
    }

    public BusinessException(HttpStatus status, String message, Map<String, Object> properties) {
        super(message);
        this.status = status;
        this.properties = properties;
    }
}
