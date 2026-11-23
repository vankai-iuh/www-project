package www.n14.dto.account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** UC-04 bước 5, BR-04.9: đặt mật khẩu bằng link trong email; quy tắc mật khẩu như đăng ký (Q-89). */
public record SetPasswordRequest(
        @NotBlank(message = "Link đặt mật khẩu không hợp lệ hoặc đã hết hạn. "
                + "Vui lòng liên hệ Admin doanh nghiệp để được gửi lại.") String token,
        @NotBlank(message = "Vui lòng nhập mật khẩu.")
        @Pattern(regexp = "(?=.*\\p{L})(?=.*\\d).{8,72}", message = "Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số.")
        @MaxUtf8Bytes(value = 72, message = "Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số.")
        String password) {
}
