package www.n14.dto.supplier;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import www.n14.dto.account.WardResponse;
import www.n14.entity.supplier.SubmissionStatus;
import www.n14.entity.supplier.SupplierMenuPhoto;
import www.n14.entity.supplier.SupplierStatus;

/**
 * UC-11 bước 2: hồ sơ của nhà cung cấp đang đăng nhập. missingFields theo BR-11.11; foodSafetyCert.valid tính
 * lúc trả (BR-11.5). priceRange, samplePackages lấy từ UC-16, UC-28 (BR-11.3).
 */
public record SupplierProfileResponse(
        Long supplierId,
        String legalName,
        String taxCode,
        SupplierStatus status,
        Instant verifiedAt,
        String displayName,
        String avatarFileName,
        String businessContact,
        Integer minCapacity,
        Integer maxCapacity,
        boolean servesSavory,
        boolean servesVegetarian,
        Integer dailyOutput,
        Integer preparationLeadTimeHours,
        List<WardResponse> deliveryWards,
        List<MealTypeItem> mealTypes,
        KitchenInfo kitchen,
        FoodSafetyCert foodSafetyCert,
        List<MenuPhoto> menuPhotos,
        List<String> missingFields,
        LatestSubmission latestSubmission,
        Object priceRange,
        List<Object> samplePackages) {

    public record MealTypeItem(Long id, String name) {
    }

    public record KitchenInfo(String code, String name, String address, Long wardId, String wardName,
            Long provinceId, String provinceName) {
    }

    public record FoodSafetyCert(String fileName, LocalDate issuedOn, LocalDate expiresOn, boolean valid) {
    }

    public record MenuPhoto(Long id, String fileName) {

        public static MenuPhoto from(SupplierMenuPhoto p) {
            return new MenuPhoto(p.getId(), p.getFileName());
        }
    }

    /** reason chỉ có khi status là NEEDS_INFO (BR-11.10). */
    public record LatestSubmission(SubmissionStatus status, Instant submittedAt, String reason) {
    }
}
