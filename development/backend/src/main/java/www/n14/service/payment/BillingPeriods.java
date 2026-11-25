package www.n14.service.payment;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import www.n14.entity.contract.BillingCycle;

/** Kỳ thanh toán và hạn thanh toán của UC-22 (BR-22.1, BR-22.3, BR-22.5, Q-94); hàm thuần, kiểm bằng BillingPeriodsTests. */
public final class BillingPeriods {

    private BillingPeriods() {}

    public record Period(LocalDate start, LocalDate end) {}

    /** Kỳ chứa ngày phục vụ, cắt theo ngày bắt đầu và ngày phục vụ cuối của hợp đồng. Chu kỳ Ngày: chính ngày đó. */
    public static Period of(BillingCycle cycle, LocalDate date, LocalDate contractStart, LocalDate lastDay) {
        LocalDate start = switch (cycle) {
            case DAY -> date;
            case WEEK -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case MONTH -> date.withDayOfMonth(1);
            case QUARTER -> LocalDate.of(date.getYear(), (date.getMonthValue() - 1) / 3 * 3 + 1, 1);
        };
        LocalDate end = switch (cycle) {
            case DAY -> date;
            case WEEK -> start.plusDays(6);
            case MONTH -> start.plusMonths(1).minusDays(1);
            case QUARTER -> start.plusMonths(3).minusDays(1);
        };
        return new Period(max(start, contractStart), min(end, lastDay));
    }

    /** Mốc trần của hạn: ngày phục vụ cuối cộng số ngày thanh toán; lập sau mốc đó thì hạn bằng ngày lập. */
    public static LocalDate maxDue(LocalDate lastDay, int dueDays, LocalDate createdOn) {
        return max(lastDay.plusDays(dueDays), createdOn);
    }

    /**
     * Hạn đề xuất: ngày cuối kỳ cộng số ngày thanh toán; ngày đó đã trước ngày lập (lập muộn) thì tính từ ngày lập, để
     * bảng kê không quá hạn ngay khi lập. Không vượt mốc trần.
     */
    public static LocalDate suggestedDue(LocalDate periodEnd, LocalDate createdOn, LocalDate lastDay, int dueDays) {
        LocalDate due = periodEnd.plusDays(dueDays);
        if (due.isBefore(createdOn)) {
            due = createdOn.plusDays(dueDays);
        }
        return min(due, maxDue(lastDay, dueDays, createdOn));
    }

    private static LocalDate max(LocalDate a, LocalDate b) {
        return a.isAfter(b) ? a : b;
    }

    private static LocalDate min(LocalDate a, LocalDate b) {
        return a.isBefore(b) ? a : b;
    }
}
