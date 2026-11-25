package www.n14.menu;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;
import www.n14.config.SchedulingConfig;
import www.n14.scheduler.ScheduledJobs;

/**
 * Dữ liệu chung của đợt 7 lượt 7b: thực đơn tuần kế tiếp đã công bố, ca Trưa (đóng 09:00) và Tối (đóng 10:00) Thứ Hai
 * đến Thứ Tư; gói P01 Phần mặn: Món mặn chọn 1 trong 2 (M01 Gà kho gừng, M03 Cá basa sốt cà), Canh đi kèm (C01); gói
 * P02 chỉ có Món mặn 1 và Canh 1 nên cả hai nhóm đi kèm. Nhân viên Minh (EMPLOYEE) và Admin Lan cùng doanh nghiệp.
 */
abstract class OrderFixture extends MenuFixture {

    @Autowired ScheduledJobs jobs;

    LocalDate monday;
    long lunchShift, dinnerShift, menuP01, menuP02, dinnerMenu, week, dishM03, employeeAccount;
    String employee;

    @BeforeEach
    void orderFixture() throws Exception {
        monday = today().plusWeeks(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        dishM03 = dish("M03", "Cá basa sốt cà", "ACTIVE", catMain);
        copy(v1, "P02", "Suất đặc biệt", 45000, itemMain1);
        jdbc.update("insert into delivery_address (point_name, receiver_name, receiver_phone, contract_id, address_id) "
                + "values ('Nhà ăn tầng 1', 'Nguyễn Thị Lan', '0901234567', ?, ?)", contractId,
                address("12 Nguyễn Văn Linh", ward("Phường Tân Mỹ", "TP. Hồ Chí Minh")));
        jdbc.update("insert into contract_scope (serving_weekdays, contract_id, meal_type_id) values "
                + "('MON,TUE,WED,THU,FRI,SAT', ?, ?)", contractId, dinner);
        lunchShift = lunchShift();
        dinnerShift = id(send(supplier, post("/api/supplier/contracts/{c}/shifts", contractId), Map.of("mealTypeId", dinner,
                "openDayOffset", -1, "openTime", "14:00", "closeDayOffset", 0, "closeTime", "10:00",
                "deliveryTime", "17:30")), "$.shift.id");
        menuP01 = servingMenu(lunchShift, "P01", "Suất thường");
        menuP02 = servingMenu(lunchShift, "P02", "Suất đặc biệt");
        dinnerMenu = servingMenu(dinnerShift, "P01", "Suất thường");
        week = id(send(supplier, post("/api/supplier/contracts/{c}/weekly-menus", contractId),
                Map.of("weekStart", monday.toString())).andExpect(status().isCreated()), "$.weeklyMenu.id");
        for (Map<String, Object> r : jdbc.queryForList("select mc.id, mc.dish_structure_item_id as item from menu_cell mc "
                + "join shift_day sd on sd.id = mc.shift_day_id where sd.weekly_menu_id = ? and mc.dish_id is null", week)) {
            long item = ((Number) r.get("item")).longValue();
            long dish = item == itemSoup1 ? dishC01 : item == itemMain2 ? dishM03 : dishM01;
            send(supplier, put("/api/supplier/weekly-menus/{w}/cells/{c}", week, ((Number) r.get("id")).longValue()),
                    Map.of("dishId", dish)).andExpect(status().isOk());
        }
        as(supplier, post("/api/supplier/weekly-menus/{w}/publish", week)).andExpect(status().isOk());
        employeeAccount = employeeAccount("minh@anphat.vn", "NV002");
        employee = bearer(employeeAccount);
    }

    private long servingMenu(long shift, String code, String name) throws Exception {
        return id(send(supplier, post("/api/supplier/shifts/{s}/serving-menus", shift), Map.of("packageCode", code,
                "name", name, "weekdays", List.of("MON", "TUE", "WED"), "defaults", List.of()))
                .andExpect(status().isCreated()), "$.servingMenu.id");
    }

    long employeeAccount(String email, String code) {
        long department = jdbc.queryForObject("select min(id) from department where company_id = ?", Long.class, companyId);
        long emp = id("insert into employee (employee_code, full_name, company_id, department_id) values "
                + "(?, 'Phạm Văn Minh', ?, ?)", code, companyId, department);
        return id("insert into user_account (account_type, email, password_hash, full_name, status, role, employee_id) "
                + "values ('COMPANY', ?, 'x', 'Phạm Văn Minh', 'ACTIVE', 'EMPLOYEE', ?)", email, emp);
    }

    void at(LocalDateTime local) {
        clock.advance(Duration.between(clock.instant(), local.atZone(SchedulingConfig.ZONE).toInstant()));
    }

    /** 14:01 ngày trước date: ca Trưa và Tối của date đã tới giờ mở; chạy tác vụ mở ca. */
    void openFor(LocalDate date) {
        at(date.minusDays(1).atTime(14, 1));
        jobs.openShifts();
    }

    long day(LocalDate date, long shift) {
        return jdbc.queryForObject("select id from shift_day where weekly_menu_id = ? and service_date = ? and meal_shift_id = ?",
                Long.class, week, date, shift);
    }

    Map<String, Object> booking(long shiftDay, long servingMenu, String portion, Long... dishIds) {
        return Map.of("shiftDayId", shiftDay, "servingMenuId", servingMenu, "portionName", portion,
                "dishIds", List.of(dishIds));
    }

    ResultActions book(String token, LocalDate date, Long... dishIds) throws Exception {
        return send(token, post("/api/employee/bookings"), booking(day(date, lunchShift), menuP01, "Phần mặn", dishIds));
    }
}
