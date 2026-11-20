package www.n14.dto.account;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

/**
 * UC-02, BR-02.10. Nhận dạng multipart/form-data, các trường phẳng. Trường chung kiểm và chuẩn hóa giống
 * CompanyRegistrationRequest (UC-01); address là số nhà và đường của bếp (BR-02.6). Nhóm giấy an toàn thực phẩm
 * tùy chọn (BR-02.3): không gửi gì thì bỏ qua, có file thì bắt buộc hai ngày, có ngày thì bắt buộc file.
 */
public record SupplierRegistrationRequest(
        @NotBlank(message = "Vui lòng nhập tên pháp lý.") @Size(max = 255) String legalName,
        @NotBlank(message = "Vui lòng nhập mã số thuế.")
        @Pattern(regexp = "\\d{10}(\\d{3})?", message = "Mã số thuế gồm 10 chữ số, hoặc 10 chữ số kèm 3 chữ số chi nhánh.")
        String taxCode,
        @NotBlank(message = "Vui lòng nhập số nhà và đường.") @Size(max = 255) String address,
        @NotNull(message = "Vui lòng chọn Phường/Xã.") Long wardId,
        @NotBlank(message = "Vui lòng nhập họ tên người liên hệ.") @Size(max = 255) String contactName,
        @NotBlank(message = "Vui lòng nhập email.") @Email(message = "Email không đúng định dạng.") @Size(max = 255)
        String email,
        @NotBlank(message = "Vui lòng nhập số điện thoại.")
        @Pattern(regexp = "0\\d{9}", message = "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0.")
        String phone,
        @NotBlank(message = "Vui lòng nhập mật khẩu.")
        @Pattern(regexp = "(?=.*\\p{L})(?=.*\\d).{8,72}", message = "Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số.")
        @MaxUtf8Bytes(value = 72, message = "Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số.")
        String password,
        @NotNull(message = "Vui lòng đính kèm giấy chứng nhận đăng ký kinh doanh.") MultipartFile businessLicense,
        MultipartFile foodSafetyCert,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate foodSafetyIssuedOn,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate foodSafetyExpiresOn) {

    private static final String SEPARATORS = "[\\s.\\-]";

    public SupplierRegistrationRequest {
        taxCode = taxCode == null ? null : taxCode.replaceAll(SEPARATORS, "");
        phone = phone == null ? null : phone.replaceAll(SEPARATORS, "");
        email = email == null ? null : email.strip();
        legalName = legalName == null ? null : legalName.strip();
        contactName = contactName == null ? null : contactName.strip();
        // Ô chọn file để trống vẫn gửi một phần rỗng: coi như không đính kèm.
        businessLicense = businessLicense == null || businessLicense.isEmpty() ? null : businessLicense;
        foodSafetyCert = foodSafetyCert == null || foodSafetyCert.isEmpty() ? null : foodSafetyCert;
    }

    // Ba ràng buộc giữa các trường của nhóm ATTP; tên phương thức isX gắn câu lỗi vào trường X trong errors.

    @AssertTrue(message = "Vui lòng nhập ngày cấp.")
    boolean isFoodSafetyIssuedOn() {
        return foodSafetyCert == null || foodSafetyIssuedOn != null;
    }

    @AssertTrue(message = "Vui lòng nhập ngày hết hạn.")
    boolean isFoodSafetyExpiresOn() {
        return foodSafetyCert == null || foodSafetyExpiresOn != null;
    }

    @AssertTrue(message = "Vui lòng đính kèm giấy chứng nhận an toàn thực phẩm.")
    boolean isFoodSafetyCert() {
        return foodSafetyCert != null || (foodSafetyIssuedOn == null && foodSafetyExpiresOn == null);
    }
}
