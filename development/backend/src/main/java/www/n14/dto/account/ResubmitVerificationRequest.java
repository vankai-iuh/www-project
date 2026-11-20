package www.n14.dto.account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

/**
 * UC-11 luồng 1a, multipart/form-data: sửa thông tin pháp lý và gửi xác minh lại (BR-11.10). Tên pháp lý, mã số
 * thuế kiểm và chuẩn hóa như UC-02 (SupplierRegistrationRequest); giấy phép tùy chọn, không gửi thì dùng lại file cũ.
 */
public record ResubmitVerificationRequest(
        @NotBlank(message = "Vui lòng nhập tên pháp lý.") @Size(max = 255, message = "Giá trị không hợp lệ.")
        String legalName,
        @NotBlank(message = "Vui lòng nhập mã số thuế.")
        // Chuỗi rỗng khớp Pattern để chỉ @NotBlank báo lỗi: thứ tự hai ràng buộc không cố định.
        @Pattern(regexp = "(\\d{10}(\\d{3})?)?", message = "Mã số thuế gồm 10 chữ số, hoặc 10 chữ số kèm 3 chữ số chi nhánh.")
        String taxCode,
        MultipartFile businessLicense) {

    public ResubmitVerificationRequest {
        legalName = legalName == null ? null : legalName.strip();
        taxCode = taxCode == null ? null : taxCode.replaceAll("[\\s.\\-]", "");
        businessLicense = businessLicense == null || businessLicense.isEmpty() ? null : businessLicense;
    }
}
