package www.n14.service.contract;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import www.n14.entity.menu.DishGroupRole;

/**
 * UC-17 bước 2, thiết kế đợt 5 mục 4.5: so một phiên bản với phiên bản đã xác nhận trước đó. Hàm thuần: gói khớp theo
 * mã, nhóm theo (tên phần, nhóm món), cơ cấu món theo tên hiển thị (Q-58). structureChanged đúng khi có khác biệt
 * ngoài giá, kể cả thêm hoặc bỏ gói (BR-16.4, BR-16.13).
 */
public record PriceListDiff(Integer baseVersionNo, boolean structureChanged, List<PackageDiff> packages) {

    public enum Change { ADDED, REMOVED, CHANGED, UNCHANGED }

    /** Đầu vào: một gói của phiên bản. */
    public record Pkg(String code, String name, BigDecimal price, List<Group> groups) {}

    public record Group(String portionName, String categoryName, DishGroupRole role, int quantity, List<String> items) {}

    public record PackageDiff(String code, String name, Change change, BigDecimal oldPrice, BigDecimal newPrice,
            List<GroupDiff> groups) {}

    public record GroupDiff(String portionName, String categoryName, Change change, DishGroupRole oldRole,
            DishGroupRole newRole, Integer oldQuantity, Integer oldItemCount, Integer newQuantity, Integer newItemCount,
            List<String> addedItems, List<String> removedItems) {}

    public static PriceListDiff compare(Integer baseVersionNo, List<Pkg> base, List<Pkg> current) {
        Map<String, Pkg> old = new LinkedHashMap<>();
        base.forEach(p -> old.put(p.code(), p));
        List<PackageDiff> result = new ArrayList<>();
        boolean structureChanged = false;
        for (Pkg p : current) {
            Pkg o = old.remove(p.code());
            if (o == null) {
                result.add(new PackageDiff(p.code(), p.name(), Change.ADDED, null, p.price(), List.of()));
                structureChanged = true;
                continue;
            }
            List<GroupDiff> groups = groups(o.groups(), p.groups());
            structureChanged |= !groups.isEmpty();
            boolean priceChanged = o.price() == null || p.price() == null
                    ? !Objects.equals(o.price(), p.price()) : o.price().compareTo(p.price()) != 0;
            Change change = groups.isEmpty() && !priceChanged ? Change.UNCHANGED : Change.CHANGED;
            result.add(new PackageDiff(p.code(), p.name(), change, o.price(), p.price(), groups));
        }
        for (Pkg o : old.values()) {
            result.add(new PackageDiff(o.code(), o.name(), Change.REMOVED, o.price(), null, List.of()));
            structureChanged = true;
        }
        return new PriceListDiff(baseVersionNo, structureChanged, result);
    }

    /** Chỉ trả nhóm thêm, bỏ hoặc đổi loại, số lượng chọn, cơ cấu món. */
    private static List<GroupDiff> groups(List<Group> base, List<Group> current) {
        Map<String, Group> old = new LinkedHashMap<>();
        base.forEach(g -> old.put(key(g), g));
        List<GroupDiff> result = new ArrayList<>();
        for (Group g : current) {
            Group o = old.remove(key(g));
            if (o == null) {
                result.add(new GroupDiff(g.portionName(), g.categoryName(), Change.ADDED, null, g.role(), null, null,
                        g.quantity(), g.items().size(), g.items(), List.of()));
                continue;
            }
            List<String> added = g.items().stream().filter(i -> !o.items().contains(i)).toList();
            List<String> removed = o.items().stream().filter(i -> !g.items().contains(i)).toList();
            if (o.role() != g.role() || o.quantity() != g.quantity() || !added.isEmpty() || !removed.isEmpty()) {
                result.add(new GroupDiff(g.portionName(), g.categoryName(), Change.CHANGED, o.role(), g.role(),
                        o.quantity(), o.items().size(), g.quantity(), g.items().size(), added, removed));
            }
        }
        for (Group o : old.values()) {
            result.add(new GroupDiff(o.portionName(), o.categoryName(), Change.REMOVED, o.role(), null, o.quantity(),
                    o.items().size(), null, null, List.of(), o.items()));
        }
        return result;
    }

    private static String key(Group g) {
        return g.portionName() + "\u0000" + g.categoryName();
    }
}
