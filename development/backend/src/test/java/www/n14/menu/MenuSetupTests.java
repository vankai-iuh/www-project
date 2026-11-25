package www.n14.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** UC-26 Thiết lập ca ăn, UC-27 Thiết lập thực đơn phục vụ (thiết kế đợt 6 mục 9.1, 9.2, 9.5). */
class MenuSetupTests extends MenuFixture {

    static final String NOT_OPEN =
            "Hợp đồng chưa được doanh nghiệp xác nhận hoặc đã kết thúc nên không thiết lập được khung thực đơn.";
    static final String DISH_INVALID = "Món không thuộc nhóm món của dòng hoặc đã ngừng sử dụng.";

    private Map<String, Object> times(Object open, int openOffset, String close, int closeOffset, String delivery) {
        Map<String, Object> b = new HashMap<>(lunchTimes());
        b.put("openTime", open);
        b.put("openDayOffset", openOffset);
        b.put("closeTime", close);
        b.put("closeDayOffset", closeOffset);
        b.put("deliveryTime", delivery);
        return b;
    }

    private Map<String, Object> menu(String code, String name, List<String> days, List<Map<String, Object>> defaults) {
        Map<String, Object> b = new HashMap<>();
        b.put("packageCode", code);
        b.put("name", name);
        b.put("weekdays", days);
        b.put("defaults", defaults);
        return b;
    }

    private long servingMenu(long shift) throws Exception {
        return id(send(supplier, post("/api/supplier/shifts/{s}/serving-menus", shift),
                menu("P01", "Suất thường", List.of("MON", "TUE"),
                        List.of(Map.of("structureItemId", itemMain1, "dishId", dishM01)))), "$.servingMenu.id");
    }

    // ---- UC-26 ----

    @Test
    @DisplayName("T6-01 thêm ca Trưa với giờ mẫu, hợp đồng ACTIVE")
    void addLunchShift() throws Exception {
        as(supplier, get("/api/supplier/contracts/{c}/setup", contractId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.editable").value(true))
                .andExpect(jsonPath("$.scopes[0].weekdays.length()").value(6))
                .andExpect(jsonPath("$.mealTypeOptions[0].defaultOpenTime").value("14:00:00"))
                .andExpect(jsonPath("$.shifts").isEmpty());
        send(supplier, post("/api/supplier/contracts/{c}/shifts", contractId), lunchTimes())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Đã lưu ca Trưa. Ca chưa có thực đơn phục vụ nên chưa mở đặt món."))
                .andExpect(jsonPath("$.shift.openDayOffset").value(-1))
                .andExpect(jsonPath("$.shift.deliveryTime").value("11:15:00"));
        as(supplier, get("/api/supplier/contracts/{c}/setup", contractId))
                .andExpect(jsonPath("$.mealTypeOptions").isEmpty()).andExpect(jsonPath("$.shifts.length()").value(1));
    }

    @Test
    @DisplayName("T6-02 chỉ hợp đồng CONFIRMED, ACTIVE, TERMINATING thiết lập được khung")
    void onlyConfirmedContracts() throws Exception {
        for (String s : List.of("CONFIRMED", "TERMINATING")) {
            jdbc.update("update contract set status = ? where id = ?", s, contractId);
            jdbc.update("delete from meal_shift");
            send(supplier, post("/api/supplier/contracts/{c}/shifts", contractId), lunchTimes())
                    .andExpect(status().isCreated());
        }
        long shift = jdbc.queryForObject("select id from meal_shift", Long.class);
        for (String s : List.of("DRAFT", "SENT", "EXPIRED")) {
            jdbc.update("update contract set status = ? where id = ?", s, contractId);
            send(supplier, post("/api/supplier/contracts/{c}/shifts", contractId), lunchTimes())
                    .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(NOT_OPEN));
            send(supplier, put("/api/supplier/shifts/{s}", shift), lunchTimes()).andExpect(status().isConflict());
            as(supplier, delete("/api/supplier/shifts/{s}", shift)).andExpect(status().isConflict());
            send(supplier, post("/api/supplier/shifts/{s}/serving-menus", shift),
                    menu("P01", "Suất thường", List.of("MON"), List.of())).andExpect(status().isConflict());
            as(supplier, get("/api/supplier/contracts/{c}/setup", contractId)).andExpect(jsonPath("$.editable").value(false));
        }
    }

    @Test
    @DisplayName("T6-03 loại bữa ngoài phạm vi hợp đồng")
    void mealTypeOutOfScope() throws Exception {
        Map<String, Object> b = new HashMap<>(lunchTimes());
        b.put("mealTypeId", dinner);
        send(supplier, post("/api/supplier/contracts/{c}/shifts", contractId), b).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Loại bữa không có trong phạm vi hợp đồng."))
                .andExpect(jsonPath("$.errors.mealTypeId").exists());
    }

    @Test
    @DisplayName("T6-04 loại bữa đã có ca")
    void duplicateShift() throws Exception {
        lunchShift();
        send(supplier, post("/api/supplier/contracts/{c}/shifts", contractId), lunchTimes())
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value("Hợp đồng đã có ca cho loại bữa này."));
    }

