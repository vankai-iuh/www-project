package www.n14.dto.supplier;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import www.n14.dto.account.WardResponse;

/**
 * UC-12 bước 6. Không chứa mã số thuế, tên pháp lý, giấy phép, người liên hệ đăng ký, trạng thái nội bộ.
 * pendingInvitationId chỉ có khi relation là PENDING_INVITATION.
 */
public record PublicSupplierProfile(Long id, String displayName, boolean hasAvatar, String businessContact,
        List<WardResponse> deliveryWards, Integer minCapacity, Integer maxCapacity, boolean servesSavory, boolean servesVegetarian,
        List<String> mealTypes, PublicKitchen kitchen, List<Long> menuPhotoIds, Instant verifiedAt,
        boolean foodSafetyCertValid, List<PublicSamplePackage> samplePackages, BigDecimal minPrice,
        BigDecimal maxPrice, Relation relation, Long pendingInvitationId) {

    /** GUEST: người gọi không phải Admin doanh nghiệp, không có nút mời. */
    public enum Relation { GUEST, NONE, PENDING_INVITATION, PARTNER }

    /** address là địa chỉ đầy đủ của bếp; prepTimeNote là thời gian chuẩn bị đơn, vd "24 giờ". */
    public record PublicKitchen(String name, String address, String wardName, Integer dailyOutput,
            String prepTimeNote) {
    }

    /** structureSummary: mỗi phần một dòng, vd "Phần mặn: Món mặn (chọn 1/2), Canh". */
    public record PublicSamplePackage(String code, String name, List<String> structureSummary,
            BigDecimal samplePrice) {
    }
}
