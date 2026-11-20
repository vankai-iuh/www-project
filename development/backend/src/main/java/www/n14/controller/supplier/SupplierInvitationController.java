package www.n14.controller.supplier;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.supplier.DeclineInvitationRequest;
import www.n14.dto.supplier.InvitationDetail;
import www.n14.dto.supplier.NewInvitationCount;
import www.n14.dto.supplier.ReceivedInvitation;
import www.n14.security.CurrentUser;
import www.n14.service.supplier.InvitationService;

/** UC-14; /api/supplier/** chỉ cho SUPPLIER_ADMIN, nhà cung cấp lấy từ tài khoản đang đăng nhập. */
@Tag(name = "supplier")
@RestController
@RequestMapping("/api/supplier/invitations")
@RequiredArgsConstructor
public class SupplierInvitationController {

    private final InvitationService invitations;

    @Operation(summary = "UC-14 Lời mời nhận được; status như phía doanh nghiệp")
    @GetMapping
    public List<ReceivedInvitation> received(@RequestParam(required = false) String status) {
        return invitations.received(supplierId(), status);
    }

    @Operation(summary = "Số lời mời mới (SENT) cho trang tổng quan")
    @GetMapping("/new-count")
    public NewInvitationCount newCount() {
        return invitations.newCount(supplierId());
    }

    @Operation(summary = "UC-14 Chi tiết lời mời; lần mở đầu chuyển SENT sang VIEWED")
    @GetMapping("/{id}")
    public InvitationDetail detail(@PathVariable long id) {
        return invitations.detail(supplierId(), id);
    }

    @Operation(summary = "UC-14 Chấp nhận lời mời, tạo quan hệ hợp tác")
    @PostMapping("/{id}/accept")
    public InvitationDetail accept(@PathVariable long id) {
        return invitations.accept(supplierId(), id);
    }

    @Operation(summary = "UC-14 luồng 5a Từ chối lời mời kèm lý do")
    @PostMapping("/{id}/decline")
    public InvitationDetail decline(@PathVariable long id, @RequestBody DeclineInvitationRequest request) {
        return invitations.decline(supplierId(), id, request);
    }

    private static long supplierId() {
        return CurrentUser.get().supplierId();
    }
}
