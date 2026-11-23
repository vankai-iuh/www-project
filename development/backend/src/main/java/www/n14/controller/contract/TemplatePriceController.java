package www.n14.controller.contract;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.contract.TemplatePriceRequest;
import www.n14.dto.contract.TemplatePriceRow;
import www.n14.dto.contract.TemplatePriceSaved;
import www.n14.security.CurrentUser;
import www.n14.service.contract.TemplatePriceService;

/** UC-16 luồng 1a; /api/supplier/** chỉ cho SUPPLIER_ADMIN, nhà cung cấp lấy từ tài khoản đang đăng nhập. */
@Tag(name = "contract")
@RestController
@RequestMapping("/api/supplier/template-prices")
@RequiredArgsConstructor
public class TemplatePriceController {

    private final TemplatePriceService templatePrices;

    @Operation(summary = "UC-16 1a.2 Bảng giá mẫu: gói mẫu chưa xóa kèm giá mẫu")
    @GetMapping
    public List<TemplatePriceRow> list() {
        return templatePrices.list(CurrentUser.get().supplierId());
    }

    @Operation(summary = "UC-16 1a.3 Lưu bảng giá mẫu (thay cả tập)")
    @PutMapping
    public TemplatePriceSaved save(@Valid @RequestBody TemplatePriceRequest request) {
        return templatePrices.save(CurrentUser.get().supplierId(), request);
    }
}
