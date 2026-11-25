package www.n14.controller.menu;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
import www.n14.dto.menu.WeeklyContract;
import www.n14.dto.menu.WeeklyMenuDetail;
import www.n14.dto.menu.WeeklyMenuResults.CellRequest;
import www.n14.dto.menu.WeeklyMenuResults.CellResult;
import www.n14.dto.menu.WeeklyMenuResults.CreateWeeklyMenuRequest;
import www.n14.dto.menu.WeeklyMenuResults.SyncPreview;
import www.n14.dto.menu.WeeklyMenuResults.WeeklyMenuCreated;
import www.n14.dto.menu.WeeklyMenuResults.WeeklyMenuResult;
import www.n14.dto.menu.WeeklyMenuRow;
import www.n14.security.CurrentUser;
import www.n14.service.menu.WeeklyMenuService;

/** UC-29 Lập và công bố thực đơn tuần (thiết kế đợt 6 mục 10.4); chỉ SUPPLIER_ADMIN (SecurityConfig). */
@Tag(name = "menu")
@RestController
@RequestMapping("/api/supplier")
@RequiredArgsConstructor
public class WeeklyMenuController {

    private final WeeklyMenuService service;

    @Operation(summary = "UC-29 bước 1 Hợp đồng lập được thực đơn tuần")
    @GetMapping("/weekly-menus/contracts")
    public List<WeeklyContract> contracts() {
        return service.contracts(CurrentUser.get().supplierId());
    }

    @Operation(summary = "UC-29 luồng 1a Các tuần đã khởi tạo của hợp đồng")
    @GetMapping("/contracts/{contractId}/weekly-menus")
    public List<WeeklyMenuRow> list(@PathVariable long contractId) {
        return service.list(CurrentUser.get().supplierId(), contractId);
    }

    @Operation(summary = "UC-29 bước 1, 2 Khởi tạo thực đơn tuần")
    @PostMapping("/contracts/{contractId}/weekly-menus")
    @ResponseStatus(HttpStatus.CREATED)
    public WeeklyMenuCreated create(@PathVariable long contractId, @RequestBody CreateWeeklyMenuRequest request) {
        return service.create(CurrentUser.get().supplierId(), contractId, request.weekStart());
    }

    @Operation(summary = "UC-29 bước 3 Lưới thực đơn tuần")
    @GetMapping("/weekly-menus/{id}")
    public WeeklyMenuDetail get(@PathVariable long id) {
        return service.get(CurrentUser.get().supplierId(), id);
    }

    @Operation(summary = "UC-29 bước 4, 5, luồng 4a Điền hoặc đổi món của một ô")
    @PutMapping("/weekly-menus/{id}/cells/{cellId}")
    public CellResult updateCell(@PathVariable long id, @PathVariable long cellId, @RequestBody CellRequest request) {
        CurrentUser user = CurrentUser.get();
        return service.updateCell(user.supplierId(), user.accountId(), id, cellId, request.dishId());
    }

    @Operation(summary = "UC-29 bước 6, 7 Công bố thực đơn tuần")
    @PostMapping("/weekly-menus/{id}/publish")
    public WeeklyMenuResult publish(@PathVariable long id) {
        return service.publish(CurrentUser.get().supplierId(), id);
    }

    @Operation(summary = "UC-29 luồng 4b Bản xem trước Cập nhật cấu hình mới nhất")
    @GetMapping("/weekly-menus/{id}/sync-preview")
    public SyncPreview syncPreview(@PathVariable long id) {
        return service.syncPreview(CurrentUser.get().supplierId(), id);
    }

    @Operation(summary = "UC-29 luồng 4b Áp dụng Cập nhật cấu hình mới nhất")
    @PostMapping("/weekly-menus/{id}/sync")
    public WeeklyMenuResult sync(@PathVariable long id) {
        return service.sync(CurrentUser.get().supplierId(), id);
    }
}
