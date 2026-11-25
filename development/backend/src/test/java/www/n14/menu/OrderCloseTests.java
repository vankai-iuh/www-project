package www.n14.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionTemplate;
import www.n14.service.order.OrderCloseService;

/** Đợt 7 lượt 7b: UC-34 Chốt đơn (ma trận mục 9.3). */
class OrderCloseTests extends OrderFixture {

    @Autowired OrderCloseService closer;
    @Autowired TransactionTemplate tx;

    private String code(int seq) {
        return "HĐ-2026-0001-" + monday.format(DateTimeFormatter.BASIC_ISO_DATE) + "-%02d".formatted(seq);
    }

    private List<Map<String, Object>> lines(long order) {
        return jdbc.queryForList("select line_type, package_code, package_name, portion_name, dish_code, dish_name, "
                + "unit_price, ordered_qty from order_line where meal_order_id = ? order by id", order);
    }

    private int count(String sql, Object... args) {
        return jdbc.queryForObject(sql, Integer.class, args);
    }

    private long secondEmployee() {
        return employeeAccount("hoa@anphat.vn", "NV003");
    }

    @Test
    @DisplayName("T7-40 chốt ca có hai gói, một suất chọn hai món: dòng suất, dòng món, đơn giá, LOCKED, email")
    void closeWithOrders() throws Exception {
        // Nhóm Món mặn của P01 thành chọn 2 trong 3: thêm Món mặn 3 (Thịt kho trứng) vào gói và ô của ca Trưa Thứ Hai.
        long group = jdbc.queryForObject("select g.id from portion_dish_group g join portion p on p.id = g.portion_id "
                + "join meal_package m on m.id = p.meal_package_id join price_list_package i on i.id = m.price_list_package_id "
                + "where g.role = 'MAIN' and m.code = 'P01' and i.price_list_version_id = ?", Long.class, v1);
        jdbc.update("update portion_dish_group set selection_quantity = 2 where id = ?", group);
        long itemMain3 = item(catMain, "Món mặn 3");
        jdbc.update("insert into portion_item (portion_dish_group_id, dish_structure_item_id) values (?, ?)", group, itemMain3);
        jdbc.update("insert into menu_cell (package_code, hidden, shift_day_id, serving_menu_id, dish_structure_item_id, dish_id) "
                + "values ('P01', false, ?, ?, ?, ?)", day(monday, lunchShift), menuP01, itemMain3,
                dish("M04", "Thịt kho trứng", "ACTIVE", catMain));
        openFor(monday);
        book(employee, monday, dishM01, dishM03).andExpect(status().isCreated());
        book(bearer(secondEmployee()), monday, dishM03).andExpect(status().isCreated());
        send(company, org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/employee/bookings"),
                booking(day(monday, lunchShift), menuP02, "Phần mặn")).andExpect(status().isCreated());
        at(monday.atTime(9, 0));
        jobs.closeShifts();

        Map<String, Object> order = jdbc.queryForMap("select * from meal_order");
        assertThat(order).containsEntry("order_code", code(1)).containsEntry("status", "CLOSED")
                .containsEntry("type", "REGULAR").containsEntry("seq_no", 1)
                .containsEntry("delivery_address_snapshot", "Nhà ăn tầng 1, 12 Nguyễn Văn Linh, Phường Tân Mỹ, TP. Hồ Chí Minh")
                .containsEntry("receiver_name", "Nguyễn Thị Lan").containsEntry("receiver_phone", "0901234567");
        assertThat(((Number) order.get("total_amount")).intValue()).isEqualTo(2 * 35000 + 45000);
        long id = ((Number) order.get("id")).longValue();
        assertThat(lines(id)).extracting(l -> l.get("line_type") + " " + l.get("package_code") + " " + l.get("portion_name")
                        + " " + l.get("dish_code") + " " + l.get("ordered_qty") + " " + l.get("unit_price"))
                .containsExactly(
                        "PORTION P01 Phần mặn null 2 35000",
                        "DISH P01 Phần mặn C01 2 null",
                        "DISH P01 Phần mặn M01 1 null",
                        "DISH P01 Phần mặn M03 2 null",
                        "PORTION P02 Phần mặn null 1 45000",
                        "DISH P02 Phần mặn C01 1 null",
                        "DISH P02 Phần mặn M01 1 null");
        assertThat(count("select count(*) from meal_registration where status = 'LOCKED' and meal_order_id = ?", id)).isEqualTo(3);
        assertThat(count("select count(*) from shift_day where id = ? and closed", day(monday, lunchShift))).isEqualTo(1);
        String date = DateTimeFormatter.ofPattern("dd/MM").format(monday);
        assertThat(jdbc.queryForList("select subject from notification_outbox where event_type = 'SHIFT_CLOSED'", String.class))
                .hasSize(2).allMatch(("Đã chốt ca Trưa " + date + ": 3 suất.")::equals);
        // Sau khi chốt, nút đặt món bị khóa (BR-34.5).
        book(employee, monday, dishM01).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("T7-41 hai ca cùng ngày cùng hợp đồng: mã -01, -02 theo thứ tự chốt")
    void twoShiftsSameDay() throws Exception {
        openFor(monday);
        book(employee, monday, dishM03).andExpect(status().isCreated());
        send(employee, org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/employee/bookings"),
                booking(day(monday, dinnerShift), dinnerMenu, "Phần mặn", dishM01)).andExpect(status().isCreated());
        at(monday.atTime(9, 0));
        jobs.closeShifts();
        at(monday.atTime(10, 0));
        jobs.closeShifts();
        assertThat(jdbc.queryForList("select order_code from meal_order order by id", String.class))
                .containsExactly(code(1), code(2));
        assertThat(jdbc.queryForObject("select shift_day_id from meal_order where seq_no = 2", Long.class))
                .isEqualTo(day(monday, dinnerShift));
    }

    @Test
    @DisplayName("Lỗi 7b tìm ở E2E 7c: mã đơn trùng với đơn của nhà cung cấp khác cùng số hợp đồng (V14), vẫn chốt được (V19)")
    void sameCodeOtherSupplier() throws Exception {
        long other = id("insert into supplier (legal_name, display_name, status) values ('Công ty Hồng Phát', 'Hồng Phát', 'VERIFIED')");
        long partnership = id("insert into partnership (started_at, status, company_id, supplier_id) values (now(), 'ACTIVE', ?, ?)",
                companyId, other);
        long otherContract = id("insert into contract (contract_no, status, partnership_id, contract_template_id, kitchen_id, "
                + "created_at, start_date, end_date) select 'HĐ-2026-0001', 'ACTIVE', ?, contract_template_id, kitchen_id, now(), "
                + "start_date, end_date from contract where id = ?", partnership, contractId);
        jdbc.update("insert into meal_order (order_code, service_date, type, status, seq_no, contract_id, shift_day_id) "
                + "values (?, ?, 'REGULAR', 'CLOSED', 1, ?, ?)", code(1), monday, otherContract, day(monday, dinnerShift));
        openFor(monday);
        book(employee, monday, dishM03).andExpect(status().isCreated());
        at(monday.atTime(9, 0));
        jobs.closeShifts();
        assertThat(jdbc.queryForObject("select order_code from meal_order where contract_id = ?", String.class, contractId))
                .isEqualTo(code(1));
    }

    @Test
    @DisplayName("T7-42 ca không có lượt đặt: không tạo đơn, không giữ số, email 0 suất")
    void emptyShift() throws Exception {
        openFor(monday);
        send(employee, org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/employee/bookings"),
                booking(day(monday, dinnerShift), dinnerMenu, "Phần mặn", dishM01)).andExpect(status().isCreated());
        at(monday.atTime(10, 0));
        jobs.closeShifts();
        assertThat(jdbc.queryForList("select order_code from meal_order", String.class)).containsExactly(code(1));
        String date = DateTimeFormatter.ofPattern("dd/MM").format(monday);
        assertThat(jdbc.queryForList("select subject from notification_outbox where event_type = 'SHIFT_CLOSED'", String.class))
                .contains("Ca Trưa " + date + ": 0 suất", "Đã chốt ca Tối " + date + ": 1 suất.");
        assertThat(count("select count(*) from shift_day where id = ? and closed", day(monday, lunchShift))).isEqualTo(1);
    }

    @Test
    @DisplayName("T7-43 chạy hai lần không tạo trùng; chạy bù mọi ca đã quá giờ đóng")
    void idempotentAndCatchUp() throws Exception {
        openFor(monday);
        book(employee, monday, dishM03).andExpect(status().isCreated());
        openFor(monday.plusDays(1));
        book(employee, monday.plusDays(1), dishM01).andExpect(status().isCreated());
        at(monday.plusDays(2).atTime(12, 0));    // server tắt suốt từ Thứ Hai 14:01 tới Thứ Tư 12:00
        jobs.closeShifts();
        jobs.closeShifts();
        assertThat(count("select count(*) from meal_order")).isEqualTo(2);
        assertThat(count("select count(*) from shift_day where weekly_menu_id = ? and opened and not closed", week)).isZero();
        assertThat(count("select count(*) from meal_registration where status = 'PLACED'")).isZero();
    }

    @Test
    @DisplayName("T7-44 lỗi khi tạo đơn của một ca: ca đó lùi lại, ca khác vẫn chốt, lần quét sau chốt được")
    void failureRollsBack() throws Exception {
        openFor(monday);
        book(employee, monday, dishM03).andExpect(status().isCreated());
        send(employee, org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/employee/bookings"),
                booking(day(monday, dinnerShift), dinnerMenu, "Phần mặn", dishM01)).andExpect(status().isCreated());
        long lunchDay = day(monday, lunchShift);
        // Đơn giả chiếm chỗ (shift_day_id, REGULAR) làm tạo đơn của ca Trưa lỗi ở chỉ mục duy nhất.
        jdbc.update("insert into meal_order (order_code, service_date, type, status, seq_no, contract_id, shift_day_id) "
                + "values ('GIA', ?, 'REGULAR', 'CLOSED', 99, ?, ?)", monday.minusDays(7), contractId, lunchDay);
        at(monday.atTime(10, 0));
        jobs.closeShifts();
        assertThat(count("select count(*) from shift_day where id = ? and closed", lunchDay)).isZero();
        assertThat(count("select count(*) from meal_registration where shift_day_id = ? and status = 'PLACED'", lunchDay)).isEqualTo(1);
        assertThat(count("select count(*) from shift_day where id = ? and closed", day(monday, dinnerShift))).isEqualTo(1);
        book(employee, monday, dishM01).andExpect(status().isConflict());     // vẫn quá giờ đóng nên không đặt được
        jdbc.update("delete from meal_order where order_code = 'GIA'");
        jobs.closeShifts();
        assertThat(count("select count(*) from shift_day where id = ? and closed", lunchDay)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select order_code from meal_order where shift_day_id = ?", String.class, lunchDay))
                .isEqualTo(code(2));
    }

    @Test
    @DisplayName("T7-45 đặt món đồng thời với tác vụ chốt: lượt đặt nằm trong đơn hoặc bị 409, không còn PLACED")
    void bookingDuringClose() throws Exception {
        openFor(monday);
        book(employee, monday, dishM03).andExpect(status().isCreated());   // ghi xong trước khi chốt: vào đơn
        at(monday.atTime(9, 0));
        long lunchDay = day(monday, lunchShift);
        String other = bearer(secondEmployee());
        ExecutorService pool = Executors.newSingleThreadExecutor();
        CountDownLatch locked = new CountDownLatch(1);
        Future<Integer> late;
        try {
            late = tx.execute(s -> {
                closer.close(lunchDay);             // giữ khóa dòng ngày của ca tới khi giao dịch kết thúc
                Future<Integer> f = pool.submit(() -> {
                    locked.countDown();
                    return book(other, monday, dishM01).andReturn().getResponse().getStatus();
                });
                try {
                    locked.await();
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return f;
            });
            assertThat(late.get()).isEqualTo(409);
        } finally {
            pool.shutdown();
        }
        assertThat(count("select count(*) from meal_registration where status = 'PLACED'")).isZero();
        assertThat(count("select count(*) from meal_registration where status = 'LOCKED' and meal_order_id is not null")).isEqualTo(1);
    }

    @Test
    @DisplayName("T7-46 T7-47 đổi tên gói, tên món, bảng giá mới sau khi chốt: đơn giữ bản sao và đơn giá cũ")
    void snapshotsKept() throws Exception {
        openFor(monday);
        book(employee, monday, dishM03).andExpect(status().isCreated());
        at(monday.atTime(9, 0));
        jobs.closeShifts();
        jdbc.update("update meal_package set name = 'Suất mới' where code = 'P01'");
        jdbc.update("update dish set name = 'Cá basa chiên' where id = ?", dishM03);
        jdbc.update("update price_list_package set unit_price = 99000");
        long order = jdbc.queryForObject("select id from meal_order", Long.class);
        assertThat(lines(order)).anySatisfy(l -> assertThat(l).containsEntry("package_name", "Suất thường")
                .containsEntry("line_type", "PORTION"));
        assertThat(lines(order)).anySatisfy(l -> assertThat(l).containsEntry("dish_name", "Cá basa sốt cà"));
        assertThat(jdbc.queryForObject("select unit_price from order_line where meal_order_id = ? and line_type = 'PORTION'",
                Integer.class, order)).isEqualTo(35000);
        assertThat(jdbc.queryForObject("select total_amount from meal_order", Integer.class)).isEqualTo(35000);
    }
}
