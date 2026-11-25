package www.n14.service.menu;

import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.menu.DishCategoryRequest;
import www.n14.dto.menu.DishCategoryResponse;
import www.n14.entity.menu.DishCategory;
import www.n14.exception.BusinessException;
import www.n14.repository.menu.DishCategoryRepository;
import www.n14.repository.supplier.SupplierRepository;

/** UC-25 luồng 3e: danh mục nhóm món của nhà cung cấp đang đăng nhập (supplierId lấy từ CurrentUser). */
@Service
@RequiredArgsConstructor
public class DishCategoryService {

    static final String NOT_FOUND = "Không tìm thấy nhóm món.";
    static final String DUPLICATE_NAME = "Tên nhóm món đã tồn tại.";   // ngoại lệ 3e.2.1
    private static final String UNIQUE_NAME = "ux_dish_category_supplier_name";

    private final DishCategoryRepository categories;
    private final SupplierRepository suppliers;

    @Transactional(readOnly = true)
    public List<DishCategoryResponse> list(long supplierId) {
        return categories.findBySupplierIdOrderById(supplierId).stream().map(DishCategoryResponse::from).toList();
    }

    @Transactional
    public DishCategoryResponse create(long supplierId, DishCategoryRequest r) {
        if (categories.nameTaken(supplierId, r.name(), null)) {
            throw duplicateName();
        }
        return DishCategoryResponse.from(save(DishCategory.create(r.name(), suppliers.getReferenceById(supplierId))));
    }

    @Transactional
    public DishCategoryResponse rename(long supplierId, long id, DishCategoryRequest r) {
        DishCategory c = own(supplierId, id);
        if (categories.nameTaken(supplierId, r.name(), id)) {
            throw duplicateName();
        }
        c.rename(r.name());
        return DishCategoryResponse.from(save(c));
    }

    @Transactional
    public DishCategoryResponse deactivate(long supplierId, long id) {
        DishCategory c = own(supplierId, id);
        c.deactivate();
        return DishCategoryResponse.from(c);
    }

    @Transactional
    public DishCategoryResponse activate(long supplierId, long id) {
        DishCategory c = own(supplierId, id);
        c.activate();
        return DishCategoryResponse.from(c);
    }

    private DishCategory own(long supplierId, long id) {
        return categories.findByIdAndSupplierId(id, supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, NOT_FOUND));
    }

    /** Lỗi do đúng ràng buộc constraint (tên chỉ mục trong migration) gây ra. */
    public static boolean violates(DataIntegrityViolationException e, String constraint) {
        return e.getCause() instanceof ConstraintViolationException c && constraint.equals(c.getConstraintName());
    }

    private DishCategory save(DishCategory c) {
        try {
            return categories.saveAndFlush(c);
        } catch (DataIntegrityViolationException e) {
            // Hai yêu cầu cùng tên đến cùng lúc: chỉ mục chặn; lỗi ràng buộc khác ném tiếp.
            if (violates(e, UNIQUE_NAME)) {
                throw duplicateName();
            }
            throw e;
        }
    }

    private static BusinessException duplicateName() {
        return new BusinessException(HttpStatus.CONFLICT, DUPLICATE_NAME, Map.of("errors", Map.of("name", DUPLICATE_NAME)));
    }
}
