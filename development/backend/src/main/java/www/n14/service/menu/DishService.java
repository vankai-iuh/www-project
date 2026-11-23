package www.n14.service.menu;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import www.n14.dto.menu.DishDeactivationResponse;
import www.n14.dto.menu.DishRequest;
import www.n14.dto.menu.DishResponse;
import www.n14.dto.menu.DishUsage;
import www.n14.entity.menu.Dish;
import www.n14.entity.menu.DishCategory;
import www.n14.entity.menu.RecordStatus;
import www.n14.exception.BusinessException;
import www.n14.file.FileStorage;
import www.n14.file.FileStorage.FileType;
import www.n14.file.StoredFile;
import www.n14.repository.menu.DishCategoryRepository;
import www.n14.repository.menu.DishRepository;
import www.n14.repository.supplier.SupplierRepository;

/**
 * UC-25 ngân hàng món. supplierId luôn là nhà cung cấp của tài khoản đang đăng nhập (controller lấy từ CurrentUser);
 * món hoặc nhóm của nhà cung cấp khác trả 404. usageFrom là truy vấn "chỗ đang dùng" để UC-27, UC-29 dùng lại.
 */
@Service
@RequiredArgsConstructor
public class DishService {

    public static final String IMAGE_INVALID = "Chỉ chấp nhận ảnh JPG, PNG, tối đa 5 MB.";
    static final String NOT_FOUND = "Không tìm thấy món.";
    static final String DUPLICATE_CODE = "Mã món đã tồn tại.";                                          // ngoại lệ 4.1
    static final String NO_CATEGORY = "Món chưa thuộc nhóm món nào nên sẽ không chọn được khi điền thực đơn.";   // 4a.1
    static final String USED_IN_WEEKLY_MENU =
            "Món đã được dùng trong thực đơn tuần nên không xóa được. Bạn có thể chọn Ngừng sử dụng.";    // 3d.2.1
    static final String USED_AS_DEFAULT =
            "Món đang là món mặc định của thực đơn phục vụ nên không xóa được. Bạn có thể chọn Ngừng sử dụng.";
    static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;
    private static final Set<FileType> IMAGE_TYPES = EnumSet.of(FileType.JPG, FileType.PNG);
    private static final String FILE_CATEGORY = "dish";
    private static final String UNIQUE_CODE = "ux_dish_supplier_code";

    private final DishRepository dishes;
    private final DishCategoryRepository categories;
    private final SupplierRepository suppliers;
    private final FileStorage files;
    private final Clock clock;

    /** Bước 2: sắp theo mã; categoryId, status null là không lọc. */
    @Transactional(readOnly = true)
    public List<DishResponse> list(long supplierId, Long categoryId, RecordStatus status) {
        return dishes.findForList(supplierId, categoryId, status).stream().map(DishResponse::from).toList();
    }

    /** Bước 3 đến 5: kiểm mã (4.1), rồi nhóm (4a.1, nhóm ngừng dùng, nhóm lạ), lưu ACTIVE. */
    @Transactional
    public DishResponse create(long supplierId, DishRequest r) {
        if (dishes.existsBySupplierIdAndCode(supplierId, r.code())) {
            throw duplicateCode();
        }
        List<DishCategory> chosen = resolveCategories(supplierId, r, Set.of());
        try {
            return DishResponse.from(dishes.saveAndFlush(new Dish(r.code(), r.name(), r.description(), chosen,
                    suppliers.getReferenceById(supplierId))));
        } catch (DataIntegrityViolationException e) {
            // Hai yêu cầu cùng mã đến cùng lúc: chỉ mục chặn; lỗi ràng buộc khác ném tiếp.
            if (DishCategoryService.violates(e, UNIQUE_CODE)) {
                throw duplicateCode();
            }
            throw e;
        }
    }

    /** Luồng 3a: bỏ qua mã; bỏ nhóm khi món đang được dùng thuộc nhóm đó thì 409 (3a.2.1, BR-25.7). */
    @Transactional
    public DishResponse update(long supplierId, long id, DishRequest r) {
        Dish dish = own(supplierId, id);
        Set<Long> current = ids(dish.getCategories());
        List<DishCategory> chosen = resolveCategories(supplierId, r, current);
        Set<Long> kept = ids(chosen);
        LocalDate today = LocalDate.now(clock);
        List<DishCategory> removed = dish.getCategories().stream().filter(c -> !kept.contains(c.getId()))
                .sorted(Comparator.comparing(DishCategory::getCode)).toList();
        for (DishCategory c : removed) {
            DishUsage usage = usageFrom(supplierId, dish.getId(), c.getId(), today);
            if (!usage.cells().isEmpty() || !usage.defaults().isEmpty()) {
                throw new BusinessException(HttpStatus.CONFLICT, "Món đang được dùng ở " + usage.cells().size()
                        + " ô và " + usage.defaults().size() + " món mặc định thuộc nhóm " + c.getName()
                        + ". Vui lòng đổi món ở các chỗ này trước.", Map.of("usage", usage));
            }
        }
        dish.update(r.name(), r.description(), chosen);
        return DishResponse.from(dish);
    }

