package www.n14.controller.order;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.order.OrderViews.OrderDetail;
import www.n14.dto.order.OrderViews.OrderRegistration;
import www.n14.dto.order.OrderViews.OrderResult;
import www.n14.dto.order.OrderViews.OrderRow;
import www.n14.dto.order.OrderViews.ReceiveRequest;
import www.n14.security.CurrentUser;
import www.n14.service.order.DeliveryService;

/** UC-38 Xác nhận nhận hàng (thiết kế đợt 7 mục 10.4); vai trò COMPANY_ADMIN (SecurityConfig). */
@Tag(name = "order")
@RestController
@RequestMapping("/api/company/orders")
@RequiredArgsConstructor
public class CompanyOrderController {

    private final DeliveryService service;

    @Operation(summary = "UC-38 bước 1 Đơn hàng của ngày")
    @GetMapping
    public List<OrderRow> list(@RequestParam(required = false) LocalDate date) {
        return service.companyOrders(CurrentUser.get().companyId(), date);
    }

    @Operation(summary = "UC-38 bước 2 Chi tiết đơn")
    @GetMapping("/{id}")
    public OrderDetail detail(@PathVariable long id) {
        return service.companyOrder(CurrentUser.get().companyId(), id);
    }

    @Operation(summary = "UC-38 luồng 2a Danh sách nhân viên đặt trong đơn")
    @GetMapping("/{id}/registrations")
    public List<OrderRegistration> registrations(@PathVariable long id) {
        return service.companyOrderRegistrations(CurrentUser.get().companyId(), id);
    }

    @Operation(summary = "UC-38 bước 3 đến 5, luồng 1a Xác nhận nhận hàng")
    @PostMapping("/{id}/receive")
    public OrderResult receive(@PathVariable long id, @Valid @RequestBody ReceiveRequest request) {
        CurrentUser user = CurrentUser.get();
        return service.receive(user.companyId(), user.accountId(), id, request);
    }
}
