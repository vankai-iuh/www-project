package www.n14.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;
import www.n14.config.SchedulingConfig;

/** UC-29 Lập và công bố thực đơn tuần; nối BR-16.13, BR-17.3, BR-17.5 (thiết kế đợt 6 mục 9.3 đến 9.5). */
class WeeklyMenuTests extends MenuFixture {

    static final DateTimeFormatter VN = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    LocalDate monday;
    long shift, menu;

    @BeforeEach
    void weekly() throws Exception {
        monday = today().plusWeeks(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        shift = lunchShift();
        menu = id(send(supplier, post("/api/supplier/shifts/{s}/serving-menus", shift), Map.of("packageCode", "P01",
                "name", "Suất thường", "weekdays", List.of("MON", "TUE", "WED"),
                "defaults", List.of(Map.of("structureItemId", itemMain1, "dishId", dishM01),
                        Map.of("structureItemId", itemSoup1, "dishId", dishC01)))), "$.servingMenu.id");
    }

    private ResultActions create(LocalDate weekStart) throws Exception {
        return send(supplier, post("/api/supplier/contracts/{c}/weekly-menus", contractId), Map.of("weekStart", weekStart.toString()));
    }

    private long week() throws Exception {
        return id(create(monday).andExpect(status().isCreated()), "$.weeklyMenu.id");
    }

    private long cell(long week, LocalDate date, long item) {
        return jdbc.queryForObject("select mc.id from menu_cell mc join shift_day sd on sd.id = mc.shift_day_id "
                + "where sd.weekly_menu_id = ? and sd.service_date = ? and mc.dish_structure_item_id = ?",
                Long.class, week, date, item);
    }

    private ResultActions fill(long week, long cell, Long dish) throws Exception {
        Map<String, Object> b = new HashMap<>();
        b.put("dishId", dish);
        return send(supplier, put("/api/supplier/weekly-menus/{w}/cells/{c}", week, cell), b);
    }

    private void fillAll(long week) throws Exception {
        for (Map<String, Object> r : jdbc.queryForList("select mc.id, mc.dish_structure_item_id as item from menu_cell mc "
                + "join shift_day sd on sd.id = mc.shift_day_id where sd.weekly_menu_id = ? and mc.dish_id is null", week)) {
            long item = ((Number) r.get("item")).longValue();
            fill(week, ((Number) r.get("id")).longValue(), item == itemSoup1 ? dishC01 : dishM01).andExpect(status().isOk());
        }
    }

    /** Tua đồng hồ tới sau giờ mở đặt món của ngày (14:00 ngày hôm trước). */
    private void passOpening(LocalDate date) {
        var open = date.minusDays(1).atTime(14, 1).atZone(SchedulingConfig.ZONE).toInstant();
        clock.advance(Duration.between(clock.instant(), open));
    }

    private long pending(LocalDate proposed) {
        return id("insert into price_list_version (version_no, proposed_effective_date, status, partnership_id, created_at, "
                + "sent_at) values (3, ?, 'PENDING', ?, now(), now())", proposed, partnershipId);
    }

    // ---- khởi tạo ----

    @Test
    @DisplayName("T6-20 khởi tạo: chép ca, thực đơn phục vụ theo ngày áp dụng, món mặc định ACTIVE")
    void initialize() throws Exception {
        jdbc.update("update dish set status = 'INACTIVE' where id = ?", dishC01);   // món mặc định đã ngừng không được điền
        create(monday).andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Đã khởi tạo thực đơn tuần %d/%d.".formatted(
                        monday.get(java.time.temporal.IsoFields.WEEK_OF_WEEK_BASED_YEAR),
                        monday.get(java.time.temporal.IsoFields.WEEK_BASED_YEAR))))
                .andExpect(jsonPath("$.weeklyMenu.status").value("DRAFT"))
                .andExpect(jsonPath("$.weeklyMenu.days.length()").value(7))
                .andExpect(jsonPath("$.weeklyMenu.days[0].shifts[0].menus[0].servingMenuName").value("Suất thường"))
                .andExpect(jsonPath("$.weeklyMenu.days[0].shifts[0].menus[0].portions[0].groups[0].cells.length()").value(2))
                .andExpect(jsonPath("$.weeklyMenu.days[0].shifts[0].menus[0].portions[0].groups[0].cells[0].dishId").value(dishM01))
                .andExpect(jsonPath("$.weeklyMenu.days[0].shifts[0].menus[0].portions[0].groups[1].cells[0].dishId").isEmpty())
                .andExpect(jsonPath("$.weeklyMenu.days[3].shifts").isEmpty())
                .andExpect(jsonPath("$.weeklyMenu.emptyCount").value(6))
                .andExpect(jsonPath("$.skipped").isEmpty());
        assertThat(jdbc.queryForObject("select count(*) from shift_day", Integer.class)).isEqualTo(3);
        as(supplier, get("/api/supplier/contracts/{c}/weekly-menus", contractId))
                .andExpect(jsonPath("$[0].emptyCount").value(6));
        as(supplier, get("/api/supplier/weekly-menus/contracts")).andExpect(jsonPath("$[0].id").value(contractId));
    }

    @Test
    @DisplayName("T6-21 T6-22 tuần một phần và hoàn toàn ngoài thời hạn hợp đồng")
    void contractTerm() throws Exception {
        jdbc.update("update contract set end_date = ? where id = ?", monday.plusDays(1), contractId);
        create(monday).andExpect(status().isCreated());
        assertThat(jdbc.queryForObject("select count(*) from shift_day", Integer.class)).isEqualTo(2);
        create(monday.plusWeeks(1)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Tuần này nằm ngoài thời hạn của hợp đồng đã xác nhận."));
    }

    @Test
    @DisplayName("T6-23 chưa có ca hoặc thực đơn phục vụ")
    void noSetup() throws Exception {
        as(supplier, org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete(
                "/api/supplier/serving-menus/{id}", menu)).andExpect(status().isNoContent());
        create(monday).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Chưa có khung thực đơn. Vui lòng thiết lập ca và thực đơn phục vụ trước."));
    }

    @Test
    @DisplayName("T6-24 ngày dùng phiên bản không có gói của thực đơn phục vụ thì bỏ qua")
    void skippedPackage() throws Exception {
        send(supplier, post("/api/supplier/shifts/{s}/serving-menus", shift), Map.of("packageCode", "P02",
                "name", "Suất đặc biệt", "weekdays", List.of("MON"), "defaults", List.of())).andExpect(status().isCreated());
        create(monday).andExpect(status().isCreated())
                .andExpect(jsonPath("$.skipped.length()").value(1))
                .andExpect(jsonPath("$.skipped[0].servingMenuName").value("Suất đặc biệt"))
                .andExpect(jsonPath("$.skipped[0].date").value(monday.toString()))
                .andExpect(jsonPath("$.weeklyMenu.days[0].shifts[0].menus.length()").value(1));
    }

    @Test
    @DisplayName("T6-25 T6-26 tuần đã khởi tạo; ngày bắt đầu không phải Thứ Hai")
    void duplicateAndNotMonday() throws Exception {
        long week = week();
        create(monday).andExpect(status().isConflict()).andExpect(jsonPath("$.weeklyMenuId").value(week));
        create(monday.plusDays(1)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Ngày bắt đầu tuần phải là Thứ Hai."));
    }

    // ---- điền món, công bố ----

    @Test
    @DisplayName("T6-27 T6-28 T6-41 điền món đúng nhóm; khác nhóm, ngừng, của nhà cung cấp khác; cảnh báo trùng món")
    void fillCells() throws Exception {
        long week = week();
        long main2 = cell(week, monday, itemMain2);
        fill(week, main2, dishC01).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Món không thuộc nhóm món của dòng hoặc đã ngừng sử dụng."));
        fill(week, main2, dishM02).andExpect(status().isBadRequest());
        long foreign = id("insert into dish (code, name, status, supplier_id) values ('X01', 'Món lạ', 'ACTIVE', "
                + "(select id from supplier where id <> ? limit 1))", supplierId);
        jdbc.update("insert into dish_dish_category (dish_id, dish_category_id) values (?, ?)", foreign, catMain);
        fill(week, main2, foreign).andExpect(status().isBadRequest());
        fill(week, main2, dishM01).andExpect(status().isOk())
                .andExpect(jsonPath("$.cell.dishName").value("Gà kho gừng"))
                .andExpect(jsonPath("$.emptyCount").value(2))
                .andExpect(jsonPath("$.warning").value("Nhóm Món mặn của Suất thường ngày " + VN.format(monday)
                        + " có hai dòng cùng món Gà kho gừng; nhân viên sẽ phải chọn giữa hai món giống nhau."));
        fill(week, cell(week, monday, itemSoup1), dishC01).andExpect(jsonPath("$.warning").isEmpty());
    }

    @Test
    @DisplayName("T6-29 T6-30 công bố còn ô trống; công bố đủ ô, email doanh nghiệp")
    void publish() throws Exception {
        long week = week();
        as(supplier, post("/api/supplier/weekly-menus/{w}/publish", week)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Còn 3 ô chưa có món."))
                .andExpect(jsonPath("$.missing.length()").value(3))
                .andExpect(jsonPath("$.missing[0].servingMenuName").value("Suất thường"));
        fillAll(week);
        as(supplier, post("/api/supplier/weekly-menus/{w}/publish", week)).andExpect(status().isOk())
                .andExpect(jsonPath("$.weeklyMenu.status").value("PUBLISHED"));
        assertThat(jdbc.queryForObject("select count(*) from notification_outbox where event_type = 'WEEKLY_MENU_PUBLISHED'",
                Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select subject from notification_outbox where event_type = 'WEEKLY_MENU_PUBLISHED'",
                String.class)).isEqualTo("Thực đơn tuần %d của Phúc Lộc đã được công bố.".formatted(
                        monday.get(java.time.temporal.IsoFields.WEEK_OF_WEEK_BASED_YEAR)));
        as(supplier, post("/api/supplier/weekly-menus/{w}/publish", week)).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("T6-31 T6-32 sau công bố đổi món ghi lịch sử; ngày đã tới giờ mở không đổi được")
    void changeAfterPublish() throws Exception {
        long week = week();
        fillAll(week);
        as(supplier, post("/api/supplier/weekly-menus/{w}/publish", week)).andExpect(status().isOk());
        long tuesdayMain2 = cell(week, monday.plusDays(1), itemMain2);
        long other = dish("M03", "Thịt kho trứng", "ACTIVE", catMain);
        fill(week, tuesdayMain2, other).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select count(*) from menu_cell_history where new_dish_id = ?", Integer.class, other))
                .isEqualTo(1);
        passOpening(monday);
        fill(week, cell(week, monday, itemMain2), other).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ca đã mở đặt món nên không đổi được món của ngày này."));
        fill(week, tuesdayMain2, dishM01).andExpect(status().isOk());
    }

    @Test
    @DisplayName("T6-33 cập nhật cấu hình mới nhất: thêm ngày, bớt ngày, đổi giờ; giữ món dòng còn lại")
    void syncLatestSetup() throws Exception {
        long week = week();
        long mondayMain2 = cell(week, monday, itemMain2);
        fill(week, mondayMain2, dishM01).andExpect(status().isOk());
        send(supplier, put("/api/supplier/serving-menus/{id}", menu), Map.of("packageCode", "P01", "name", "Suất thường",
                "weekdays", List.of("MON", "TUE", "THU"), "defaults", List.of(Map.of("structureItemId", itemMain1, "dishId", dishM01))))
                .andExpect(status().isOk());
        Map<String, Object> times = new HashMap<>(lunchTimes());
        times.put("deliveryTime", "11:30");
        send(supplier, put("/api/supplier/shifts/{s}", shift), times).andExpect(status().isOk());
        as(supplier, get("/api/supplier/weekly-menus/{w}/sync-preview", week)).andExpect(status().isOk())
                .andExpect(jsonPath("$.added[0].date").value(monday.plusDays(3).toString()))
                .andExpect(jsonPath("$.removed[0].date").value(monday.plusDays(2).toString()))
                .andExpect(jsonPath("$.timeChanged.length()").value(3))
                .andExpect(jsonPath("$.lostCells").value(2))
                .andExpect(jsonPath("$.unchanged").value(false));
        as(supplier, post("/api/supplier/weekly-menus/{w}/sync", week)).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã cập nhật cấu hình mới nhất; 2 ô mới cần điền."))
                .andExpect(jsonPath("$.weeklyMenu.days[2].shifts").isEmpty())
                .andExpect(jsonPath("$.weeklyMenu.days[3].shifts.length()").value(1));
        assertThat(jdbc.queryForObject("select dish_id from menu_cell where id = ?", Long.class, mondayMain2)).isEqualTo(dishM01);
        as(supplier, get("/api/supplier/weekly-menus/{w}/sync-preview", week)).andExpect(jsonPath("$.unchanged").value(true));
    }

    @Test
    @DisplayName("T6-33 cập nhật cấu hình không đổi ngày đã tới giờ mở")
    void syncSkipsOpenedDays() throws Exception {
        long week = week();
        Map<String, Object> times = new HashMap<>(lunchTimes());
        times.put("deliveryTime", "11:30");
        send(supplier, put("/api/supplier/shifts/{s}", shift), times).andExpect(status().isOk());
        passOpening(monday);
        as(supplier, get("/api/supplier/weekly-menus/{w}/sync-preview", week)).andExpect(jsonPath("$.timeChanged.length()").value(2));
    }

    // ---- nối bảng giá ----

    @Test
    @DisplayName("T6-35 gửi phiên bản bỏ gói đang gắn với thực đơn phục vụ thì cảnh báo")
    void droppedPackageWarning() throws Exception {
        jdbc.update("update price_list_version set status = 'CANCELLED' where id = ?", v2);
        long draft = id("insert into price_list_version (proposed_effective_date, status, partnership_id, created_at, "
                + "adjustment_reason) values (?, 'DRAFT', ?, now(), 'Đổi gói')", today().plusDays(10), partnershipId);
        copy(draft, "P02", "Suất đặc biệt", 45000, itemMain1);
        send(supplier, post("/api/supplier/price-lists/{id}/send", draft), Map.of("confirmDroppedPackages", false))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.startsWith(
                        "Gói P01 đang gắn với thực đơn phục vụ Suất thường.")));
    }

    @Test
    @DisplayName("T6-36 xác nhận phiên bản đổi cơ cấu lùi ngày hiệu lực qua ngày ca đã mở")
    void effectiveDateAfterOpenedShift() throws Exception {
        long week = week();
        fillAll(week);
        as(supplier, post("/api/supplier/weekly-menus/{w}/publish", week)).andExpect(status().isOk());
        passOpening(monday);
        long v3 = pending(monday);
        copy(v3, "P01", "Suất thường", 36000, itemMain1);
        as(company, post("/api/company/price-lists/{id}/confirm", v3)).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Bảng giá phiên bản 3 có hiệu lực từ " + VN.format(monday.plusDays(1)) + "."));
    }

    @Test
    @DisplayName("T6-37 xác nhận phiên bản đổi cơ cấu cập nhật ô các ngày chưa mở, email nhà cung cấp")
    void restructureOnConfirm() throws Exception {
        long week = week();
        long mondayMain1 = cell(week, monday, itemMain1);
        long itemMain3 = item(catMain, "Món mặn 3");
        long v3 = pending(monday.plusDays(1));
        copy(v3, "P01", "Suất thường", 36000, itemMain1, itemMain3);
        as(company, post("/api/company/price-lists/{id}/confirm", v3)).andExpect(status().isOk());
        // Thứ Hai vẫn theo phiên bản 1; Thứ Ba, Thứ Tư theo phiên bản 3: Món mặn 2 mất, Món mặn 3 thêm ô trống
        assertThat(jdbc.queryForObject("select count(*) from menu_cell where dish_structure_item_id = ?", Integer.class, itemMain2))
                .isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from menu_cell where dish_structure_item_id = ? and dish_id is null",
                Integer.class, itemMain3)).isEqualTo(2);
        assertThat(jdbc.queryForObject("select dish_id from menu_cell where id = ?", Long.class, mondayMain1)).isEqualTo(dishM01);
        assertThat(jdbc.queryForObject("select count(*) from menu_cell mc join shift_day sd on sd.id = mc.shift_day_id "
                + "where sd.service_date = ? and mc.dish_structure_item_id = ? and mc.dish_id = ?", Integer.class,
                monday.plusDays(1), itemMain1, dishM01)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select subject from notification_outbox where event_type = 'WEEKLY_MENU_RESTRUCTURED'",
                String.class)).isEqualTo("Bảng giá phiên bản 3 đổi cơ cấu: 2 ô thực đơn tuần cần điền");
    }

    // ---- phân quyền, tách dữ liệu ----

    @Test
    @DisplayName("T6-38 T6-39 T6-40 không đăng nhập 401, sai vai trò 403, nhà cung cấp khác 404")
    void accessControl() throws Exception {
        long week = week();
        long c = cell(week, monday, itemMain2);
        mvc.perform(get("/api/supplier/weekly-menus/{w}", week)).andExpect(status().isUnauthorized());
        as(company, get("/api/supplier/weekly-menus/{w}", week)).andExpect(status().isForbidden());
        as(company, get("/api/supplier/weekly-menus/contracts")).andExpect(status().isForbidden());
        as(otherSupplier, get("/api/supplier/weekly-menus/contracts")).andExpect(jsonPath("$").isEmpty());
        as(otherSupplier, get("/api/supplier/contracts/{c}/weekly-menus", contractId)).andExpect(status().isNotFound());
        send(otherSupplier, post("/api/supplier/contracts/{c}/weekly-menus", contractId), Map.of("weekStart", monday.plusWeeks(1).toString()))
                .andExpect(status().isNotFound());
        as(otherSupplier, get("/api/supplier/weekly-menus/{w}", week)).andExpect(status().isNotFound());
        send(otherSupplier, put("/api/supplier/weekly-menus/{w}/cells/{c}", week, c), Map.of("dishId", dishM01))
                .andExpect(status().isNotFound());
        as(otherSupplier, post("/api/supplier/weekly-menus/{w}/publish", week)).andExpect(status().isNotFound());
        as(otherSupplier, get("/api/supplier/weekly-menus/{w}/sync-preview", week)).andExpect(status().isNotFound());
        as(otherSupplier, post("/api/supplier/weekly-menus/{w}/sync", week)).andExpect(status().isNotFound());
    }
}