    /** Luồng 3b: ô đã điền giữ món; trả các chỗ đang dùng (mọi nhóm, ô từ hôm nay) để nhà cung cấp tự đổi. */
    @Transactional
    public DishDeactivationResponse deactivate(long supplierId, long id) {
        Dish dish = own(supplierId, id);
        dish.deactivate();
        return new DishDeactivationResponse(DishResponse.from(dish),
                usageFrom(supplierId, dish.getId(), null, LocalDate.now(clock)));
    }

    /** Luồng 3c. */
    @Transactional
    public DishResponse activate(long supplierId, long id) {
        Dish dish = own(supplierId, id);
        dish.activate();
        return DishResponse.from(dish);
    }

    /** Luồng 3d: món từng có trong thực đơn tuần hoặc đơn đặt món (3d.2.1), hoặc đang là món mặc định thì không xóa. */
    @Transactional
    public void delete(long supplierId, long id) {
        Dish dish = own(supplierId, id);
        if (dishes.usedInWeeklyMenu(supplierId, id)) {
            throw new BusinessException(HttpStatus.CONFLICT, USED_IN_WEEKLY_MENU);
        }
        if (dishes.usedAsDefault(supplierId, id)) {
            throw new BusinessException(HttpStatus.CONFLICT, USED_AS_DEFAULT);
        }
        dishes.delete(dish);   // xóa kèm các dòng dish_dish_category
        if (dish.getImageFileKey() != null) {
            files.deleteAfterCommit(List.of(dish.getImageFileKey()));
        }
    }

    @Transactional
    public DishResponse changeImage(long supplierId, long id, MultipartFile file) {
        if (file == null || file.isEmpty() || file.getSize() > MAX_IMAGE_BYTES || !IMAGE_TYPES.contains(files.detect(file))) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, IMAGE_INVALID, Map.of("errors", Map.of("file", IMAGE_INVALID)));
        }
        Dish dish = own(supplierId, id);
        String old = dish.changeImage(files.save(file, FILE_CATEGORY).key());
        if (old != null) {
            files.deleteAfterCommit(List.of(old));
        }
        return DishResponse.from(dish);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Resource> image(long supplierId, long id) {
        Dish dish = own(supplierId, id);
        if (dish.getImageFileKey() == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, FileStorage.NOT_FOUND);
        }
        return files.inline(new StoredFile(dish.getImageFileKey(), dish.getCode()));
    }

    /**
     * Chỗ đang dùng món: ô thực đơn tuần có ngày phục vụ từ from và thực đơn phục vụ dùng món làm món mặc định;
     * categoryId khác null thì chỉ tính cơ cấu món thuộc nhóm đó (BR-25.7), null là mọi nhóm (BR-25.5).
     * Món không thuộc supplierId thì trả rỗng (truy vấn lọc theo nhà cung cấp sở hữu món, NFR-10).
     */
    @Transactional(readOnly = true)
    public DishUsage usageFrom(long supplierId, Long dishId, Long categoryId, LocalDate from) {
        List<DishUsage.Cell> cells = dishes.findCells(supplierId, dishId, categoryId, from).stream()
                .map(c -> new DishUsage.Cell(c.getServiceDate(), c.getMealTypeName(), c.getPackageCode(),
                        c.getStructureItemName()))
                .toList();
        List<DishUsage.DefaultDish> defaults = dishes.findDefaults(supplierId, dishId, categoryId).stream()
                .map(d -> new DishUsage.DefaultDish(d.getServingMenuName(), d.getPackageCode(), d.getStructureItemName()))
                .toList();
        return new DishUsage(cells, defaults);
    }

    /**
     * Nhóm đã chọn phải thuộc nhà cung cấp (không thì 404); nhóm ngừng dùng chỉ được giữ nếu món đã có (BR-25.6);
     * không có nhóm thì phải có cờ xác nhận (4a.1).
     */
    private List<DishCategory> resolveCategories(long supplierId, DishRequest r, Set<Long> current) {
        Set<Long> wanted = new HashSet<>(r.categoryIds());
        if (wanted.isEmpty()) {
            if (!Boolean.TRUE.equals(r.confirmNoCategory())) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, NO_CATEGORY);
            }
            return List.of();
        }
        if (wanted.contains(null)) {
            throw new BusinessException(HttpStatus.NOT_FOUND, DishCategoryService.NOT_FOUND);
        }
        List<DishCategory> found = categories.findBySupplierIdAndIdIn(supplierId, wanted);
        if (found.size() != wanted.size()) {
            throw new BusinessException(HttpStatus.NOT_FOUND, DishCategoryService.NOT_FOUND);
        }
        for (DishCategory c : found) {
            if (c.getStatus() == RecordStatus.INACTIVE && !current.contains(c.getId())) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Nhóm món " + c.getName() + " đã ngừng dùng.");
            }
        }
        return found;
    }

    private Dish own(long supplierId, long id) {
        return dishes.findByIdAndSupplierId(id, supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, NOT_FOUND));
    }

    private static Set<Long> ids(Iterable<DishCategory> list) {
        Set<Long> ids = new HashSet<>();
        list.forEach(c -> ids.add(c.getId()));
        return ids;
    }

    private static BusinessException duplicateCode() {
        return new BusinessException(HttpStatus.CONFLICT, DUPLICATE_CODE, Map.of("errors", Map.of("code", DUPLICATE_CODE)));
    }
}
