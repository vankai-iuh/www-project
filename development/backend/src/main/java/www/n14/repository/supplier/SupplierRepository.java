package www.n14.repository.supplier;

import jakarta.persistence.LockModeType;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.supplier.Supplier;
import www.n14.entity.supplier.SupplierStatus;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    /**
     * Mọi dòng supplier đều là nhà cung cấp đã kích hoạt (BR-02.1, chỉ mục ux_supplier_tax_code).
     */
    boolean existsByTaxCode(String taxCode);

    /**
     * Mã số thuế đã thuộc nhà cung cấp khác (UC-11 ngoại lệ 1a.2.1).
     */
    boolean existsByTaxCodeAndIdNot(String taxCode, Long id);

    /** Trang Nhà cung cấp của quản trị nền tảng: pattern như CompanyRepository.search; null là không lọc. */
    @Query("""
            select s from Supplier s
            where (:pattern is null or lower(s.legalName) like :pattern escape '\\' or s.taxCode like :pattern escape '\\')
              and (:status is null or s.status = :status)
            order by s.legalName, s.id""")
    List<Supplier> adminSearch(String pattern, SupplierStatus status);

    /**
     * Khóa dòng nhà cung cấp tới hết giao dịch khi sửa hồ sơ (UC-11): hai yêu cầu cùng lúc chạy lần lượt, nên
     * giới hạn 10 ảnh và "gửi lại chỉ một lần" kiểm trên dữ liệu mới nhất (NFR-14).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Supplier s where s.id = :id")
    Optional<Supplier> findForUpdate(Long id);

    long countByStatus(SupplierStatus status);

    /**
     * BR-12.1: cùng điều kiện với Supplier.missingProfileFields() và trạng thái VERIFIED.
     */
    String VISIBLE = """
            s.status = 'VERIFIED' and btrim(coalesce(s.display_name, '')) <> ''
            and s.min_capacity is not null and s.max_capacity is not null
            and exists (select 1 from supplier_ward v where v.supplier_id = s.id)
            and exists (select 1 from supplier_meal_type v where v.supplier_id = s.id)
            """;

    /**
     * BR-12.3, BR-12.7; tham số null là không lọc. Giá mẫu bỏ gói đã xóa, như MealPackageRepository.findSamplePrices. q đã chuẩn hóa bằng Supplier.searchKey và thoát ký tự %, _.
     */
    String SEARCH_WHERE = " where " + VISIBLE + """
            and (cast(:q as text) is null or s.search_text like '%' || cast(:q as text) || '%')
            and (cast(:wardId as bigint) is null or exists (select 1 from supplier_ward w
                 where w.supplier_id = s.id and w.ward_id = cast(:wardId as bigint)))
            and (cast(:provinceId as bigint) is null or exists (select 1 from supplier_ward w
                 join ward wd on wd.id = w.ward_id
                 where w.supplier_id = s.id and wd.province_id = cast(:provinceId as bigint)))
            and (cast(:minCapacity as integer) is null or s.max_capacity >= cast(:minCapacity as integer))
            and (cast(:vegetarian as boolean) is not true or s.serves_vegetarian)
            and (cast(:mealTypeId as bigint) is null or exists (select 1 from supplier_meal_type m
                 where m.supplier_id = s.id and m.meal_type_id = cast(:mealTypeId as bigint)))
            and (cast(:maxPrice as numeric) is null or (select min(t.sample_price) from template_price_item t
                 join meal_package mp on mp.id = t.meal_package_id
                 where t.supplier_id = s.id and mp.deleted_at is null) <= cast(:maxPrice as numeric))
            """;

    @Query(value = "select s.id from supplier s where " + VISIBLE + " order by s.id", nativeQuery = true)
    List<Long> findVisibleIds();

    @Query(value = "select s.id from supplier s where s.id in (:ids) and " + VISIBLE, nativeQuery = true)
    List<Long> findVisibleIdsIn(Collection<Long> ids);

    @Query(
            value = "select s.id from supplier s where s.embedding_hash is not null and not (" + VISIBLE + ")",
            nativeQuery = true
    )
    List<Long> findEmbeddedButHiddenIds();

    /** Tìm kiếm ngữ nghĩa, bước 8: mọi nhà cung cấp không hiện, dùng khi dựng lại chỉ mục. */
    @Query(value = "select s.id from supplier s where not (" + VISIBLE + ")", nativeQuery = true)
    List<Long> findHiddenIds();

    /** Tìm kiếm ngữ nghĩa, bước 8: tối đa 50 nhà cung cấp ghi vector lỗi. */
    List<Supplier> findTop50ByEmbeddingErrorIsNotNullOrderByIdAsc();

    /** Tìm kiếm ngữ nghĩa, bước 8: quên mọi vector đã ghi, lượt đồng bộ sau ghi lại toàn bộ. */
    @Modifying
    @Query("update Supplier s set s.embeddingHash = null, s.embeddedAt = null, s.embeddingError = null")
    int clearAllEmbeddings();

    /** Tìm kiếm ngữ nghĩa, bước 9: như search nhưng giới hạn trong các mã ứng viên, không phân trang. */
    @Query(value = """
            select s.id as "id", s.display_name as "displayName", s.avatar_file_key is not null as "hasAvatar",
                   s.min_capacity as "minCapacity", s.max_capacity as "maxCapacity",
                   s.serves_vegetarian as "servesVegetarian", p.min_price as "minPrice", p.max_price as "maxPrice"
            from supplier s
            cross join lateral (select min(t.sample_price) as min_price, max(t.sample_price) as max_price
                                from template_price_item t join meal_package mp on mp.id = t.meal_package_id
                                where t.supplier_id = s.id and mp.deleted_at is null) p
            """ + SEARCH_WHERE + " and s.id in (:ids)", nativeQuery = true)
    List<SearchRow> searchAmong(Collection<Long> ids, String q, Long wardId, Long provinceId, Integer minCapacity, Boolean vegetarian,
            Long mealTypeId, BigDecimal maxPrice);

    /**
     * UC-12 bước 4: sắp theo giá mẫu thấp nhất, chưa có giá xếp cuối ở cả hai chiều, bằng nhau theo tên hiển thị
     * (BR-12.4). Khi desc là false, biểu thức sắp đầu tiên luôn null nên chỉ còn chiều tăng.
     */
    @Query(value = """
            select s.id as "id", s.display_name as "displayName", s.avatar_file_key is not null as "hasAvatar",
                   s.min_capacity as "minCapacity", s.max_capacity as "maxCapacity",
                   s.serves_vegetarian as "servesVegetarian", p.min_price as "minPrice", p.max_price as "maxPrice"
            from supplier s
            cross join lateral (select min(t.sample_price) as min_price, max(t.sample_price) as max_price
                                from template_price_item t join meal_package mp on mp.id = t.meal_package_id
                                where t.supplier_id = s.id and mp.deleted_at is null) p
            """ + SEARCH_WHERE + """
            order by case when cast(:desc as boolean) then p.min_price end desc nulls last,
                     p.min_price asc nulls last, s.display_name, s.id
            """,
            countQuery = "select count(*) from supplier s" + SEARCH_WHERE,
            nativeQuery = true)
    Page<SearchRow> search(String q, Long wardId, Long provinceId, Integer minCapacity, Boolean vegetarian, Long mealTypeId,
                           BigDecimal maxPrice, boolean desc, Pageable page);

    /**
     * Hồ sơ đang hiển thị trên trang tìm kiếm (BR-12.1, BR-12.8).
     */
    @Query(value = "select count(*) > 0 from supplier s where s.id = :id and " + VISIBLE, nativeQuery = true)
    boolean visible(Long id);

    @Query("select s.id as supplierId, w.name as name from Supplier s join s.deliveryWards w "
            + "where s.id in :ids order by w.name")
    List<NameRow> findDeliveryWardNames(Collection<Long> ids);

    @Query("select s.id as supplierId, m.name as name from Supplier s join s.mealTypes m "
            + "where s.id in :ids order by m.id")
    List<NameRow> findMealTypeNames(Collection<Long> ids);

    /**
     * Dữ liệu có trước V12 chưa có search_text.
     */
    List<Supplier> findBySearchTextIsNull();

    interface SearchRow {
        Long getId();

        String getDisplayName();

        Boolean getHasAvatar();

        Integer getMinCapacity();

        Integer getMaxCapacity();

        Boolean getServesVegetarian();

        BigDecimal getMinPrice();

        BigDecimal getMaxPrice();
    }

    interface NameRow {
        Long getSupplierId();

        String getName();
    }
}
