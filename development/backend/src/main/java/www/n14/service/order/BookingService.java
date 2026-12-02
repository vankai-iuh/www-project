package www.n14.service.order;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.config.SchedulingConfig;
import www.n14.dto.account.MessageResponse;
import www.n14.dto.order.BookingResults.BookingRequest;
import www.n14.dto.order.BookingResults.BookingResult;
import www.n14.dto.order.BookingResults.MyBooking;
import www.n14.dto.order.EmployeeMenu;
import www.n14.dto.order.EmployeeMenu.BookingView;
import www.n14.dto.order.EmployeeMenu.DishRef;
import www.n14.dto.order.EmployeeMenu.MenuDay;
import www.n14.dto.order.EmployeeMenu.MenuGroup;
import www.n14.dto.order.EmployeeMenu.MenuPackage;
import www.n14.dto.order.EmployeeMenu.MenuPortion;
import www.n14.dto.order.EmployeeMenu.MenuShift;
import www.n14.entity.account.AccountStatus;
import www.n14.entity.account.CompanyUserAccount;
import www.n14.entity.account.Employee;
import www.n14.entity.contract.Contract;
import www.n14.entity.contract.PriceListVersion;
import www.n14.entity.menu.Dish;
import www.n14.entity.menu.DishGroupRole;
import www.n14.entity.menu.DishStructureItem;
import www.n14.entity.menu.MealPackage;
import www.n14.entity.menu.MenuCell;
import www.n14.entity.menu.Portion;
import www.n14.entity.menu.PortionDishGroup;
import www.n14.entity.menu.ServingMenu;
import www.n14.entity.menu.ShiftDay;
import www.n14.entity.menu.WeeklyMenuStatus;
import www.n14.entity.order.MealRegistration;
import www.n14.entity.order.RegistrationStatus;
import www.n14.entity.supplier.Supplier;
import www.n14.exception.BusinessException;
import www.n14.repository.account.EmployeeRepository;
import www.n14.repository.account.UserAccountRepository;
import www.n14.repository.menu.MealPackageRepository;
import www.n14.repository.menu.ShiftDayRepository;
import www.n14.repository.order.MealRegistrationRepository;
import www.n14.service.contract.ContractRules;
import www.n14.service.contract.PriceLookup;

/**
 * UC-32 Đặt món (thiết kế đợt 7 mục 3). Thực đơn trong ngày tính lúc đọc từ ô của ngày và bản chép gói trong phiên bản
 * áp dụng ngày phục vụ: n trong ngày bằng min(n, số món còn hiện), bằng số món còn hiện thì nhóm đi kèm, nhóm hết món
 * thì ẩn, phần hết Món chính thì không chọn được (mục 2.3, Q-55, Q-74). Đặt, đổi, hủy khóa dòng nhân viên rồi dòng
 * ngày của ca (BR-32.4, BR-34.10).
 */
@Service
@RequiredArgsConstructor
public class BookingService {

    static final String NO_SHIFT = "Không có ca nào đang mở hoặc sắp mở.";                                // 2.1
    static final String CLOSED = "Ca đã đóng đặt món lúc %s. Không thể đặt hoặc sửa.";                      // 6.1
    static final String NOT_OPEN = "Ca chưa mở đặt món.";                                                   // đề xuất
    static final String DUPLICATE = "Bạn đã có suất bữa %s ngày %s của %s.";                               // 6.2
    static final String CHOICE = "Vui lòng chọn ít nhất 1 và tối đa %d món ở nhóm %s của %s.";              // 6.3
    static final String INVALID = "Gói hoặc phần đã chọn không còn trong thực đơn của ca.";                 // đề xuất
    static final String DISABLED = "Tài khoản đã bị vô hiệu hóa. Vui lòng liên hệ quản trị của tổ chức.";      // như UC-03
    static final String SHIFT_NOT_FOUND = "Không tìm thấy ca đặt món.";
    static final String BOOKING_NOT_FOUND = "Không tìm thấy lượt đặt món.";
    static final String PLACED = "Đã đặt %s, %s, %s cho bữa %s %s.";                                        // bước 7
    static final String SAVED = "Đã lưu lựa chọn.";                                                         // 3a, đề xuất
    static final String CANCELLED = "Đã hủy đặt món bữa %s %s.";                                            // 3b, đề xuất
    static final int DAYS = 7;
    static final String RANGE_INVALID = "Khoảng ngày không hợp lệ, tối đa 92 ngày.";                       // 1a.2.1
    static final int MAX_RANGE_DAYS = 92;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm").withZone(SchedulingConfig.ZONE);
    private static final List<String> WEEKDAYS =
            List.of("Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy", "Chủ Nhật");

