package www.n14.controller.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.account.AdminCompanyDtos.AdminCompanyDetail;
import www.n14.dto.account.AdminCompanyDtos.AdminCompanyRow;
import www.n14.dto.account.AdminCompanyDtos.CompanyLockRequest;
import www.n14.dto.account.AdminCompanyDtos.CompanyLockResult;
import www.n14.entity.account.CompanyStatus;
import www.n14.security.CurrentUser;
import www.n14.service.account.CompanyLockService;

/** UC-42; /api/admin/** chỉ cho PLATFORM_ADMIN (SecurityConfig). */
@Tag(name = "account")
@RestController
@RequestMapping("/api/admin/companies")
@RequiredArgsConstructor
public class AdminCompanyController {

    private final CompanyLockService service;

    @Operation(summary = "UC-42 Danh sách doanh nghiệp, tìm theo tên hoặc mã số thuế")
    @GetMapping
    public List<AdminCompanyRow> list(@RequestParam(required = false) String q,
            @RequestParam(required = false) CompanyStatus status) {
        return service.list(q, status);
    }

    @Operation(summary = "UC-42 Thông tin, Admin, hợp đồng chưa kết thúc và lịch sử khóa của doanh nghiệp")
    @GetMapping("/{id}")
    public AdminCompanyDetail detail(@PathVariable long id) {
        return service.detail(id);
    }

    @Operation(summary = "UC-42 Khóa doanh nghiệp")
    @PostMapping("/{id}/lock")
    public CompanyLockResult lock(@PathVariable long id, @Valid @RequestBody CompanyLockRequest request) {
        return service.lock(id, request.reason(), CurrentUser.get().accountId());
    }

    @Operation(summary = "UC-42 Mở khóa doanh nghiệp")
    @PostMapping("/{id}/unlock")
    public CompanyLockResult unlock(@PathVariable long id, @Valid @RequestBody CompanyLockRequest request) {
        return service.unlock(id, request.reason(), CurrentUser.get().accountId());
    }
}
