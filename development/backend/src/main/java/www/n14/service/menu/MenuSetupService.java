package www.n14.service.menu;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.menu.MenuSetup;
import www.n14.dto.menu.PackageOptions;
import www.n14.dto.menu.ServingMenuDetail;
import www.n14.dto.menu.ServingMenuRequest;
import www.n14.dto.menu.ServingMenuResult;
import www.n14.dto.menu.ShiftRequest;
import www.n14.dto.menu.ShiftResult;
import www.n14.dto.menu.ShiftView;
import www.n14.dto.menu.StructurePortion;
import www.n14.entity.contract.Contract;
import www.n14.entity.contract.ContractScope;
import www.n14.entity.contract.PriceListStatus;
import www.n14.entity.contract.PriceListVersion;
import www.n14.entity.menu.DefaultDish;
import www.n14.entity.menu.Dish;
import www.n14.entity.menu.DishStructureItem;
import www.n14.entity.menu.MealPackage;
import www.n14.entity.menu.MealShift;
import www.n14.entity.menu.MealType;
import www.n14.entity.menu.Portion;
import www.n14.entity.menu.PortionDishGroup;
import www.n14.entity.menu.RecordStatus;
import www.n14.entity.menu.ServingMenu;
import www.n14.exception.BusinessException;
import www.n14.repository.contract.ContractRepository;
import www.n14.repository.contract.PriceListVersionRepository;
import www.n14.repository.menu.DishRepository;
import www.n14.repository.menu.MealPackageRepository;
import www.n14.repository.menu.MealShiftRepository;
import www.n14.repository.menu.ServingMenuRepository;
import www.n14.service.contract.ContractRules;
import www.n14.service.contract.PriceLookup;

/**
 * UC-26 ca ăn, UC-27 thực đơn phục vụ (thiết kế đợt 6 mục 2, 3, 10.2, 10.3). supplierId luôn là nhà cung cấp của tài
 * khoản đang đăng nhập; hợp đồng, ca, thực đơn phục vụ của nhà cung cấp khác trả 404.
 */
@Service
@RequiredArgsConstructor
public class MenuSetupService {

    public static final List<String> WEEKDAYS = List.of("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN");

    static final String CONTRACT_NOT_FOUND = "Không tìm thấy hợp đồng.";
    static final String SHIFT_NOT_FOUND = "Không tìm thấy ca.";
    static final String MENU_NOT_FOUND = "Không tìm thấy thực đơn phục vụ.";
    public static final String NOT_OPEN =
            "Hợp đồng chưa được doanh nghiệp xác nhận hoặc đã kết thúc nên không thiết lập được khung thực đơn.";
    static final String MEAL_TYPE_REQUIRED = "Vui lòng chọn loại bữa.";
    static final String MEAL_TYPE_OUT = "Loại bữa không có trong phạm vi hợp đồng.";
    static final String SHIFT_EXISTS = "Hợp đồng đã có ca cho loại bữa này.";                               // UC-26 4.1
    static final String TIME_ORDER = "Giờ mở đặt món phải trước giờ đóng, và giờ đóng phải trước giờ giao."; // UC-26 6.1
    static final String TIME_RANGE = "Giờ giao phải nằm trong ngày phục vụ; giờ mở và giờ đóng đặt món phải từ "
            + "00:00 ngày hôm trước tới trước giờ giao.";                                                  // UC-26 6.2
    static final String SHIFT_USED = "Ca đã được dùng trong thực đơn tuần nên không xóa được.";             // UC-26 3b.2.1
    static final String SHIFT_SAVED_EMPTY = "Đã lưu ca %s. Ca chưa có thực đơn phục vụ nên chưa mở đặt món."; // UC-26 bước 6
    static final String SHIFT_SAVED = "Đã lưu ca %s.";
    static final String NAME_REQUIRED = "Vui lòng nhập tên thực đơn phục vụ.";
    static final String NAME_TOO_LONG = "Tên thực đơn phục vụ tối đa 100 ký tự.";
    static final String NO_DAY = "Vui lòng chọn ít nhất một ngày áp dụng.";                                 // UC-27 6.1
    static final String DAY_OUT = "Ngày áp dụng phải nằm trong ngày phục vụ của hợp đồng.";
    static final String PACKAGE_OUT = "Gói không có trong bảng giá đã xác nhận của hợp đồng.";
    static final String PACKAGE_USED = "Gói này đã có thực đơn phục vụ trong ca.";
    static final String PACKAGE_LOCKED = "Không đổi được gói của thực đơn phục vụ.";
    public static final String DISH_INVALID = "Món không thuộc nhóm món của dòng hoặc đã ngừng sử dụng.";
    static final String MENU_SAVED = "Đã lưu thực đơn phục vụ %s.";
    private static final int MAX_NAME = 100;

