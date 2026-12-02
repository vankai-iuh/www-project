package www.n14.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionTemplate;
import www.n14.service.account.EmployeeService;

/** Đợt 7 lượt 7b: UC-32 Đặt món (ma trận mục 9.2, T7-13, T7-70, T7-71). */
class BookingTests extends OrderFixture {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private String menuJson(String token) throws Exception {
        return as(token, get("/api/employee/menu").param("from", monday.toString())).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    private String closed() {
        return "Ca đã đóng đặt món lúc 09:00. Không thể đặt hoặc sửa.";
    }

    private String choice() {
        return "Vui lòng chọn ít nhất 1 và tối đa 1 món ở nhóm Món mặn của Phần mặn.";
    }

    /** Hợp đồng, bảng giá P01, thực đơn tuần đã công bố, ca Trưa Thứ Hai đã mở của nhà cung cấp thứ hai (SQL). */
    private long secondSupplierDay() {
        long other = id("insert into supplier (legal_name, display_name, status) values ('Công ty Hồng Phát', 'Hồng Phát', 'VERIFIED')");
        long partnership = id("insert into partnership (started_at, status, company_id, supplier_id) values (now(), 'ACTIVE', ?, ?)",
                companyId, other);
        long template = jdbc.queryForObject("select min(id) from contract_template", Long.class);
        long kitchen = id("insert into kitchen (code, name, supplier_id, address_id) values ('B01', 'Bếp Hồng Phát', ?, ?)",
                other, address("1 Lê Lợi", ward("Phường Bến Thành", "TP. Hồ Chí Minh")));
        long contract = id("insert into contract (contract_no, status, partnership_id, contract_template_id, kitchen_id, "
                + "created_at, start_date, end_date) values ('HĐ-2026-0001', 'ACTIVE', ?, ?, ?, now(), ?, ?)",
                partnership, template, kitchen, today().minusDays(30), today().plusYears(1));
        long version = id("insert into price_list_version (version_no, effective_date, status, partnership_id, created_at) "
                + "values (1, ?, 'ACTIVE', ?, now())", today().minusDays(30), partnership);
        long item = id("insert into price_list_package (unit_price, price_list_version_id) values (30000, ?)", version);
        long pkg = id("insert into meal_package (code, name, status, price_list_package_id) values ('G00001', 'Suất văn phòng', 'ACTIVE', ?)", item);
        long portion = id("insert into portion (name, meal_package_id) values ('Phần mặn', ?)", pkg);
        long group = id("insert into portion_dish_group (role, selection_quantity, portion_id, dish_category_id) "
                + "values ('MAIN', 1, ?, ?)", portion, catMain);
        jdbc.update("insert into portion_item (portion_dish_group_id, dish_structure_item_id) values (?, ?)", group, itemMain1);
        long shift = id("insert into meal_shift (open_day_offset, open_time, close_day_offset, close_time, delivery_time, "
                + "contract_id, meal_type_id) values (-1, '14:00', 0, '09:00', '11:15', ?, ?)", contract, lunch);
        long menu = id("insert into serving_menu (name, package_code, applicable_weekdays, meal_shift_id) values "
                + "('Suất văn phòng', 'G00001', 'MON', ?)", shift);
        long weekly = id("insert into weekly_menu (week_start_date, status, contract_id, version, created_at, published_at) "
                + "values (?, 'PUBLISHED', ?, 0, now(), now())", monday, contract);
        long day = id("insert into shift_day (service_date, opened, closed, open_at, close_at, delivery_at, weekly_menu_id, "
                + "meal_shift_id) select service_date, opened, closed, open_at, close_at, delivery_at, ?, ? from shift_day "
                + "where id = ?", weekly, shift, day(monday, lunchShift));
        jdbc.update("insert into menu_cell (package_code, hidden, shift_day_id, serving_menu_id, dish_structure_item_id, dish_id) "
                + "values ('G00001', false, ?, ?, ?, ?)", day, menu, itemMain1, dishM01);
        return day;
    }

