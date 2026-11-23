package www.n14.controller.menu;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
import org.springframework.web.multipart.MultipartFile;
import www.n14.dto.menu.DishDeactivationResponse;
import www.n14.dto.menu.DishRequest;
import www.n14.dto.menu.DishResponse;
import www.n14.dto.menu.OnCreate;
import www.n14.entity.menu.RecordStatus;
import www.n14.security.CurrentUser;
import www.n14.service.menu.DishService;

/** UC-25 ngân hàng món; chỉ SUPPLIER_ADMIN (SecurityConfig), nhà cung cấp lấy từ tài khoản đang đăng nhập (ADR-001). */
@Tag(name = "menu")
@RestController
@RequestMapping("/api/menu/dishes")
@RequiredArgsConstructor
public class DishController {

    private final DishService service;

    @Operation(summary = "UC-25 Danh sách món, sắp theo mã, lọc theo nhóm món và trạng thái")
    @GetMapping
    public List<DishResponse> list(@RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) RecordStatus status) {
        return service.list(supplierId(), categoryId, status);
    }

    @Operation(summary = "UC-25 Thêm món")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DishResponse create(@Validated({Default.class, OnCreate.class}) @RequestBody DishRequest request) {
        return service.create(supplierId(), request);
    }

    @Operation(summary = "UC-25 Sửa món (bỏ qua mã)")
    @PutMapping("/{id}")
    public DishResponse update(@PathVariable long id, @Valid @RequestBody DishRequest request) {
        return service.update(supplierId(), id, request);
    }

    @Operation(summary = "UC-25 Ngừng sử dụng món, trả các chỗ đang dùng món")
    @PostMapping("/{id}/deactivate")
    public DishDeactivationResponse deactivate(@PathVariable long id) {
        return service.deactivate(supplierId(), id);
    }

    @Operation(summary = "UC-25 Dùng lại món")
    @PostMapping("/{id}/activate")
    public DishResponse activate(@PathVariable long id) {
        return service.activate(supplierId(), id);
    }

    @Operation(summary = "UC-25 Xóa món chưa từng dùng trong thực đơn tuần")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(supplierId(), id);
    }

    @Operation(summary = "UC-25 Tải lên ảnh món (JPG, PNG, tối đa 5 MB)")
    @PostMapping(path = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DishResponse changeImage(@PathVariable long id, @RequestParam(required = false) MultipartFile file) {
        return service.changeImage(supplierId(), id, file);
    }

    @Operation(summary = "UC-25 Xem ảnh món")
    @GetMapping("/{id}/image")
    public ResponseEntity<Resource> image(@PathVariable long id) {
        return service.image(supplierId(), id);
    }

    private static long supplierId() {
        return CurrentUser.get().supplierId();
    }
}
