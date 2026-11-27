package www.n14.controller.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.account.PortalContentDtos.PortalContentRequest;
import www.n14.dto.account.PortalContentDtos.PortalContentResult;
import www.n14.dto.account.PortalContentDtos.PortalContentView;
import www.n14.entity.account.PortalTexts;
import www.n14.security.CurrentUser;
import www.n14.service.account.PortalContentService;

/** Trang giới thiệu cho khách: đọc công khai; sửa dưới /api/admin/** chỉ cho PLATFORM_ADMIN (SecurityConfig). */
@Tag(name = "account")
@RestController
@RequiredArgsConstructor
public class PortalContentController {

    private final PortalContentService service;

    @Operation(summary = "Nội dung trang giới thiệu cho khách")
    @GetMapping("/api/public/portal-content")
    public PortalTexts publicContent() {
        return service.publicContent();
    }

    @Operation(summary = "Quản trị xem nội dung trang giới thiệu kèm phiên bản")
    @GetMapping("/api/admin/portal-content")
    public PortalContentView adminView() {
        return service.adminView();
    }

    @Operation(summary = "Quản trị lưu nội dung trang giới thiệu (409 khi phiên bản đã cũ)")
    @PutMapping("/api/admin/portal-content")
    public PortalContentResult save(@Valid @RequestBody PortalContentRequest request) {
        return service.save(request, CurrentUser.get().accountId());
    }
}