    @Test
    @DisplayName("T6-05 mốc giờ sai thứ tự")
    void timeOrder() throws Exception {
        String msg = "Giờ mở đặt món phải trước giờ đóng, và giờ đóng phải trước giờ giao.";
        send(supplier, post("/api/supplier/contracts/{c}/shifts", contractId), times("10:00", 0, "09:00", 0, "11:15"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(msg));
        send(supplier, post("/api/supplier/contracts/{c}/shifts", contractId), times("14:00", -1, "11:30", 0, "11:15"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(msg));
        // mở 20:00 hôm trước, đóng 08:00 ngày phục vụ: đúng thứ tự dù giờ mở lớn hơn
        send(supplier, post("/api/supplier/contracts/{c}/shifts", contractId), times("20:00", -1, "08:00", 0, "11:15"))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("T6-06 ngày tương đối khác -1 và 0")
    void dayOffsetRange() throws Exception {
        send(supplier, post("/api/supplier/contracts/{c}/shifts", contractId), times("14:00", -2, "09:00", 0, "11:15"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value("Giờ giao phải nằm trong ngày "
                        + "phục vụ; giờ mở và giờ đóng đặt món phải từ 00:00 ngày hôm trước tới trước giờ giao."));
        send(supplier, post("/api/supplier/contracts/{c}/shifts", contractId), times(null, -1, "09:00", 0, "11:15"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.openTime").value("Vui lòng nhập giờ mở đặt món."));
    }

    @Test
    @DisplayName("T6-07 sửa giờ ca, ngày của ca đã khởi tạo giữ giờ cũ")
    void editShiftTimes() throws Exception {
        long shift = lunchShift();
        long weekly = id("insert into weekly_menu (week_start_date, status, contract_id, created_at) values (?, 'DRAFT', ?, now())",
                today(), contractId);
        jdbc.update("insert into shift_day (service_date, weekly_menu_id, meal_shift_id, open_at, close_at, delivery_at) "
                + "values (?, ?, ?, now(), now(), now())", today(), weekly, shift);
        var before = jdbc.queryForObject("select open_at from shift_day", java.time.OffsetDateTime.class);
        send(supplier, put("/api/supplier/shifts/{s}", shift), times("15:00", -1, "09:30", 0, "11:30"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.shift.openTime").value("15:00:00"))
                .andExpect(jsonPath("$.message").value("Đã lưu ca Trưa. Ca chưa có thực đơn phục vụ nên chưa mở đặt món."));
        assertThat(jdbc.queryForObject("select open_at from shift_day", java.time.OffsetDateTime.class)).isEqualTo(before);
    }

    @Test
    @DisplayName("T6-08 xóa ca chưa dùng cùng thực đơn phục vụ")
    void deleteUnusedShift() throws Exception {
        long shift = lunchShift();
        servingMenu(shift);
        as(supplier, delete("/api/supplier/shifts/{s}", shift)).andExpect(status().isNoContent());
        assertThat(jdbc.queryForObject("select count(*) from serving_menu", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from default_dish", Integer.class)).isZero();
    }

    @Test
    @DisplayName("T6-09 xóa ca đã có trong thực đơn tuần")
    void deleteUsedShift() throws Exception {
        long shift = lunchShift();
        long weekly = id("insert into weekly_menu (week_start_date, status, contract_id, created_at) values (?, 'DRAFT', ?, now())",
                today(), contractId);
        jdbc.update("insert into shift_day (service_date, weekly_menu_id, meal_shift_id, open_at, close_at, delivery_at) "
                + "values (?, ?, ?, now(), now(), now())", today(), weekly, shift);
        as(supplier, delete("/api/supplier/shifts/{s}", shift)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ca đã được dùng trong thực đơn tuần nên không xóa được."));
    }

    // ---- UC-27 ----

    @Test
    @DisplayName("T6-11 danh sách gói: giá hiện hành, gói chưa tới ngày hiệu lực, ẩn gói đã gắn")
    void packageOptions() throws Exception {
        long shift = lunchShift();
        as(supplier, get("/api/supplier/shifts/{s}/package-options", shift)).andExpect(status().isOk())
                .andExpect(jsonPath("$.shift.allowedWeekdays.length()").value(6))
                .andExpect(jsonPath("$.packages.length()").value(2))
                .andExpect(jsonPath("$.packages[0].code").value("P01"))
                .andExpect(jsonPath("$.packages[0].currentPrice").value(35000))
                .andExpect(jsonPath("$.packages[0].effectiveFrom").isEmpty())
                .andExpect(jsonPath("$.packages[0].portions[0].groups[0].items.length()").value(2))
                .andExpect(jsonPath("$.packages[0].portions[0].groups[0].items[0].dishOptions.length()").value(1))
                .andExpect(jsonPath("$.packages[1].code").value("P02"))
                .andExpect(jsonPath("$.packages[1].currentPrice").value(45000))
                .andExpect(jsonPath("$.packages[1].effectiveFrom").value(today().plusDays(30).toString()));
        servingMenu(shift);
        as(supplier, get("/api/supplier/shifts/{s}/package-options", shift))
                .andExpect(jsonPath("$.packages.length()").value(1)).andExpect(jsonPath("$.packages[0].code").value("P02"));
    }

    @Test
    @DisplayName("T6-12 mọi gói đã gắn trong ca thì danh sách rỗng")
    void allPackagesUsed() throws Exception {
        long shift = lunchShift();
        servingMenu(shift);
        send(supplier, post("/api/supplier/shifts/{s}/serving-menus", shift),
                menu("P02", "Suất đặc biệt", List.of("MON"), List.of())).andExpect(status().isCreated());
        as(supplier, get("/api/supplier/shifts/{s}/package-options", shift)).andExpect(jsonPath("$.packages").isEmpty());
    }

    @Test
    @DisplayName("T6-13 thêm thực đơn phục vụ có món mặc định, ngày phục vụ của ca cập nhật")
    void addServingMenu() throws Exception {
        long shift = lunchShift();
        send(supplier, post("/api/supplier/shifts/{s}/serving-menus", shift),
                menu("P01", "Suất thường", List.of("TUE", "MON"),
                        List.of(Map.of("structureItemId", itemMain1, "dishId", dishM01),
                                Map.of("structureItemId", itemSoup1, "dishId", dishC01))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Đã lưu thực đơn phục vụ Suất thường."))
                .andExpect(jsonPath("$.servingMenu.weekdays[0]").value("MON"))
                .andExpect(jsonPath("$.servingMenu.portions[0].groups[0].items[0].defaultDishId").value(dishM01))
                .andExpect(jsonPath("$.servingMenu.portions[0].groups[0].items[1].defaultDishId").isEmpty())
                .andExpect(jsonPath("$.servingMenu.portions[0].groups[1].items[0].defaultDishId").value(dishC01));
        as(supplier, get("/api/supplier/contracts/{c}/setup", contractId))
                .andExpect(jsonPath("$.shifts[0].servingWeekdays.length()").value(2))
                .andExpect(jsonPath("$.shifts[0].servingMenus[0].defaultCount").value(2))
                .andExpect(jsonPath("$.shifts[0].servingMenus[0].itemCount").value(3))
                .andExpect(jsonPath("$.shifts[0].servingMenus[0].currentPrice").value(35000));
        send(supplier, put("/api/supplier/shifts/{s}", shift), lunchTimes())
                .andExpect(jsonPath("$.message").value("Đã lưu ca Trưa."));
    }

    @Test
    @DisplayName("T6-14 không chọn ngày áp dụng")
    void noWeekday() throws Exception {
        long shift = lunchShift();
        send(supplier, post("/api/supplier/shifts/{s}/serving-menus", shift), menu("P01", "Suất thường", List.of(), List.of()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Vui lòng chọn ít nhất một ngày áp dụng."));
        send(supplier, post("/api/supplier/shifts/{s}/serving-menus", shift), menu("P01", " ", List.of("MON"), List.of()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    @DisplayName("T6-15 ngày áp dụng ngoài phạm vi loại bữa")
    void weekdayOutOfScope() throws Exception {
        long shift = lunchShift();
        for (String day : List.of("SUN", "XYZ")) {
            send(supplier, post("/api/supplier/shifts/{s}/serving-menus", shift),
                    menu("P01", "Suất thường", List.of("MON", day), List.of())).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail").value("Ngày áp dụng phải nằm trong ngày phục vụ của hợp đồng."));
        }
    }

    @Test
    @DisplayName("T6-16 gói không có trong bảng giá đã xác nhận")
    void packageNotInPriceList() throws Exception {
        long shift = lunchShift();
        long draft = version(3, null, "DRAFT");
        copy(draft, "P03", "Suất nháp", 30000, itemMain1);
        for (String code : List.of("P03", "P99")) {
            send(supplier, post("/api/supplier/shifts/{s}/serving-menus", shift), menu(code, "Suất", List.of("MON"), List.of()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail").value("Gói không có trong bảng giá đã xác nhận của hợp đồng."));
        }
    }

    @Test
    @DisplayName("T6-17 gói đã gắn trong ca")
    void packageAlreadyInShift() throws Exception {
        long shift = lunchShift();
        servingMenu(shift);
        send(supplier, post("/api/supplier/shifts/{s}/serving-menus", shift), menu("P01", "Suất 2", List.of("MON"), List.of()))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value("Gói này đã có thực đơn phục vụ trong ca."));
    }

    @Test
    @DisplayName("T6-18 T6-41 món mặc định ngừng, khác nhóm, của nhà cung cấp khác, cơ cấu món không có trong gói")
    void invalidDefaultDish() throws Exception {
        long shift = lunchShift();
        long otherSupplierDish = id("insert into dish (code, name, status, supplier_id) "
                + "values ('X01', 'Món lạ', 'ACTIVE', (select id from supplier where id <> ? limit 1))", supplierId);
        long outside = item(catMain, "Món mặn 9");
        List<Map<String, Object>> bad = List.of(
                Map.of("structureItemId", itemMain1, "dishId", dishM02),
                Map.of("structureItemId", itemMain1, "dishId", dishC01),
                Map.of("structureItemId", itemMain1, "dishId", otherSupplierDish),
                Map.of("structureItemId", outside, "dishId", dishM01));
        for (Map<String, Object> d : bad) {
            send(supplier, post("/api/supplier/shifts/{s}/serving-menus", shift),
                    menu("P01", "Suất thường", List.of("MON"), List.of(d)))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(DISH_INVALID));
        }
    }

    @Test
    @DisplayName("T6-19 sửa tên, ngày, món mặc định; xóa mềm")
    void editAndDeleteServingMenu() throws Exception {
        long shift = lunchShift();
        long sm = servingMenu(shift);
        send(supplier, put("/api/supplier/serving-menus/{id}", sm), menu("P01", "Suất văn phòng", List.of("WED"),
                List.of(Map.of("structureItemId", itemMain2, "dishId", dishM01))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.servingMenu.name").value("Suất văn phòng"))
                .andExpect(jsonPath("$.servingMenu.portions[0].groups[0].items[0].defaultDishId").isEmpty())
                .andExpect(jsonPath("$.servingMenu.portions[0].groups[0].items[1].defaultDishId").value(dishM01));
        send(supplier, put("/api/supplier/serving-menus/{id}", sm), menu("P02", "Suất", List.of("WED"), List.of()))
                .andExpect(status().isBadRequest());
        as(supplier, delete("/api/supplier/serving-menus/{id}", sm)).andExpect(status().isNoContent());
        assertThat(jdbc.queryForObject("select deleted_at is not null from serving_menu where id = ?", Boolean.class, sm)).isTrue();
        as(supplier, get("/api/supplier/serving-menus/{id}", sm)).andExpect(status().isNotFound());
        as(supplier, get("/api/supplier/contracts/{c}/setup", contractId)).andExpect(jsonPath("$.shifts[0].servingMenus").isEmpty());
        // gói đã xóa mềm được gắn lại
        servingMenu(shift);
    }

    // ---- phân quyền, tách dữ liệu ----

    @Test
    @DisplayName("T6-38 T6-39 T6-40 không đăng nhập 401, sai vai trò 403, nhà cung cấp khác 404")
    void accessControl() throws Exception {
        long shift = lunchShift();
        long sm = servingMenu(shift);
        mvc.perform(get("/api/supplier/contracts/{c}/setup", contractId)).andExpect(status().isUnauthorized());
        as(company, get("/api/supplier/contracts/{c}/setup", contractId)).andExpect(status().isForbidden());
        as(company, get("/api/supplier/serving-menus/{id}", sm)).andExpect(status().isForbidden());
        as(otherSupplier, get("/api/supplier/contracts/{c}/setup", contractId)).andExpect(status().isNotFound());
        send(otherSupplier, post("/api/supplier/contracts/{c}/shifts", contractId), lunchTimes()).andExpect(status().isNotFound());
        send(otherSupplier, put("/api/supplier/shifts/{s}", shift), lunchTimes()).andExpect(status().isNotFound());
        as(otherSupplier, delete("/api/supplier/shifts/{s}", shift)).andExpect(status().isNotFound());
        as(otherSupplier, get("/api/supplier/shifts/{s}/package-options", shift)).andExpect(status().isNotFound());
        send(otherSupplier, post("/api/supplier/shifts/{s}/serving-menus", shift), menu("P02", "X", List.of("MON"), List.of()))
                .andExpect(status().isNotFound());
        as(otherSupplier, get("/api/supplier/serving-menus/{id}", sm)).andExpect(status().isNotFound());
        send(otherSupplier, put("/api/supplier/serving-menus/{id}", sm), menu("P01", "X", List.of("MON"), List.of()))
                .andExpect(status().isNotFound());
        as(otherSupplier, delete("/api/supplier/serving-menus/{id}", sm)).andExpect(status().isNotFound());
    }
}
