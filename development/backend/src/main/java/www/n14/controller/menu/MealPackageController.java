package www.n14.controller.menu;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.menu.PackageRequest;
import www.n14.dto.menu.PackageResponse;
import www.n14.dto.menu.PackageSummary;
import www.n14.entity.menu.RecordStatus;
import www.n14.security.CurrentUser;
import www.n14.service.menu.MealPackageService;

/** UC-28 gói suất mẫu; chỉ SUPPLIER_ADMIN (SecurityConfig), nhà cung cấp lấy từ tài khoản đang đăng nhập (ADR-001). */
@Tag(name = "menu")
@RestController
@RequestMapping("/api/menu/packages")
@RequiredArgsConstructor
public class MealPackageController {

    private final MealPackageService service;

    @Operation(summary = "UC-28 Danh sách gói suất mẫu, sắp theo mã, lọc theo trạng thái")
    @GetMapping
    public List<PackageSummary> list(@RequestParam(required = false) RecordStatus status) {
        return service.list(supplierId(), status);
    }

    @Operation(summary = "UC-28 Xem gói kèm cơ cấu suất")
    @GetMapping("/{id}")
    public PackageResponse get(@PathVariable long id) {
        return service.get(supplierId(), id);
    }

    @Operation(summary = "UC-28 Thêm gói suất mẫu kèm cơ cấu suất")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PackageResponse create(@Valid @RequestBody PackageRequest request) {
        return service.create(supplierId(), request);
    }

    @Operation(summary = "UC-28 Sửa gói (luồng 3a): thay toàn bộ cơ cấu")
    @PutMapping("/{id}")
    public PackageResponse update(@PathVariable long id, @Valid @RequestBody PackageRequest request) {
        return service.update(supplierId(), id, request);
    }

    @Operation(summary = "UC-28 Xóa gói chưa dùng trong bảng giá (luồng 3b), mã giữ lại")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(supplierId(), id);
    }

    @Operation(summary = "UC-28 Ngừng dùng gói (luồng 3c)")
    @PostMapping("/{id}/deactivate")
    public PackageResponse deactivate(@PathVariable long id) {
        return service.deactivate(supplierId(), id);
    }

    @Operation(summary = "UC-28 Dùng lại gói")
    @PostMapping("/{id}/activate")
    public PackageResponse activate(@PathVariable long id) {
        return service.activate(supplierId(), id);
    }

    private static long supplierId() {
        return CurrentUser.get().supplierId();
    }
}
