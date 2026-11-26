package www.n14.service.order;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.entity.account.AccountStatus;
import www.n14.entity.contract.Contract;
import www.n14.entity.order.MealRegistration;
import www.n14.repository.account.UserAccountRepository;
import www.n14.repository.order.MealRegistrationRepository;
import www.n14.service.notification.EmailService;

/**
 * BR-21.7, BR-21.9, BR-32.12: hủy lượt đặt chưa chốt khi hợp đồng kết thúc, bị hủy, hoặc ca nằm ngoài thời hạn; mỗi
 * nhân viên nhận một thông báo liệt kê các lượt bị hủy (không có giá, Q-71).
 */
@Service
@RequiredArgsConstructor
public class BookingCancellation {

    static final String EVENT = "BOOKING_CANCELLED_BY_CONTRACT";
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final MealRegistrationRepository registrations;
    private final UserAccountRepository accounts;
    private final EmailService email;
    private final Clock clock;

    /** Hủy lượt PLACED của hợp đồng có ngày phục vụ sau after. why ghép sau tên nhà cung cấp, vd "đã chấm dứt". */
    @Transactional
    public int cancelAfter(Contract c, LocalDate after, String why) {
        return cancel(c, registrations.findPlacedForContractAfter(c.getId(), after), why);
    }

    @Transactional
    public int cancel(Contract c, List<MealRegistration> placed, String why) {
        Instant now = clock.instant();
        Map<Long, List<MealRegistration>> byEmployee = new LinkedHashMap<>();
        for (MealRegistration r : placed) {
            r.cancel(now);
            byEmployee.computeIfAbsent(r.getEmployee().getId(), k -> new ArrayList<>()).add(r);
        }
        long companyId = c.getPartnership().getCompany().getId();
        String message = "Các lượt đặt suất ăn sau đã bị hủy vì hợp đồng với "
                + c.getPartnership().getSupplier().getDisplayName() + " " + why + ".";
        byEmployee.forEach((employeeId, regs) -> accounts.findEmployeeAccount(companyId, employeeId)
                .filter(a -> a.getStatus() == AccountStatus.ACTIVE)
                .ifPresent(a -> email.enqueue(EVENT, a, "Lượt đặt suất ăn đã bị hủy", "menu-notice",
                        Map.of("message", message, "link", email.page("/employee/menu"), "lines", regs.stream()
                                .map(r -> r.getMealType().getName() + " ngày " + DAY.format(r.getServiceDate())).toList()),
                        EVENT + ":" + regs.get(0).getId() + ":" + a.getId())));
        return placed.size();
    }
}
