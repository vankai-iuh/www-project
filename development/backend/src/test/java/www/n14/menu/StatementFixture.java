package www.n14.menu;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;
import www.n14.service.payment.DocumentNumbers;

/**
 * Dữ liệu chung của đợt 8 (UC-22): hợp đồng HĐ-2026-0001 chu kỳ Tháng, hạn 10 ngày, thời hạn 15/12/2026 đến 20/03/2027.
 * Đơn hoàn thành tạo thẳng bằng SQL: mỗi đơn một dòng suất P01 35.000đ, có thể thêm P02 45.000đ.
 */
abstract class StatementFixture extends OrderFixture {

    static final String CONTRACT_NO = "HĐ-2026-0001";

    @Autowired DocumentNumbers numbers;

    static LocalDate d(String s) {
        return LocalDate.parse(s);
    }

    void now(String date) {
        at(d(date).atTime(9, 0));
    }

    /** Đơn hoàn thành ngày date với qty suất P01 (35.000đ), kèm dòng P02 (45.000đ) nếu p02 > 0. */
    long completed(String date, int qty, int p02) {
        long sd = id("insert into shift_day (service_date, weekly_menu_id, meal_shift_id, open_at, close_at, delivery_at, "
                + "opened, closed) values (?, ?, ?, now(), now(), now(), true, true)", d(date), week, lunchShift);
        long o = id("insert into meal_order (order_code, service_date, seq_no, type, status, contract_id, shift_day_id, "
                + "total_amount) values (?, ?, 1, 'REGULAR', 'COMPLETED', ?, ?, ?)",
                CONTRACT_NO + "-" + date.replace("-", "") + "-01", d(date), contractId, sd, qty * 35000 + p02 * 45000);
        line(o, "P01", "Suất thường", qty, 35000);
        if (p02 > 0) {
            line(o, "P02", "Suất đặc biệt", p02, 45000);
        }
        return o;
    }

    long completed(String date, int qty) {
        return completed(date, qty, 0);
    }

    void line(long order, String code, String name, int qty, int price) {
        jdbc.update("insert into order_line (line_type, package_code, package_name, portion_name, ordered_qty, "
                + "delivered_qty, accepted_qty, unit_price, meal_order_id) values ('PORTION', ?, ?, 'Phần mặn', ?, ?, ?, ?, ?)",
                code, name, qty, qty, qty, price, order);
    }

    ResultActions create(String token, String periodStart) throws Exception {
        return send(token, post("/api/supplier/contracts/{c}/statements", contractId), Map.of("periodStart", periodStart));
    }

    long draft(String periodStart) throws Exception {
        return id(create(supplier, periodStart).andExpect(status().isCreated()), "$.statement.summary.id");
    }

    ResultActions sendStatement(long id, String due) throws Exception {
        return send(supplier, post("/api/supplier/statements/{id}/send", id), Map.of("dueDate", due));
    }

    ResultActions changeDue(long id, String due) throws Exception {
        return send(supplier, put("/api/supplier/statements/{id}/due-date", id), Map.of("dueDate", due));
    }

    /** Đơn DELIVERED (giao lúc 10:00 ngày date) để hoàn thành qua API giao nhận của đợt 7. */
    long delivered(String date) {
        long o = completed(date, 2);
        jdbc.update("update meal_order set status = 'DELIVERED', total_amount = null, delivered_at = ? where id = ?",
                java.sql.Timestamp.from(d(date).atTime(10, 0).atZone(www.n14.config.SchedulingConfig.ZONE).toInstant()), o);
        jdbc.update("update order_line set accepted_qty = null where meal_order_id = ?", o);
        return o;
    }

    @BeforeEach
    void monthlyContract() {
        jdbc.update("update contract set billing_cycle = 'MONTH', payment_due_days = 10, start_date = ?, end_date = ?, "
                + "sent_at = now() where id = ?", d("2026-12-15"), d("2027-03-20"), contractId);
        jdbc.update("delete from notification_outbox");
    }

    List<String> mails(String event) {
        return jdbc.queryForList("select subject from notification_outbox where event_type = ? order by id", String.class, event);
    }

    /** Bảng kê kỳ tháng 1/2027 đã gửi (lập ngày 02/02/2027, hạn 10/02/2027) với các đơn cho trước; trả id bảng kê. */
    long sentJanuary(int... qty) throws Exception {
        int day = 5;
        for (int q : qty) {
            completed("2027-01-%02d".formatted(day++), q);
        }
        now("2027-02-02");
        long s = draft("2027-01-01");
        sendStatement(s, "2027-02-10").andExpect(status().isOk());
        jdbc.update("delete from notification_outbox");
        return s;
    }
}
