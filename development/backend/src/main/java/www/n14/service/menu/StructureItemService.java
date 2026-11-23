package www.n14.service.menu;

import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.menu.StructureItemRequest;
import www.n14.dto.menu.StructureItemResponse;
import www.n14.entity.menu.DishCategory;
import www.n14.entity.menu.DishStructureItem;
import www.n14.entity.menu.RecordStatus;
import www.n14.exception.BusinessException;
import www.n14.repository.menu.DishCategoryRepository;
import www.n14.repository.menu.DishStructureItemRepository;

/** UC-28 luồng 8a, BR-28.9: danh mục cơ cấu món của nhà cung cấp đang đăng nhập (qua nhóm món). */
@Service
@RequiredArgsConstructor
public class StructureItemService {

    static final String NOT_FOUND = "Không tìm thấy cơ cấu món.";
    static final String DUPLICATE_NAME = "Tên cơ cấu món đã tồn tại trong nhóm.";
    static final String IN_USE =
            "Cơ cấu món đã được dùng trong gói suất nên không xóa được. Bạn có thể chọn Ngừng dùng.";
    private static final String UNIQUE_NAME = "ux_dish_structure_item_category_name";

    private final DishStructureItemRepository items;
    private final DishCategoryRepository categories;

    /** Sắp theo mã nhóm rồi id; categoryId của nhà cung cấp khác thì 404. */
    @Transactional(readOnly = true)
    public List<StructureItemResponse> list(long supplierId, Long categoryId, RecordStatus status) {
        if (categoryId != null) {
            category(supplierId, categoryId);
        }
        return items.findForList(supplierId, categoryId, status).stream().map(StructureItemResponse::from).toList();
    }

    @Transactional
    public StructureItemResponse create(long supplierId, StructureItemRequest r) {
        DishCategory c = category(supplierId, r.dishCategoryId());
        if (c.getStatus() == RecordStatus.INACTIVE) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Nhóm món " + c.getName() + " đã ngừng dùng.");
        }
        if (items.nameTaken(c.getId(), r.displayName(), null)) {
            throw duplicateName();
        }
        return StructureItemResponse.from(save(new DishStructureItem(c, r.displayName())));
    }

    /** Mục đã ngừng dùng không đổi tên (không được dùng lại cho nghĩa khác, BR-28.9). */
    @Transactional
    public StructureItemResponse rename(long supplierId, long id, StructureItemRequest r) {
        DishStructureItem i = own(supplierId, id);
        if (i.getStatus() == RecordStatus.INACTIVE) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Cơ cấu món " + i.getDisplayName() + " đã ngừng dùng.");
        }
        if (items.nameTaken(i.getDishCategory().getId(), r.displayName(), i.getId())) {
            throw duplicateName();
        }
        i.rename(r.displayName());
        return StructureItemResponse.from(save(i));
    }

    @Transactional
    public StructureItemResponse deactivate(long supplierId, long id) {
        DishStructureItem i = own(supplierId, id);
        i.deactivate();
        return StructureItemResponse.from(i);
    }

    @Transactional
    public StructureItemResponse activate(long supplierId, long id) {
        DishStructureItem i = own(supplierId, id);
        i.activate();
        return StructureItemResponse.from(i);
    }

    /** Chỉ xóa mục chưa có trong gói, món mặc định, thực đơn tuần (BR-28.9). */
    @Transactional
    public void delete(long supplierId, long id) {
        DishStructureItem i = own(supplierId, id);
        if (items.inUse(id)) {
            throw new BusinessException(HttpStatus.CONFLICT, IN_USE);
        }
        items.delete(i);
    }

    private DishStructureItem save(DishStructureItem i) {
        try {
            return items.saveAndFlush(i);
        } catch (DataIntegrityViolationException e) {
            // Hai yêu cầu cùng tên đến cùng lúc: chỉ mục chặn; lỗi ràng buộc khác ném tiếp.
            if (DishCategoryService.violates(e, UNIQUE_NAME)) {
                throw duplicateName();
            }
            throw e;
        }
    }

    private DishCategory category(long supplierId, long categoryId) {
        return categories.findByIdAndSupplierId(categoryId, supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, DishCategoryService.NOT_FOUND));
    }

    private DishStructureItem own(long supplierId, long id) {
        return items.findByIdAndDishCategorySupplierId(id, supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, NOT_FOUND));
    }

    private static BusinessException duplicateName() {
        return new BusinessException(HttpStatus.CONFLICT, DUPLICATE_NAME,
                Map.of("errors", Map.of("displayName", DUPLICATE_NAME)));
    }
}