    private final ShiftDayRepository shiftDays;
    private final MealRegistrationRepository registrations;
    private final MealPackageRepository packages;
    private final EmployeeRepository employees;
    private final UserAccountRepository accounts;
    private final PriceLookup priceLookup;
    private final Clock clock;

    // ---- xem thực đơn ----

    /** Bước 2, BR-32.13: các ngày có ca trong tuần Thứ Hai đến Chủ Nhật chứa from (không trước tuần hiện tại). */
    @Transactional(readOnly = true)
    public EmployeeMenu menu(long companyId, long accountId, LocalDate requested) {
        Instant now = clock.instant();
        LocalDate thisWeek = LocalDate.now(clock).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate asked = requested == null ? thisWeek : requested.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate from = asked.isBefore(thisWeek) ? thisWeek : asked;
        LocalDate to = from.plusDays(DAYS - 1);
        long employeeId = employee(accountId).getId();
        Map<Long, MealRegistration> booked = registrations.findActiveBetween(employeeId, from, to).stream()
                .collect(Collectors.toMap(r -> r.getShiftDay().getId(), r -> r, (a, b) -> a));
        Copies copies = new Copies();
        Map<LocalDate, List<MenuShift>> byDate = new LinkedHashMap<>();
        for (ShiftDay day : shiftDays.findForCompany(companyId, ContractRules.CONFIRMED_UNFINISHED, from, to)) {
            Contract c = day.getWeeklyMenu().getContract();
            MealRegistration r = booked.get(day.getId());
            byDate.computeIfAbsent(day.getServiceDate(), k -> new ArrayList<>()).add(new MenuShift(day.getId(),
                    day.getMealShift().getMealType().getName(), supplierName(c), deliveryText(c),
                    day.getOpenAt(), day.getCloseAt(), state(day, now), r == null ? null : view(r),
                    menus(day, copies).stream().map(BookingService::view).toList()));
        }
        List<MenuDay> days = byDate.entrySet().stream()
                .map(e -> new MenuDay(e.getKey(), weekday(e.getKey()), e.getValue())).toList();
        return new EmployeeMenu(from, to, days);
    }

