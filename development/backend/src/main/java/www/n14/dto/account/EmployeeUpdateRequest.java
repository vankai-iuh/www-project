package www.n14.dto.account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** UC-04 luồng 3a: như khi thêm nhưng không có email (không đổi được, Q-72). */
public record EmployeeUpdateRequest(
        @NotBlank(message = CODE_REQUIRED) @Size(max = 30) String employeeCode,
        @NotBlank(message = NAME_REQUIRED) @Size(max = 255) String fullName,
        @NotBlank(message = DEPARTMENT_REQUIRED) @Size(max = 100) String departmentName,
        @NotBlank(message = PHONE_REQUIRED) @Pattern(regexp = PHONE_PATTERN, message = PHONE_INVALID) String phone) {

    static final String CODE_REQUIRED = "Vui lòng nhập mã nhân viên.";
    static final String NAME_REQUIRED = "Vui lòng nhập họ tên.";
    static final String DEPARTMENT_REQUIRED = "Vui lòng nhập phòng ban.";
    static final String PHONE_REQUIRED = "Vui lòng nhập số điện thoại.";
    static final String PHONE_PATTERN = "0\\d{9}";   // Q-90, như đăng ký
    static final String PHONE_INVALID = "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0.";
    static final String PHONE_SEPARATORS = "[\\s.\\-]";

    public EmployeeUpdateRequest {
        employeeCode = employeeCode == null ? null : employeeCode.strip();
        fullName = fullName == null ? null : fullName.strip();
        departmentName = departmentName == null ? null : departmentName.strip();
        phone = phone == null ? null : phone.replaceAll(PHONE_SEPARATORS, "");
    }
}
