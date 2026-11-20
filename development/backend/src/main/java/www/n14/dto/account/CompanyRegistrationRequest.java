package www.n14.dto.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * UC-01, BR-01.10. Mã số thuế và số điện thoại được chuẩn hóa trong constructor (bỏ khoảng trắng,
 * dấu chấm, dấu gạch) trước khi kiểm, nên "0312 345 678" hợp lệ và lưu "0312345678" (BR-01.1, Q-90).
 */
public record CompanyRegistrationRequest(
        @NotBlank(message = "Vui lòng nhập tên pháp lý.") @Size(max = 255) String legalName,
        @NotBlank(message = "Vui lòng nhập mã số thuế.")
        @Pattern(regexp = "\\d{10}(\\d{3})?", message = "Mã số thuế gồm 10 chữ số, hoặc 10 chữ số kèm 3 chữ số chi nhánh.")
        String taxCode,
        @NotBlank(message = "Vui lòng nhập số nhà và đường.") @Size(max = 255) String address,
        @NotNull(message = "Vui lòng chọn Phường/Xã.") Long wardId,
        @NotNull(message = "Vui lòng nhập quy mô nhân sự.") @Positive(message = "Quy mô nhân sự phải lớn hơn 0.")
        Integer workforceSize,
        @NotBlank(message = "Vui lòng nhập họ tên người liên hệ.") @Size(max = 255) String contactName,
        @NotBlank(message = "Vui lòng nhập email.") @Email(message = "Email không đúng định dạng.") @Size(max = 255)
        String email,
        @NotBlank(message = "Vui lòng nhập số điện thoại.")
        @Pattern(regexp = "0\\d{9}", message = "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0.")
        String phone,
        @NotBlank(message = "Vui lòng nhập mật khẩu.")
        @Pattern(regexp = "(?=.*\\p{L})(?=.*\\d).{8,72}", message = "Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số.")
        @MaxUtf8Bytes(value = 72, message = "Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số.")
        String password) {

    private static final String SEPARATORS = "[\\s.\\-]";

    public CompanyRegistrationRequest {
        taxCode = taxCode == null ? null : taxCode.replaceAll(SEPARATORS, "");
        phone = phone == null ? null : phone.replaceAll(SEPARATORS, "");
        email = email == null ? null : email.strip();
        legalName = legalName == null ? null : legalName.strip();
        contactName = contactName == null ? null : contactName.strip();
    }
}
