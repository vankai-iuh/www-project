package www.n14.controller.menu;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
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
import www.n14.dto.menu.OnCreate;
import www.n14.dto.menu.StructureItemRequest;
import www.n14.dto.menu.StructureItemResponse;
import www.n14.entity.menu.RecordStatus;
import www.n14.security.CurrentUser;
import www.n14.service.menu.StructureItemService;

/** UC-28 danh mục cơ cấu món (luồng 8a, BR-28.9); chỉ SUPPLIER_ADMIN, nhà cung cấp lấy từ tài khoản đang đăng nhập. */
@Tag(name = "menu")
@RestController
@RequestMapping("/api/menu/structure-items")
@RequiredArgsConstructor
public class StructureItemController {

    private final StructureItemService service;

    @Operation(summary = "UC-28 Danh mục cơ cấu món, sắp theo mã nhóm rồi id, lọc theo nhóm và trạng thái")
    @GetMapping
    public List<StructureItemResponse> list(@RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) RecordStatus status) {
        return service.list(supplierId(), categoryId, status);
    }

    @Operation(summary = "UC-28 Thêm cơ cấu món (luồng 8a)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StructureItemResponse create(
            @Validated({Default.class, OnCreate.class}) @RequestBody StructureItemRequest request) {
        return service.create(supplierId(), request);
    }

    @Operation(summary = "UC-28 Đổi tên cơ cấu món đang dùng")
    @PutMapping("/{id}")
    public StructureItemResponse rename(@PathVariable long id, @Valid @RequestBody StructureItemRequest request) {
        return service.rename(supplierId(), id, request);
    }

    @Operation(summary = "UC-28 Ngừng dùng cơ cấu món")
    @PostMapping("/{id}/deactivate")
    public StructureItemResponse deactivate(@PathVariable long id) {
        return service.deactivate(supplierId(), id);
    }

    @Operation(summary = "UC-28 Dùng lại cơ cấu món")
    @PostMapping("/{id}/activate")
    public StructureItemResponse activate(@PathVariable long id) {
        return service.activate(supplierId(), id);
    }

    @Operation(summary = "UC-28 Xóa cơ cấu món chưa dùng")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(supplierId(), id);
    }

    private static long supplierId() {
        return CurrentUser.get().supplierId();
    }
}
