package www.n14.controller.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.account.AdminDashboardResponse;
import www.n14.service.account.AdminDashboardService;

@Tag(name = "account")
@RestController
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService service;

    @Operation(summary = "Tổng quan quản trị nền tảng")
    @GetMapping("/api/admin/dashboard")
    public AdminDashboardResponse dashboard() {
        return service.summary();
    }
}
