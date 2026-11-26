package www.n14.controller.contract;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.account.MessageResponse;
import www.n14.dto.contract.ContractResult;
import www.n14.dto.contract.TerminationInput;
import www.n14.dto.supplier.DeclineInvitationRequest;
import www.n14.entity.account.OrganizationType;
import www.n14.security.CurrentUser;
import www.n14.service.contract.TerminationService;

/** UC-21 phía nhà cung cấp (thiết kế đợt 9 mục 8); chỉ SUPPLIER_ADMIN. */
@Tag(name = "contract")
@RestController
@RequestMapping("/api/supplier")
@RequiredArgsConstructor
public class SupplierTerminationController {

    private static final OrganizationType SIDE = OrganizationType.SUPPLIER;

    private final TerminationService terminations;

    @Operation(summary = "UC-21 bước 3 đến 5, luồng 3a, 1b Gửi thông báo đơn phương, đề xuất chấm dứt hoặc đề xuất hủy")
    @PostMapping("/contracts/{id}/termination-requests")
    public ContractResult request(@PathVariable long id, @RequestBody(required = false) TerminationInput body) {
        CurrentUser me = CurrentUser.get();
        return terminations.request(SIDE, me.supplierId(), me.accountId(), id, body);
    }

    @Operation(summary = "UC-21 luồng 3a.3, 1b.3 Xác nhận đề xuất của bên kia")
    @PostMapping("/contracts/{id}/termination-requests/{requestId}/accept")
    public ContractResult accept(@PathVariable long id, @PathVariable long requestId) {
        CurrentUser me = CurrentUser.get();
        return terminations.accept(SIDE, me.supplierId(), me.accountId(), id, requestId);
    }

    @Operation(summary = "UC-21 luồng 3b, 1c Từ chối đề xuất của bên kia, kèm lý do")
    @PostMapping("/contracts/{id}/termination-requests/{requestId}/reject")
    public ContractResult reject(@PathVariable long id, @PathVariable long requestId,
            @RequestBody(required = false) DeclineInvitationRequest body) {
        CurrentUser me = CurrentUser.get();
        return terminations.reject(SIDE, me.supplierId(), me.accountId(), id, requestId, body == null ? null : body.reason());
    }

    @Operation(summary = "UC-21 luồng 3c, 6a Rút đề xuất hoặc rút lại thông báo đơn phương")
    @PostMapping("/contracts/{id}/termination-requests/{requestId}/withdraw")
    public ContractResult withdraw(@PathVariable long id, @PathVariable long requestId) {
        return terminations.withdraw(SIDE, CurrentUser.get().supplierId(), id, requestId);
    }

    @Operation(summary = "UC-21 luồng 1d Kết thúc quan hệ hợp tác")
    @PostMapping("/partners/{partnershipId}/end")
    public MessageResponse end(@PathVariable long partnershipId) {
        return terminations.endPartnership(SIDE, CurrentUser.get().supplierId(), partnershipId);
    }
}
