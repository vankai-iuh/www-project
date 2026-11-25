package www.n14.service.menu;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Q-91, BR-25.1, BR-28.7: mã món (M00001) và mã gói (G00001) theo dãy riêng của từng nhà cung cấp. Dòng đếm bị khóa
 * tới hết giao dịch nên hai yêu cầu cùng lúc nhận hai số khác nhau; giao dịch lưu thất bại thì số không bị mất.
 */
@Component
@RequiredArgsConstructor
public class CodeSequence {

    public static final String DISH = "M";
    public static final String PACKAGE = "G";

    private final JdbcTemplate jdbc;

    public String next(long supplierId, String prefix) {
        Integer no = jdbc.queryForObject("""
                insert into supplier_code_counter (supplier_id, prefix, last_no) values (?, ?, 1)
                on conflict (supplier_id, prefix) do update set last_no = supplier_code_counter.last_no + 1
                returning last_no""", Integer.class, supplierId, prefix);
        return prefix + "%05d".formatted(no);
    }
}
