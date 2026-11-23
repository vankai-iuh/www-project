package www.n14.service.menu;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import www.n14.dto.menu.PackageRequest;
import www.n14.dto.menu.PackageRequest.GroupRequest;
import www.n14.entity.menu.DishGroupRole;
import www.n14.entity.menu.RecordStatus;

/**
 * UC-28 bước 12: kiểm cơ cấu suất, hàm thuần (danh mục truyền vào, không đọc cơ sở dữ liệu). Gom mọi lỗi theo đường
 * dẫn; mỗi đường dẫn giữ lỗi có thứ tự ưu tiên cao nhất; detail là câu của lỗi đầu tiên theo thứ tự thiếu phần, 12.1,
 * 12.2, BR-28.3, ngừng dùng, 12.3 (thiết kế UC-28 mục 9).
 */
public final class PackageStructureValidator {

    public static final String NO_PORTION = "Gói cần ít nhất một phần.";
    public static final String ONE_MAIN = "Mỗi phần cần đúng một nhóm Món chính.";                                // 12.1
    public static final String ITEMS_REQUIRED =
            "Mỗi nhóm món cần ít nhất một cơ cấu món; nhóm món và cơ cấu món không được lặp lại.";               // 12.2
    public static final String QUANTITY_RANGE = "Số lượng chọn phải từ 1 tới số cơ cấu món của nhóm.";           // 12.3

    /** Thông tin danh mục cần để kiểm; đã lọc theo nhà cung cấp. */
    public record Category(String name, RecordStatus status) {}

    public record Item(long categoryId, String name, RecordStatus status) {}

    /** keptCategoryIds, keptItemIds: nhóm, cơ cấu món gói đã có ở lần lưu trước (được giữ dù đã ngừng dùng). */
    public record Catalog(Map<Long, Category> categories, Map<Long, Item> items, Set<Long> keptCategoryIds,
            Set<Long> keptItemIds) {}

    public record Result(String detail, Map<String, String> errors) {}

    private record Error(int rank, int seq, String path, String message) {}

    private PackageStructureValidator() {}

    /** Trả null khi cơ cấu hợp lệ. Mọi id trong request phải có trong catalog (service đã trả 404 trước). */
    public static Result validate(PackageRequest request, Catalog catalog) {
        List<Error> errors = new ArrayList<>();
        if (request.portions().isEmpty()) {
            add(errors, 0, "portions", NO_PORTION);
        }
        Set<Long> itemsInPackage = new HashSet<>();
        for (int i = 0; i < request.portions().size(); i++) {
            List<GroupRequest> groups = request.portions().get(i).groups();
            String portionPath = "portions[" + i + "]";
            if (groups.stream().filter(g -> g.role() == DishGroupRole.MAIN).count() != 1) {
                add(errors, 1, portionPath, ONE_MAIN);
            }
            Set<Long> categoriesInPortion = new HashSet<>();
            for (int j = 0; j < groups.size(); j++) {
                GroupRequest g = groups.get(j);
                String path = portionPath + ".groups[" + j + "]";
                boolean repeated = !categoriesInPortion.add(g.dishCategoryId());
                for (Long id : g.structureItemIds()) {
                    repeated |= !itemsInPackage.add(id);
                }
                if (g.structureItemIds().isEmpty() || repeated) {
                    add(errors, 2, path, ITEMS_REQUIRED);
                }
                Category category = catalog.categories().get(g.dishCategoryId());
                for (Long id : g.structureItemIds()) {
                    Item item = catalog.items().get(id);
                    if (item.categoryId() != g.dishCategoryId()) {
                        add(errors, 3, path, "Cơ cấu món " + item.name() + " không thuộc nhóm món " + category.name() + ".");
                    }
                }
                if (category.status() == RecordStatus.INACTIVE && !catalog.keptCategoryIds().contains(g.dishCategoryId())) {
                    add(errors, 4, path, "Nhóm món " + category.name() + " đã ngừng dùng.");
                }
                for (Long id : g.structureItemIds()) {
                    Item item = catalog.items().get(id);
                    if (item.status() == RecordStatus.INACTIVE && !catalog.keptItemIds().contains(id)) {
                        add(errors, 4, path, "Cơ cấu món " + item.name() + " đã ngừng dùng.");
                    }
                }
                int k = g.structureItemIds().size();
                if (k > 0 && (g.selectionQuantity() < 1 || g.selectionQuantity() > k)) {
                    add(errors, 5, path + ".selectionQuantity", QUANTITY_RANGE);
                }
            }
        }
        if (errors.isEmpty()) {
            return null;
        }
        Map<String, String> byPath = new LinkedHashMap<>();
        errors.stream().sorted(Comparator.comparingInt(Error::rank).thenComparingInt(Error::seq))
                .forEach(e -> byPath.putIfAbsent(e.path(), e.message()));
        return new Result(byPath.values().iterator().next(), byPath);
    }

    private static void add(List<Error> errors, int rank, String path, String message) {
        errors.add(new Error(rank, errors.size(), path, message));
    }
}
