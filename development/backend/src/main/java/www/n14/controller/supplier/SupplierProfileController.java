package www.n14.controller.supplier;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import www.n14.dto.account.MessageResponse;
import www.n14.dto.account.ResubmitVerificationRequest;
import www.n14.dto.supplier.FoodSafetyCertRequest;
import www.n14.dto.supplier.SupplierProfileRequest;
import www.n14.dto.supplier.SupplierProfileResponse;
import www.n14.dto.supplier.SupplierProfileResponse.MenuPhoto;
import www.n14.security.CurrentUser;
import www.n14.service.account.SupplierVerificationService;
import www.n14.service.supplier.SupplierProfileService;

/**
 * UC-11; /api/supplier/** chỉ cho SUPPLIER_ADMIN (SecurityConfig). Nhà cung cấp luôn lấy từ tài khoản đang đăng
 * nhập, không nhận từ request (ADR-001).
 */
@Tag(name = "supplier")
@RestController
@RequestMapping("/api/supplier")
@RequiredArgsConstructor
public class SupplierProfileController {

    private final SupplierProfileService profiles;
    private final SupplierVerificationService verifications;

    @Operation(summary = "UC-11 Hồ sơ công khai của nhà cung cấp đang đăng nhập")
    @GetMapping("/profile")
    public SupplierProfileResponse profile() {
        return profiles.profile(supplierId());
    }

    @Operation(summary = "UC-11 Lưu hồ sơ công khai")
    @PutMapping("/profile")
    public MessageResponse update(@Valid @RequestBody SupplierProfileRequest request) {
        return profiles.update(supplierId(), request);
    }

    @Operation(summary = "UC-11 Tải lên ảnh đại diện (JPG, PNG, tối đa 5 MB)")
    @PostMapping(path = "/profile/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MessageResponse changeAvatar(@RequestParam(required = false) MultipartFile file) {
        return profiles.changeAvatar(supplierId(), file);
    }

    @Operation(summary = "UC-11 Xem ảnh đại diện")
    @GetMapping("/profile/avatar")
    public ResponseEntity<Resource> avatar() {
        return profiles.avatar(supplierId());
    }

    @Operation(summary = "UC-11 Thêm ảnh thực đơn mẫu (JPG, PNG, tối đa 5 MB, tối đa 10 ảnh)")
    @PostMapping(path = "/profile/menu-photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MenuPhoto addMenuPhoto(@RequestParam(required = false) MultipartFile file) {
        return profiles.addMenuPhoto(supplierId(), file);
    }

    @Operation(summary = "UC-11 Xem ảnh thực đơn mẫu")
    @GetMapping("/profile/menu-photos/{photoId}")
    public ResponseEntity<Resource> menuPhoto(@PathVariable long photoId) {
        return profiles.menuPhoto(supplierId(), photoId);
    }

    @Operation(summary = "UC-11 Xóa ảnh thực đơn mẫu")
    @DeleteMapping("/profile/menu-photos/{photoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMenuPhoto(@PathVariable long photoId) {
        profiles.deleteMenuPhoto(supplierId(), photoId);
    }

    @Operation(summary = "UC-11 Tải lên giấy chứng nhận an toàn thực phẩm kèm ngày cấp, ngày hết hạn")
    @PostMapping(path = "/profile/food-safety-cert", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MessageResponse changeFoodSafetyCert(@Valid @ModelAttribute FoodSafetyCertRequest request) {
        return profiles.changeFoodSafetyCert(supplierId(), request);
    }

    @Operation(summary = "UC-11 Tải giấy chứng nhận an toàn thực phẩm")
    @GetMapping("/profile/food-safety-cert")
    public ResponseEntity<Resource> foodSafetyCert() {
        return profiles.foodSafetyCert(supplierId());
    }

    @Operation(summary = "UC-11 Sửa thông tin pháp lý và gửi xác minh lại sau khi bị yêu cầu bổ sung")
    @PostMapping(path = "/verification/resubmit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MessageResponse resubmit(@Valid @ModelAttribute ResubmitVerificationRequest request) {
        return verifications.resubmit(supplierId(), request);
    }

    private static long supplierId() {
        return CurrentUser.get().supplierId();
    }
}
