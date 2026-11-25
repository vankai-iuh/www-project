package www.n14.service.menu;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.format.DateTimeFormatter;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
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
import www.n14.dto.menu.WeeklyContract;
import www.n14.dto.menu.WeeklyMenuDetail;
import www.n14.dto.menu.WeeklyMenuResults.CellResult;
import www.n14.dto.menu.WeeklyMenuResults.MissingCell;
import www.n14.dto.menu.WeeklyMenuResults.SkippedMenu;
import www.n14.dto.menu.WeeklyMenuResults.SyncEntry;
import www.n14.dto.menu.WeeklyMenuResults.SyncPreview;
import www.n14.dto.menu.WeeklyMenuResults.WeeklyMenuCreated;
import www.n14.dto.menu.WeeklyMenuResults.WeeklyMenuResult;
import www.n14.dto.menu.WeeklyMenuRow;
import www.n14.entity.account.UserAccount;
import www.n14.entity.contract.Contract;
import www.n14.entity.contract.ContractStatus;
import www.n14.entity.contract.PriceListVersion;
import www.n14.entity.menu.DefaultDish;
import www.n14.entity.menu.Dish;
import www.n14.entity.menu.DishStructureItem;
import www.n14.entity.menu.MealPackage;
import www.n14.entity.menu.MealShift;
import www.n14.entity.menu.MenuCell;
import www.n14.entity.menu.MenuCellHistory;
import www.n14.entity.menu.Portion;
import www.n14.entity.menu.PortionDishGroup;
import www.n14.entity.menu.RecordStatus;
import www.n14.entity.menu.ServingMenu;
import www.n14.entity.menu.ShiftDay;
import www.n14.entity.menu.WeeklyMenu;
import www.n14.entity.menu.WeeklyMenuStatus;
import www.n14.exception.BusinessException;
import www.n14.repository.account.UserAccountRepository;
import www.n14.repository.contract.ContractRepository;
import www.n14.repository.menu.DishRepository;
import www.n14.repository.menu.MealPackageRepository;
import www.n14.repository.menu.MealShiftRepository;
import www.n14.repository.menu.MenuCellHistoryRepository;
import www.n14.repository.menu.ShiftDayRepository;
import www.n14.repository.menu.WeeklyMenuRepository;
import www.n14.service.contract.ContractRules;
import www.n14.service.contract.PriceLookup;
import www.n14.service.notification.EmailService;

/**
 * UC-29 Lập và công bố thực đơn tuần (thiết kế đợt 6 mục 4, 5, 10.4). supplierId luôn là nhà cung cấp của tài khoản
 * đang đăng nhập; thực đơn tuần, ô của nhà cung cấp khác trả 404. "Đã mở đặt món" đọc theo open_at của ngày (mục 7).
 */
@Service
@RequiredArgsConstructor
public class WeeklyMenuService {

    static final String NOT_FOUND = "Không tìm thấy thực đơn tuần.";
    static final String CELL_NOT_FOUND = "Không tìm thấy ô thực đơn.";
    static final String NOT_MONDAY = "Ngày bắt đầu tuần phải là Thứ Hai.";
    static final String EXISTS = "Thực đơn tuần này đã được khởi tạo.";                                     // luồng 1a
    static final String OUT_OF_TERM = "Tuần này nằm ngoài thời hạn của hợp đồng đã xác nhận.";             // 2.1
    static final String NO_SETUP = "Chưa có khung thực đơn. Vui lòng thiết lập ca và thực đơn phục vụ trước."; // 2.2
    static final String CREATED = "Đã khởi tạo thực đơn tuần %d/%d.";
    static final String LOCKED = "Ca đã mở đặt món nên không đổi được món của ngày này.";                   // 4a.2.1
    static final String DUPLICATE = "Nhóm %s của %s ngày %s có hai dòng cùng món %s; nhân viên sẽ phải chọn giữa "
            + "hai món giống nhau.";                                                                        // 5a.1
    static final String MISSING = "Còn %d ô chưa có món.";                                                  // 7.1
    static final String PUBLISHED = "Đã công bố thực đơn tuần %d/%d.";
    static final String STATE_CHANGED = "Trạng thái đã thay đổi, vui lòng tải lại.";
    static final String PUBLISHED_SUBJECT = "Thực đơn tuần %d của %s đã được công bố.";                     // bước 7
    static final String SYNCED = "Đã cập nhật cấu hình mới nhất; %d ô mới cần điền.";
    static final String PUBLISHED_EVENT = "WEEKLY_MENU_PUBLISHED";
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ContractRepository contracts;
    private final MealShiftRepository shifts;
    private final WeeklyMenuRepository weeklyMenus;
    private final ShiftDayRepository shiftDays;
    private final MenuCellHistoryRepository history;
    private final MealPackageRepository packages;
    private final DishRepository dishes;
    private final UserAccountRepository accounts;
    private final MenuSetupService setup;
    private final PriceLookup priceLookup;
    private final EmailService email;
    private final MenuScheduleService schedule;
    private final Clock clock;