    // ---- xem thực đơn ----

    @Test
    @DisplayName("Ảnh món trong thực đơn: nhân viên của công ty xem được, công ty khác nhận 404")
    void dishImageForEmployees() throws Exception {
        openFor(monday);
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13};
        as(supplier, multipart("/api/menu/dishes/{id}/image", dishM01)
                .file(new MockMultipartFile("file", "ga.png", "image/png", png))).andExpect(status().isOk());

        assertThat(menuJson(employee)).contains("\"id\":" + dishM01 + ",\"name\":\"Gà kho gừng\",\"hasImage\":true");
        as(employee, get("/api/employee/dishes/{id}/image", dishM01)).andExpect(status().isOk());
        as(employee, get("/api/employee/dishes/{id}/image", dishM02)).andExpect(status().isNotFound());   // chưa có ảnh

        String other = bearer(companyAccount("binh@khac.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        as(other, get("/api/employee/dishes/{id}/image", dishM01)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("T7-20 thực đơn hai nhà cung cấp, ca đã đóng, đang mở, chưa mở; không có trường giá")
    void menuStates() throws Exception {
        openFor(monday);
        secondSupplierDay();
        at(monday.atTime(15, 0));
        jobs.openShifts();                       // Thứ Ba đã tới giờ mở (14:00 Thứ Hai), Thứ Tư chưa
        as(employee, get("/api/employee/menu").param("from", monday.toString())).andExpect(status().isOk())
                .andExpect(jsonPath("$.days", hasSize(3)))
                .andExpect(jsonPath("$.days[0].weekday").value("Thứ Hai"))
                .andExpect(jsonPath("$.days[0].shifts[*].supplierName", containsInAnyOrder("Phúc Lộc", "Phúc Lộc", "Hồng Phát")))
                .andExpect(jsonPath("$.days[0].shifts[0].state").value("CLOSED"))
                .andExpect(jsonPath("$.days[0].shifts[0].deliveryAddress").value(
                        "Nhà ăn tầng 1, 12 Nguyễn Văn Linh, Phường Tân Mỹ, TP. Hồ Chí Minh"))
                .andExpect(jsonPath("$.days[1].shifts[0].state").value("OPEN"))
                .andExpect(jsonPath("$.days[2].shifts[0].state").value("NOT_OPEN"))
                .andExpect(jsonPath("$.days[1].shifts[0].menus[*].packageName", contains("Suất thường", "Suất đặc biệt")));
        String body = menuJson(employee);
        assertThat(body).doesNotContain("rice").doesNotContain("35000").doesNotContain("amount");
    }

    @Test
    @DisplayName("T7-13 số lượng chọn trong ngày: nhóm còn ít dòng thì đi kèm, hết dòng thì ẩn, phần hết món chính không chọn được")
    void dayStructure() throws Exception {
        openFor(monday);
        long lunchDay = day(monday, lunchShift);
        String path = "$.days[0].shifts[0].menus[0].portions[0]";
        as(employee, get("/api/employee/menu").param("from", monday.toString()))
                .andExpect(jsonPath("$.days[0].shifts[0].shiftDayId").value(lunchDay));
        as(employee, get("/api/employee/menu").param("from", monday.toString()))
                .andExpect(jsonPath(path + ".groups[0].choose").value(1))
                .andExpect(jsonPath(path + ".groups[0].fixed").value(false))
                .andExpect(jsonPath(path + ".groups[0].dishes", hasSize(2)))
                .andExpect(jsonPath(path + ".groups[1].fixed").value(true));
        jdbc.update("update menu_cell set hidden = true where shift_day_id = ? and serving_menu_id = ? "
                + "and dish_structure_item_id = ?", lunchDay, menuP01, itemMain2);
        as(employee, get("/api/employee/menu").param("from", monday.toString()))
                .andExpect(jsonPath(path + ".groups[0].fixed").value(true))
                .andExpect(jsonPath(path + ".groups[0].dishes[*].name", contains("Gà kho gừng")));
        jdbc.update("update menu_cell set hidden = true where shift_day_id = ? and serving_menu_id = ? "
                + "and dish_structure_item_id in (?, ?)", lunchDay, menuP01, itemMain1, itemSoup1);
        as(employee, get("/api/employee/menu").param("from", monday.toString()))
                .andExpect(jsonPath(path + ".selectable").value(false))
                .andExpect(jsonPath(path + ".groups", hasSize(0)));
    }

    @Test
    @DisplayName("BR-32.13 thực đơn theo tuần Thứ Hai đến Chủ Nhật chứa from, không trước tuần hiện tại")
    void menuWeekRange() throws Exception {
        as(employee, get("/api/employee/menu").param("from", monday.plusDays(2).toString()))
                .andExpect(jsonPath("$.from").value(monday.toString()))
                .andExpect(jsonPath("$.to").value(monday.plusDays(6).toString()));
        as(employee, get("/api/employee/menu").param("from", monday.minusWeeks(3).toString()))
                .andExpect(jsonPath("$.from").value(monday.minusWeeks(1).toString()));
        as(employee, get("/api/employee/menu")).andExpect(jsonPath("$.from").value(monday.minusWeeks(1).toString()));
    }

    @Test
    @DisplayName("BR-32.14 Suất đã đặt: chỉ lượt của mình, gồm cả lượt đã hủy, không có giá; khoảng ngày sai là 400")
    void myBookings() throws Exception {
        openFor(monday);
        String id = String.valueOf(((Number) com.jayway.jsonpath.JsonPath.read(book(employee, monday, dishM03)
                .andReturn().getResponse().getContentAsString(), "$.booking.id")).longValue());
        as(employee, delete("/api/employee/bookings/{id}", id)).andExpect(status().isOk());
        book(employee, monday, dishM01).andExpect(status().isCreated());
        book(bearer(employeeAccount("hoa@anphat.vn", "NV003")), monday, dishM01).andExpect(status().isCreated());
        String body = as(employee, get("/api/employee/bookings")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].status").value("PLACED"))
                .andExpect(jsonPath("$[0].weekday").value("Thứ Hai"))
                .andExpect(jsonPath("$[0].mealTypeName").value("Trưa"))
                .andExpect(jsonPath("$[0].supplierName").value("Phúc Lộc"))
                .andExpect(jsonPath("$[0].packageName").value("Suất thường"))
                .andExpect(jsonPath("$[0].portionName").value("Phần mặn"))
                .andExpect(jsonPath("$[1].status").value("CANCELLED"))
                .andExpect(jsonPath("$[1].dishes", hasItem("Cá basa sốt cà")))
                .andReturn().getResponse().getContentAsString();
        assertThat(body).doesNotContain("35000").doesNotContain("price");
        as(employee, get("/api/employee/bookings").param("from", monday.plusDays(1).toString())
                .param("to", monday.plusDays(5).toString())).andExpect(jsonPath("$", hasSize(0)));
        as(employee, get("/api/employee/bookings").param("from", monday.toString()).param("to", monday.minusDays(1).toString()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value("Khoảng ngày không hợp lệ, tối đa 92 ngày."));
        as(employee, get("/api/employee/bookings").param("from", monday.toString()).param("to", monday.plusDays(92).toString()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("T7-21 không có ca nào trong 7 ngày thì danh sách rỗng")
    void emptyRange() throws Exception {
        as(employee, get("/api/employee/menu").param("from", monday.plusWeeks(2).toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.days", hasSize(0)));
    }

    @Test
    @DisplayName("T7-22 thực đơn tuần DRAFT hoặc hợp đồng của doanh nghiệp khác không xuất hiện")
    void hiddenMenus() throws Exception {
        String otherAdmin = bearer(companyAccount("binh@khac.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        as(otherAdmin, get("/api/employee/menu").param("from", monday.toString())).andExpect(jsonPath("$.days", hasSize(0)));
        jdbc.update("update weekly_menu set status = 'DRAFT' where id = ?", week);
        as(employee, get("/api/employee/menu").param("from", monday.toString())).andExpect(jsonPath("$.days", hasSize(0)));
    }

    // ---- đặt món ----

    @Test
    @DisplayName("T7-23 đặt đúng cơ cấu: 201 PLACED, câu thông báo bước 7, lưu cả món đi kèm")
    void place() throws Exception {
        openFor(monday);
        book(employee, monday, dishM03).andExpect(status().isCreated())
                .andExpect(jsonPath("$.booking.status").value("PLACED"))
                .andExpect(jsonPath("$.booking.dishes[*].name", contains("Cá basa sốt cà", "Canh bí đỏ")))
                .andExpect(jsonPath("$.message").value("Đã đặt Suất thường, Phần mặn, Cá basa sốt cà cho bữa Trưa Thứ Hai, "
                        + DATE.format(monday) + "."));
        assertThat(jdbc.queryForObject("select count(*) from meal_registration_dish", Integer.class)).isEqualTo(2);
        as(employee, get("/api/employee/menu").param("from", monday.toString()))
                .andExpect(jsonPath("$.days[0].shifts[0].booking.portionName").value("Phần mặn"));
    }

    @Test
    @DisplayName("T7-24 đặt khi ca đã đóng, kể cả đúng 09:00:00")
    void placeClosed() throws Exception {
        openFor(monday);
        at(monday.atTime(9, 0));
        book(employee, monday, dishM03).andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(closed()));
    }

    @Test
    @DisplayName("T7-25 đặt khi ca chưa mở")
    void placeNotOpen() throws Exception {
        at(monday.minusDays(1).atTime(13, 59));
        book(employee, monday, dishM03).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ca chưa mở đặt món."));
    }

    @Test
    @DisplayName("T7-26 đã có suất cùng loại bữa trong ngày, cùng hoặc khác nhà cung cấp")
    void duplicateMeal() throws Exception {
        openFor(monday);
        long otherDay = secondSupplierDay();
        send(employee, post("/api/employee/bookings"), booking(otherDay,
                jdbc.queryForObject("select serving_menu_id from menu_cell where shift_day_id = ?", Long.class, otherDay),
                "Phần mặn")).andExpect(status().isCreated());
        String expected = "Bạn đã có suất bữa Trưa ngày " + DATE.format(monday) + " của Hồng Phát.";
        book(employee, monday, dishM03).andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(expected));
        send(employee, post("/api/employee/bookings"), booking(otherDay,
                jdbc.queryForObject("select serving_menu_id from menu_cell where shift_day_id = ?", Long.class, otherDay),
                "Phần mặn")).andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(expected));
        // Bữa Tối cùng ngày vẫn đặt được.
        send(employee, post("/api/employee/bookings"), booking(day(monday, dinnerShift), dinnerMenu, "Phần mặn", dishM01))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("T7-27 hai yêu cầu đặt cùng lúc cùng loại bữa và ngày: một 201, một 409")
    void concurrentPlace() throws Exception {
        openFor(monday);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> results = new ArrayList<>();
        for (Long dish : List.of(dishM01, dishM03)) {
            Callable<Integer> task = () -> {
                start.await();
                return book(employee, monday, dish).andReturn().getResponse().getStatus();
            };
            results.add(pool.submit(task));
        }
        start.countDown();
        List<Integer> statuses = new ArrayList<>();
        for (Future<Integer> f : results) {
            statuses.add(f.get());
        }
        pool.shutdown();
        assertThat(statuses).containsExactlyInAnyOrder(201, 409);
        assertThat(jdbc.queryForObject("select count(*) from meal_registration", Integer.class)).isEqualTo(1);
    }

    @Test
    @DisplayName("T7-28 nhóm có lựa chọn chưa chọn, chọn quá n, món không thuộc nhóm hoặc dòng bị ẩn: 400 câu 6.3")
    void invalidChoice() throws Exception {
        openFor(monday);
        book(employee, monday).andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(choice()));
        book(employee, monday, dishM01, dishM03).andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(choice()));
        book(employee, monday, dishM03, dishM02).andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(choice()));
        book(employee, monday, dishM03, dishC01).andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(choice()));
        jdbc.update("update menu_cell set hidden = true where shift_day_id = ? and serving_menu_id = ? "
                + "and dish_structure_item_id = ?", day(monday, lunchShift), menuP01, itemMain2);
        book(employee, monday, dishM03).andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(choice()));
        assertThat(jdbc.queryForObject("select count(*) from meal_registration", Integer.class)).isZero();
    }

    @Test
    @DisplayName("T7-29 đổi lượt đặt khi ca mở")
    void change() throws Exception {
        openFor(monday);
        long id = id(book(employee, monday, dishM03), "$.booking.id");
        send(employee, put("/api/employee/bookings/{id}", id), booking(day(monday, lunchShift), menuP02, "Phần mặn"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.message").value("Đã lưu lựa chọn."))
                .andExpect(jsonPath("$.booking.packageName").value("Suất đặc biệt"))
                .andExpect(jsonPath("$.booking.dishes[*].name", contains("Gà kho gừng", "Canh bí đỏ")));
        assertThat(jdbc.queryForObject("select count(*) from meal_registration", Integer.class)).isEqualTo(1);
    }

    @Test
    @DisplayName("T7-30 hủy rồi đặt lại tạo lượt mới (Q-83)")
    void cancelAndRebook() throws Exception {
        openFor(monday);
        long id = id(book(employee, monday, dishM03), "$.booking.id");
        as(employee, delete("/api/employee/bookings/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã hủy đặt món bữa Trưa " + DATE.format(monday) + "."));
        assertThat(jdbc.queryForObject("select status from meal_registration where id = ?", String.class, id))
                .isEqualTo("CANCELLED");
        long again = id(book(employee, monday, dishM01).andExpect(status().isCreated()), "$.booking.id");
        assertThat(again).isNotEqualTo(id);
        as(employee, delete("/api/employee/bookings/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("T7-31 đổi hoặc hủy sau giờ đóng")
    void changeAfterClose() throws Exception {
        openFor(monday);
        long id = id(book(employee, monday, dishM03), "$.booking.id");
        at(monday.atTime(9, 0));
        send(employee, put("/api/employee/bookings/{id}", id), booking(day(monday, lunchShift), menuP01, "Phần mặn", dishM01))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(closed()));
        as(employee, delete("/api/employee/bookings/{id}", id)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(closed()));
        jobs.closeShifts();
        as(employee, delete("/api/employee/bookings/{id}", id)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(closed()));
    }

    @Test
    @DisplayName("T7-32 lượt đặt của nhân viên khác, ca của doanh nghiệp khác: 404")
    void otherPeople() throws Exception {
        openFor(monday);
        long id = id(book(employee, monday, dishM03), "$.booking.id");
        as(company, delete("/api/employee/bookings/{id}", id)).andExpect(status().isNotFound());
        send(company, put("/api/employee/bookings/{id}", id), booking(day(monday, lunchShift), menuP01, "Phần mặn", dishM01))
                .andExpect(status().isNotFound());
        String otherAdmin = bearer(companyAccount("binh@khac.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        book(otherAdmin, monday, dishM03).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("T7-33 vô hiệu hóa nhân viên: lượt PLACED sang CANCELLED, lượt LOCKED giữ nguyên")
    void disableCancels() throws Exception {
        openFor(monday);
        long locked = id(book(employee, monday, dishM03), "$.booking.id");
        openFor(monday.plusDays(1));             // Thứ Hai 14:01: ca Thứ Hai đã đóng, ca Thứ Ba mở
        jobs.closeShifts();
        long placed = id(book(employee, monday.plusDays(1), dishM01).andExpect(status().isCreated()), "$.booking.id");
        long employeeId = jdbc.queryForObject("select employee_id from user_account where id = ?", Long.class, employeeAccount);
        as(company, post("/api/company/employees/{id}/disable", employeeId)).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select status from meal_registration where id = ?", String.class, locked)).isEqualTo("LOCKED");
        assertThat(jdbc.queryForObject("select status from meal_registration where id = ?", String.class, placed)).isEqualTo("CANCELLED");
    }

    @Test
    @DisplayName("T7-34 Admin doanh nghiệp đặt món (kế thừa vai trò EMPLOYEE)")
    void adminBooks() throws Exception {
        openFor(monday);
        book(company, monday, dishM01).andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Backlog 7b số 1: vô hiệu hóa nhân viên đúng lúc đang đặt: lượt đặt chờ khóa rồi bị từ chối, không còn PLACED")
    void disableDuringBooking(@Autowired EmployeeService employees, @Autowired TransactionTemplate tx) throws Exception {
        openFor(monday);
        long admin = jdbc.queryForObject("select id from user_account where email = 'lan@anphat.vn'", Long.class);
        long emp = jdbc.queryForObject("select employee_id from user_account where id = ?", Long.class, employeeAccount);
        ExecutorService pool = Executors.newSingleThreadExecutor();
        CountDownLatch started = new CountDownLatch(1);
        try {
            Future<Integer> late = tx.execute(s -> {
                employees.disable(companyId, admin, emp);    // giữ khóa dòng nhân viên tới khi giao dịch kết thúc
                Future<Integer> f = pool.submit(() -> {
                    started.countDown();
                    return book(employee, monday, dishM03).andReturn().getResponse().getStatus();
                });
                try {
                    started.await();
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return f;
            });
            assertThat(late.get()).isEqualTo(401);
        } finally {
            pool.shutdown();
        }
        assertThat(jdbc.queryForObject("select count(*) from meal_registration where status = 'PLACED'", Integer.class)).isZero();
    }

    @Test
    @DisplayName("T7-72 nhân viên khác cùng doanh nghiệp đổi, hủy lượt đặt không phải của mình: 404")
    void otherEmployeesBooking() throws Exception {
        openFor(monday);
        long booking = id(book(employee, monday, dishM03).andExpect(status().isCreated()), "$.booking.id");
        String other = bearer(employeeAccount("hoa@anphat.vn", "NV003"));
        send(other, put("/api/employee/bookings/{id}", booking), booking(day(monday, lunchShift), menuP01, "Phần mặn", dishM01))
                .andExpect(status().isNotFound());
        as(other, delete("/api/employee/bookings/{id}", booking)).andExpect(status().isNotFound());
        assertThat(jdbc.queryForObject("select status from meal_registration where id = ?", String.class, booking)).isEqualTo("PLACED");
    }

    @Test
    @DisplayName("T7-70 T7-71 không có token 401; nhà cung cấp gọi /api/employee/** 403")
    void security() throws Exception {
        mvc.perform(get("/api/employee/menu")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/employee/bookings")).andExpect(status().isUnauthorized());
        mvc.perform(put("/api/employee/bookings/1")).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/employee/bookings/1")).andExpect(status().isUnauthorized());
        as(supplier, get("/api/employee/menu")).andExpect(status().isForbidden());
        as(supplier, delete("/api/employee/bookings/1")).andExpect(status().isForbidden());
        as(bearer(platformAdmin("admin@nentang.vn")), get("/api/employee/menu")).andExpect(status().isForbidden());
    }
}