    /** Luồng 1a, BR-32.14: "Suất đã đặt" của chính nhân viên, mặc định 30 ngày trước tới 13 ngày sau hôm nay. */
    @Transactional(readOnly = true)
    public List<MyBooking> bookings(long accountId, LocalDate from, LocalDate to) {
        LocalDate today = LocalDate.now(clock);
        LocalDate start = from == null ? today.minusDays(30) : from;
        LocalDate end = to == null ? today.plusDays(13) : to;
        if (end.isBefore(start) || ChronoUnit.DAYS.between(start, end) >= MAX_RANGE_DAYS) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, RANGE_INVALID);
        }
        return registrations.findForEmployee(employee(accountId).getId(), start, end).stream()
                .map(r -> new MyBooking(r.getId(), r.getServiceDate(), weekday(r.getServiceDate()), r.getMealType().getName(),
                        supplierName(r.getShiftDay().getWeeklyMenu().getContract()), r.getStatus(),
                        r.getPortion().getMealPackage().getName(), r.getPortion().getName(),
                        r.getDishes().stream().map(Dish::getName).toList()))
                .toList();
    }

    // ---- đặt, đổi, hủy ----

    /** Bước 5 đến 7. */
    @Transactional
    public BookingResult place(long companyId, long accountId, BookingRequest request) {
        Employee employee = lockEmployee(accountId);
        ShiftDay day = openDay(companyId, request.shiftDayId());
        Instant now = clock.instant();
        Optional<MealRegistration> existing = registrations.findActive(employee.getId(), day.getServiceDate(),
                day.getMealShift().getMealType().getId());
        if (existing.isPresent()) {
            MealRegistration other = existing.get();
            throw new BusinessException(HttpStatus.CONFLICT, DUPLICATE.formatted(other.getMealType().getName(),
                    DATE.format(other.getServiceDate()), supplierName(other.getShiftDay().getWeeklyMenu().getContract())));
        }
        Choice choice = choose(day, request);
        MealRegistration r = new MealRegistration(employee, day, now);
        choice.applyTo(r, now);
        registrations.save(r);
        return new BookingResult(view(r), PLACED.formatted(choice.packageName(), choice.portion().getName(),
                choice.chosenNames(), day.getMealShift().getMealType().getName(), dayLabel(day.getServiceDate())));
    }

    /** Luồng 3a: đổi gói, phần, món của lượt PLACED trong cùng ngày của ca. */
    @Transactional
    public BookingResult change(long companyId, long accountId, long id, BookingRequest request) {
        Employee employee = lockEmployee(accountId);
        MealRegistration r = own(employee, id);
        if (!r.getShiftDay().getId().equals(request.shiftDayId())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, INVALID);
        }
        ShiftDay day = openDay(companyId, r.getShiftDay().getId());
        requirePlaced(r, day);
        choose(day, request).applyTo(r, clock.instant());
        return new BookingResult(view(r), SAVED);
    }

    /** Luồng 3b. */
    @Transactional
    public MessageResponse cancel(long companyId, long accountId, long id) {
        Employee employee = lockEmployee(accountId);
        MealRegistration r = own(employee, id);
        ShiftDay day = openDay(companyId, r.getShiftDay().getId());
        requirePlaced(r, day);
        r.cancel(clock.instant());
        return new MessageResponse(CANCELLED.formatted(day.getMealShift().getMealType().getName(),
                DATE.format(day.getServiceDate())));
    }

    // ---- thực đơn trong ngày ----

    /** Một thực đơn phục vụ của ngày: bản chép gói và các phần còn hiện. */
    record DayMenu(ServingMenu servingMenu, MealPackage copy, List<DayPortion> portions) {}

    record DayPortion(Portion portion, boolean selectable, List<DayGroup> groups) {}

    record DayGroup(PortionDishGroup group, int choose, boolean fixed, List<Dish> dishes) {}

    /** Bản chép gói theo phiên bản áp dụng ngày phục vụ (PriceLookup.versionFor), nhớ trong một lần gọi. */
    private final class Copies {
        private final Map<String, Optional<PriceListVersion>> versions = new HashMap<>();
        private final Map<Long, Map<String, MealPackage>> copies = new HashMap<>();

        MealPackage get(long partnershipId, LocalDate date, String code) {
            return versions.computeIfAbsent(partnershipId + ":" + date, k -> priceLookup.versionFor(partnershipId, date))
                    .map(v -> copies.computeIfAbsent(v.getId(), k -> packages.findCopies(k).stream()
                            .collect(Collectors.toMap(MealPackage::getCode, p -> p, (a, b) -> a))).get(code))
                    .orElse(null);
        }
    }

    private List<DayMenu> menus(ShiftDay day, Copies copies) {
        long partnershipId = day.getWeeklyMenu().getContract().getPartnership().getId();
        Map<ServingMenu, Map<Long, Dish>> shown = new LinkedHashMap<>();
        for (MenuCell cell : day.getCells()) {
            Map<Long, Dish> byItem = shown.computeIfAbsent(cell.getServingMenu(), k -> new HashMap<>());
            if (!cell.isHidden() && cell.getDish() != null) {
                byItem.put(cell.getStructureItem().getId(), cell.getDish());
            }
        }
        List<DayMenu> result = new ArrayList<>();
        shown.forEach((menu, byItem) -> {
            MealPackage copy = copies.get(partnershipId, day.getServiceDate(), menu.getPackageCode());
            if (copy == null) {
                return;
            }
            List<DayPortion> portions = new ArrayList<>();
            for (Portion p : copy.getPortions()) {
                List<DayGroup> groups = new ArrayList<>();
                for (PortionDishGroup g : p.getGroups()) {
                    Map<Long, Dish> dishes = new LinkedHashMap<>();
                    for (DishStructureItem item : g.getItems()) {
                        Dish d = byItem.get(item.getId());
                        if (d != null) {
                            dishes.putIfAbsent(d.getId(), d);
                        }
                    }
                    if (dishes.isEmpty()) {
                        continue;
                    }
                    int choose = Math.min(g.getSelectionQuantity(), dishes.size());
                    groups.add(new DayGroup(g, choose, choose == dishes.size(), List.copyOf(dishes.values())));
                }
                boolean selectable = groups.stream().anyMatch(g -> g.group().getRole() == DishGroupRole.MAIN);
                portions.add(new DayPortion(p, selectable, groups));
            }
            result.add(new DayMenu(menu, copy, portions));
        });
        result.sort((a, b) -> a.servingMenu().getId().compareTo(b.servingMenu().getId()));
        return result;
    }

    /** Lựa chọn đã kiểm theo cơ cấu (BR-32.5): món gồm món chọn và món đi kèm. */
    record Choice(ServingMenu servingMenu, String packageName, Portion portion, List<Dish> chosen, List<Dish> all) {

        void applyTo(MealRegistration r, Instant now) {
            r.choose(servingMenu, portion, all, now);
        }

        String chosenNames() {
            return (chosen.isEmpty() ? all : chosen).stream().map(Dish::getName).collect(Collectors.joining(", "));
        }
    }

    private Choice choose(ShiftDay day, BookingRequest request) {
        DayMenu menu = menus(day, new Copies()).stream()
                .filter(m -> m.servingMenu().getId().equals(request.servingMenuId())).findFirst()
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, INVALID));
        DayPortion portion = menu.portions().stream()
                .filter(p -> p.selectable() && p.portion().getName().equals(request.portionName())).findFirst()
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, INVALID));
        Set<Long> picked = new LinkedHashSet<>(request.dishIds() == null ? List.of() : request.dishIds());
        picked.removeIf(Objects::isNull);
        String portionName = portion.portion().getName();
        List<Dish> chosen = new ArrayList<>();
        List<Dish> all = new ArrayList<>();
        Set<Long> allowed = new LinkedHashSet<>();
        DayGroup firstChoice = portion.groups().get(0);
        boolean anyChoice = false;
        for (DayGroup g : portion.groups()) {
            if (g.fixed()) {
                all.addAll(g.dishes());
                continue;
            }
            firstChoice = anyChoice ? firstChoice : g;
            anyChoice = true;
            List<Dish> selected = g.dishes().stream().filter(d -> picked.contains(d.getId())).toList();
            g.dishes().forEach(d -> allowed.add(d.getId()));
            if (selected.isEmpty() || selected.size() > g.choose()) {
                throw choiceError(g, portionName);
            }
            chosen.addAll(selected);
            all.addAll(selected);
        }
        if (!allowed.containsAll(picked)) {
            throw choiceError(firstChoice, portionName);
        }
        return new Choice(menu.servingMenu(), menu.copy().getName(), portion.portion(), chosen,
                all.stream().distinct().toList());
    }

    private static BusinessException choiceError(DayGroup g, String portionName) {
        return new BusinessException(HttpStatus.BAD_REQUEST,
                CHOICE.formatted(g.choose(), g.group().getDishCategory().getName(), portionName));
    }

    // ---- dùng chung ----

    /** Mục 3.2: đã chốt hoặc tới giờ đóng là đóng (BR-32.3); chưa mở mà chưa tới giờ đóng là chưa mở. */
    static String state(ShiftDay day, Instant now) {
        if (day.isClosed() || !now.isBefore(day.getCloseAt())) {
            return "CLOSED";
        }
        return day.isOpened() ? "OPEN" : "NOT_OPEN";
    }

    /** Khóa ngày của ca của doanh nghiệp, rồi kiểm ca đang mở theo giờ server lúc ghi (BR-32.3, BR-34.10, NFR-07). */
    private ShiftDay openDay(long companyId, long shiftDayId) {
        ShiftDay day = shiftDays.lockById(shiftDayId).filter(d -> visible(d, companyId))
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, SHIFT_NOT_FOUND));
        switch (state(day, clock.instant())) {
            case "CLOSED" -> throw new BusinessException(HttpStatus.CONFLICT, CLOSED.formatted(TIME.format(day.getCloseAt())));
            case "NOT_OPEN" -> throw new BusinessException(HttpStatus.CONFLICT, NOT_OPEN);
            default -> {
                return day;
            }
        }
    }

    /** BR-32.1: thực đơn tuần đã công bố của hợp đồng đã xác nhận của doanh nghiệp, ngày trong thời hạn. */
    private static boolean visible(ShiftDay day, long companyId) {
        Contract c = day.getWeeklyMenu().getContract();
        return c.getPartnership().getCompany().getId() == companyId
                && day.getWeeklyMenu().getStatus() == WeeklyMenuStatus.PUBLISHED
                && ContractRules.coversServiceDate(c, day.getServiceDate());
    }

    /** Lượt đã chốt thì báo như ca đã đóng (6.1); lượt đã hủy không còn sửa được. */
    private static void requirePlaced(MealRegistration r, ShiftDay day) {
        if (r.getStatus() == RegistrationStatus.LOCKED) {
            throw new BusinessException(HttpStatus.CONFLICT, CLOSED.formatted(TIME.format(day.getCloseAt())));
        }
        if (r.getStatus() != RegistrationStatus.PLACED) {
            throw new BusinessException(HttpStatus.NOT_FOUND, BOOKING_NOT_FOUND);
        }
    }

    private MealRegistration own(Employee employee, long id) {
        return registrations.findByIdAndEmployeeId(id, employee.getId())
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, BOOKING_NOT_FOUND));
    }

    private Employee employee(long accountId) {
        return ((CompanyUserAccount) accounts.findById(accountId).orElseThrow()).getEmployee();
    }

    /** Khóa dòng nhân viên rồi kiểm lại tài khoản: Admin vừa vô hiệu hóa trong lúc yêu cầu chờ khóa thì từ chối (BR-04.7). */
    private Employee lockEmployee(long accountId) {
        Employee e = employees.findForUpdate(employee(accountId).getId()).orElseThrow();
        if (accounts.statusOf(accountId) != AccountStatus.ACTIVE) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, DISABLED);
        }
        return e;
    }

    private static MenuPackage view(DayMenu m) {
        return new MenuPackage(m.servingMenu().getId(), m.copy().getName(), m.portions().stream()
                .map(p -> new MenuPortion(p.portion().getName(), p.selectable(), p.groups().stream()
                        .map(g -> new MenuGroup(g.group().getDishCategory().getName(), g.group().getRole(), g.choose(),
                                g.fixed(), g.dishes().stream().map(BookingService::ref).toList()))
                        .toList()))
                .toList());
    }

    static BookingView view(MealRegistration r) {
        return new BookingView(r.getId(), r.getStatus(), r.getServingMenu().getId(),
                r.getPortion().getMealPackage().getName(), r.getPortion().getName(),
                r.getDishes().stream().map(BookingService::ref).toList());
    }

    private static DishRef ref(Dish d) {
        return new DishRef(d.getId(), d.getName(), d.getImageFileKey() != null);
    }

    public static String supplierName(Contract c) {
        Supplier s = c.getPartnership().getSupplier();
        return s.getDisplayName() == null || s.getDisplayName().isBlank() ? s.getLegalName() : s.getDisplayName();
    }

    static String deliveryText(Contract c) {
        return c.getDelivery() == null ? null : c.getDelivery().fullText();
    }

    static String weekday(LocalDate date) {
        return WEEKDAYS.get(date.getDayOfWeek().getValue() - 1);
    }

    /** "Thứ Hai, 26/10/2026". */
    static String dayLabel(LocalDate date) {
        return weekday(date) + ", " + DATE.format(date);
    }
}
