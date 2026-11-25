package www.n14.controller.order;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.order.OrderViews.DeliverRequest;
import www.n14.dto.order.OrderViews.OrderDetail;
import www.n14.dto.order.OrderViews.OrderResult;
import www.n14.dto.order.OrderViews.SupplierOrders;
import www.n14.security.CurrentUser;
import www.n14.service.order.DeliveryService;

/** UC-37 Giao hàng (thiết kế đợt 7 mục 10.3); vai trò SUPPLIER_ADMIN (SecurityConfig). */
@Tag(name = "order")
@RestController
@RequestMapping("/api/supplier/orders")
@RequiredArgsConstructor
public class SupplierOrderController {

    private final DeliveryService service;

    @Operation(summary = "UC-37 bước 1, 2 Phiếu giao nhận của ngày, kèm đơn tồn ngày trước")
    @GetMapping
    public SupplierOrders list(@RequestParam(required = false) LocalDate date) {
        return service.supplierOrders(CurrentUser.get().supplierId(), date);
    }

    @Operation(summary = "UC-37 Phiếu giao nhận")
    @GetMapping("/{id}")
    public OrderDetail detail(@PathVariable long id) {
        return service.supplierOrder(CurrentUser.get().supplierId(), id);
    }

    @Operation(summary = "UC-37 bước 3, 4 Xuất giao")
    @PostMapping("/{id}/dispatch")
    public OrderResult dispatch(@PathVariable long id) {
        return service.dispatch(CurrentUser.get().supplierId(), id);
    }

    @Operation(summary = "UC-37 bước 5, 6 Đã giao")
    @PostMapping("/{id}/deliver")
    public OrderResult deliver(@PathVariable long id, @Valid @RequestBody DeliverRequest request) {
        return service.deliver(CurrentUser.get().supplierId(), id, request);
    }

    @Operation(summary = "UC-37 luồng 3a Đánh dấu hoàn thành")
    @PostMapping("/{id}/complete")
    public OrderResult complete(@PathVariable long id) {
        return service.complete(CurrentUser.get().supplierId(), id);
    }
}
