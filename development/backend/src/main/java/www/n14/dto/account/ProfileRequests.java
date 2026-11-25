package www.n14.dto.account;

import jakarta.validation.constraints.Size;

/** UC-41 (thiết kế đợt 9 mục 2, 3, 8): service kiểm và trả đúng câu của đặc tả, DTO chỉ giới hạn độ dài. */
public final class ProfileRequests {

    private ProfileRequests() {}

    public record ProfileUpdate(@Size(max = 255) String fullName, @Size(max = 30) String phone) {}

    public record ProfileResult(MeResponse me, String message) {}

    public record ChangePassword(@Size(max = 200) String currentPassword, @Size(max = 200) String newPassword,
            @Size(max = 200) String confirmPassword) {}

    public record ForgotPassword(@Size(max = 255) String email) {}

    public record ResetPassword(@Size(max = 200) String token, @Size(max = 200) String password,
            @Size(max = 200) String confirmPassword) {}
}
