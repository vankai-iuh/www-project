package www.n14.repository.menu;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.menu.MealPackage;
import www.n14.entity.menu.RecordStatus;

public interface MealPackageRepository extends JpaRepository<MealPackage, Long> {

    /** UC-28 bước 2: gói mẫu của nhà cung cấp, sắp theo mã, bỏ gói đã xóa. */
    @Query("""
            select p from MealPackage p
            where p.supplier.id = :supplierId and p.deletedAt is null and (:status is null or p.status = :status)
            order by p.code""")
    List<MealPackage> findForList(Long supplierId, RecordStatus status);

    /** Gói chỉ đọc, sửa được qua đúng nhà cung cấp sở hữu (chống IDOR); gói đã xóa coi như không có. */
    Optional<MealPackage> findByIdAndSupplierIdAndDeletedAtIsNull(Long id, Long supplierId);

    /** Gồm cả gói đã xóa: mã không tái sử dụng (BR-28.7). */
    boolean existsBySupplierIdAndCode(Long supplierId, String code);

    /**
     * Giá mẫu (template_price_item) và cờ đã dùng trong bảng giá: có giá mẫu, hoặc có bản chép cùng mã thuộc bảng giá
     * của chính nhà cung cấp (BR-28.11). Bảng giá thuộc UC-16 nên hiện luôn rỗng.
     */
    @Query(value = """
            select mp.id as "id",
                   (select t.sample_price from template_price_item t where t.meal_package_id = mp.id
                    order by t.id limit 1) as "samplePrice",
                   (exists (select 1 from template_price_item t where t.meal_package_id = mp.id)
                    or exists (select 1 from meal_package c
                               join price_list_package plp on plp.id = c.price_list_package_id
                               join price_list_version v on v.id = plp.price_list_version_id
                               join partnership pa on pa.id = v.partnership_id
                               where c.code = mp.code and pa.supplier_id = mp.supplier_id)) as "used"
            from meal_package mp where mp.id in (:ids)""", nativeQuery = true)
    List<PriceRow> findPriceRows(Collection<Long> ids);

    interface PriceRow {
        Long getId();
        BigDecimal getSamplePrice();
        Boolean getUsed();
    }

    /** UC-12 bước 6: gói trong bảng giá mẫu của nhà cung cấp (template_price_item, UC-16), sắp theo mã gói. */
    @Query(value = """
            select t.meal_package_id as "id", t.sample_price as "samplePrice"
            from template_price_item t join meal_package mp on mp.id = t.meal_package_id
            where t.supplier_id = :supplierId and mp.deleted_at is null
            order by mp.code, t.id""", nativeQuery = true)
    List<SamplePriceRow> findSamplePrices(Long supplierId);

    interface SamplePriceRow {
        Long getId();
        BigDecimal getSamplePrice();
    }

    /** UC-16 bảng giá mẫu: gói mẫu chưa xóa theo thứ tự nhập. */
    List<MealPackage> findBySupplierIdAndDeletedAtIsNullOrderById(Long supplierId);

    /** Bản chép của các gói trong một phiên bản bảng giá, theo thứ tự thêm (Q-84). */
    @Query("""
            select p from MealPackage p join fetch p.priceListPackage i
            where i.priceListVersion.id = :versionId order by i.id""")
    List<MealPackage> findCopies(Long versionId);

    Optional<MealPackage> findByPriceListPackageId(Long priceListPackageId);
}
