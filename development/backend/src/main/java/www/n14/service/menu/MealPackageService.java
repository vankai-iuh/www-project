package www.n14.service.menu;

import java.time.Clock;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.menu.PackageRequest;
import www.n14.dto.menu.PackageRequest.GroupRequest;
import www.n14.dto.menu.PackageRequest.PortionRequest;
import www.n14.dto.menu.PackageResponse;
import www.n14.dto.menu.PackageSummary;
import www.n14.entity.menu.DishCategory;
import www.n14.entity.menu.DishStructureItem;
import www.n14.entity.menu.MealPackage;
import www.n14.entity.menu.Portion;
import www.n14.entity.menu.PortionDishGroup;
import www.n14.entity.menu.RecordStatus;
import www.n14.exception.BusinessException;
import www.n14.repository.menu.DishCategoryRepository;
import www.n14.repository.menu.DishStructureItemRepository;
import www.n14.repository.menu.MealPackageRepository;
import www.n14.repository.menu.MealPackageRepository.PriceRow;
import www.n14.repository.supplier.SupplierRepository;

/**
 * UC-28 gói suất mẫu. supplierId luôn là nhà cung cấp của tài khoản đang đăng nhập (controller lấy từ CurrentUser);
 * gói, nhóm món, cơ cấu món của nhà cung cấp khác (hoặc gói đã xóa) trả 404.
 */
@Service
@RequiredArgsConstructor
public class MealPackageService {

    public static final String NOT_FOUND = "Không tìm thấy gói suất.";
    static final String DUPLICATE_CODE = "Mã gói đã tồn tại.";                                                  // 12.4
    static final String CODE_LOCKED = "Mã gói đã được dùng trong bảng giá nên không sửa được.";                 // 3a.2.1
    static final String USED_IN_PRICE_LIST =
            "Gói đã được dùng trong bảng giá nên không xóa được. Bạn có thể chọn Ngừng dùng.";                  // 3b.2.1
    private static final String UNIQUE_CODE = "ux_meal_package_supplier_code";

    private final MealPackageRepository packages;
    private final DishCategoryRepository categories;
    private final DishStructureItemRepository items;
    private final SupplierRepository suppliers;
    private final Clock clock;

    /** Bước 2: sắp theo mã, bỏ gói đã xóa; status null là không lọc. */
    @Transactional(readOnly = true)
    public List<PackageSummary> list(long supplierId, RecordStatus status) {
        List<MealPackage> found = packages.findForList(supplierId, status);
        Map<Long, PriceRow> prices = prices(found.stream().map(MealPackage::getId).toList());
        return found.stream().map(p -> {
            PriceRow r = prices.get(p.getId());
            return PackageSummary.from(p, r.getUsed(), r.getSamplePrice());
        }).toList();
    }

    @Transactional(readOnly = true)
    public PackageResponse get(long supplierId, long id) {
        return response(own(supplierId, id));
    }

    /** Bước 3 đến 12: kiểm mã (12.4, gồm cả mã của gói đã xóa), kiểm cơ cấu, lưu cả cây. */
    @Transactional
    public PackageResponse create(long supplierId, PackageRequest r) {
        if (packages.existsBySupplierIdAndCode(supplierId, r.code())) {
            throw duplicateCode();
        }
        Built built = check(supplierId, r, Set.of(), Set.of());
        MealPackage p = new MealPackage(r.code(), r.name(), suppliers.getReferenceById(supplierId));
        fill(p, r, built);
        return response(save(p));
    }

    /** Luồng 3a: đổi mã chỉ khi gói chưa dùng trong bảng giá (3a.2.1); xóa toàn bộ phần cũ rồi tạo lại (BR-28.7). */
    @Transactional
    public PackageResponse update(long supplierId, long id, PackageRequest r) {
        MealPackage p = own(supplierId, id);
        if (!p.getCode().equals(r.code())) {
            if (used(p)) {
                throw new BusinessException(HttpStatus.CONFLICT, CODE_LOCKED, Map.of("errors", Map.of("code", CODE_LOCKED)));
            }
            if (packages.existsBySupplierIdAndCode(supplierId, r.code())) {
                throw duplicateCode();
            }
        }
        return response(replaceStructure(supplierId, p, r));
    }

    /**
     * Kiểm rồi thay cả cây cơ cấu và tên (mã theo r). Dùng chung cho gói mẫu (luồng 3a) và bản chép trong bảng giá
     * nháp (UC-16, BR-16.8); nhóm, cơ cấu món đã có trong gói được giữ dù đã ngừng dùng.
     */
    public MealPackage replaceStructure(long supplierId, MealPackage p, PackageRequest r) {
        Set<Long> keptCategories = new HashSet<>();
        Set<Long> keptItems = new HashSet<>();
        for (Portion o : p.getPortions()) {
            for (PortionDishGroup g : o.getGroups()) {
                keptCategories.add(g.getDishCategory().getId());
                g.getItems().forEach(i -> keptItems.add(i.getId()));
            }
        }
        Built built = check(supplierId, r, keptCategories, keptItems);
        p.rename(r.code(), r.name());
        p.getPortions().clear();
        packages.flush();   // xóa cây cũ trước khi chèn cây mới
        fill(p, r, built);
        return save(p);
    }

