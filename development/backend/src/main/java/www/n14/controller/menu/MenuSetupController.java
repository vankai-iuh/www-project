package www.n14.controller.menu;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import www.n14.dto.menu.MenuSetup;
import www.n14.dto.menu.PackageOptions;
import www.n14.dto.menu.ServingMenuDetail;
import www.n14.dto.menu.ServingMenuRequest;
import www.n14.dto.menu.ServingMenuResult;
import www.n14.dto.menu.ShiftRequest;
import www.n14.dto.menu.ShiftResult;
import www.n14.security.CurrentUser;
import www.n14.service.menu.MenuSetupService;

/** UC-26 ca ăn, UC-27 thực đơn phục vụ (thiết kế đợt 6 mục 10.2, 10.3); chỉ SUPPLIER_ADMIN (SecurityConfig). */
@Tag(name = "menu")
@RestController
@RequestMapping("/api/supplier")
@RequiredArgsConstructor
public class MenuSetupController {

    private final MenuSetupService service;

    @Operation(summary = "UC-26 bước 2 Khung thực đơn của hợp đồng: phạm vi, ca, thực đơn phục vụ")
    @GetMapping("/contracts/{contractId}/setup")
    public MenuSetup setup(@PathVariable long contractId) {
        return service.setup(supplierId(), contractId);
    }

    @Operation(summary = "UC-26 bước 3 đến 6 Thêm ca")
    @PostMapping("/contracts/{contractId}/shifts")
    @ResponseStatus(HttpStatus.CREATED)
    public ShiftResult createShift(@PathVariable long contractId, @Valid @RequestBody ShiftRequest request) {
        return service.createShift(supplierId(), contractId, request);
    }

    @Operation(summary = "UC-26 luồng 3a Sửa giờ ca")
    @PutMapping("/shifts/{id}")
    public ShiftResult updateShift(@PathVariable long id, @Valid @RequestBody ShiftRequest request) {
        return service.updateShift(supplierId(), id, request);
    }

    @Operation(summary = "UC-26 luồng 3b Xóa ca cùng các thực đơn phục vụ")
    @DeleteMapping("/shifts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteShift(@PathVariable long id) {
        service.deleteShift(supplierId(), id);
    }

    @Operation(summary = "UC-27 bước 2 Gói chọn được cho ca")
    @GetMapping("/shifts/{shiftId}/package-options")
    public PackageOptions packageOptions(@PathVariable long shiftId) {
        return service.packageOptions(supplierId(), shiftId);
    }

    @Operation(summary = "UC-27 bước 3 đến 6 Thêm thực đơn phục vụ")
    @PostMapping("/shifts/{shiftId}/serving-menus")
    @ResponseStatus(HttpStatus.CREATED)
    public ServingMenuResult createServingMenu(@PathVariable long shiftId, @RequestBody ServingMenuRequest request) {
        return service.createServingMenu(supplierId(), shiftId, request);
    }

    @Operation(summary = "UC-27 luồng 3a Xem thực đơn phục vụ")
    @GetMapping("/serving-menus/{id}")
    public ServingMenuDetail getServingMenu(@PathVariable long id) {
        return service.getServingMenu(supplierId(), id);
    }

    @Operation(summary = "UC-27 luồng 3a Sửa thực đơn phục vụ")
    @PutMapping("/serving-menus/{id}")
    public ServingMenuResult updateServingMenu(@PathVariable long id, @RequestBody ServingMenuRequest request) {
        return service.updateServingMenu(supplierId(), id, request);
    }

    @Operation(summary = "UC-27 luồng 3a Xóa thực đơn phục vụ (xóa mềm)")
    @DeleteMapping("/serving-menus/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteServingMenu(@PathVariable long id) {
        service.deleteServingMenu(supplierId(), id);
    }

    private static long supplierId() {
        return CurrentUser.get().supplierId();
    }
}
