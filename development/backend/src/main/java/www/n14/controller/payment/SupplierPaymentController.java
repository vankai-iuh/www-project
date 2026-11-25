package www.n14.controller.payment;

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
import www.n14.dto.payment.PaymentViews.Ledger;
import www.n14.dto.payment.PaymentViews.RecordRequest;
import www.n14.dto.payment.PaymentViews.VoidRequest;
import www.n14.dto.payment.StatementViews.StatementResult;
import www.n14.security.CurrentUser;
import www.n14.service.payment.LedgerService;
import www.n14.service.payment.PaymentService;

/** UC-22 bước 9, 10, luồng 5a, 10a phía nhà cung cấp (thiết kế đợt 8 mục 5.3, 5.4, 7.1, 11.2); vai trò SUPPLIER_ADMIN. */
@Tag(name = "payment")
@RestController
@RequestMapping("/api/supplier")
@RequiredArgsConstructor
public class SupplierPaymentController {

    private final PaymentService payments;
    private final LedgerService ledger;

    @Operation(summary = "UC-22 bước 9, 10 Xác nhận đã thu")
    @PostMapping("/payments/{id}/record")
    public StatementResult record(@PathVariable long id, @Valid @RequestBody RecordRequest request) {
        CurrentUser user = CurrentUser.get();
        return payments.record(user.supplierId(), user.accountId(), id, request);
    }

    @Operation(summary = "UC-22 luồng 10a Hủy lần thu")
    @PostMapping("/payments/{id}/void")
    public StatementResult voidPayment(@PathVariable long id, @Valid @RequestBody VoidRequest request) {
        CurrentUser user = CurrentUser.get();
        return payments.voidPayment(user.supplierId(), user.accountId(), id, request.reason());
    }

    @Operation(summary = "UC-22 luồng 5a Sổ đối soát của một hợp đồng")
    @GetMapping("/ledger")
    public Ledger ledger(@RequestParam long contractId, @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to) {
        return ledger.forSupplier(CurrentUser.get().supplierId(), contractId, from, to);
    }
}
