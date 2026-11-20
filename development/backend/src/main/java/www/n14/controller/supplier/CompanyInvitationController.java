package www.n14.controller.supplier;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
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
import www.n14.dto.supplier.InvitationCreated;
import www.n14.dto.supplier.InvitationPrefill;
import www.n14.dto.supplier.InvitationRequest;
import www.n14.dto.supplier.SentInvitation;
import www.n14.security.CurrentUser;
import www.n14.service.supplier.InvitationService;

/** UC-13; /api/company/** chỉ cho COMPANY_ADMIN (SecurityConfig), doanh nghiệp lấy từ tài khoản đang đăng nhập. */
@Tag(name = "supplier")
@RestController
@RequestMapping("/api/company/invitations")
@RequiredArgsConstructor
public class CompanyInvitationController {

    private final InvitationService invitations;

    @Operation(summary = "UC-13 Kiểm điều kiện gửi và dữ liệu điền sẵn")
    @GetMapping("/prefill")
    public InvitationPrefill prefill(@RequestParam long supplierId) {
        CurrentUser me = CurrentUser.get();
        return invitations.prefill(me.companyId(), me.accountId(), supplierId);
    }

    @Operation(summary = "UC-13 Gửi lời mời hợp tác")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InvitationCreated send(@Valid @RequestBody InvitationRequest request) {
        return invitations.send(companyId(), request);
    }

    @Operation(summary = "UC-13 Lời mời đã gửi; status: PENDING, ACCEPTED, DECLINED, CANCELLED, trống là tất cả")
    @GetMapping
    public List<SentInvitation> sent(@RequestParam(required = false) String status) {
        return invitations.sent(companyId(), status);
    }

    @Operation(summary = "UC-13 luồng 1a Hủy lời mời đang chờ")
    @PostMapping("/{id}/cancel")
    public SentInvitation cancel(@PathVariable long id) {
        return invitations.cancel(companyId(), id);
    }

    private static long companyId() {
        return CurrentUser.get().companyId();
    }
}
