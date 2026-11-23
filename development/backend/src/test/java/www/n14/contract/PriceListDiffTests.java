package www.n14.contract;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import www.n14.entity.menu.DishGroupRole;
import www.n14.service.contract.PriceListDiff;
import www.n14.service.contract.PriceListDiff.Change;
import www.n14.service.contract.PriceListDiff.Group;
import www.n14.service.contract.PriceListDiff.Pkg;

/** Thiết kế đợt 5 mục 4.5, BR-16.4, BR-16.13: so phiên bản với phiên bản đã xác nhận trước. */
class PriceListDiffTests {

    private static final Group SAVORY = new Group("Phần mặn", "Món mặn", DishGroupRole.MAIN, 1, List.of("Món mặn 1", "Món mặn 2"));
    private static final Group DESSERT = new Group("Phần mặn", "Tráng miệng", DishGroupRole.SIDE, 2, List.of("Tráng miệng 1", "Tráng miệng 2"));

    private static Pkg g01(int price, Group... groups) {
        return new Pkg("G01", "Suất thường", BigDecimal.valueOf(price), List.of(groups));
    }

    static Stream<Arguments> cases() {
        Pkg base = g01(35000, SAVORY, DESSERT);
        return Stream.of(
                // tên ca, phiên bản mới, đổi cơ cấu, trạng thái gói G01, thay đổi nhóm đầu tiên (null khi không có)
                Arguments.of("không đổi", List.of(base), false, Change.UNCHANGED, null),
                Arguments.of("chỉ đổi giá", List.of(g01(37000, SAVORY, DESSERT)), false, Change.CHANGED, null),
                Arguments.of("giá cùng số khác scale", List.of(new Pkg("G01", "Suất thường", new BigDecimal("35000.00"),
                        List.of(SAVORY, DESSERT))), false, Change.UNCHANGED, null),
                Arguments.of("đổi số lượng chọn", List.of(g01(35000, SAVORY, new Group("Phần mặn", "Tráng miệng",
                        DishGroupRole.SIDE, 1, DESSERT.items()))), true, Change.CHANGED, Change.CHANGED),
                Arguments.of("đổi loại", List.of(g01(35000, SAVORY, new Group("Phần mặn", "Tráng miệng",
                        DishGroupRole.MAIN, 2, DESSERT.items()))), true, Change.CHANGED, Change.CHANGED),
                Arguments.of("thêm cơ cấu món", List.of(g01(35000, new Group("Phần mặn", "Món mặn", DishGroupRole.MAIN, 1,
                        List.of("Món mặn 1", "Món mặn 2", "Món mặn 3")), DESSERT)), true, Change.CHANGED, Change.CHANGED),
                Arguments.of("bỏ nhóm", List.of(g01(35000, SAVORY)), true, Change.CHANGED, Change.REMOVED),
                Arguments.of("thêm nhóm", List.of(g01(35000, SAVORY, DESSERT,
                        new Group("Phần chay", "Món chay", DishGroupRole.MAIN, 1, List.of("Món chay 1")))),
                        true, Change.CHANGED, Change.ADDED),
                Arguments.of("bỏ gói", List.of(), true, Change.REMOVED, null),
                Arguments.of("thêm gói khác", List.of(base, new Pkg("G02", "Suất chay", BigDecimal.ONE, List.of())),
                        true, Change.UNCHANGED, null));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cases")
    void compare(String name, List<Pkg> current, boolean structureChanged, Change packageChange, Change groupChange) {
        PriceListDiff diff = PriceListDiff.compare(1, List.of(g01(35000, SAVORY, DESSERT)), current);
        assertThat(diff.baseVersionNo()).isEqualTo(1);
        assertThat(diff.structureChanged()).isEqualTo(structureChanged);
        PriceListDiff.PackageDiff g01 = diff.packages().stream().filter(p -> p.code().equals("G01")).findFirst().orElseThrow();
        assertThat(g01.change()).isEqualTo(packageChange);
        assertThat(g01.groups().isEmpty() ? null : g01.groups().get(0).change()).isEqualTo(groupChange);
    }

    @Test
    void newPackageIsAddedAndRemovedPackageKeepsOldPrice() {
        PriceListDiff diff = PriceListDiff.compare(1, List.of(g01(35000, SAVORY)),
                List.of(new Pkg("G02", "Suất chay", BigDecimal.TEN, List.of())));
        assertThat(diff.packages()).extracting(PriceListDiff.PackageDiff::code, PriceListDiff.PackageDiff::change)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("G02", Change.ADDED),
                        org.assertj.core.groups.Tuple.tuple("G01", Change.REMOVED));
        assertThat(diff.packages().get(1).oldPrice()).isEqualByComparingTo("35000");
    }

    @Test
    void changedGroupListsAddedAndRemovedItemsAndOldNewQuantity() {
        Group after = new Group("Phần mặn", "Tráng miệng", DishGroupRole.SIDE, 1, List.of("Tráng miệng 2", "Tráng miệng 3"));
        PriceListDiff.GroupDiff g = PriceListDiff.compare(1, List.of(g01(35000, DESSERT)), List.of(g01(35000, after)))
                .packages().get(0).groups().get(0);
        assertThat(g.addedItems()).containsExactly("Tráng miệng 3");
        assertThat(g.removedItems()).containsExactly("Tráng miệng 1");
        assertThat(List.of(g.oldQuantity(), g.oldItemCount(), g.newQuantity(), g.newItemCount())).containsExactly(2, 2, 1, 2);
    }
}
