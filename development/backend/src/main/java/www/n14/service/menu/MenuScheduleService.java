package www.n14.service.menu;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.entity.account.AccountStatus;
import www.n14.entity.account.SupplierUserAccount;
import www.n14.entity.account.UserAccount;
import www.n14.entity.contract.Contract;
import www.n14.entity.menu.DefaultDish;
import www.n14.entity.menu.Dish;
import www.n14.entity.menu.MenuCell;
import www.n14.entity.menu.MenuCellHistory;
import www.n14.entity.menu.ServingMenu;
import www.n14.entity.menu.ShiftDay;
import www.n14.entity.menu.WeeklyMenu;
import www.n14.entity.menu.WeeklyMenuStatus;
import www.n14.repository.account.UserAccountRepository;
import www.n14.repository.contract.ContractRepository;
import www.n14.repository.menu.MealShiftRepository;
import www.n14.repository.menu.MenuCellHistoryRepository;
import www.n14.repository.menu.ShiftDayRepository;
import www.n14.repository.menu.WeeklyMenuRepository;
import www.n14.service.contract.ContractRules;
import www.n14.service.notification.EmailService;

/**
 * Tác vụ theo lịch của thực đơn tuần (thiết kế đợt 7 mục 2.3 đến 2.5): mở ca và lấp ô trống (BR-29.9), báo tới giờ mở
 * mà tuần chưa công bố, mở ngay khi công bố muộn (BR-29.5), nhắc công bố 17:00 Thứ Sáu (BR-29.4). Mỗi ngày của ca một
 * giao dịch, khóa dòng shift_day; email chống trùng bằng dedupe_key nên chạy lại không gửi lần hai (NFR-06).
 */
@Service
@RequiredArgsConstructor
public class MenuScheduleService {

    static final String GAPS_EVENT = "SHIFT_OPENED_GAPS";
    static final String UNPUBLISHED_EVENT = "WEEKLY_MENU_UNPUBLISHED_AT_OPEN";
    static final String REMINDER_EVENT = "WEEKLY_MENU_REMINDER";
    static final String MISSING_LINE = "%s %s thiếu %d món: %s";                                    // BR-29.9
    static final String FILLED_LINE = "%s %s lấy món mặc định: %s";
    static final String GAPS_SUBJECT = "Ca %s ngày %s đã mở đặt món với ô thực đơn được lấp tự động";
    static final String UNPUBLISHED = "Thực đơn tuần %d của hợp đồng %s chưa công bố nên ca %s ngày %s chưa mở đặt món.";
    static final String REMINDER = "Thực đơn tuần %d của hợp đồng %s chưa được công bố.";
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ShiftDayRepository shiftDays;
    private final WeeklyMenuRepository weeklyMenus;
    private final MealShiftRepository shifts;
    private final ContractRepository contracts;
    private final MenuCellHistoryRepository history;
    private final UserAccountRepository accounts;
    private final EmailService email;
    private final Clock clock;

    // ---- mở ca ----

    @Transactional(readOnly = true)
    public List<Long> dueToOpen() {
        return shiftDays.findDueToOpen(clock.instant());
    }

    /** Mục 2.3: ngày của tuần đã công bố, trong thời hạn hợp đồng thì lấp ô và mở; tuần chưa công bố thì chỉ báo. */
    @Transactional
    public void open(long shiftDayId) {
        ShiftDay day = shiftDays.lockById(shiftDayId).orElseThrow();
        Instant now = clock.instant();
        WeeklyMenu w = day.getWeeklyMenu();
        if (day.isOpened() || day.getOpenAt().isAfter(now) || !day.getCloseAt().isAfter(now)
                || !ContractRules.coversServiceDate(w.getContract(), day.getServiceDate())) {
            return;
        }
        if (w.getStatus() == WeeklyMenuStatus.PUBLISHED) {
            openDay(day, now);
            return;
        }
        Contract c = w.getContract();
        String text = UNPUBLISHED.formatted(WeeklyMenuService.weekNo(w.getWeekStartDate()), c.getContractNo(),
                day.getMealShift().getMealType().getName(), DATE.format(day.getServiceDate()));
        notifyParties(c, UNPUBLISHED_EVENT, text, List.of(), "/supplier/weekly-menus/" + w.getId(),
                UNPUBLISHED_EVENT + ":" + w.getId());
    }

    /** Mục 2.4 (BR-29.5): công bố muộn thì mở ngay các ngày đã qua giờ mở, chưa tới giờ đóng; giờ đóng giữ nguyên. */
    void openLate(WeeklyMenu w, Instant now) {
        for (ShiftDay day : w.getDays()) {
            if (!day.isOpened() && !day.getOpenAt().isAfter(now) && day.getCloseAt().isAfter(now)
                    && ContractRules.coversServiceDate(w.getContract(), day.getServiceDate())) {
                openDay(day, now);
            }
        }
    }

