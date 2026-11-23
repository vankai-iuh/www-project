package www.n14.dto.account;

/** UC-04 bước 5, luồng 3d: dòng nhân viên kèm câu thông báo của đặc tả. */
public record EmployeeResult(EmployeeRow employee, String message) {
}
