package www.n14.contract;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import www.n14.service.contract.PriceListRules;

/** BR-17.2: ngày hiệu lực thực tế tính lúc xác nhận. */
class PriceListRulesTests {

    @ParameterizedTest(name = "đề xuất {0}, xác nhận {1} thì hiệu lực {2}")
    @CsvSource({
            "2026-12-01, 2026-11-21, 2026-12-01",   // xác nhận trước ngày đề xuất
            "2026-11-22, 2026-11-21, 2026-11-22",   // trước một ngày
            "2026-11-21, 2026-11-21, 2026-11-22",   // xác nhận đúng ngày đề xuất: hôm sau
            "2026-11-15, 2026-11-21, 2026-11-22",   // xác nhận muộn: hôm sau, không hồi tố
            "2026-12-31, 2026-12-31, 2027-01-01",   // qua năm
    })
    void effectiveDate(LocalDate proposed, LocalDate today, LocalDate expected) {
        assertThat(PriceListRules.effectiveDate(proposed, today)).isEqualTo(expected);
    }
}
