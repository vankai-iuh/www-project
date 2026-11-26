package www.n14.controller.payment;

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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.payment.PaymentMethodViews.BankView;
import www.n14.dto.payment.PaymentMethodViews.PaymentMethodRequest;
import www.n14.dto.payment.PaymentMethodViews.PaymentMethodResult;
import www.n14.dto.payment.PaymentMethodViews.PaymentMethodView;
import www.n14.entity.payment.PaymentMethodStatus;
import www.n14.security.CurrentUser;
import www.n14.service.payment.PaymentMethodService;

/** UC-22 luồng 5b (thiết kế đợt 8 mục 2, 11.2); vai trò SUPPLIER_ADMIN (SecurityConfig). */
@Tag(name = "payment")
@RestController
@RequestMapping("/api/supplier")
@RequiredArgsConstructor
public class SupplierPaymentMethodController {

    private final PaymentMethodService service;

    @Operation(summary = "UC-22 Danh mục ngân hàng kèm mã BIN")
    @GetMapping("/banks")
    public List<BankView> banks() {
        return service.banks();
    }

    @Operation(summary = "UC-22 luồng 5b Phương thức thanh toán")
    @GetMapping("/payment-methods")
    public List<PaymentMethodView> list() {
        return service.list(CurrentUser.get().supplierId());
    }

    @Operation(summary = "UC-22 luồng 5b Thêm phương thức")
    @PostMapping("/payment-methods")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentMethodResult create(@Valid @RequestBody PaymentMethodRequest request) {
        return service.create(CurrentUser.get().supplierId(), request);
    }

    @Operation(summary = "UC-22 luồng 5b Sửa phương thức chưa dùng")
    @PutMapping("/payment-methods/{id}")
    public PaymentMethodResult update(@PathVariable long id, @Valid @RequestBody PaymentMethodRequest request) {
        return service.update(CurrentUser.get().supplierId(), id, request);
    }

    @Operation(summary = "UC-22 luồng 5b Ngưng dùng")
    @PostMapping("/payment-methods/{id}/deactivate")
    public PaymentMethodResult deactivate(@PathVariable long id) {
        return service.setStatus(CurrentUser.get().supplierId(), id, PaymentMethodStatus.INACTIVE);
    }

    @Operation(summary = "UC-22 luồng 5b Dùng lại")
    @PostMapping("/payment-methods/{id}/activate")
    public PaymentMethodResult activate(@PathVariable long id) {
        return service.setStatus(CurrentUser.get().supplierId(), id, PaymentMethodStatus.ACTIVE);
    }

    @Operation(summary = "UC-22 luồng 5b Xóa phương thức chưa dùng")
    @DeleteMapping("/payment-methods/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(CurrentUser.get().supplierId(), id);
    }
}