    /** BR-29.9, Q-55, Q-80 (1): ô trống lấy món mặc định còn dùng được, không có thì ẩn dòng; ghi lịch sử và báo. */
    private void openDay(ShiftDay day, Instant now) {
        Map<ServingMenu, List<String>> missing = new LinkedHashMap<>();
        Map<ServingMenu, List<String>> filled = new LinkedHashMap<>();
        for (MenuCell cell : day.getCells()) {
            if (cell.getDish() != null || cell.isHidden()) {
                continue;
            }
            Dish fallback = cell.getServingMenu().getDefaults().stream()
                    .filter(d -> d.getStructureItem().getId().equals(cell.getStructureItem().getId()))
                    .map(DefaultDish::getDish).filter(d -> WeeklyMenuService.fits(d, cell.getStructureItem()))
                    .findFirst().orElse(null);
            String item = cell.getStructureItem().getDisplayName();
            if (fallback == null) {
                cell.hide();
                missing.computeIfAbsent(cell.getServingMenu(), k -> new ArrayList<>()).add(item);
            } else {
                cell.setDish(fallback);
                filled.computeIfAbsent(cell.getServingMenu(), k -> new ArrayList<>()).add(item + " " + fallback.getName());
            }
            history.save(new MenuCellHistory(cell, null, fallback, null, now));
        }
        day.markOpened();
        if (missing.isEmpty() && filled.isEmpty()) {
            return;
        }
        String date = DAY.format(day.getServiceDate());
        List<String> lines = new ArrayList<>();
        missing.forEach((m, items) -> lines.add(MISSING_LINE.formatted(m.getName(), date, items.size(), String.join(", ", items))));
        filled.forEach((m, items) -> lines.add(FILLED_LINE.formatted(m.getName(), date, String.join(", ", items))));
        WeeklyMenu w = day.getWeeklyMenu();
        notifyParties(w.getContract(), GAPS_EVENT,
                GAPS_SUBJECT.formatted(day.getMealShift().getMealType().getName(), DATE.format(day.getServiceDate())),
                lines, "/supplier/weekly-menus/" + w.getId(), GAPS_EVENT + ":" + day.getId());
    }

    // ---- nhắc công bố ----

    /**
     * Mục 2.5 (BR-29.4): từ 17:00 Thứ Sáu tới hết Chủ Nhật, hợp đồng đã xác nhận có ca, có thời hạn giao với tuần kế tiếp
     * mà thực đơn tuần đó chưa khởi tạo hoặc còn nháp thì nhắc nhà cung cấp và báo Admin doanh nghiệp, mỗi tuần một lần.
     */
    @Transactional
    public int remindDue() {
        LocalDateTime local = LocalDateTime.now(clock);
        LocalDate monday = local.toLocalDate().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        if (local.isBefore(monday.minusDays(3).atTime(17, 0))) {
            return 0;
        }
        int sent = 0;
        for (Contract c : contracts.findOverlapping(ContractRules.CONFIRMED_UNFINISHED, monday, monday.plusDays(6))) {
            if (c.lastServiceDate().isBefore(monday) || shifts.findByContractIdOrderById(c.getId()).isEmpty()) {
                continue;   // TERMINATING: ngày chấm dứt trước tuần cần nhắc
            }
            var w = weeklyMenus.findByContractIdAndWeekStartDate(c.getId(), monday);
            if (w.isPresent() && w.get().getStatus() == WeeklyMenuStatus.PUBLISHED) {
                continue;
            }
            notifyParties(c, REMINDER_EVENT, REMINDER.formatted(WeeklyMenuService.weekNo(monday), c.getContractNo()),
                    List.of(WeeklyMenuService.weekLabel(monday)), "/supplier/weekly-menus?contractId=" + c.getId(),
                    REMINDER_EVENT + ":" + c.getId() + ":" + monday);
            sent++;
        }
        return sent;
    }

    // ---- dùng chung ----

    /**
     * Nhà cung cấp và Admin doanh nghiệp của hợp đồng, tài khoản đang hoạt động; khóa chống trùng thêm id người nhận.
     * Dùng cả ở UC-34 (OrderCloseService).
     */
    public void notifyParties(Contract c, String event, String subject, List<String> lines, String supplierPath,
            String dedupe) {
        List<UserAccount> to = new ArrayList<>(accounts.findActiveCompanyAdmins(c.getPartnership().getCompany().getId()));
        accounts.findSupplierAccounts(c.getPartnership().getSupplier().getId()).stream()
                .filter(a -> a.getStatus() == AccountStatus.ACTIVE).forEach(to::add);
        for (UserAccount a : to) {
            String link = email.page(a instanceof SupplierUserAccount ? supplierPath : "/company/contracts/" + c.getId());
            email.enqueue(event, a, subject, "menu-notice", Map.of("message", subject, "lines", lines, "link", link),
                    dedupe + ":" + a.getId());
        }
    }
}
