package www.n14.entity.account;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Câu chữ của trang giới thiệu, lưu JSON trong portal_content.content (V26, design/ui/cong-thong-tin-khach.md mục 10).
 * Tiêu đề khối và nhãn nút cố định trong mã giao diện. Record con có tiền tố Portal để springdoc không gộp schema trùng tên.
 */
public record PortalTexts(
        @NotNull(message = REQUIRED) @Valid PortalHome home,
        @NotNull(message = REQUIRED) @Valid PortalForCompanies forCompanies,
        @NotNull(message = REQUIRED) @Valid PortalForSuppliers forSuppliers,
        @NotNull(message = REQUIRED) @Valid PortalFooter footer) {

    static final String REQUIRED = "Vui lòng nhập nội dung.";
    static final String TOO_LONG = "Tối đa {max} ký tự.";
    static final String ITEMS = "Cần từ {min} đến {max} mục.";

    public record PortalHome(
            @NotBlank(message = REQUIRED) @Size(max = 150, message = TOO_LONG) String heroTitle,
            @NotBlank(message = REQUIRED) @Size(max = 500, message = TOO_LONG) String heroLead,
            @NotNull(message = REQUIRED) @Size(min = 1, max = 9, message = ITEMS) List<@NotNull @Valid PortalStep> steps,
            @NotNull(message = REQUIRED) @Valid PortalAudience company,
            @NotNull(message = REQUIRED) @Valid PortalAudience employee,
            @NotNull(message = REQUIRED) @Valid PortalAudience supplier,
            @NotNull(message = REQUIRED) @Size(max = 20, message = ITEMS) List<@NotNull @Valid PortalFaq> faq) {}

    public record PortalStep(
            @NotBlank(message = REQUIRED) @Size(max = 100, message = TOO_LONG) String title,
            @NotBlank(message = REQUIRED) @Size(max = 300, message = TOO_LONG) String text) {}

    /** Ba thẻ "Dành cho ai"; note là dòng chữ phụ dưới danh sách, có thể trống. */
    public record PortalAudience(
            @NotNull(message = REQUIRED) @Size(min = 1, max = 6, message = ITEMS)
            List<@NotBlank(message = REQUIRED) @Size(max = 150, message = TOO_LONG) String> points,
            @Size(max = 300, message = TOO_LONG) String note) {}

    public record PortalFaq(
            @NotBlank(message = REQUIRED) @Size(max = 200, message = TOO_LONG) String question,
            @NotBlank(message = REQUIRED) @Size(max = 1000, message = TOO_LONG) String answer) {}

    public record PortalForCompanies(
            @NotBlank(message = REQUIRED) @Size(max = 500, message = TOO_LONG) String lead,
            @NotNull(message = REQUIRED) @Size(min = 1, max = 12, message = ITEMS)
            List<@NotBlank(message = REQUIRED) @Size(max = 300, message = TOO_LONG) String> steps,
            @NotBlank(message = REQUIRED) @Size(max = 150, message = TOO_LONG) String highlightTitle,
            @NotBlank(message = REQUIRED) @Size(max = 500, message = TOO_LONG) String highlightText,
            @NotBlank(message = REQUIRED) @Size(max = 150, message = TOO_LONG) String ctaTitle) {}

    public record PortalForSuppliers(
            @NotBlank(message = REQUIRED) @Size(max = 500, message = TOO_LONG) String lead,
            @NotNull(message = REQUIRED) @Size(min = 1, max = 12, message = ITEMS)
            List<@NotBlank(message = REQUIRED) @Size(max = 300, message = TOO_LONG) String> steps,
            @Size(max = 300, message = TOO_LONG) String note,
            @NotBlank(message = REQUIRED) @Size(max = 150, message = TOO_LONG) String ctaTitle) {}

    public record PortalFooter(
            @NotBlank(message = REQUIRED) @Size(max = 300, message = TOO_LONG) String description,
            @Size(max = 300, message = TOO_LONG) String bottomNote) {}
}
