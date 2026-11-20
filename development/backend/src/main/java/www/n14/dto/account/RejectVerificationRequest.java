package www.n14.dto.account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** UC-06 luồng 5a: lý do từ chối bắt buộc (BR-06.3, ngoại lệ 5a.2.1). */
public record RejectVerificationRequest(
        @NotBlank(message = "Vui lòng nhập lý do từ chối.")
        @Size(max = RejectVerificationRequest.MAX_REASON, message = "Lý do tối đa 1000 ký tự.") String reason) {

    static final int MAX_REASON = 1000;
}
