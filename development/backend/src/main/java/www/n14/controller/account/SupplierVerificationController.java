package www.n14.controller.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.account.MessageResponse;
import www.n14.dto.account.PendingVerificationResponse;
import www.n14.dto.account.RejectVerificationRequest;
import www.n14.dto.account.SupplierVerificationDetailResponse;
import www.n14.dto.supplier.PublicSupplierProfile;
import www.n14.security.CurrentUser;
import www.n14.service.account.SupplierVerificationService;
import www.n14.service.supplier.SupplierSearchService;

/** UC-06; /api/admin/** chỉ cho PLATFORM_ADMIN (SecurityConfig). */
@Tag(name = "account")
@RestController
@RequestMapping("/api/admin/supplier-verifications")
@RequiredArgsConstructor
public class SupplierVerificationController {

    private final SupplierVerificationService service;
    private final SupplierSearchService search;

    @Operation(summary = "UC-06 Danh sách nhà cung cấp chờ xác minh")
    @GetMapping
    public List<PendingVerificationResponse> list() {
        return service.awaitingReview();
    }

    @Operation(summary = "UC-06 Hồ sơ và lịch sử xác minh của nhà cung cấp")
    @GetMapping("/{supplierId}")
    public SupplierVerificationDetailResponse detail(@PathVariable long supplierId) {
        return service.detail(supplierId);
    }

    @Operation(summary = "UC-06 Hồ sơ nhà cung cấp như Xem trước hồ sơ, kể cả khi chưa công khai")
    @GetMapping("/{supplierId}/profile")
    public PublicSupplierProfile profile(@PathVariable long supplierId) {
        return search.adminProfile(supplierId);
    }

    @Operation(summary = "UC-06 Ảnh đại diện của nhà cung cấp")
    @GetMapping("/{supplierId}/avatar")
    public ResponseEntity<Resource> avatar(@PathVariable long supplierId) {
        return search.adminAvatar(supplierId);
    }

    @Operation(summary = "UC-06 Ảnh thực đơn mẫu của nhà cung cấp")
    @GetMapping("/{supplierId}/menu-photos/{photoId}")
    public ResponseEntity<Resource> menuPhoto(@PathVariable long supplierId, @PathVariable long photoId) {
        return search.adminMenuPhoto(supplierId, photoId);
    }

    @Operation(summary = "UC-06 Tải giấy chứng nhận đăng ký kinh doanh của một lần gửi")
    @GetMapping("/{supplierId}/submissions/{submissionId}/business-license")
    public ResponseEntity<Resource> businessLicense(@PathVariable long supplierId, @PathVariable long submissionId) {
        return service.businessLicense(supplierId, submissionId);
    }

    @Operation(summary = "UC-06 Tải giấy chứng nhận an toàn thực phẩm")
    @GetMapping("/{supplierId}/food-safety-cert")
    public ResponseEntity<Resource> foodSafetyCert(@PathVariable long supplierId) {
        return service.foodSafetyCert(supplierId);
    }

    @Operation(summary = "UC-06 Xác minh nhà cung cấp")
    @PostMapping("/{supplierId}/submissions/{submissionId}/verify")
    public MessageResponse verify(@PathVariable long supplierId, @PathVariable long submissionId) {
        return service.verify(supplierId, submissionId, CurrentUser.get().accountId());
    }

    @Operation(summary = "UC-06 Từ chối, yêu cầu nhà cung cấp bổ sung hồ sơ")
    @PostMapping("/{supplierId}/submissions/{submissionId}/reject")
    public MessageResponse reject(@PathVariable long supplierId, @PathVariable long submissionId,
            @Valid @RequestBody RejectVerificationRequest request) {
        return service.requestInfo(supplierId, submissionId, request.reason(), CurrentUser.get().accountId());
    }
}
