package www.n14.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static www.n14.entity.menu.DishGroupRole.MAIN;
import static www.n14.entity.menu.DishGroupRole.SIDE;
import static www.n14.service.menu.PackageStructureValidator.ITEMS_REQUIRED;
import static www.n14.service.menu.PackageStructureValidator.NO_PORTION;
import static www.n14.service.menu.PackageStructureValidator.ONE_MAIN;
import static www.n14.service.menu.PackageStructureValidator.QUANTITY_RANGE;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import www.n14.dto.menu.PackageRequest;
import www.n14.dto.menu.PackageRequest.GroupRequest;
import www.n14.dto.menu.PackageRequest.PortionRequest;
import www.n14.entity.menu.DishGroupRole;
import www.n14.entity.menu.RecordStatus;
import www.n14.service.menu.PackageStructureValidator;
import www.n14.service.menu.PackageStructureValidator.Catalog;
import www.n14.service.menu.PackageStructureValidator.Category;
import www.n14.service.menu.PackageStructureValidator.Item;
import www.n14.service.menu.PackageStructureValidator.Result;

/** UC-28 bước 12: bảng kiểm thử ở hướng dẫn uc-28 mục 6. */
class PackageStructureValidatorTests {

    // Nhóm 1 Món mặn (cơ cấu 11, 12), 2 Cơm (21), 3 Canh (31), 4 Món chay (41, ngừng dùng).
    private static final Catalog CATALOG = new Catalog(
            Map.of(1L, new Category("Món mặn", RecordStatus.ACTIVE), 2L, new Category("Cơm", RecordStatus.ACTIVE),
                    3L, new Category("Canh", RecordStatus.ACTIVE), 4L, new Category("Món chay", RecordStatus.INACTIVE)),
            Map.of(11L, new Item(1, "Món mặn 1", RecordStatus.ACTIVE), 12L, new Item(1, "Món mặn 2", RecordStatus.ACTIVE),
                    21L, new Item(2, "Cơm 1", RecordStatus.ACTIVE), 31L, new Item(3, "Canh 1", RecordStatus.ACTIVE),
                    41L, new Item(4, "Món chay 1", RecordStatus.ACTIVE)),
            Set.of(), Set.of());

    private static GroupRequest group(long category, DishGroupRole role, int n, Long... items) {
        return new GroupRequest(category, role, n, List.of(items));
    }

    private static Result check(PortionRequest... portions) {
        return PackageStructureValidator.validate(new PackageRequest("G01", "Suất thường", List.of(portions)), CATALOG);
    }

    private static PortionRequest portion(GroupRequest... groups) {
        return new PortionRequest("Phần mặn", List.of(groups));
    }

    @Test
    void validPackagePasses() {
        assertThat(check(portion(group(1, MAIN, 1, 11L, 12L), group(2, SIDE, 1, 21L), group(3, SIDE, 1, 31L)))).isNull();
    }

    @Test
    void packageNeedsAPortion() {
        Result r = check();
        assertThat(r.detail()).isEqualTo(NO_PORTION);
        assertThat(r.errors()).containsEntry("portions", NO_PORTION);
    }

    @Test
    void eachPortionNeedsExactlyOneMain() {
        assertThat(check(portion(group(2, SIDE, 1, 21L))).errors()).containsEntry("portions[0]", ONE_MAIN);
        assertThat(check(portion(group(1, MAIN, 1, 11L)), portion(group(1, MAIN, 1, 11L), group(2, MAIN, 1, 21L))))
                .satisfies(r -> assertThat(r.detail()).isEqualTo(ONE_MAIN))
                .satisfies(r -> assertThat(r.errors()).containsEntry("portions[1]", ONE_MAIN));
    }

    @Test
    void groupsNeedItemsAndNoRepeats() {
        assertThat(check(portion(group(1, MAIN, 1))).errors()).containsEntry("portions[0].groups[0]", ITEMS_REQUIRED)
                .doesNotContainKey("portions[0].groups[0].selectionQuantity");
        // Nhóm Canh hai lần trong phần.
        assertThat(check(portion(group(1, MAIN, 1, 11L), group(3, SIDE, 1, 31L), group(3, SIDE, 1, 31L))).errors())
                .containsEntry("portions[0].groups[2]", ITEMS_REQUIRED).doesNotContainKey("portions[0].groups[1]");
        // "Món mặn 1" ở hai phần.
        Result r = check(portion(group(1, MAIN, 1, 11L)), portion(group(1, MAIN, 1, 11L)));
        assertThat(r.detail()).isEqualTo(ITEMS_REQUIRED);
        assertThat(r.errors()).containsOnlyKeys("portions[1].groups[0]");
    }

    @Test
    void selectionQuantityMustBeBetweenOneAndItemCount() {
        assertThat(check(portion(group(1, MAIN, 3, 11L, 12L))).errors())
                .containsEntry("portions[0].groups[0].selectionQuantity", QUANTITY_RANGE);
        assertThat(check(portion(group(1, MAIN, 0, 11L))).detail()).isEqualTo(QUANTITY_RANGE);
        assertThat(check(portion(group(1, MAIN, 2, 11L, 12L)))).isNull();
    }

    @Test
    void structureItemMustBelongToTheGroupCategory() {
        Result r = check(portion(group(1, MAIN, 1, 31L)));
        assertThat(r.detail()).isEqualTo("Cơ cấu món Canh 1 không thuộc nhóm món Món mặn.");
        assertThat(r.errors()).containsEntry("portions[0].groups[0]", r.detail());
    }

    @Test
    void inactiveCategoryOnlyKeptWhenAlreadyInPackage() {
        Result r = check(portion(group(4, MAIN, 1, 41L)));
        assertThat(r.detail()).isEqualTo("Nhóm món Món chay đã ngừng dùng.");
        Catalog kept = new Catalog(CATALOG.categories(), CATALOG.items(), Set.of(4L), Set.of());
        assertThat(PackageStructureValidator.validate(new PackageRequest("G01", "Suất thường",
                List.of(portion(group(4, MAIN, 1, 41L)))), kept)).isNull();
    }

    @Test
    void detailFollowsPriorityOrder() {
        // 12.3 ở phần đầu, 12.2 ở phần sau, 12.1 ở phần cuối: detail là 12.1, errors có cả ba.
        Result r = check(portion(group(1, MAIN, 5, 11L)), portion(group(1, MAIN, 1)), portion(group(2, SIDE, 1, 21L)));
        assertThat(r.detail()).isEqualTo(ONE_MAIN);
        assertThat(r.errors()).containsEntry("portions[0].groups[0].selectionQuantity", QUANTITY_RANGE)
                .containsEntry("portions[1].groups[0]", ITEMS_REQUIRED).containsEntry("portions[2]", ONE_MAIN);
    }
}
