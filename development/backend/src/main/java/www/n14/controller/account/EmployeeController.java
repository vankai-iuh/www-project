package www.n14.controller.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.account.CompanyDashboard;
import www.n14.dto.account.DepartmentResponse;
import www.n14.dto.account.EmployeeRequest;
import www.n14.dto.account.EmployeeResult;
import www.n14.dto.account.EmployeeRow;
import www.n14.dto.account.EmployeeUpdateRequest;
import www.n14.dto.account.RoleRequest;
import www.n14.security.CurrentUser;
import www.n14.service.account.EmployeeService;

/** UC-04; /api/company/** chỉ cho COMPANY_ADMIN, doanh nghiệp lấy từ tài khoản đang đăng nhập (ADR-001). */
@Tag(name = "account")
@RestController
@RequestMapping("/api/company")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employees;

    @Operation(summary = "UC-04 Danh sách nhân viên, lọc theo phòng ban")
    @GetMapping("/employees")
    public List<EmployeeRow> list(@RequestParam(required = false) Long departmentId) {
        CurrentUser me = CurrentUser.get();
        return employees.list(me.companyId(), me.accountId(), departmentId);
    }

    @Operation(summary = "UC-04 Phòng ban của doanh nghiệp")
    @GetMapping("/departments")
    public List<DepartmentResponse> departments() {
        return employees.departments(CurrentUser.get().companyId());
    }

    @Operation(summary = "UC-04 Thêm nhân viên, gửi email đặt mật khẩu")
    @PostMapping("/employees")
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResult create(@Valid @RequestBody EmployeeRequest request) {
        CurrentUser me = CurrentUser.get();
        return employees.create(me.companyId(), me.accountId(), request);
    }

    @Operation(summary = "UC-04 luồng 3a Sửa thông tin nhân viên")
    @PutMapping("/employees/{id}")
    public EmployeeRow update(@PathVariable long id, @Valid @RequestBody EmployeeUpdateRequest request) {
        CurrentUser me = CurrentUser.get();
        return employees.update(me.companyId(), me.accountId(), id, request);
    }

    @Operation(summary = "UC-04 luồng 3b Nâng hoặc hạ quyền Admin")
    @PostMapping("/employees/{id}/role")
    public EmployeeRow changeRole(@PathVariable long id, @Valid @RequestBody RoleRequest request) {
        CurrentUser me = CurrentUser.get();
        return employees.changeRole(me.companyId(), me.accountId(), id, request.role());
    }

    @Operation(summary = "UC-04 luồng 3c Vô hiệu hóa tài khoản nhân viên")
    @PostMapping("/employees/{id}/disable")
    public EmployeeRow disable(@PathVariable long id) {
        CurrentUser me = CurrentUser.get();
        return employees.disable(me.companyId(), me.accountId(), id);
    }

    @Operation(summary = "UC-04 luồng 3d Kích hoạt lại tài khoản, gửi email đặt mật khẩu mới")
    @PostMapping("/employees/{id}/enable")
    public EmployeeResult enable(@PathVariable long id) {
        CurrentUser me = CurrentUser.get();
        return employees.enable(me.companyId(), me.accountId(), id);
    }

    @Operation(summary = "UC-04 Gửi lại email đặt mật khẩu (BR-04.9)")
    @PostMapping("/employees/{id}/resend-setup")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resendSetup(@PathVariable long id) {
        employees.resendSetup(CurrentUser.get().companyId(), id);
    }

    @Operation(summary = "Trang tổng quan Admin doanh nghiệp")
    @GetMapping("/dashboard")
    public CompanyDashboard dashboard() {
        CurrentUser me = CurrentUser.get();
        return employees.dashboard(me.companyId(), me.accountId());
    }
}
