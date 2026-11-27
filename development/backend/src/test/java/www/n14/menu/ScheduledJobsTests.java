package www.n14.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import www.n14.config.SchedulingConfig;
import www.n14.scheduler.ScheduledJobs;
import www.n14.service.menu.MenuScheduleService;

/** Đợt 7 lượt 7a: loại bữa nạp sẵn, tác vụ chuyển trạng thái, mở ca, công bố muộn, nhắc công bố (mục 9.1). */
class ScheduledJobsTests extends MenuFixture {

    @Autowired ScheduledJobs jobs;
    @Autowired MenuScheduleService schedule;

    LocalDate monday;
    long shift;

    @BeforeEach
    void setUpWeek() throws Exception {
        monday = today().plusWeeks(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        shift = lunchShift();
        send(supplier, post("/api/supplier/shifts/{s}/serving-menus", shift), Map.of("packageCode", "P01",
                "name", "Suất thường", "weekdays", List.of("MON", "TUE"),
                "defaults", List.of(Map.of("structureItemId", itemMain1, "dishId", dishM01),
                        Map.of("structureItemId", itemSoup1, "dishId", dishC01)))).andExpect(status().isCreated());
    }

    // ---- dữ liệu hỗ trợ ----

    private long week() throws Exception {
        return id(send(supplier, post("/api/supplier/contracts/{c}/weekly-menus", contractId),
                Map.of("weekStart", monday.toString())).andExpect(status().isCreated()), "$.weeklyMenu.id");
    }

    private void fillAll(long week) throws Exception {
        for (Map<String, Object> r : jdbc.queryForList("select mc.id, mc.dish_structure_item_id as item from menu_cell mc "
                + "join shift_day sd on sd.id = mc.shift_day_id where sd.weekly_menu_id = ? and mc.dish_id is null", week)) {
            long item = ((Number) r.get("item")).longValue();
            send(supplier, put("/api/supplier/weekly-menus/{w}/cells/{c}", week, ((Number) r.get("id")).longValue()),
                    Map.of("dishId", item == itemSoup1 ? dishC01 : dishM01)).andExpect(status().isOk());
        }
    }

    private long published() throws Exception {
        long week = week();
        fillAll(week);
        as(supplier, post("/api/supplier/weekly-menus/{w}/publish", week)).andExpect(status().isOk());
        return week;
    }

    private void at(LocalDateTime local) {
        clock.advance(Duration.between(clock.instant(), local.atZone(SchedulingConfig.ZONE).toInstant()));
    }

    /** 14:01 ngày hôm trước, sau giờ mở đặt món của ca Trưa. */
    private void passOpening(LocalDate date) {
        at(date.minusDays(1).atTime(14, 1));
    }

    private void clearCell(long week, LocalDate date, long item) {
        jdbc.update("update menu_cell set dish_id = null where dish_structure_item_id = ? and shift_day_id = "
                + "(select id from shift_day where weekly_menu_id = ? and service_date = ?)", item, week, date);
    }

    private Map<String, Object> cell(long week, LocalDate date, long item) {
        return jdbc.queryForMap("select mc.dish_id, mc.hidden from menu_cell mc join shift_day sd on sd.id = mc.shift_day_id "
                + "where sd.weekly_menu_id = ? and sd.service_date = ? and mc.dish_structure_item_id = ?", week, date, item);
    }

    private boolean opened(long week, LocalDate date) {
        return jdbc.queryForObject("select opened from shift_day where weekly_menu_id = ? and service_date = ?",
                Boolean.class, week, date);
    }

    private int outbox(String event) {
        return jdbc.queryForObject("select count(*) from notification_outbox where event_type = ?", Integer.class, event);
    }

    private String state(String table, long id) {
        return jdbc.queryForObject("select status from " + table + " where id = ?", String.class, id);
    }

    private long contract(String no, String status, LocalDate start, LocalDate end) {
        long template = jdbc.queryForObject("select min(id) from contract_template", Long.class);
        long kitchen = jdbc.queryForObject("select min(id) from kitchen", Long.class);
        long c = id("insert into contract (contract_no, status, partnership_id, contract_template_id, kitchen_id, created_at, "
                + "sent_at, start_date, end_date) values (?, ?, ?, ?, ?, now(), now(), ?, ?)",
                no, status, partnershipId, template, kitchen, start, end);
        jdbc.update("insert into delivery_address (point_name, receiver_name, contract_id, address_id) values "
                + "('Nhà ăn', 'Nguyễn Thị Lan', ?, ?)", c, address("12 Nguyễn Văn Linh", ward("Phường Tân Mỹ", "TP. Hồ Chí Minh")));
        return c;
    }

    // ---- loại bữa ----

    @Test
    @DisplayName("T7-01 V17 nạp bốn loại bữa, giữ loại bữa đã có, chạy lại không nhân đôi")
    void seedMealTypes() throws Exception {
        assertThat(jdbc.queryForObject("select count(*) from flyway_schema_history where version = '17' and success",
                Integer.class)).isEqualTo(1);
        String sql = new ClassPathResource("db/migration/V17__meal_types_and_jobs.sql")
                .getContentAsString(StandardCharsets.UTF_8);
        String insert = sql.substring(sql.indexOf("INSERT INTO meal_type"), sql.indexOf("DO NOTHING;") + "DO NOTHING".length());
        jdbc.update("update meal_type set name = 'trưa', default_open_time = '07:00' where id = ?", lunch);
        jdbc.execute(insert);
        jdbc.execute(insert);
        assertThat(jdbc.queryForList("select name from meal_type order by name", String.class))
                .containsExactlyInAnyOrder("trưa", "Tối", "Sáng", "Chiều");
        assertThat(jdbc.queryForObject("select default_open_time::text from meal_type where id = ?", String.class, lunch))
                .isEqualTo("07:00:00");
        assertThat(jdbc.queryForObject("select default_open_time || ' ' || default_close_time || ' ' || default_delivery_time "
                + "from meal_type where name = 'Sáng'", String.class)).isEqualTo("14:00:00 20:00:00 06:30:00");
        assertThat(jdbc.queryForObject("select default_open_time || ' ' || default_close_time || ' ' || default_delivery_time "
                + "from meal_type where name = 'Chiều'", String.class)).isEqualTo("08:00:00 11:00:00 15:00:00");
    }

    // ---- chuyển trạng thái ----

    @Test
    @DisplayName("T7-02 T7-03 hợp đồng CONFIRMED tới ngày bắt đầu sang ACTIVE, báo hai bên một lần; chưa tới thì giữ")
    void activateContract() {
        long due = contract("HĐ-2026-0002", "CONFIRMED", today(), today().plusMonths(1));
        long later = contract("HĐ-2026-0003", "CONFIRMED", today().plusDays(1), today().plusMonths(1));
        jobs.transitionStatuses();
        jobs.transitionStatuses();
        assertThat(state("contract", due)).isEqualTo("ACTIVE");
        assertThat(state("contract", later)).isEqualTo("CONFIRMED");
        assertThat(state("contract", contractId)).isEqualTo("ACTIVE");
        assertThat(outbox("CONTRACT_ACTIVATED")).isEqualTo(2);
    }

    @Test
    @DisplayName("T7-04 hợp đồng ACTIVE quá ngày kết thúc sang EXPIRED")
    void expireContract() {
        long old = contract("HĐ-2026-0002", "ACTIVE", today().minusMonths(2), today().minusDays(1));
        jobs.transitionStatuses();
        assertThat(state("contract", old)).isEqualTo("EXPIRED");
        assertThat(state("contract", contractId)).isEqualTo("ACTIVE");
    }

    @Test
    @DisplayName("T7-05 bảng giá CONFIRMED tới ngày hiệu lực sang ACTIVE, phiên bản trước SUPERSEDED; chạy lại không đổi")
    void activatePriceList() {
        jobs.transitionStatuses();
        assertThat(state("price_list_version", v2)).isEqualTo("CONFIRMED");
        clock.advance(Duration.ofDays(30));
        jobs.transitionStatuses();
        jobs.transitionStatuses();
        assertThat(state("price_list_version", v2)).isEqualTo("ACTIVE");
        assertThat(state("price_list_version", v1)).isEqualTo("SUPERSEDED");
    }

    @Test
    @DisplayName("T7-06 nút dự phòng sau khi tác vụ đã chuyển ACTIVE: 200, không gửi email lần hai")
    void fallbackAfterJob() throws Exception {
        long due = contract("HĐ-2026-0002", "CONFIRMED", today(), today().plusMonths(1));
        jobs.transitionStatuses();
        as(company, post("/api/company/contracts/{id}/activate", due)).andExpect(status().isOk());
        assertThat(outbox("CONTRACT_ACTIVATED")).isEqualTo(2);
        clock.advance(Duration.ofDays(30));
        as(company, post("/api/company/price-lists/{id}/activate", v2)).andExpect(status().isOk());
        jobs.transitionStatuses();
        assertThat(state("price_list_version", v2)).isEqualTo("ACTIVE");
        assertThat(state("price_list_version", v1)).isEqualTo("SUPERSEDED");
    }

    // ---- mở ca ----

    @Test
    @DisplayName("T7-07 T7-08 mở ca: ô trống lấy món mặc định, không có thì ẩn dòng; ghi lịch sử, báo hai bên")
    void openFillsAndHides() throws Exception {
        long week = published();
        clearCell(week, monday, itemSoup1);     // có món mặc định C01
        clearCell(week, monday, itemMain2);     // không có món mặc định
        passOpening(monday);
        jobs.openShifts();
        jobs.openShifts();
        assertThat(opened(week, monday)).isTrue();
        assertThat(opened(week, monday.plusDays(1))).isFalse();
        assertThat(cell(week, monday, itemSoup1)).containsEntry("dish_id", dishC01).containsEntry("hidden", false);
        assertThat(cell(week, monday, itemMain2)).containsEntry("hidden", true);
        assertThat(cell(week, monday, itemMain1)).containsEntry("dish_id", dishM01);
        assertThat(jdbc.queryForObject("select count(*) from menu_cell_history where changed_by_id is null", Integer.class))
                .isEqualTo(2);
        assertThat(outbox(MenuSchedule.GAPS)).isEqualTo(2);
        String day = DateTimeFormatter.ofPattern("dd/MM").format(monday);
        assertThat(jdbc.queryForList("select body from notification_outbox where event_type = ?", String.class, MenuSchedule.GAPS))
                .allSatisfy(b -> assertThat(b).contains("Suất thường " + day + " thiếu 1 món: Món mặn 2")
                        .contains("Suất thường " + day + " lấy món mặc định: Canh 1 Canh bí đỏ"));
    }

    @Test
    @DisplayName("T7-08 món mặc định đã ngừng thì ẩn dòng")
    void inactiveDefaultHides() throws Exception {
        long week = published();
        clearCell(week, monday, itemSoup1);
        jdbc.update("update dish set status = 'INACTIVE' where id = ?", dishC01);
        passOpening(monday);
        jobs.openShifts();
        assertThat(cell(week, monday, itemSoup1)).containsEntry("hidden", true);
    }

    @Test
    @DisplayName("T7-07 ô đủ món thì chỉ mở, không gửi email")
    void openWithoutGaps() throws Exception {
        long week = published();
        passOpening(monday);
        jobs.openShifts();
        assertThat(opened(week, monday)).isTrue();
        assertThat(outbox(MenuSchedule.GAPS)).isZero();
    }

    @Test
    @DisplayName("T7-09 tới giờ mở mà tuần chưa công bố: không mở, báo một lần")
    void unpublishedAlert() throws Exception {
        long week = week();
        passOpening(monday);
        jobs.openShifts();
        jobs.openShifts();
        clock.advance(Duration.ofHours(1));
        jobs.openShifts();
        assertThat(opened(week, monday)).isFalse();
        assertThat(outbox(MenuSchedule.UNPUBLISHED)).isEqualTo(2);
    }

    @Test
    @DisplayName("T7-10 công bố muộn: mở ngay ngày đã qua giờ mở chưa tới giờ đóng; ngày đã qua giờ đóng không mở")
    void latePublishOpens() throws Exception {
        long week = week();
        fillAll(week);
        at(monday.atTime(15, 0));   // Thứ Hai đã đóng 09:00; Thứ Ba đã qua giờ mở (14:00 Thứ Hai), chưa tới giờ đóng
        as(supplier, post("/api/supplier/weekly-menus/{w}/publish", week)).andExpect(status().isOk());
        assertThat(opened(week, monday)).isFalse();
        assertThat(opened(week, monday.plusDays(1))).isTrue();
        assertThat(jdbc.queryForObject("select close_at from shift_day where weekly_menu_id = ? and service_date = ?",
                java.sql.Timestamp.class, week, monday.plusDays(1)).toInstant())
                .isEqualTo(monday.plusDays(1).atTime(9, 0).atZone(SchedulingConfig.ZONE).toInstant());
    }

    @Test
    @DisplayName("T7-11 ngày ngoài thời hạn hợp đồng hoặc hợp đồng CANCELLED thì không mở")
    void outOfTermNotOpened() throws Exception {
        long week = published();
        jdbc.update("update contract set end_date = ? where id = ?", monday.minusDays(1), contractId);
        passOpening(monday);
        jobs.openShifts();
        assertThat(opened(week, monday)).isFalse();
        jdbc.update("update contract set end_date = ?, status = 'CANCELLED' where id = ?", monday.plusYears(1), contractId);
        jobs.openShifts();
        assertThat(opened(week, monday)).isFalse();
    }

    // ---- nhắc công bố ----

    @Test
    @DisplayName("T7-12 17:00 Thứ Sáu nhắc tuần kế tiếp chưa công bố một lần; trước 17:00 không nhắc")
    void fridayReminder() throws Exception {
        LocalDate friday = monday.minusDays(3);
        at(friday.atTime(16, 59));
        jobs.remindWeeklyMenus();
        assertThat(outbox(MenuSchedule.REMINDER)).isZero();
        week();                                  // còn nháp vẫn nhắc
        at(friday.atTime(17, 0));
        jobs.remindWeeklyMenus();
        at(friday.plusDays(1).atTime(9, 0));
        jobs.remindWeeklyMenus();
        assertThat(outbox(MenuSchedule.REMINDER)).isEqualTo(2);
    }

    @Test
    @DisplayName("T7-12 tuần kế tiếp đã công bố thì không nhắc")
    void noReminderWhenPublished() throws Exception {
        published();
        at(monday.minusDays(3).atTime(17, 30));
        assertThat(schedule.remindDue()).isZero();
        assertThat(outbox(MenuSchedule.REMINDER)).isZero();
    }

    @Test
    @DisplayName("BR-29.4 hợp đồng chấm dứt trước tuần kế tiếp (ngày chấm dứt) thì không nhắc")
    void noReminderAfterTerminationDate() throws Exception {
        week();
        jdbc.update("update contract set termination_date = ? where id = ?", monday.minusDays(1), contractId);
        at(monday.minusDays(3).atTime(17, 30));
        assertThat(schedule.remindDue()).isZero();
        assertThat(outbox(MenuSchedule.REMINDER)).isZero();
    }

    /** Tên sự kiện email trong notification_outbox (MenuScheduleService). */
    static final class MenuSchedule {
        static final String GAPS = "SHIFT_OPENED_GAPS";
        static final String UNPUBLISHED = "WEEKLY_MENU_UNPUBLISHED_AT_OPEN";
        static final String REMINDER = "WEEKLY_MENU_REMINDER";
    }
}