    /** Kết quả cập nhật cơ cấu khi bảng giá đổi cơ cấu (BR-17.5): số ô mới cần điền và các tuần bị ảnh hưởng. */
    public record Restructured(int emptyCells, List<String> weeks) {}

    // ---- danh sách, khởi tạo ----

    @Transactional(readOnly = true)
    public List<WeeklyContract> contracts(long supplierId) {
        return contracts.findForSupplier(supplierId, (ContractStatus) null).stream().filter(ContractRules::isSetupOpen)
                .map(c -> new WeeklyContract(c.getId(), c.getContractNo(), c.getPartnership().getCompany().getLegalName(),
                        c.getStartDate(), c.getEndDate())).toList();
    }

    @Transactional(readOnly = true)
    public List<WeeklyMenuRow> list(long supplierId, long contractId) {
        Contract c = contract(supplierId, contractId);
        Instant now = clock.instant();
        return weeklyMenus.findByContractIdOrderByWeekStartDateDesc(c.getId()).stream()
                .map(w -> new WeeklyMenuRow(w.getId(), w.getWeekStartDate(), weekNo(w.getWeekStartDate()),
                        weekYear(w.getWeekStartDate()), w.getStatus(), emptyCells(w, now).size())).toList();
    }

    /** Bước 1, 2 (BR-29.1, BR-29.12): chép ca, thực đơn phục vụ theo ngày áp dụng, cơ cấu theo phiên bản của từng ngày. */
    @Transactional
    public WeeklyMenuCreated create(long supplierId, long contractId, LocalDate weekStart) {
        Contract c = MenuSetupService.open(contract(supplierId, contractId));
        if (weekStart == null || weekStart.getDayOfWeek() != DayOfWeek.MONDAY) {
            throw MenuSetupService.field(NOT_MONDAY, "weekStart");
        }
        Optional<WeeklyMenu> existing = weeklyMenus.findByContractIdAndWeekStartDate(c.getId(), weekStart);
        if (existing.isPresent()) {
            throw new BusinessException(HttpStatus.CONFLICT, EXISTS, Map.of("weeklyMenuId", existing.get().getId()));
        }
        List<LocalDate> dates = weekStart.datesUntil(weekStart.plusDays(7))
                .filter(d -> ContractRules.coversServiceDate(c, d)).toList();
        if (dates.isEmpty()) {
            throw new BusinessException(HttpStatus.CONFLICT, OUT_OF_TERM);
        }
        List<MealShift> list = shifts.findByContractIdOrderById(c.getId());
        if (list.stream().allMatch(s -> s.activeMenus().isEmpty())) {
            throw new BusinessException(HttpStatus.CONFLICT, NO_SETUP);
        }
        WeeklyMenu w = new WeeklyMenu(c, weekStart, clock.instant());
        Structures st = new Structures(c.getPartnership().getId());
        List<SkippedMenu> skipped = new ArrayList<>();
        for (LocalDate d : dates) {
            for (MealShift s : list) {
                ShiftDay day = new ShiftDay(w, s, d);
                copyTimes(day, s);
                for (ServingMenu m : menusFor(s, d)) {
                    MealPackage copy = st.copy(d, m.getPackageCode());
                    if (copy == null) {
                        skipped.add(new SkippedMenu(d, m.getName()));
                    } else {
                        reconcile(day, m, copy, true);
                    }
                }
                if (!day.getCells().isEmpty()) {
                    w.getDays().add(day);
                }
            }
        }
        weeklyMenus.saveAndFlush(w);
        return new WeeklyMenuCreated(detail(w, st), skipped, CREATED.formatted(weekNo(weekStart), weekYear(weekStart)));
    }