    /** Câu lỗi cơ cấu đầu tiên của gói đã lưu, null khi hợp lệ (UC-16 câu 6.1); nhóm, cơ cấu món của gói coi như giữ. */
    public static String structureError(MealPackage p) {
        Map<Long, PackageStructureValidator.Category> categories = new HashMap<>();
        Map<Long, PackageStructureValidator.Item> items = new HashMap<>();
        List<PortionRequest> portions = p.getPortions().stream().map(o -> new PortionRequest(o.getName(),
                o.getGroups().stream().map(g -> {
                    DishCategory c = g.getDishCategory();
                    categories.put(c.getId(), new PackageStructureValidator.Category(c.getName(), c.getStatus()));
                    g.getItems().forEach(i -> items.put(i.getId(), new PackageStructureValidator.Item(
                            i.getDishCategory().getId(), i.getDisplayName(), i.getStatus())));
                    return new GroupRequest(c.getId(), g.getRole(), g.getSelectionQuantity(),
                            g.getItems().stream().map(DishStructureItem::getId).toList());
                }).toList())).toList();
        PackageStructureValidator.Result result = PackageStructureValidator.validate(
                new PackageRequest(p.getCode(), p.getName(), portions),
                new PackageStructureValidator.Catalog(categories, items, categories.keySet(), items.keySet()));
        return result == null ? null : result.detail();
    }

    /** Luồng 3b: gói đã dùng trong bảng giá thì 409; không thì ghi deletedAt, xóa cây cơ cấu, giữ mã. */
    @Transactional
    public void delete(long supplierId, long id) {
        MealPackage p = own(supplierId, id);
        if (used(p)) {
            throw new BusinessException(HttpStatus.CONFLICT, USED_IN_PRICE_LIST);
        }
        p.delete(clock.instant());
    }

    /** Luồng 3c (BR-28.11). */
    @Transactional
    public PackageResponse deactivate(long supplierId, long id) {
        MealPackage p = own(supplierId, id);
        p.deactivate();
        return response(p);
    }

    @Transactional
    public PackageResponse activate(long supplierId, long id) {
        MealPackage p = own(supplierId, id);
        p.activate();
        return response(p);
    }

    private record Built(Map<Long, DishCategory> categories, Map<Long, DishStructureItem> items) {}

    /** Nhóm, cơ cấu món phải thuộc nhà cung cấp (không thì 404), rồi kiểm cơ cấu (400 kèm errors theo đường dẫn). */
    private Built check(long supplierId, PackageRequest r, Set<Long> keptCategories, Set<Long> keptItems) {
        Set<Long> categoryIds = new HashSet<>();
        Set<Long> itemIds = new HashSet<>();
        for (PortionRequest o : r.portions()) {
            for (GroupRequest g : o.groups()) {
                categoryIds.add(g.dishCategoryId());
                itemIds.addAll(g.structureItemIds());
            }
        }
        Map<Long, DishCategory> foundCategories = categories.findBySupplierIdAndIdIn(supplierId, categoryIds).stream()
                .collect(Collectors.toMap(DishCategory::getId, Function.identity()));
        if (foundCategories.size() != categoryIds.size()) {
            throw new BusinessException(HttpStatus.NOT_FOUND, DishCategoryService.NOT_FOUND);
        }
        Map<Long, DishStructureItem> foundItems = items.findByDishCategorySupplierIdAndIdIn(supplierId, itemIds).stream()
                .collect(Collectors.toMap(DishStructureItem::getId, Function.identity()));
        if (foundItems.size() != itemIds.size()) {
            throw new BusinessException(HttpStatus.NOT_FOUND, StructureItemService.NOT_FOUND);
        }
        var catalog = new PackageStructureValidator.Catalog(
                foundCategories.values().stream().collect(Collectors.toMap(DishCategory::getId,
                        c -> new PackageStructureValidator.Category(c.getName(), c.getStatus()))),
                foundItems.values().stream().collect(Collectors.toMap(DishStructureItem::getId,
                        i -> new PackageStructureValidator.Item(i.getDishCategory().getId(), i.getDisplayName(),
                                i.getStatus()))),
                keptCategories, keptItems);
        PackageStructureValidator.Result result = PackageStructureValidator.validate(r, catalog);
        if (result != null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, result.detail(), Map.of("errors", result.errors()));
        }
        return new Built(foundCategories, foundItems);
    }

    private static void fill(MealPackage p, PackageRequest r, Built built) {
        for (PortionRequest o : r.portions()) {
            Portion portion = p.addPortion(o.name());
            for (GroupRequest g : o.groups()) {
                portion.addGroup(built.categories().get(g.dishCategoryId()), g.role(), g.selectionQuantity(),
                        g.structureItemIds().stream().map(built.items()::get).toList());
            }
        }
    }

    private MealPackage save(MealPackage p) {
        try {
            return packages.saveAndFlush(p);
        } catch (DataIntegrityViolationException e) {
            // Hai yêu cầu cùng mã đến cùng lúc: chỉ mục chặn; lỗi ràng buộc khác ném tiếp.
            if (DishCategoryService.violates(e, UNIQUE_CODE)) {
                throw duplicateCode();
            }
            throw e;
        }
    }

    private PackageResponse response(MealPackage p) {
        PriceRow r = prices(List.of(p.getId())).get(p.getId());
        return PackageResponse.from(p, r.getUsed(), r.getSamplePrice());
    }

    private boolean used(MealPackage p) {
        return prices(List.of(p.getId())).get(p.getId()).getUsed();
    }

    private Map<Long, PriceRow> prices(List<Long> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        return packages.findPriceRows(ids).stream().collect(Collectors.toMap(PriceRow::getId, Function.identity()));
    }

    private MealPackage own(long supplierId, long id) {
        return packages.findByIdAndSupplierIdAndDeletedAtIsNull(id, supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, NOT_FOUND));
    }

    private static BusinessException duplicateCode() {
        return new BusinessException(HttpStatus.CONFLICT, DUPLICATE_CODE, Map.of("errors", Map.of("code", DUPLICATE_CODE)));
    }
}
