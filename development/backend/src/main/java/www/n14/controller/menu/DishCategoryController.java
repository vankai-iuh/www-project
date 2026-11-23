package www.n14.controller.menu;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.menu.DishCategoryRequest;
import www.n14.dto.menu.DishCategoryResponse;
import www.n14.dto.menu.OnCreate;
import www.n14.security.CurrentUser;
import www.n14.service.menu.DishCategoryService;

/** UC-25 luồng 3e; chỉ SUPPLIER_ADMIN (SecurityConfig), nhà cung cấp lấy từ tài khoản đang đăng nhập (ADR-001). */
@Tag(name = "menu")
@RestController
@RequestMapping("/api/menu/dish-categories")
@RequiredArgsConstructor
public class DishCategoryController {

    private final DishCategoryService service;

    @Operation(summary = "UC-25 Danh mục nhóm món, sắp theo mã")
    @GetMapping
    public List<DishCategoryResponse> list() {
        return service.list(supplierId());
    }

    @Operation(summary = "UC-25 Thêm nhóm món")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DishCategoryResponse create(@Validated({Default.class, OnCreate.class}) @RequestBody DishCategoryRequest request) {
        return service.create(supplierId(), request);
    }

    @Operation(summary = "UC-25 Sửa tên nhóm món (mã không đổi)")
    @PutMapping("/{id}")
    public DishCategoryResponse rename(@PathVariable long id, @Valid @RequestBody DishCategoryRequest request) {
        return service.rename(supplierId(), id, request);
    }

    @Operation(summary = "UC-25 Ngừng dùng nhóm món")
    @PostMapping("/{id}/deactivate")
    public DishCategoryResponse deactivate(@PathVariable long id) {
        return service.deactivate(supplierId(), id);
    }

    @Operation(summary = "UC-25 Dùng lại nhóm món")
    @PostMapping("/{id}/activate")
    public DishCategoryResponse activate(@PathVariable long id) {
        return service.activate(supplierId(), id);
    }

    private static long supplierId() {
        return CurrentUser.get().supplierId();
    }
}
