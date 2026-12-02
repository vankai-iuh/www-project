package www.n14.controller.supplier;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.supplier.PublicSupplierProfile;
import www.n14.dto.supplier.SupplierSearchResponse;
import www.n14.security.CurrentUser;
import www.n14.service.supplier.SupplierSearchService;

/** UC-12; /api/public/** cho mọi người, có token hợp lệ thì đọc người gọi (SecurityConfig). */
@Tag(name = "supplier")
@RestController
@RequestMapping("/api/public/suppliers")
@RequiredArgsConstructor
public class PublicSupplierController {

    private final SupplierSearchService search;

    @Operation(summary = "UC-12 Tìm nhà cung cấp; wardId rỗng là mọi khu vực, không gửi là khu vực mặc định")
    @GetMapping
    public SupplierSearchResponse search(@RequestParam(required = false) String q,
            @RequestParam(required = false) String wardId, @RequestParam(required = false) Long provinceId,
            @RequestParam(required = false) Integer minCapacity,
            @RequestParam(required = false) Boolean vegetarian, @RequestParam(required = false) Long mealTypeId,
            @RequestParam(required = false) BigDecimal maxPrice, @RequestParam(required = false) String sort,
            @RequestParam(required = false) Boolean interpret, @RequestParam(defaultValue = "0") int page) {
        return search.search(caller(), q, wardId, provinceId, minCapacity, vegetarian, mealTypeId, maxPrice, sort, interpret,
                page);
    }

    @Operation(summary = "UC-12 Hồ sơ công khai của nhà cung cấp")
    @GetMapping("/{id}")
    public PublicSupplierProfile profile(@PathVariable long id) {
        return search.profile(caller(), id);
    }

    @Operation(summary = "UC-12 Ảnh đại diện")
    @GetMapping("/{id}/avatar")
    public ResponseEntity<Resource> avatar(@PathVariable long id) {
        return search.avatar(caller(), id);
    }

    @Operation(summary = "UC-12 Ảnh thực đơn mẫu")
    @GetMapping("/{id}/menu-photos/{photoId}")
    public ResponseEntity<Resource> menuPhoto(@PathVariable long id, @PathVariable long photoId) {
        return search.menuPhoto(caller(), id, photoId);
    }

    private static CurrentUser caller() {
        return CurrentUser.find().orElse(null);
    }
}