    @Transactional(readOnly = true)
    public WeeklyMenuDetail get(long supplierId, long id) {
        WeeklyMenu w = own(supplierId, id);
        return detail(w, new Structures(w.getContract().getPartnership().getId()));
    }

    // ---- điền món, công bố ----

    /** Bước 4, 5, luồng 4a, 5a: chỉ món ACTIVE thuộc nhóm món của dòng (BR-29.3); ngày đã mở thì không đổi (BR-29.6). */
    @Transactional
    public CellResult updateCell(long supplierId, long accountId, long id, long cellId, Long dishId) {
        WeeklyMenu w = own(supplierId, id);
        MenuSetupService.open(w.getContract());
        MenuCell cell = w.getDays().stream().flatMap(d -> d.getCells().stream())
                .filter(x -> x.getId() == cellId).findFirst()
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, CELL_NOT_FOUND));
        Instant now = clock.instant();
        if (cell.getShiftDay().lockedAt(now)) {
            throw new BusinessException(HttpStatus.CONFLICT, LOCKED);
        }
        Dish dish = dishId == null ? null : dishes.findByIdAndSupplierId(dishId, supplierId)
                .filter(d -> fits(d, cell.getStructureItem()))
                .orElseThrow(() -> MenuSetupService.field(MenuSetupService.DISH_INVALID, "dishId"));
        Dish old = cell.getDish();
        if (!Objects.equals(old == null ? null : old.getId(), dishId)) {
            cell.setDish(dish);
            if (w.getStatus() == WeeklyMenuStatus.PUBLISHED) {
                history.save(new MenuCellHistory(cell, old, dish, accounts.getReferenceById(accountId), now));
            }
        }
        Structures st = new Structures(w.getContract().getPartnership().getId());
        return new CellResult(view(cell), emptyCells(w, now).size(), duplicateWarning(cell, st));
    }

    /**
     * Bước 6, 7 (BR-29.4): đủ món ở các ngày chưa mở (đợt 6 mục 8, đề xuất 6) thì công bố và báo doanh nghiệp; ngày đã
     * qua giờ mở mà chưa tới giờ đóng được mở ngay (BR-29.5, đợt 7 mục 2.4).
     */
    @Transactional
    public WeeklyMenuResult publish(long supplierId, long id) {
        MenuSetupService.open(own(supplierId, id).getContract());
        WeeklyMenu w = weeklyMenus.lockById(id).orElseThrow();
        if (w.getStatus() != WeeklyMenuStatus.DRAFT) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        Instant now = clock.instant();
        List<MenuCell> empty = emptyCells(w, now);
        if (!empty.isEmpty()) {
            List<MissingCell> missing = empty.stream().map(c -> new MissingCell(c.getId(), c.getShiftDay().getServiceDate(),
                    c.getShiftDay().getMealShift().getMealType().getName(), c.getServingMenu().getName(),
                    c.getStructureItem().getDisplayName())).toList();
            throw new BusinessException(HttpStatus.BAD_REQUEST, MISSING.formatted(missing.size()), Map.of("missing", missing));
        }
        w.publish(now);
        schedule.openLate(w, now);   // BR-29.5: công bố muộn thì mở ngay ca chưa tới giờ đóng
        int weekNo = weekNo(w.getWeekStartDate());
        String supplierName = w.getContract().getPartnership().getSupplier().getDisplayName();
        String subject = PUBLISHED_SUBJECT.formatted(weekNo, supplierName);
        Map<String, Object> variables = Map.of("supplierName", supplierName, "weekLabel", weekLabel(w.getWeekStartDate()),
                "link", email.page("/employee/menu"));
        for (UserAccount to : accounts.findActiveCompanyAccounts(w.getContract().getPartnership().getCompany().getId())) {
            email.enqueue(PUBLISHED_EVENT, to, subject, "weekly-menu-published", variables,
                    PUBLISHED_EVENT + ":" + w.getId() + ":" + to.getId());
        }
        return new WeeklyMenuResult(detail(w, new Structures(w.getContract().getPartnership().getId())),
                PUBLISHED.formatted(weekNo, weekYear(w.getWeekStartDate())));
    }

    // ---- cập nhật cấu hình mới nhất (BR-29.10) ----

    @Transactional(readOnly = true)
    public SyncPreview syncPreview(long supplierId, long id) {
        WeeklyMenu w = own(supplierId, id);
        return sync(w, false).preview();
    }

    @Transactional
    public WeeklyMenuResult sync(long supplierId, long id) {
        WeeklyMenu w = own(supplierId, id);
        MenuSetupService.open(w.getContract());
        Synced r = sync(w, true);
        weeklyMenus.flush();
        return new WeeklyMenuResult(detail(w, new Structures(w.getContract().getPartnership().getId())),
                SYNCED.formatted(r.newEmpty()));
    }

    private record Synced(SyncPreview preview, int newEmpty) {}

    /**
     * Với mỗi ngày chưa mở trong thời hạn: thực đơn phục vụ theo khung (ngày áp dụng, gói có trong phiên bản của ngày)
     * so với thực đơn phục vụ đang có trong ngày; mốc giờ của ca. apply thì ghi thay đổi, giữ món các dòng còn lại.
     */
    private Synced sync(WeeklyMenu w, boolean apply) {
        Contract c = w.getContract();
        Instant now = clock.instant();
        Structures st = new Structures(c.getPartnership().getId());
        List<SyncEntry> added = new ArrayList<>();
        List<SyncEntry> removed = new ArrayList<>();
        List<SyncEntry> timeChanged = new ArrayList<>();
        int lost = 0;
        int newEmpty = 0;
        List<MealShift> list = shifts.findByContractIdOrderById(c.getId());
        for (LocalDate d : w.getWeekStartDate().datesUntil(w.getWeekStartDate().plusDays(7))
                .filter(x -> ContractRules.coversServiceDate(c, x)).toList()) {
            for (MealShift s : list) {
                ShiftDay day = w.getDays().stream()
                        .filter(x -> x.getServiceDate().equals(d) && x.getMealShift().getId().equals(s.getId()))
                        .findFirst().orElse(null);
                ShiftDay probe = day != null ? day : new ShiftDay(w, s, d);
                if (day == null) {
                    copyTimes(probe, s);
                }
                if (probe.lockedAt(now)) {
                    continue;
                }
                List<ServingMenu> desired = menusFor(s, d).stream().filter(m -> st.copy(d, m.getPackageCode()) != null).toList();
                Set<ServingMenu> current = new LinkedHashSet<>();
                probe.getCells().forEach(x -> current.add(x.getServingMenu()));
                for (ServingMenu m : desired) {
                    if (!current.contains(m)) {
                        added.add(new SyncEntry(d, m.getName()));
                    }
                }
                for (ServingMenu m : current) {
                    if (!desired.contains(m)) {
                        removed.add(new SyncEntry(d, m.getName()));
                        lost += (int) probe.getCells().stream()
                                .filter(x -> x.getServingMenu().equals(m) && x.getDish() != null).count();
                    }
                }
                if (day != null && timesDiffer(day, s)) {
                    timeChanged.add(new SyncEntry(d, s.getMealType().getName()));
                }
                if (!apply) {
                    continue;
                }
                probe.getCells().removeIf(x -> !desired.contains(x.getServingMenu()));
                for (ServingMenu m : desired) {
                    newEmpty += reconcile(probe, m, st.copy(d, m.getPackageCode()), !current.contains(m));
                }
                copyTimes(probe, s);
                if (day == null && !probe.getCells().isEmpty()) {
                    w.getDays().add(probe);
                } else if (day != null && probe.getCells().isEmpty()) {
                    w.getDays().remove(day);
                }
            }
        }
        boolean unchanged = added.isEmpty() && removed.isEmpty() && timeChanged.isEmpty();
        return new Synced(new SyncPreview(added, removed, timeChanged, lost, unchanged), newEmpty);
    }

    // ---- nối với bảng giá (thiết kế đợt 6 mục 5) ----

    /**
     * BR-17.5, BR-29.8: khớp lại ô của các ngày chưa mở từ ngày from theo cơ cấu của phiên bản áp dụng ngày đó; dòng
     * còn lại giữ món, dòng mới để trống, dòng bị bỏ thì xóa; gói không còn trong phiên bản thì gỡ thực đơn phục vụ.
     */
    @Transactional
    public Restructured restructure(long partnershipId, LocalDate from) {
        Instant now = clock.instant();
        Structures st = new Structures(partnershipId);
        int empty = 0;
        Set<String> weeks = new LinkedHashSet<>();
        for (ShiftDay day : shiftDays.findUnopened(partnershipId, from, now)) {
            Set<ServingMenu> menus = new LinkedHashSet<>();
            day.getCells().forEach(x -> menus.add(x.getServingMenu()));
            int before = empty;
            for (ServingMenu m : menus) {
                MealPackage copy = st.copy(day.getServiceDate(), m.getPackageCode());
                if (copy == null) {
                    day.getCells().removeIf(x -> x.getServingMenu().equals(m));
                } else {
                    empty += reconcile(day, m, copy, false);
                }
            }
            if (empty > before) {
                weeks.add(weekLabel(day.getWeeklyMenu().getWeekStartDate()));
            }
            if (day.getCells().isEmpty()) {
                day.getWeeklyMenu().getDays().remove(day);
            }
        }
        return new Restructured(empty, List.copyOf(weeks));
    }

    // ---- dùng chung ----

    /** Bản chép gói theo ngày phục vụ (PriceLookup.versionFor), nhớ trong một lần gọi. */
    private final class Structures {
        private final long partnershipId;
        private final Map<LocalDate, Optional<PriceListVersion>> versions = new HashMap<>();
        private final Map<Long, Map<String, MealPackage>> copies = new HashMap<>();

        Structures(long partnershipId) {
            this.partnershipId = partnershipId;
        }

        MealPackage copy(LocalDate date, String code) {
            return versions.computeIfAbsent(date, d -> priceLookup.versionFor(partnershipId, d))
                    .map(v -> copies.computeIfAbsent(v.getId(), k -> packages.findCopies(k).stream()
                            .collect(Collectors.toMap(MealPackage::getCode, p -> p, (a, b) -> a))).get(code))
                    .orElse(null);
        }
    }

    /** Thêm ô cho dòng còn thiếu, xóa ô của dòng không còn trong cơ cấu; trả số ô mới còn trống. */
    private static int reconcile(ShiftDay day, ServingMenu m, MealPackage copy, boolean fillDefaults) {
        List<DishStructureItem> items = new ArrayList<>();
        for (Portion p : copy.getPortions()) {
            for (PortionDishGroup g : p.getGroups()) {
                items.addAll(g.getItems());
            }
        }
        Set<Long> wanted = items.stream().map(DishStructureItem::getId).collect(Collectors.toSet());
        day.getCells().removeIf(x -> x.getServingMenu().equals(m) && !wanted.contains(x.getStructureItem().getId()));
        Set<Long> have = day.getCells().stream().filter(x -> x.getServingMenu().equals(m))
                .map(x -> x.getStructureItem().getId()).collect(Collectors.toSet());
        Map<Long, Dish> defaults = new HashMap<>();
        if (fillDefaults) {
            for (DefaultDish dd : m.getDefaults()) {
                defaults.put(dd.getStructureItem().getId(), dd.getDish());
            }
        }
        int empty = 0;
        for (DishStructureItem item : items) {
            if (have.contains(item.getId())) {
                continue;
            }
            Dish dish = defaults.get(item.getId());
            if (dish != null && !fits(dish, item)) {
                dish = null;   // BR-29.12: món mặc định đã ngừng sử dụng không được điền
            }
            day.getCells().add(new MenuCell(day, m, item, dish));
            if (dish == null) {
                empty++;
            }
        }
        return empty;
    }

    /** BR-27.5, BR-29.3: món ACTIVE thuộc nhóm món của dòng. */
    static boolean fits(Dish dish, DishStructureItem item) {
        return dish.getStatus() == RecordStatus.ACTIVE
                && dish.getCategories().stream().anyMatch(c -> c.getId().equals(item.getDishCategory().getId()));
    }

    private static List<ServingMenu> menusFor(MealShift s, LocalDate d) {
        String code = MenuSetupService.WEEKDAYS.get(d.getDayOfWeek().getValue() - 1);
        return s.activeMenus().stream().filter(m -> m.weekdays().contains(code)).toList();
    }

    private static Instant at(LocalDate d, int offset, LocalTime t) {
        return d.plusDays(offset).atTime(t).atZone(SchedulingConfig.ZONE).toInstant();
    }

    private static void copyTimes(ShiftDay day, MealShift s) {
        LocalDate d = day.getServiceDate();
        day.setTimes(at(d, s.getOpenDayOffset(), s.getOpenTime()), at(d, s.getCloseDayOffset(), s.getCloseTime()),
                at(d, 0, s.getDeliveryTime()));
    }

    private static boolean timesDiffer(ShiftDay day, MealShift s) {
        LocalDate d = day.getServiceDate();
        return !day.getOpenAt().equals(at(d, s.getOpenDayOffset(), s.getOpenTime()))
                || !day.getCloseAt().equals(at(d, s.getCloseDayOffset(), s.getCloseTime()))
                || !day.getDeliveryAt().equals(at(d, 0, s.getDeliveryTime()));
    }

    /** Ô còn trống ở các ngày chưa mở (mục 8, đề xuất 6). */
    private static List<MenuCell> emptyCells(WeeklyMenu w, Instant now) {
        return w.getDays().stream().filter(d -> !d.lockedAt(now)).flatMap(d -> d.getCells().stream())
                .filter(c -> c.getDish() == null).toList();
    }

    /** 5a.1, BR-29.11: cùng món ở hai dòng của một nhóm có lựa chọn trong cùng ngày. */
    private static String duplicateWarning(MenuCell cell, Structures st) {
        if (cell.getDish() == null) {
            return null;
        }
        MealPackage copy = st.copy(cell.getShiftDay().getServiceDate(), cell.getPackageCode());
        if (copy == null) {
            return null;
        }
        for (Portion p : copy.getPortions()) {
            for (PortionDishGroup g : p.getGroups()) {
                Set<Long> ids = g.getItems().stream().map(DishStructureItem::getId).collect(Collectors.toSet());
                if (!ids.contains(cell.getStructureItem().getId()) || g.getSelectionQuantity() >= ids.size()) {
                    continue;
                }
                boolean twice = cell.getShiftDay().getCells().stream().anyMatch(x -> x != cell
                        && x.getServingMenu().equals(cell.getServingMenu()) && ids.contains(x.getStructureItem().getId())
                        && x.getDish() != null && x.getDish().getId().equals(cell.getDish().getId()));
                if (twice) {
                    return DUPLICATE.formatted(g.getDishCategory().getName(), cell.getServingMenu().getName(),
                            DATE.format(cell.getShiftDay().getServiceDate()), cell.getDish().getName());
                }
            }
        }
        return null;
    }

    private WeeklyMenuDetail detail(WeeklyMenu w, Structures st) {
        Contract c = w.getContract();
        Instant now = clock.instant();
        List<WeeklyMenuDetail.WeekDay> days = new ArrayList<>();
        for (LocalDate d : w.getWeekStartDate().datesUntil(w.getWeekStartDate().plusDays(7)).toList()) {
            List<ShiftDay> list = w.getDays().stream().filter(x -> x.getServiceDate().equals(d))
                    .sorted(Comparator.comparing(x -> x.getMealShift().getId())).toList();
            int empty = (int) list.stream().filter(x -> !x.lockedAt(now)).flatMap(x -> x.getCells().stream())
                    .filter(x -> x.getDish() == null).count();
            days.add(new WeeklyMenuDetail.WeekDay(d, MenuSetupService.WEEKDAYS.get(d.getDayOfWeek().getValue() - 1), empty,
                    list.stream().map(x -> dayShift(x, st, now)).toList()));
        }
        return new WeeklyMenuDetail(w.getId(), c.getId(), c.getContractNo(), c.getPartnership().getCompany().getLegalName(),
                w.getWeekStartDate(), weekNo(w.getWeekStartDate()), weekYear(w.getWeekStartDate()), w.getStatus(),
                w.getPublishedAt(), emptyCells(w, now).size(), days,
                setup.dishOptions(c.getPartnership().getSupplier().getId()));
    }

    private static WeeklyMenuDetail.DayShift dayShift(ShiftDay day, Structures st, Instant now) {
        Map<ServingMenu, List<MenuCell>> byMenu = new LinkedHashMap<>();
        day.getCells().stream().sorted(Comparator.comparing((MenuCell x) -> x.getServingMenu().getId()))
                .forEach(x -> byMenu.computeIfAbsent(x.getServingMenu(), k -> new ArrayList<>()).add(x));
        List<WeeklyMenuDetail.DayMenu> menus = new ArrayList<>();
        byMenu.forEach((m, cells) -> {
            MealPackage copy = st.copy(day.getServiceDate(), m.getPackageCode());
            Map<Long, MenuCell> byItem = cells.stream().collect(Collectors.toMap(x -> x.getStructureItem().getId(), x -> x));
            List<WeeklyMenuDetail.DayPortion> portions = copy == null
                    ? List.of(new WeeklyMenuDetail.DayPortion("", List.of(new WeeklyMenuDetail.DayGroup(null, "", null, 0,
                            cells.stream().map(WeeklyMenuService::view).toList()))))
                    : copy.getPortions().stream().map(p -> new WeeklyMenuDetail.DayPortion(p.getName(), p.getGroups().stream()
                            .map(g -> new WeeklyMenuDetail.DayGroup(g.getDishCategory().getId(), g.getDishCategory().getName(),
                                    g.getRole(), g.getSelectionQuantity(), g.getItems().stream().map(i -> byItem.get(i.getId()))
                                    .filter(Objects::nonNull).map(WeeklyMenuService::view).toList()))
                            .toList())).toList();
            menus.add(new WeeklyMenuDetail.DayMenu(m.getId(), m.getName(), m.getPackageCode(), portions));
        });
        return new WeeklyMenuDetail.DayShift(day.getId(), day.getMealShift().getMealType().getName(), day.getOpenAt(),
                day.getCloseAt(), day.getDeliveryAt(), day.lockedAt(now), menus);
    }

    private static WeeklyMenuDetail.CellView view(MenuCell c) {
        Dish d = c.getDish();
        return new WeeklyMenuDetail.CellView(c.getId(), c.getStructureItem().getId(), c.getStructureItem().getDisplayName(),
                d == null ? null : d.getId(), d == null ? null : d.getName());
    }

    static int weekNo(LocalDate monday) {
        return monday.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
    }

    static int weekYear(LocalDate monday) {
        return monday.get(IsoFields.WEEK_BASED_YEAR);
    }

    /** BR-29.1: "Tuần 53/2026 (28/12/2026 đến 03/01/2027)". */
    static String weekLabel(LocalDate monday) {
        return "Tuần %d/%d (%s đến %s)".formatted(weekNo(monday), weekYear(monday), DATE.format(monday),
                DATE.format(monday.plusDays(6)));
    }

    private Contract contract(long supplierId, long contractId) {
        return contracts.findForSupplier(contractId, supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, MenuSetupService.CONTRACT_NOT_FOUND));
    }

    private WeeklyMenu own(long supplierId, long id) {
        return weeklyMenus.findForSupplier(id, supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, NOT_FOUND));
    }
}
