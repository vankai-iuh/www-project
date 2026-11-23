package www.n14.dto.supplier;

/** UC-13 bước 2: thông tin doanh nghiệp từ hồ sơ, người liên hệ từ tài khoản đang đăng nhập. */
public record InvitationPrefill(PrefillSupplier supplier, PrefillCompany company, ContactInfo contact) {

    public record PrefillSupplier(Long id, String displayName) {
    }

    public record PrefillCompany(String legalName, String taxCode, String address) {
    }
}
