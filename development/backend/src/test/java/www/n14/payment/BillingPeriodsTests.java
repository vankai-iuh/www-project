package www.n14.payment;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import www.n14.entity.contract.BillingCycle;
import www.n14.service.payment.BillingPeriods;
import www.n14.service.payment.BillingPeriods.Period;

/** Đợt 8 T8-10: kỳ thanh toán và hạn thanh toán (BR-22.1, BR-22.3, BR-22.5, Q-94; thiết kế mục 3.1). */
class BillingPeriodsTests {

    private static LocalDate d(String s) {
        return LocalDate.parse(s);
    }

    private static final LocalDate START = d("2026-12-15");
    private static final LocalDate LAST = d("2027-12-31");

    @Test
    @DisplayName("T8-10 kỳ tuần, tháng, quý, ngày; kỳ đầu, kỳ cuối cắt theo thời hạn hợp đồng")
    void periods() {
        assertThat(BillingPeriods.of(BillingCycle.WEEK, d("2027-01-06"), START, LAST))
                .isEqualTo(new Period(d("2027-01-04"), d("2027-01-10")));
        assertThat(BillingPeriods.of(BillingCycle.MONTH, d("2027-02-14"), START, LAST))
                .isEqualTo(new Period(d("2027-02-01"), d("2027-02-28")));
        assertThat(BillingPeriods.of(BillingCycle.QUARTER, d("2027-05-20"), START, LAST))
                .isEqualTo(new Period(d("2027-04-01"), d("2027-06-30")));
        assertThat(BillingPeriods.of(BillingCycle.DAY, d("2027-05-20"), START, LAST))
                .isEqualTo(new Period(d("2027-05-20"), d("2027-05-20")));
        assertThat(BillingPeriods.of(BillingCycle.MONTH, d("2026-12-20"), START, LAST))
                .isEqualTo(new Period(START, d("2026-12-31")));
        assertThat(BillingPeriods.of(BillingCycle.QUARTER, d("2027-12-01"), START, d("2027-11-15")))
                .isEqualTo(new Period(d("2027-10-01"), d("2027-11-15")));
    }

    @Test
    @DisplayName("T8-10 hạn đề xuất: lập đúng lúc, lập muộn, kẹp theo mốc trần, lập sau mốc trần")
    void dueDates() {
        assertThat(BillingPeriods.suggestedDue(d("2026-10-31"), d("2026-11-02"), LAST, 10)).isEqualTo(d("2026-11-10"));
        assertThat(BillingPeriods.suggestedDue(d("2026-10-31"), d("2026-11-10"), LAST, 10)).isEqualTo(d("2026-11-10"));
        assertThat(BillingPeriods.suggestedDue(d("2026-10-31"), d("2026-11-20"), LAST, 10)).isEqualTo(d("2026-11-30"));
        assertThat(BillingPeriods.suggestedDue(d("2027-03-20"), d("2027-03-25"), d("2027-03-20"), 10))
                .isEqualTo(d("2027-03-30"));
        assertThat(BillingPeriods.maxDue(d("2027-03-20"), 10, d("2027-03-25"))).isEqualTo(d("2027-03-30"));
        assertThat(BillingPeriods.suggestedDue(d("2027-03-20"), d("2027-04-15"), d("2027-03-20"), 10))
                .isEqualTo(d("2027-04-15"));
        assertThat(BillingPeriods.maxDue(d("2027-03-20"), 10, d("2027-04-15"))).isEqualTo(d("2027-04-15"));
    }
}
