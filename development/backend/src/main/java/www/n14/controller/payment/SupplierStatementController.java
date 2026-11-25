package www.n14.controller.payment;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.payment.StatementViews.BillablePeriod;
import www.n14.dto.payment.StatementViews.CreateStatementRequest;
import www.n14.dto.payment.StatementViews.DueDateRequest;
import www.n14.dto.payment.StatementViews.PendingStatements;
import www.n14.dto.payment.StatementViews.StatementDetail;
import www.n14.dto.payment.StatementViews.StatementResult;
import www.n14.dto.payment.StatementViews.StatementRow;
import www.n14.security.CurrentUser;
import www.n14.service.payment.StatementService;

/** UC-22 bước 1 đến 6, luồng 3a phía nhà cung cấp (thiết kế đợt 8 mục 3, 4, 11.2); vai trò SUPPLIER_ADMIN. */
@Tag(name = "payment")
@RestController
@RequestMapping("/api/supplier")
@RequiredArgsConstructor
public class SupplierStatementController {

    private final StatementService service;

    @Operation(summary = "UC-22 Danh sách bảng kê; status DRAFT, OPEN, OVERDUE, PAID; partnerId là id doanh nghiệp")
    @GetMapping("/statements")
    public List<StatementRow> list(@RequestParam(required = false) String status,
            @RequestParam(required = false) Long partnerId) {
        return service.supplierList(CurrentUser.get().supplierId(), status, partnerId);
    }

    @Operation(summary = "UC-22 Kỳ chờ lập bảng kê và bảng kê nháp")
    @GetMapping("/statements/pending")
    public PendingStatements pending() {
        return service.pending(CurrentUser.get().supplierId());
    }

    @Operation(summary = "UC-22 Chi tiết bảng kê")
    @GetMapping("/statements/{id}")
    public StatementDetail detail(@PathVariable long id) {
        return service.supplierDetail(CurrentUser.get().supplierId(), id);
    }

    @Operation(summary = "UC-22 luồng 3a Lưu hạn thanh toán của bảng kê nháp")
    @PutMapping("/statements/{id}/due-date")
    public StatementResult changeDueDate(@PathVariable long id, @Valid @RequestBody DueDateRequest request) {
        return service.changeDueDate(CurrentUser.get().supplierId(), id, request.dueDate());
    }

    @Operation(summary = "UC-22 bước 3, 4 Gửi bảng kê")
    @PostMapping("/statements/{id}/send")
    public StatementResult send(@PathVariable long id, @Valid @RequestBody DueDateRequest request) {
        CurrentUser user = CurrentUser.get();
        return service.send(user.supplierId(), user.accountId(), id, request.dueDate());
    }

    @Operation(summary = "UC-22 bước 1 Kỳ đã kết thúc còn đơn chưa vào bảng kê")
    @GetMapping("/contracts/{id}/billable-periods")
    public List<BillablePeriod> billablePeriods(@PathVariable long id) {
        return service.billablePeriods(CurrentUser.get().supplierId(), id);
    }

    @Operation(summary = "UC-22 bước 1, 2 Lập bảng kê nháp")
    @PostMapping("/contracts/{id}/statements")
    @ResponseStatus(HttpStatus.CREATED)
    public StatementResult create(@PathVariable long id, @Valid @RequestBody CreateStatementRequest request) {
        CurrentUser user = CurrentUser.get();
        return service.create(user.supplierId(), user.accountId(), id, request.periodStart());
    }
}
