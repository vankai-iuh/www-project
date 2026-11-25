package www.n14.contract;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import www.n14.service.contract.ContractRules;

/** BR-18.2: hai thời hạn giao nhau khi có chung ít nhất một ngày. */
class ContractRulesTests {

    private static final LocalDate D1 = LocalDate.of(2026, 12, 1);

    @Test
    void overlapsIncludesSharedBoundaryDay() {
        assertThat(ContractRules.overlaps(D1, D1.plusDays(30), D1.plusDays(30), D1.plusDays(60))).isTrue();
        assertThat(ContractRules.overlaps(D1, D1.plusDays(30), D1.plusDays(31), D1.plusDays(60))).isFalse();
        assertThat(ContractRules.overlaps(D1.plusDays(31), D1.plusDays(60), D1, D1.plusDays(30))).isFalse();
        assertThat(ContractRules.overlaps(D1, D1.plusDays(60), D1.plusDays(10), D1.plusDays(20))).isTrue();
    }
}
