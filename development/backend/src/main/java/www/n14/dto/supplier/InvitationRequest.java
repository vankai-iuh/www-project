package www.n14.dto.supplier;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** UC-13 bước 3. Số điện thoại chuẩn hóa như đăng ký (Q-90): bỏ khoảng trắng, dấu chấm, dấu gạch. */
public record InvitationRequest(
        @NotNull(message = "Vui lòng chọn nhà cung cấp.") Long supplierId,
        @NotBlank(message = CONTACT_REQUIRED) @Size(max = 255) String contactName,
        @NotBlank(message = CONTACT_REQUIRED)
        @Pattern(regexp = "0\\d{9}", message = "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0.") String contactPhone,
        @NotBlank(message = CONTACT_REQUIRED) @Email(message = "Email không đúng định dạng.") @Size(max = 255)
        String contactEmail,
        Boolean requestSampleMenu,
        Boolean requestPriceList,
        @Size(max = 1000, message = MESSAGE_TOO_LONG) String message) {

    /** UC-13 ngoại lệ 4.1. */
    public static final String CONTACT_REQUIRED = "Vui lòng nhập họ tên, số điện thoại và email người liên hệ.";
    public static final String MESSAGE_TOO_LONG = "Lời nhắn tối đa 1000 ký tự.";

    public InvitationRequest {
        contactName = contactName == null ? null : contactName.strip();
        contactPhone = contactPhone == null ? null : contactPhone.replaceAll("[\\s.\\-]", "");
        contactEmail = contactEmail == null ? null : contactEmail.strip();
        message = message == null || message.isBlank() ? null : message.strip();
        requestSampleMenu = Boolean.TRUE.equals(requestSampleMenu);   // không gửi là không yêu cầu
        requestPriceList = Boolean.TRUE.equals(requestPriceList);
    }

    /** Câu chung của 400: 4.1 khi thiếu người liên hệ, câu lời nhắn khi chỉ sai lời nhắn. */
    public boolean contactMissing() {
        return contactName == null || contactName.isEmpty() || contactPhone == null || contactPhone.isEmpty()
                || contactEmail == null || contactEmail.isEmpty();
    }
}
