package www.n14.dto.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** UC-04 bước 3. Phòng ban nhập tên; tên chưa có thì tạo mới (thiết kế đợt 4 mục 8, đề xuất 2). */
public record EmployeeRequest(
        @NotBlank(message = EmployeeUpdateRequest.CODE_REQUIRED) @Size(max = 30) String employeeCode,
        @NotBlank(message = EmployeeUpdateRequest.NAME_REQUIRED) @Size(max = 255) String fullName,
        @NotBlank(message = EmployeeUpdateRequest.DEPARTMENT_REQUIRED) @Size(max = 100) String departmentName,
        @NotBlank(message = "Vui lòng nhập email.") @Email(message = "Email không đúng định dạng.") @Size(max = 255)
        String email,
        @NotBlank(message = EmployeeUpdateRequest.PHONE_REQUIRED)
        @Pattern(regexp = EmployeeUpdateRequest.PHONE_PATTERN, message = EmployeeUpdateRequest.PHONE_INVALID)
        String phone) {

    public EmployeeRequest {
        employeeCode = employeeCode == null ? null : employeeCode.strip();
        fullName = fullName == null ? null : fullName.strip();
        departmentName = departmentName == null ? null : departmentName.strip();
        email = email == null ? null : email.strip();
        phone = phone == null ? null : phone.replaceAll(EmployeeUpdateRequest.PHONE_SEPARATORS, "");
    }
}
