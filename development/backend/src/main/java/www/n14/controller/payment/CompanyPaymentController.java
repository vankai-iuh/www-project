package www.n14.controller.payment;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.payment.PaymentViews.CreatePaymentRequest;
import www.n14.dto.payment.PaymentViews.Ledger;
import www.n14.dto.payment.PaymentViews.PaymentCreated;
import www.n14.dto.payment.PaymentViews.PaymentInstruction;
import www.n14.dto.payment.StatementViews.StatementResult;
import www.n14.security.CurrentUser;
import www.n14.service.payment.LedgerService;
import www.n14.service.payment.PaymentService;

/** UC-22 bước 7, 8, luồng 5a, 8a phía doanh nghiệp (thiết kế đợt 8 mục 5.1, 5.2, 7.1, 11.3); vai trò COMPANY_ADMIN. */
@Tag(name = "payment")
@RestController
@RequestMapping("/api/company")
@RequiredArgsConstructor
public class CompanyPaymentController {

    private final PaymentService payments;
    private final LedgerService ledger;

    @Operation(summary = "UC-22 bước 7, 8 Tạo phiếu thanh toán")
    @PostMapping("/statements/{id}/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentCreated create(@PathVariable long id, @Valid @RequestBody CreatePaymentRequest request) {
        CurrentUser user = CurrentUser.get();
        return payments.create(user.companyId(), user.accountId(), id, request.methodId());
    }

    @Operation(summary = "UC-22 bước 8 Thông tin thanh toán của phiếu (mở lại hộp thoại)")
    @GetMapping("/payments/{id}/instruction")
    public PaymentInstruction instruction(@PathVariable long id) {
        return payments.instruction(CurrentUser.get().companyId(), id);
    }

    @Operation(summary = "UC-22 luồng 8a Xác nhận đã thanh toán (chế độ demo)")
    @PostMapping("/payments/{id}/simulate")
    public StatementResult simulate(@PathVariable long id) {
        CurrentUser user = CurrentUser.get();
        return payments.simulate(user.companyId(), user.accountId(), id);
    }

    @Operation(summary = "UC-22 luồng 5a Sổ đối soát của một hợp đồng")
    @GetMapping("/ledger")
    public Ledger ledger(@RequestParam long contractId, @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to) {
        return ledger.forCompany(CurrentUser.get().companyId(), contractId, from, to);
    }
}
