package www.n14.dto.account;

/** registrationId để frontend gửi lại link kích hoạt (UC-01 luồng 6a). */
public record RegistrationResponse(String message, Long registrationId) {
}
