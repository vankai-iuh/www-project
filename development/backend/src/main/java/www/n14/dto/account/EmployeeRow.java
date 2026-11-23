package www.n14.dto.account;

import www.n14.entity.account.AccountStatus;
import www.n14.entity.account.CompanyRole;
import www.n14.entity.account.CompanyUserAccount;
import www.n14.entity.account.Employee;

/** UC-04 bước 2: id là id hồ sơ nhân viên; self đánh dấu dòng của người đang đăng nhập (đề xuất 10). */
public record EmployeeRow(Long id, String employeeCode, String fullName, Long departmentId, String departmentName,
        String email, String phone, CompanyRole role, AccountStatus status, boolean self) {

    public static EmployeeRow from(CompanyUserAccount a, long currentAccountId) {
        Employee e = a.getEmployee();
        return new EmployeeRow(e.getId(), e.getEmployeeCode(), e.getFullName(), e.getDepartment().getId(),
                e.getDepartment().getName(), a.getEmail(), e.getPhone(), a.getRole(), a.getStatus(),
                a.getId() == currentAccountId);
    }
}
