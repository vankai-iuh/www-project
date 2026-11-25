package www.n14.service.payment;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * BR-22.14, BR-22.16, Q-93: số bảng kê BK-<năm>-<5 số> và mã phiếu PM-<năm>-<5 số> theo dãy của nhà cung cấp và năm.
 * Dòng đếm bị khóa tới hết giao dịch như CodeSequence; vượt 99999 thì số dài thêm.
 */
@Component
@RequiredArgsConstructor
public class DocumentNumbers {

    public static final String STATEMENT = "BK";
    public static final String PAYMENT = "PM";

    private final JdbcTemplate jdbc;

    public String next(long supplierId, String prefix, int year) {
        Integer no = jdbc.queryForObject("""
                insert into document_number_counter (supplier_id, prefix, year, last_no) values (?, ?, ?, 1)
                on conflict (supplier_id, prefix, year) do update set last_no = document_number_counter.last_no + 1
                returning last_no""", Integer.class, supplierId, prefix, year);
        return "%s-%d-%05d".formatted(prefix, year, no);
    }
}
