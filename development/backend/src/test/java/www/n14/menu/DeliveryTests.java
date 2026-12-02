package www.n14.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Đợt 7 lượt 7c: UC-37 Giao hàng, UC-38 Xác nhận nhận hàng, nhắc đơn tồn (ma trận mục 9.4, 9.5). Đơn Trưa Thứ Hai có
 * hai suất P01 (35.000đ) và một suất P02 (45.000đ), giờ giao dự kiến 11:15.
 */
class DeliveryTests extends OrderFixture {

    private static final String STATE = "Trạng thái đã thay đổi, vui lòng tải lại.";
    private static final String DELIVERED_QTY = "Số giao không được lớn hơn số suất của đơn; giao thiếu thì ghi lý do.";

    long order, lineP01, lineP02;
    String date;

    @BeforeEach
    void closedOrder() throws Exception {
        openFor(monday);
        book(employee, monday, dishM03).andExpect(status().isCreated());
        book(bearer(employeeAccount("hoa@anphat.vn", "NV003")), monday, dishM01).andExpect(status().isCreated());
        send(company, post("/api/employee/bookings"), booking(day(monday, lunchShift), menuP02, "Phần mặn"))
                .andExpect(status().isCreated());
        at(monday.atTime(9, 0));
        jobs.closeShifts();
        order = jdbc.queryForObject("select id from meal_order", Long.class);
        lineP01 = line("P01");
        lineP02 = line("P02");
        date = DateTimeFormatter.ofPattern("dd/MM").format(monday);
        jdbc.update("delete from notification_outbox");
    }

    private long line(String pkg) {
        return jdbc.queryForObject("select id from order_line where meal_order_id = ? and line_type = 'PORTION' "
                + "and package_code = ?", Long.class, order, pkg);
    }

    private ResultActions supplierPost(String action, Object body) throws Exception {
        return send(supplier, post("/api/supplier/orders/{id}/" + action, order), body);
    }

    private ResultActions deliver(int p01, int p02, String note) throws Exception {
        return supplierPost("deliver", Map.of("lines", List.of(Map.of("lineId", lineP01, "deliveredQty", p01),
                Map.of("lineId", lineP02, "deliveredQty", p02)), "note", note));
    }

    private ResultActions receive(int p01, int p02, String note) throws Exception {
        return send(company, post("/api/company/orders/{id}/receive", order), Map.of("lines",
                List.of(Map.of("lineId", lineP01, "acceptedQty", p01), Map.of("lineId", lineP02, "acceptedQty", p02)),
                "note", note));
    }

    private Map<String, Object> row() {
        return jdbc.queryForMap("select * from meal_order where id = ?", order);
    }

    private List<String> mails(String event) {
        return jdbc.queryForList("select subject from notification_outbox where event_type = ? order by id", String.class, event);
    }

    private void dispatched() throws Exception {
        at(monday.atTime(10, 30));
        supplierPost("dispatch", Map.of()).andExpect(status().isOk());
    }

    private void delivered() throws Exception {
        dispatched();
        at(monday.atTime(11, 12));
        deliver(2, 1, "").andExpect(status().isOk());
    }