    private final ContractRepository contracts;
    private final MealShiftRepository shifts;
    private final ServingMenuRepository servingMenus;
    private final PriceListVersionRepository versions;
    private final MealPackageRepository packages;
    private final DishRepository dishes;
    private final PriceLookup priceLookup;
    private final Clock clock;

    /** Gói chọn được của hợp đồng (mục 8, đề xuất 5): copy là bản chép trong phiên bản cho cơ cấu và giá. */
    record Option(String code, String name, BigDecimal price, LocalDate effectiveFrom, MealPackage copy) {}

    // ---- UC-26 ----

    @Transactional(readOnly = true)
    public MenuSetup setup(long supplierId, long contractId) {
        Contract c = contract(supplierId, contractId);
        List<MealShift> list = shifts.findByContractIdOrderById(c.getId());
        Map<String, Option> options = options(c);
        Set<Long> used = list.stream().map(s -> s.getMealType().getId()).collect(Collectors.toSet());
        return new MenuSetup(c.getId(), c.getContractNo(), c.getPartnership().getCompany().getLegalName(),
                c.getStatus(), c.getStartDate(), c.getEndDate(), ContractRules.isSetupOpen(c),
                c.getScopes().stream().map(s -> new MenuSetup.SetupScope(s.getMealType().getId(),
                        s.getMealType().getName(), weekdays(s))).toList(),
                c.getScopes().stream().map(ContractScope::getMealType).filter(m -> !used.contains(m.getId()))
                        .map(m -> new MenuSetup.SetupMealType(m.getId(), m.getName(), m.getDefaultOpenTime(),
                                m.getDefaultCloseTime(), m.getDefaultDeliveryTime())).toList(),
                list.stream().map(s -> view(s, options)).toList());
    }

    /** Bước 3 đến 6: loại bữa trong phạm vi (BR-26.2), chưa có ca (4.1), mốc giờ (6.1, 6.2). */
    @Transactional
    public ShiftResult createShift(long supplierId, long contractId, ShiftRequest r) {
        Contract c = open(contract(supplierId, contractId));
        if (r.mealTypeId() == null) {
            throw field(MEAL_TYPE_REQUIRED, "mealTypeId");
        }
        MealType mealType = c.getScopes().stream().map(ContractScope::getMealType)
                .filter(m -> m.getId().equals(r.mealTypeId())).findFirst()
                .orElseThrow(() -> field(MEAL_TYPE_OUT, "mealTypeId"));
        if (shifts.findByContractIdOrderById(c.getId()).stream()
                .anyMatch(s -> s.getMealType().getId().equals(mealType.getId()))) {
            throw new BusinessException(HttpStatus.CONFLICT, SHIFT_EXISTS);
        }
        checkTimes(r);
        MealShift s = new MealShift(c, mealType);
        s.setTimes(r.openDayOffset(), r.openTime(), r.closeDayOffset(), r.closeTime(), r.deliveryTime());
        shifts.saveAndFlush(s);
        return shiftResult(s, c);
    }

    /** Luồng 3a: chỉ đổi giờ; tuần đã khởi tạo giữ bản chép giờ cũ (BR-26.8). */
    @Transactional
    public ShiftResult updateShift(long supplierId, long id, ShiftRequest r) {
        MealShift s = shift(supplierId, id);
        open(s.getContract());
        checkTimes(r);
        s.setTimes(r.openDayOffset(), r.openTime(), r.closeDayOffset(), r.closeTime(), r.deliveryTime());
        return shiftResult(s, s.getContract());
    }

    /** Luồng 3b, BR-26.9: xóa ca cùng các thực đơn phục vụ khi ca chưa có trong thực đơn tuần nào. */
    @Transactional
    public void deleteShift(long supplierId, long id) {
        MealShift s = shift(supplierId, id);
        open(s.getContract());
        if (shifts.usedInWeeklyMenu(s.getId())) {
            throw new BusinessException(HttpStatus.CONFLICT, SHIFT_USED);
        }
        shifts.delete(s);
    }

