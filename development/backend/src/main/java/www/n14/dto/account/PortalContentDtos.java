package www.n14.dto.account;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import www.n14.entity.account.PortalTexts;

/** Đọc, lưu nội dung trang giới thiệu (design/ui/cong-thong-tin-khach.md mục 10). */
public final class PortalContentDtos {

    private PortalContentDtos() {}

    /** Màn hình quản trị: nội dung kèm phiên bản để chống ghi đè (NFR-14). */
    public record PortalContentView(PortalTexts content, long version, Instant updatedAt, String updatedByName) {}

    public record PortalContentRequest(@NotNull(message = "Vui lòng nhập nội dung.") @Valid PortalTexts content, @NotNull Long version) {}

    public record PortalContentResult(PortalContentView portal, String message) {}
}
