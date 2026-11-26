package www.n14.controller.payment;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.payment.StatementViews.StatementDetail;
import www.n14.dto.payment.StatementViews.StatementRow;
import www.n14.security.CurrentUser;
import www.n14.service.payment.StatementService;

/** UC-22 bước 5, 6 phía doanh nghiệp (thiết kế đợt 8 mục 4, 11.3); vai trò COMPANY_ADMIN. */
@Tag(name = "payment")
@RestController
@RequestMapping("/api/company/statements")
@RequiredArgsConstructor
public class CompanyStatementController {

    private final StatementService service;

    @Operation(summary = "UC-22 Danh sách bảng kê đã gửi; partnerId là id nhà cung cấp")
    @GetMapping
    public List<StatementRow> list(@RequestParam(required = false) String status,
            @RequestParam(required = false) Long partnerId) {
        return service.companyList(CurrentUser.get().companyId(), status, partnerId);
    }

    @Operation(summary = "UC-22 bước 5, 6 Chi tiết bảng kê")
    @GetMapping("/{id}")
    public StatementDetail detail(@PathVariable long id) {
        return service.companyDetail(CurrentUser.get().companyId(), id);
    }
}