    /** BR-26.3: mốc giờ tính bằng phút kể từ 00:00 ngày D; ngày tương đối chỉ là -1 hoặc 0. */
    static void checkTimes(ShiftRequest r) {
        if (!Set.of(-1, 0).contains(r.openDayOffset()) || !Set.of(-1, 0).contains(r.closeDayOffset())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, TIME_RANGE, Map.of("errors", Map.of("openDayOffset", TIME_RANGE)));
        }
        int open = minutes(r.openDayOffset(), r.openTime());
        int close = minutes(r.closeDayOffset(), r.closeTime());
        if (open >= close || close >= minutes(0, r.deliveryTime())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, TIME_ORDER, Map.of("errors", Map.of("closeTime", TIME_ORDER)));
        }
    }

    static int minutes(int dayOffset, LocalTime t) {
        return dayOffset * 24 * 60 + t.getHour() * 60 + t.getMinute();
    }

    private ShiftResult shiftResult(MealShift s, Contract c) {
        String name = s.getMealType().getName();
        return new ShiftResult(view(s, options(c)),
                (s.activeMenus().isEmpty() ? SHIFT_SAVED_EMPTY : SHIFT_SAVED).formatted(name));
    }

    private ShiftView view(MealShift s, Map<String, Option> options) {
        List<ServingMenu> menus = s.activeMenus();
        Set<String> days = new HashSet<>();
        menus.forEach(m -> days.addAll(m.weekdays()));
        return new ShiftView(s.getId(), s.getMealType().getId(), s.getMealType().getName(), s.getOpenDayOffset(),
                s.getOpenTime(), s.getCloseDayOffset(), s.getCloseTime(), s.getDeliveryTime(), ordered(days),
                menus.stream().map(m -> {
                    Option o = options.get(m.getPackageCode());
                    return new ShiftView.ServingMenuRow(m.getId(), m.getName(), m.getPackageCode(),
                            o == null ? null : o.name(), o == null ? null : o.price(),
                            o == null ? null : o.effectiveFrom(), m.weekdays(), m.getDefaults().size(),
                            o == null ? 0 : itemCount(o.copy()));
                }).toList());
    }

    // ---- UC-27 ----

    /** Bước 2: gói của bảng giá đã xác nhận, bỏ gói đã gắn trong ca (BR-27.4); rỗng thì giao diện hiện câu 2.1. */
    @Transactional(readOnly = true)
    public PackageOptions packageOptions(long supplierId, long shiftId) {
        MealShift s = shift(supplierId, shiftId);
        Set<String> used = s.activeMenus().stream().map(ServingMenu::getPackageCode).collect(Collectors.toSet());
        Map<Long, List<StructurePortion.DishOption>> dishOptions = dishOptions(supplierId);
        Contract c = s.getContract();
        return new PackageOptions(new PackageOptions.OptionShift(s.getId(), s.getMealType().getName(), c.getId(),
                c.getContractNo(), allowedWeekdays(s)),
                options(c).values().stream().filter(o -> !used.contains(o.code()))
                        .map(o -> new PackageOptions.PackageOption(o.code(), o.name(), o.price(), o.effectiveFrom(),
                                structure(o.copy(), Map.of(), dishOptions))).toList());
    }

    @Transactional
    public ServingMenuResult createServingMenu(long supplierId, long shiftId, ServingMenuRequest r) {
        MealShift s = shift(supplierId, shiftId);
        open(s.getContract());
        String name = name(r);
        Option o = options(s.getContract()).get(r.packageCode());
        if (o == null) {
            throw field(PACKAGE_OUT, "packageCode");
        }
        if (s.activeMenus().stream().anyMatch(m -> m.getPackageCode().equals(o.code()))) {
            throw new BusinessException(HttpStatus.CONFLICT, PACKAGE_USED);
        }
        ServingMenu m = new ServingMenu(s, o.code());
        fill(supplierId, m, name, r, o);
        s.getServingMenus().add(m);
        servingMenus.saveAndFlush(m);
        return menuResult(supplierId, m);
    }

    @Transactional(readOnly = true)
    public ServingMenuDetail getServingMenu(long supplierId, long id) {
        return detail(supplierId, servingMenu(supplierId, id));
    }

    /** Luồng 3a: sửa tên, ngày áp dụng, món mặc định; gói không đổi. */
    @Transactional
    public ServingMenuResult updateServingMenu(long supplierId, long id, ServingMenuRequest r) {
        ServingMenu m = servingMenu(supplierId, id);
        open(m.getMealShift().getContract());
        String name = name(r);
        if (!m.getPackageCode().equals(r.packageCode())) {
            throw field(PACKAGE_LOCKED, "packageCode");
        }
        Option o = options(m.getMealShift().getContract()).get(m.getPackageCode());
        if (o == null) {
            throw field(PACKAGE_OUT, "packageCode");
        }
        m.getDefaults().clear();
        servingMenus.flush();   // xóa món mặc định cũ trước khi chèn lại (ux_default_dish_menu_item)
        fill(supplierId, m, name, r, o);
        return menuResult(supplierId, m);
    }

    /** Luồng 3a "Xóa": xóa mềm (mục 8, đề xuất 4). */
    @Transactional
    public void deleteServingMenu(long supplierId, long id) {
        ServingMenu m = servingMenu(supplierId, id);
        open(m.getMealShift().getContract());
        m.delete(clock.instant());
    }

    private static String name(ServingMenuRequest r) {
        String name = r.name() == null ? "" : r.name().strip();
        if (name.isEmpty()) {
            throw field(NAME_REQUIRED, "name");
        }
        if (name.length() > MAX_NAME) {
            throw field(NAME_TOO_LONG, "name");
        }
        return name;
    }

    /** Ngày áp dụng (6.1, BR-27.3) rồi món mặc định (BR-27.5); đúng thì ghi vào m. */
    private void fill(long supplierId, ServingMenu m, String name, ServingMenuRequest r, Option o) {
        Set<String> days = new HashSet<>(r.weekdays() == null ? List.of() : r.weekdays());
        if (days.isEmpty()) {
            throw field(NO_DAY, "weekdays");
        }
        if (!new HashSet<>(allowedWeekdays(m.getMealShift())).containsAll(days)) {
            throw field(DAY_OUT, "weekdays");
        }
        Map<Long, DishStructureItem> items = new HashMap<>();
        for (Portion p : o.copy().getPortions()) {
            for (PortionDishGroup g : p.getGroups()) {
                g.getItems().forEach(i -> items.put(i.getId(), i));
            }
        }
        Map<Long, Dish> active = dishes.findForList(supplierId, null, RecordStatus.ACTIVE).stream()
                .collect(Collectors.toMap(Dish::getId, d -> d));
        Map<Long, Dish> chosen = new LinkedHashMap<>();
        if (r.defaults() != null && r.defaults().size() > items.size()) {
            throw field(DISH_INVALID, "defaults");   // mỗi cơ cấu món tối đa một món mặc định
        }
        for (ServingMenuRequest.DefaultInput d : r.defaults() == null ? List.<ServingMenuRequest.DefaultInput>of() : r.defaults()) {
            if (d.dishId() == null) {
                continue;
            }
            DishStructureItem item = items.get(d.structureItemId());
            Dish dish = active.get(d.dishId());
            if (item == null || dish == null || chosen.containsKey(item.getId()) || dish.getCategories().stream()
                    .noneMatch(c -> c.getId().equals(item.getDishCategory().getId()))) {
                throw field(DISH_INVALID, "defaults");
            }
            chosen.put(item.getId(), dish);
        }
        m.update(name, String.join(",", ordered(days)));
        chosen.forEach((itemId, dish) -> m.getDefaults().add(new DefaultDish(m, items.get(itemId), dish)));
    }

    private ServingMenuResult menuResult(long supplierId, ServingMenu m) {
        return new ServingMenuResult(detail(supplierId, m), MENU_SAVED.formatted(m.getName()));
    }

    private ServingMenuDetail detail(long supplierId, ServingMenu m) {
        MealShift s = m.getMealShift();
        Contract c = s.getContract();
        Option o = options(c).get(m.getPackageCode());
        Map<Long, Long> defaults = m.getDefaults().stream()
                .collect(Collectors.toMap(d -> d.getStructureItem().getId(), d -> d.getDish().getId()));
        return new ServingMenuDetail(m.getId(), s.getId(), c.getId(), c.getContractNo(), s.getMealType().getName(),
                m.getName(), m.getPackageCode(), o == null ? null : o.name(), o == null ? null : o.price(),
                o == null ? null : o.effectiveFrom(), m.weekdays(), allowedWeekdays(s),
                o == null ? List.of() : structure(o.copy(), defaults, dishOptions(supplierId)));
    }

    // ---- dùng chung ----

    /**
     * Mục 8, đề xuất 5: gói của phiên bản áp dụng hôm nay có giá hiện hành; gói chỉ có ở phiên bản CONFIRMED chưa tới
     * ngày hiệu lực lấy phiên bản sớm nhất có gói, kèm effectiveFrom (BR-27.7). Thứ tự theo thứ tự thêm vào bảng giá.
     */
    Map<String, Option> options(Contract c) {
        long partnershipId = c.getPartnership().getId();
        LocalDate today = LocalDate.now(clock);
        Map<String, Option> result = new LinkedHashMap<>();
        priceLookup.versionFor(partnershipId, today).ifPresent(v -> addOptions(result, v, null));
        versions.findByPartnershipId(partnershipId).stream()
                .filter(v -> v.getStatus() == PriceListStatus.CONFIRMED && v.getEffectiveDate().isAfter(today))
                .sorted(Comparator.comparing(PriceListVersion::getEffectiveDate)
                        .thenComparing(PriceListVersion::getVersionNo))
                .forEach(v -> addOptions(result, v, v.getEffectiveDate()));
        return result;
    }

    private void addOptions(Map<String, Option> result, PriceListVersion v, LocalDate effectiveFrom) {
        for (MealPackage copy : packages.findCopies(v.getId())) {
            result.putIfAbsent(copy.getCode(), new Option(copy.getCode(), copy.getName(),
                    copy.getPriceListPackage().getUnitPrice(), effectiveFrom, copy));
        }
    }

    /** Cây cơ cấu của một bản chép; defaults: cơ cấu món, món mặc định. Dùng lại ở UC-29. */
    static List<StructurePortion> structure(MealPackage copy, Map<Long, Long> defaults,
            Map<Long, List<StructurePortion.DishOption>> dishOptions) {
        return copy.getPortions().stream().map(p -> new StructurePortion(p.getName(), p.getGroups().stream()
                .map(g -> new StructurePortion.StructureGroup(g.getDishCategory().getId(), g.getDishCategory().getName(),
                        g.getRole(), g.getSelectionQuantity(), g.getItems().stream()
                        .map(i -> new StructurePortion.StructureLine(i.getId(), i.getDisplayName(), defaults.get(i.getId()),
                                dishOptions.getOrDefault(g.getDishCategory().getId(), List.of()))).toList()))
                .toList())).toList();
    }

    /** Món ACTIVE của nhà cung cấp theo nhóm món, sắp theo mã (BR-27.5, BR-29.3). */
    Map<Long, List<StructurePortion.DishOption>> dishOptions(long supplierId) {
        Map<Long, List<StructurePortion.DishOption>> result = new HashMap<>();
        for (Dish d : dishes.findForList(supplierId, null, RecordStatus.ACTIVE)) {
            d.getCategories().forEach(c -> result.computeIfAbsent(c.getId(), k -> new ArrayList<>())
                    .add(new StructurePortion.DishOption(d.getId(), d.getCode(), d.getName())));
        }
        return result;
    }

    private static int itemCount(MealPackage copy) {
        return copy.getPortions().stream().flatMap(p -> p.getGroups().stream()).mapToInt(g -> g.getItems().size()).sum();
    }

    /** BR-27.3: ngày phục vụ của dòng phạm vi hợp đồng ứng với loại bữa của ca. */
    static List<String> allowedWeekdays(MealShift s) {
        return s.getContract().getScopes().stream()
                .filter(x -> x.getMealType().getId().equals(s.getMealType().getId()))
                .findFirst().map(MenuSetupService::weekdays).orElse(List.of());
    }

    static List<String> weekdays(ContractScope s) {
        return s.getServingWeekdays() == null || s.getServingWeekdays().isBlank() ? List.of()
                : ordered(Set.of(s.getServingWeekdays().split(",")));
    }

    /** Ngày trong tuần theo thứ tự Thứ Hai đến Chủ Nhật; giá trị lạ bị bỏ ở bước kiểm (DAY_OUT). */
    static List<String> ordered(Set<String> days) {
        return WEEKDAYS.stream().filter(days::contains).toList();
    }

    private Contract contract(long supplierId, long contractId) {
        return contracts.findForSupplier(contractId, supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, CONTRACT_NOT_FOUND));
    }

    private MealShift shift(long supplierId, long id) {
        return shifts.findForSupplier(id, supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, SHIFT_NOT_FOUND));
    }

    private ServingMenu servingMenu(long supplierId, long id) {
        return servingMenus.findForSupplier(id, supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, MENU_NOT_FOUND));
    }

    /** BR-26.1, BR-27.6. */
    static Contract open(Contract c) {
        if (!ContractRules.isSetupOpen(c)) {
            throw new BusinessException(HttpStatus.CONFLICT, NOT_OPEN);
        }
        return c;
    }

    static BusinessException field(String message, String field) {
        return new BusinessException(HttpStatus.BAD_REQUEST, message, Map.of("errors", Map.of(field, message)));
    }
}