    @Test
    @DisplayName("T7-50 danh sách hôm nay của nhà cung cấp và doanh nghiệp; đơn ngày trước chưa hoàn thành ở khung riêng")
    void lists() throws Exception {
        as(supplier, get("/api/supplier/orders")).andExpect(status().isOk())
                .andExpect(jsonPath("$.orders[0].id").value(order))
                .andExpect(jsonPath("$.orders[0].mealTypeName").value("Trưa"))
                .andExpect(jsonPath("$.orders[0].companyName").value("Công ty An Phát"))
                .andExpect(jsonPath("$.orders[0].totalPortions").value(3))
                .andExpect(jsonPath("$.orders[0].status").value("CLOSED"))
                .andExpect(jsonPath("$.overdue.length()").value(0));
        as(company, get("/api/company/orders")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderCode").value(row().get("order_code")))
                .andExpect(jsonPath("$[0].supplierName").value("Phúc Lộc"));
        at(monday.plusDays(1).atTime(7, 0));
        as(supplier, get("/api/supplier/orders")).andExpect(jsonPath("$.orders.length()").value(0))
                .andExpect(jsonPath("$.overdue[0].id").value(order));
        as(supplier, get("/api/supplier/orders").param("date", monday.toString()))
                .andExpect(jsonPath("$.orders[0].id").value(order)).andExpect(jsonPath("$.overdue.length()").value(0));
        as(company, get("/api/company/orders").param("date", monday.toString())).andExpect(jsonPath("$[0].id").value(order));
    }

    @Test
    @DisplayName("BR-38.7 danh sách nhân viên đặt trong đơn: chỉ Admin doanh nghiệp của đơn, nhà cung cấp 403, doanh nghiệp khác 404")
    void registrations() throws Exception {
        String path = "/api/company/orders/{id}/registrations";
        as(company, get(path, order)).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[?(@.employeeCode == 'NV002')].fullName").value(contains("Phạm Văn Minh")))
                .andExpect(jsonPath("$[?(@.employeeCode == 'NV002')].packageName").value(contains("Suất thường")))
                .andExpect(jsonPath("$[?(@.employeeCode == 'NV002')].packageCode").value(contains("P01")))
                .andExpect(jsonPath("$[?(@.employeeCode == 'NV002')].portionName").value(contains("Phần mặn")))
                .andExpect(jsonPath("$[?(@.employeeCode == 'NV002')].departmentName").isNotEmpty());
        as(supplier, get(path, order)).andExpect(status().isForbidden());
        String other = bearer(companyAccount("binh@khac.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        as(other, get(path, order)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("T7-51 xuất giao đơn CLOSED: DELIVERING, giờ xuất giao, email Admin doanh nghiệp")
    void dispatch() throws Exception {
        dispatched();
        assertThat(row()).containsEntry("status", "DELIVERING");
        assertThat(row().get("dispatched_at")).isNotNull();
        assertThat(mails("ORDER_DISPATCHED")).containsExactly("Đơn Trưa " + date + " đang được giao.");
    }

    @Test
    @DisplayName("T7-52 xuất giao đơn không phải CLOSED, Đã giao đơn không phải DELIVERING, hoàn thành đơn chưa giao: 409")
    void wrongState() throws Exception {
        deliver(2, 1, "").andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(STATE));
        supplierPost("complete", Map.of()).andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(STATE));
        dispatched();
        supplierPost("dispatch", Map.of()).andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(STATE));
    }

    @Test
    @DisplayName("T7-53 Đã giao với số giao mặc định: DELIVERED, giờ giao thực tế, email Admin doanh nghiệp")
    void deliverDefault() throws Exception {
        dispatched();
        at(monday.atTime(11, 12));
        supplierPost("deliver", Map.of()).andExpect(status().isOk())
                .andExpect(jsonPath("$.order.status").value("DELIVERED"))
                .andExpect(jsonPath("$.order.portions[0].deliveredQty").value(2))
                .andExpect(jsonPath("$.order.portions[1].deliveredQty").value(1))
                .andExpect(jsonPath("$.message").value("Đã ghi giao đơn " + row().get("order_code") + " lúc 11:12."));
        assertThat(row()).containsEntry("delivered_time_by_company", false);
        assertThat(mails("ORDER_DELIVERED")).containsExactly("Đơn Trưa " + date + " đã giao, vui lòng xác nhận nhận hàng.");
    }

    @Test
    @DisplayName("T7-54 số giao lớn hơn số suất, nhỏ hơn mà không có lý do: 400; có lý do thì lưu")
    void deliverQuantities() throws Exception {
        dispatched();
        deliver(3, 1, "").andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(DELIVERED_QTY));
        deliver(1, 1, "  ").andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(DELIVERED_QTY));
        deliver(-1, 1, "x").andExpect(status().isBadRequest());
        supplierPost("deliver", Map.of("lines", List.of(Map.of("lineId", 999999, "deliveredQty", 1))))
                .andExpect(status().isBadRequest());
        assertThat(row()).containsEntry("status", "DELIVERING");
        deliver(1, 1, "1 suất bị đổ").andExpect(status().isOk());
        assertThat(row()).containsEntry("status", "DELIVERED").containsEntry("delivery_note", "1 suất bị đổ");
        assertThat(jdbc.queryForObject("select delivered_qty from order_line where id = ?", Integer.class, lineP01)).isEqualTo(1);
    }

    @Test
    @DisplayName("T7-55 Đã giao khi doanh nghiệp đã xác nhận lúc DELIVERING: 409")
    void deliverAfterCompanyConfirmed() throws Exception {
        dispatched();
        receive(2, 1, "").andExpect(status().isOk());
        deliver(2, 1, "").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Doanh nghiệp đã xác nhận nhận hàng cho đơn này."));
    }

    @Test
    @DisplayName("T7-56 đánh dấu hoàn thành trước 2 giờ: 409; sau 2 giờ: COMPLETED, số nhận bằng số giao, giá trị đơn, email")
    void supplierComplete() throws Exception {
        dispatched();
        at(monday.atTime(11, 12));
        deliver(1, 1, "Thiếu 1 suất").andExpect(status().isOk());
        at(monday.atTime(13, 11));
        supplierPost("complete", Map.of()).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Chỉ được đánh dấu hoàn thành sau 13:12."));
        at(monday.atTime(13, 12));
        supplierPost("complete", Map.of()).andExpect(status().isOk())
                .andExpect(jsonPath("$.order.status").value("COMPLETED"))
                .andExpect(jsonPath("$.order.completedBy").value("SUPPLIER"))
                .andExpect(jsonPath("$.order.portions[0].acceptedQty").value(1));
        assertThat(((Number) row().get("total_amount")).intValue()).isEqualTo(35000 + 45000);
        assertThat(row()).containsEntry("completed_by_type", "SUPPLIER");
        assertThat(mails("ORDER_COMPLETED")).containsExactly("Đơn Trưa " + date + " đã được đánh dấu hoàn thành.");
    }

    @Test
    @DisplayName("T7-57 xác nhận nhận hàng đơn DELIVERED có thiếu kèm lý do: COMPLETED, giá trị đơn, người xác nhận, email")
    void receiveDelivered() throws Exception {
        delivered();
        at(monday.atTime(11, 30));
        receive(1, 1, "1 suất bị đổ vỡ").andExpect(status().isOk())
                .andExpect(jsonPath("$.order.status").value("COMPLETED"))
                .andExpect(jsonPath("$.order.confirmedByName").value("Nguyễn Thị Lan"))
                .andExpect(jsonPath("$.order.totalAmount").value(80000))
                .andExpect(jsonPath("$.order.awaitingPayment").value(false));
        assertThat(row()).containsEntry("completed_by_type", "COMPANY").containsEntry("receipt_note", "1 suất bị đổ vỡ");
        assertThat(mails("ORDER_RECEIVED")).containsExactly("Doanh nghiệp đã xác nhận nhận 2 suất của đơn Trưa " + date + ".");
    }

    @Test
    @DisplayName("T7-58 xác nhận đơn DELIVERING: giờ giao bằng thời điểm xác nhận, giờ giao do doanh nghiệp ghi, số giao bằng số suất")
    void receiveDelivering() throws Exception {
        dispatched();
        at(monday.atTime(11, 40));
        send(company, post("/api/company/orders/{id}/receive", order), Map.of()).andExpect(status().isOk())
                .andExpect(jsonPath("$.order.deliveredTimeByCompany").value(true))
                .andExpect(jsonPath("$.order.portions[0].deliveredQty").value(2))
                .andExpect(jsonPath("$.order.portions[0].acceptedQty").value(2))
                .andExpect(jsonPath("$.order.totalAmount").value(2 * 35000 + 45000));
        assertThat(row()).containsEntry("delivered_time_by_company", true);
        assertThat(row().get("delivered_at")).isEqualTo(row().get("completed_at"));
    }

    @Test
    @DisplayName("T7-59 số nhận lớn hơn số giao, nhỏ hơn mà không lý do: 400")
    void receiveQuantities() throws Exception {
        delivered();
        receive(3, 1, "").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Số suất thực nhận không được lớn hơn số suất đã giao."));
        receive(1, 1, "").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Vui lòng ghi lý do chênh lệch."));
        assertThat(row()).containsEntry("status", "DELIVERED");
    }

    @Test
    @DisplayName("T7-60 xác nhận đơn đã COMPLETED do nhà cung cấp đánh dấu: 409")
    void receiveAfterSupplierCompleted() throws Exception {
        delivered();
        at(monday.atTime(13, 30));
        supplierPost("complete", Map.of()).andExpect(status().isOk());
        receive(2, 1, "").andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(
                "Đơn đã được nhà cung cấp đánh dấu hoàn thành; số suất đã giao được coi là số suất chấp nhận."));
        receive(2, 1, "").andExpect(status().isConflict());
    }

    @Test
    @DisplayName("T7-61 hợp đồng chu kỳ Ngày, đơn COMPLETED: phiếu và trang đơn chờ thanh toán")
    void awaitingPayment() throws Exception {
        jdbc.update("update contract set billing_cycle = 'DAY' where id = ?", contractId);
        delivered();
        as(company, get("/api/company/orders/{id}", order)).andExpect(jsonPath("$.awaitingPayment").value(false));
        receive(2, 1, "").andExpect(status().isOk()).andExpect(jsonPath("$.order.awaitingPayment").value(true));
        as(supplier, get("/api/supplier/orders/{id}", order)).andExpect(jsonPath("$.awaitingPayment").value(true))
                .andExpect(jsonPath("$.billingCycle").value("DAY"));
    }

    @Test
    @DisplayName("T7-62 nhắc đơn tồn lúc 08:00: một email tổng hợp mỗi người nhận mỗi ngày, không tự hoàn thành")
    void overdueReminder() throws Exception {
        dispatched();
        at(monday.plusDays(1).atTime(7, 59));
        jobs.remindOverdueOrders();
        assertThat(mails("ORDER_OVERDUE")).isEmpty();
        at(monday.plusDays(1).atTime(8, 0));
        jobs.remindOverdueOrders();
        jobs.remindOverdueOrders();
        assertThat(mails("ORDER_OVERDUE")).hasSize(2).allMatch(("Còn 1 đơn chưa hoàn thành: " + row().get("order_code") + ".")::equals);
        assertThat(row()).containsEntry("status", "DELIVERING");
        at(monday.plusDays(2).atTime(8, 5));
        jobs.remindOverdueOrders();
        assertThat(mails("ORDER_OVERDUE")).hasSize(4);
    }

    @Test
    @DisplayName("T7-70 T7-71 T7-72 không token 401, sai vai trò 403, đơn của tổ chức khác 404")
    void security() throws Exception {
        mvc.perform(get("/api/supplier/orders")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/supplier/orders/{id}", order)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/supplier/orders/{id}/dispatch", order)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/supplier/orders/{id}/deliver", order)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/supplier/orders/{id}/complete", order)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/company/orders")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/company/orders/{id}", order)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/company/orders/{id}/receive", order)).andExpect(status().isUnauthorized());

        as(company, get("/api/supplier/orders")).andExpect(status().isForbidden());
        as(employee, get("/api/company/orders")).andExpect(status().isForbidden());
        as(employee, post("/api/company/orders/{id}/receive", order)).andExpect(status().isForbidden());
        as(supplier, get("/api/company/orders")).andExpect(status().isForbidden());

        as(otherSupplier, get("/api/supplier/orders/{id}", order)).andExpect(status().isNotFound());
        send(otherSupplier, post("/api/supplier/orders/{id}/dispatch", order), Map.of()).andExpect(status().isNotFound());
        send(otherSupplier, post("/api/supplier/orders/{id}/deliver", order), Map.of()).andExpect(status().isNotFound());
        send(otherSupplier, post("/api/supplier/orders/{id}/complete", order), Map.of()).andExpect(status().isNotFound());
        as(otherSupplier, get("/api/supplier/orders")).andExpect(jsonPath("$.orders.length()").value(0));
        String otherCompany = bearer(companyAccount("mai@hoaphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        as(otherCompany, get("/api/company/orders/{id}", order)).andExpect(status().isNotFound());
        send(otherCompany, post("/api/company/orders/{id}/receive", order), Map.of()).andExpect(status().isNotFound());
        as(otherCompany, get("/api/company/orders")).andExpect(jsonPath("$.length()").value(0));
        assertThat(row()).containsEntry("status", "CLOSED");
    }
}
