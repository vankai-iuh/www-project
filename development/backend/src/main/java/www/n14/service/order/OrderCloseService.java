package www.n14.service.order;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.entity.contract.Contract;
import www.n14.entity.menu.Dish;
import www.n14.entity.menu.MealPackage;
import www.n14.entity.menu.Portion;
import www.n14.entity.menu.ShiftDay;
import www.n14.entity.order.MealOrder;
import www.n14.entity.order.MealRegistration;
import www.n14.entity.order.OrderLineType;
import www.n14.entity.order.RegistrationStatus;
import www.n14.repository.menu.ShiftDayRepository;
import www.n14.repository.order.MealOrderRepository;
import www.n14.repository.order.MealRegistrationRepository;
import www.n14.service.contract.ContractRules;
import www.n14.service.menu.MenuScheduleService;

/**
 * UC-34 Chốt đơn (thiết kế đợt 7 mục 4). Mỗi ngày của ca một giao dịch: khóa dòng, đặt cờ đã chốt rồi mới đọc lượt
 * đặt (BR-34.10); lỗi thì cả giao dịch lùi lại, lần quét sau chạy lại (BR-34.7). Đơn giá lấy từ bản chép gói mà lượt
 * đặt đã chọn, tức phiên bản áp dụng ngày phục vụ (BR-34.3).
 */
@Service
@RequiredArgsConstructor
public class OrderCloseService {

    static final String CLOSED_EVENT = "SHIFT_CLOSED";
    static final String EMPTY = "Ca %s %s: 0 suất";                                                         // BR-34.4
    static final String CLOSED = "Đã chốt ca %s %s: %d suất.";                                              // bước 5
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd/MM");

    private final ShiftDayRepository shiftDays;
    private final MealRegistrationRepository registrations;
    private final MealOrderRepository orders;
    private final MenuScheduleService menus;
    private final BookingCancellation bookings;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<Long> dueToClose() {
        return shiftDays.findDueToClose(clock.instant());
    }

    @Transactional
    public void close(long shiftDayId) {
        ShiftDay day = shiftDays.lockById(shiftDayId).orElseThrow();
        Instant now = clock.instant();
        if (!day.isOpened() || day.isClosed() || day.getCloseAt().isAfter(now)) {
            return;
        }
        day.markClosed();
        Contract contract = day.getWeeklyMenu().getContract();
        String meal = day.getMealShift().getMealType().getName();
        String date = DAY.format(day.getServiceDate());
        List<MealRegistration> placed = registrations.findByShiftDayIdAndStatusOrderById(day.getId(), RegistrationStatus.PLACED);
        if (!ContractRules.servesDate(contract, day.getServiceDate())) {
            // Hợp đồng bị hủy, hoặc ca đóng trước 00:00 cho ngày sau ngày chấm dứt (BR-21.7, BR-32.12): không tạo đơn.
            bookings.cancel(contract, placed, "không còn hiệu lực cho ngày " + date);
            return;
        }
        if (placed.isEmpty()) {
            notify(contract, day, EMPTY.formatted(meal, date), List.of());
            return;
        }
        MealOrder order = new MealOrder(day, contract, orders.maxSeq(contract.getId(), day.getServiceDate()) + 1,
                BookingService.deliveryText(contract));
        Map<Portion, List<MealRegistration>> byPortion = new LinkedHashMap<>();
        placed.stream()
                .sorted((a, b) -> a.getPortion().getMealPackage().getCode().compareTo(b.getPortion().getMealPackage().getCode()))
                .forEach(r -> byPortion.computeIfAbsent(r.getPortion(), k -> new java.util.ArrayList<>()).add(r));
        byPortion.forEach((portion, regs) -> {
            MealPackage pkg = portion.getMealPackage();
            BigDecimal price = pkg.getPriceListPackage().getUnitPrice();
            order.addLine(OrderLineType.PORTION, pkg.getCode(), pkg.getName(), portion.getName(), null, null, price,
                    regs.size());
            Map<Dish, Integer> dishes = new LinkedHashMap<>();
            regs.forEach(r -> r.getDishes().forEach(d -> dishes.merge(d, 1, Integer::sum)));
            dishes.entrySet().stream().sorted(java.util.Map.Entry.comparingByKey(java.util.Comparator.comparing(Dish::getCode)))
                    .forEach(e -> order.addLine(OrderLineType.DISH, pkg.getCode(), pkg.getName(), portion.getName(),
                            e.getKey().getCode(), e.getKey().getName(), null, e.getValue()));
        });
        orders.save(order);
        placed.forEach(r -> r.lock(order));
        notify(contract, day, CLOSED.formatted(meal, date, placed.size()), List.of("Mã đơn: " + order.getOrderCode()));
    }

    private void notify(Contract contract, ShiftDay day, String text, List<String> lines) {
        menus.notifyParties(contract, CLOSED_EVENT, text, lines, "/supplier/orders", CLOSED_EVENT + ":" + day.getId());
    }
}
