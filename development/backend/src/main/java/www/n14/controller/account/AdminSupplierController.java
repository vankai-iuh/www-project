package www.n14.controller.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.account.AdminSupplierRow;
import www.n14.entity.supplier.SupplierStatus;
import www.n14.service.account.SupplierVerificationService;

/** Trang Nhà cung cấp của quản trị nền tảng; /api/admin/** chỉ cho PLATFORM_ADMIN (SecurityConfig). */
@Tag(name = "account")
@RestController
@RequestMapping("/api/admin/suppliers")
@RequiredArgsConstructor
public class AdminSupplierController {

    private final SupplierVerificationService service;

    @Operation(summary = "Danh sách nhà cung cấp, tìm theo tên hoặc mã số thuế")
    @GetMapping
    public List<AdminSupplierRow> list(@RequestParam(required = false) String q,
            @RequestParam(required = false) SupplierStatus status) {
        return service.list(q, status);
    }
}
