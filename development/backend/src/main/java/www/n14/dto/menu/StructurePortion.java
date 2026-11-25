package www.n14.dto.menu;

import java.util.List;
import www.n14.entity.menu.DishGroupRole;

/** Cây cơ cấu suất của một gói kèm món mặc định và danh sách món chọn được của từng cơ cấu món (UC-27 bước 4, 6). */
public record StructurePortion(String name, List<StructureGroup> groups) {

    public record StructureGroup(Long categoryId, String categoryName, DishGroupRole role, int selectionQuantity,
            List<StructureLine> items) {}

    /** dishOptions: món ACTIVE của nhà cung cấp thuộc nhóm món của dòng (BR-27.5). */
    public record StructureLine(Long structureItemId, String displayName, Long defaultDishId,
            List<DishOption> dishOptions) {}

    public record DishOption(Long id, String code, String name) {}
}
