package www.n14.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;
import www.n14.service.payment.DocumentNumbers;

/**
 * Đợt 8 lượt 8a: UC-22 lập, gửi, xem bảng kê (Q-94; ma trận mục 10.2, 10.5). Hợp đồng HĐ-2026-0001 chu kỳ Tháng, hạn 10
 * ngày, thời hạn 15/12/2026 đến 20/03/2027. Đơn hoàn thành tạo thẳng bằng SQL: mỗi đơn một dòng suất P01 35.000đ.
 */
class StatementTests extends OrderFixture {

    private static final String NO_PERIOD = "Không có kỳ thanh toán nào cần lập bảng kê.";
    private static final String TAKEN = "Các đơn của kỳ này đã được lập bảng kê.";
    private static final String STATE = "Trạng thái đã thay đổi, vui lòng tải lại.";
    private static final String CONTRACT_NO = "HĐ-2026-0001";

    @Autowired DocumentNumbers numbers;

    @BeforeEach
    void monthlyContract() {
        jdbc.update("update contract set billing_cycle = 'MONTH', payment_due_days = 10, start_date = ?, end_date = ? "
                + "where id = ?", d("2026-12-15"), d("2027-03-20"), contractId);
        jdbc.update("delete from notification_outbox");
    }

    private static LocalDate d(String s) {
        return LocalDate.parse(s);
    }

    private void now(String date) {
        at(d(date).atTime(9, 0));
    }

    /** Đơn hoàn thành ngày date với qty suất P01 (35.000đ), kèm dòng P02 (45.000đ) nếu p02 > 0. */
    private long completed(String date, int qty, int p02) {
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

    private long completed(String date, int qty) {
        return completed(date, qty, 0);
    }

    private void line(long order, String code, String name, int qty, int price) {
        jdbc.update("insert into order_line (line_type, package_code, package_name, portion_name, ordered_qty, "
                + "delivered_qty, accepted_qty, unit_price, meal_order_id) values ('PORTION', ?, ?, 'Phần mặn', ?, ?, ?, ?, ?)",
                code, name, qty, qty, qty, price, order);
    }

    private ResultActions create(String token, String periodStart) throws Exception {
        return send(token, post("/api/supplier/contracts/{c}/statements", contractId), Map.of("periodStart", periodStart));
    }

    private long draft(String periodStart) throws Exception {
        return id(create(supplier, periodStart).andExpect(status().isCreated()), "$.statement.summary.id");
    }

    private ResultActions sendStatement(long id, String due) throws Exception {
        return send(supplier, post("/api/supplier/statements/{id}/send", id), Map.of("dueDate", due));
    }

    private ResultActions changeDue(long id, String due) throws Exception {
        return send(supplier, put("/api/supplier/statements/{id}/due-date", id), Map.of("dueDate", due));
    }

    private List<String> mails() {
        return jdbc.queryForList("select subject from notification_outbox where event_type = 'STATEMENT_SENT' order by id",
                String.class);
    }

    @Test
    @DisplayName("T8-11 danh sách kỳ: hai tháng đã qua có đơn, tháng hiện tại không có")
    void billablePeriods() throws Exception {
        completed("2027-01-05", 2);
        completed("2027-01-20", 3);
        completed("2027-02-03", 1);
        completed("2027-03-02", 1);
        now("2027-03-05");
        as(supplier, get("/api/supplier/contracts/{c}/billable-periods", contractId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].periodStart").value("2027-01-01"))
                .andExpect(jsonPath("$[0].periodEnd").value("2027-01-31"))
                .andExpect(jsonPath("$[0].orderCount").value(2))
                .andExpect(jsonPath("$[0].totalAmount").value(175000))
                .andExpect(jsonPath("$[1].periodStart").value("2027-02-01"));
    }

    @Test
    @DisplayName("T8-12 lập kỳ tháng: DRAFT, chưa có số, hạn đề xuất, đơn trỏ tới bảng kê; doanh nghiệp không thấy, không email")
    void createDraft() throws Exception {
        long o1 = completed("2027-01-05", 2);
        completed("2027-01-20", 3);
        long feb = completed("2027-02-01", 1);
        now("2027-02-02");
        long s = id(create(supplier, "2027-01-01").andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Đã lập bảng kê nháp kỳ 01/01/2027 đến 31/01/2027."))
                .andExpect(jsonPath("$.statement.summary.status").value("DRAFT"))
                .andExpect(jsonPath("$.statement.summary.statementNo").isEmpty())
                .andExpect(jsonPath("$.statement.summary.totalAmount").value(175000))
                .andExpect(jsonPath("$.statement.summary.dueDate").value("2027-02-10"))
                .andExpect(jsonPath("$.statement.dueDateMin").value("2027-02-02"))
                .andExpect(jsonPath("$.statement.dueDateMax").value("2027-03-30"))
                .andExpect(jsonPath("$.statement.createdByName").value("Trần Văn Tâm")), "$.statement.summary.id");
        assertThat(jdbc.queryForObject("select statement_id from meal_order where id = ?", Long.class, o1)).isEqualTo(s);
        assertThat(jdbc.queryForObject("select statement_id from meal_order where id = ?", Long.class, feb)).isNull();
        assertThat(mails()).isEmpty();
        as(company, get("/api/company/statements")).andExpect(jsonPath("$.length()").value(0));
        as(company, get("/api/company/statements/{id}", s)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("T8-12 lập muộn: hạn đề xuất tính từ ngày lập")
    void lateDraftDue() throws Exception {
        completed("2027-01-05", 2);
        now("2027-03-05");
        create(supplier, "2027-01-01").andExpect(status().isCreated())
                .andExpect(jsonPath("$.statement.summary.dueDate").value("2027-03-15"));
    }

    @Test
    @DisplayName("T8-13 gửi bảng kê nháp: UNPAID, số BK, người gửi, email Admin doanh nghiệp, doanh nghiệp thấy")
    void sendDraft() throws Exception {
        completed("2027-01-05", 2);
        now("2027-02-02");
        long s = draft("2027-01-01");
        sendStatement(s, "2027-02-10").andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã gửi bảng kê BK-2027-00001 cho doanh nghiệp."))
                .andExpect(jsonPath("$.statement.summary.status").value("UNPAID"))
                .andExpect(jsonPath("$.statement.summary.statementNo").value("BK-2027-00001"))
                .andExpect(jsonPath("$.statement.sentByName").value("Trần Văn Tâm"))
                .andExpect(jsonPath("$.statement.dueDateMin").isEmpty());
        assertThat(mails()).containsExactly("Bảng kê BK-2027-00001 của hợp đồng " + CONTRACT_NO);
        as(company, get("/api/company/statements")).andExpect(jsonPath("$[0].statementNo").value("BK-2027-00001"))
                .andExpect(jsonPath("$[0].partnerName").value("Phúc Lộc"))
                .andExpect(jsonPath("$[0].remainingAmount").value(70000));
        as(company, get("/api/company/statements/{id}", s)).andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.dueDate").value("2027-02-10"));
    }

    @Test
    @DisplayName("T8-14 sửa hạn nháp: hợp lệ 200; trước ngày lập 400; sau ngày kết thúc cộng số ngày 400")
    void changeDraftDue() throws Exception {
        completed("2027-01-05", 2);
        now("2027-02-02");
        long s = draft("2027-01-01");
        changeDue(s, "2027-02-20").andExpect(status().isOk()).andExpect(jsonPath("$.message").value("Đã lưu hạn thanh toán."))
                .andExpect(jsonPath("$.statement.summary.dueDate").value("2027-02-20"));
        changeDue(s, "2027-02-01").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Hạn thanh toán không được trước ngày lập bảng kê."));
        changeDue(s, "2027-03-31").andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail")
                .value("Hạn thanh toán không được sau 30/03/2027, là ngày kết thúc hợp đồng cộng 10 ngày thanh toán."));
        changeDue(s, "2027-03-30").andExpect(status().isOk());
    }

    @Test
    @DisplayName("T8-15 gửi khi hạn đã trước ngày gửi: 400")
    void sendPastDue() throws Exception {
        completed("2027-01-05", 2);
        now("2027-02-02");
        long s = draft("2027-01-01");
        now("2027-02-12");
        sendStatement(s, "2027-02-10").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Hạn thanh toán không được trước ngày gửi bảng kê."));
        sendStatement(s, "2027-02-12").andExpect(status().isOk());
    }

    @Test
    @DisplayName("T8-16 sửa hạn hoặc gửi bảng kê đã gửi: 409")
    void alreadySent() throws Exception {
        completed("2027-01-05", 2);
        now("2027-02-02");
        long s = draft("2027-01-01");
        sendStatement(s, "2027-02-10").andExpect(status().isOk());
        changeDue(s, "2027-02-20").andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(STATE));
        sendStatement(s, "2027-02-20").andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(STATE));
    }

    @Test
    @DisplayName("T8-17 lập kỳ chưa kết thúc, kỳ không có đơn, không có kỳ nào: 400")
    void noPeriod() throws Exception {
        now("2027-02-02");
        as(supplier, get("/api/supplier/contracts/{c}/billable-periods", contractId)).andExpect(jsonPath("$.length()").value(0));
        create(supplier, "2027-01-01").andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(NO_PERIOD));
        completed("2027-02-01", 1);
        create(supplier, "2027-02-01").andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(NO_PERIOD));
    }

    @Test
    @DisplayName("T8-18 lập nhảy kỳ: bảng kê tháng 2 chỉ có đơn tháng 2, tháng 1 vẫn chờ lập")
    void skipPeriod() throws Exception {
        completed("2027-01-05", 2);
        completed("2027-02-03", 1);
        now("2027-03-02");
        create(supplier, "2027-02-01").andExpect(status().isCreated())
                .andExpect(jsonPath("$.statement.lines.length()").value(1))
                .andExpect(jsonPath("$.statement.summary.totalAmount").value(35000));
        as(supplier, get("/api/supplier/contracts/{c}/billable-periods", contractId))
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].periodStart").value("2027-01-01"));
    }

    @Test
    @DisplayName("T8-19 đơn hoàn thành muộn của kỳ đã có bảng kê, kể cả kỳ cuối của hợp đồng EXPIRED: lập thêm được")
    void secondStatementForPeriod() throws Exception {
        completed("2027-01-05", 2);
        now("2027-02-02");
        draft("2027-01-01");
        completed("2027-01-25", 1);
        create(supplier, "2027-01-01").andExpect(status().isCreated())
                .andExpect(jsonPath("$.statement.summary.totalAmount").value(35000));
        jdbc.update("update contract set status = 'EXPIRED' where id = ?", contractId);
        completed("2027-03-10", 1);
        now("2027-03-21");
        create(supplier, "2027-03-01").andExpect(status().isCreated())
                .andExpect(jsonPath("$.statement.summary.periodEnd").value("2027-03-20"))
                .andExpect(jsonPath("$.statement.summary.dueDate").value("2027-03-30"));
        completed("2027-03-19", 2);
        now("2027-04-15");
        create(supplier, "2027-03-01").andExpect(status().isCreated())
                .andExpect(jsonPath("$.statement.summary.dueDate").value("2027-04-15"))
                .andExpect(jsonPath("$.statement.dueDateMax").value("2027-04-15"));
    }

    @Test
    @DisplayName("T8-20 hai yêu cầu lập cùng kỳ cùng lúc: một 201, một 409")
    void concurrentCreate() throws Exception {
        completed("2027-01-05", 2);
        now("2027-02-02");
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<ResultActions>> results = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            Callable<ResultActions> task = () -> {
                start.await();
                return create(supplier, "2027-01-01");
            };
            results.add(pool.submit(task));
        }
        start.countDown();
        List<Integer> statuses = new ArrayList<>();
        for (Future<ResultActions> f : results) {
            ResultActions r = f.get();
            statuses.add(r.andReturn().getResponse().getStatus());
            if (r.andReturn().getResponse().getStatus() == 409) {
                r.andExpect(jsonPath("$.detail").value(TAKEN));
            }
        }
        pool.shutdown();
        assertThat(statuses).containsExactlyInAnyOrder(201, 409);
        assertThat(jdbc.queryForObject("select count(*) from statement", Integer.class)).isEqualTo(1);
    }

    @Test
    @DisplayName("T8-21 hai nhà cung cấp cùng năm: mỗi bên dãy số riêng")
    void numbersPerSupplier() {
        long other = jdbc.queryForObject("select supplier_id from user_account where email = 'an@hongphat.vn'", Long.class);
        jdbc.execute("begin");
        assertThat(numbers.next(supplierId, DocumentNumbers.STATEMENT, 2027)).isEqualTo("BK-2027-00001");
        assertThat(numbers.next(other, DocumentNumbers.STATEMENT, 2027)).isEqualTo("BK-2027-00001");
        assertThat(numbers.next(supplierId, DocumentNumbers.STATEMENT, 2027)).isEqualTo("BK-2027-00002");
        assertThat(numbers.next(supplierId, DocumentNumbers.STATEMENT, 2028)).isEqualTo("BK-2028-00001");
        assertThat(numbers.next(supplierId, DocumentNumbers.PAYMENT, 2027)).isEqualTo("PM-2027-00001");
    }

    /** Đơn DELIVERED (giao lúc 10:00 ngày date) để hoàn thành qua API giao nhận của đợt 7. */
    private long delivered(String date) {
        long o = completed(date, 2);
        jdbc.update("update meal_order set status = 'DELIVERED', total_amount = null, delivered_at = ? where id = ?",
                java.sql.Timestamp.from(d(date).atTime(10, 0).atZone(www.n14.config.SchedulingConfig.ZONE).toInstant()), o);
        jdbc.update("update order_line set accepted_qty = null where meal_order_id = ?", o);
        return o;
    }

    @Test
    @DisplayName("T8-22 chu kỳ Ngày: doanh nghiệp xác nhận và nhà cung cấp đánh dấu hoàn thành đều tự lập bảng kê; chu kỳ Tháng thì không")
    void dayCycleAutomatic() throws Exception {
        jdbc.update("update contract set billing_cycle = 'DAY' where id = ?", contractId);
        long a = delivered("2027-01-05");
        long b = delivered("2027-01-06");
        now("2027-01-06");
        send(company, post("/api/company/orders/{id}/receive", a), Map.of()).andExpect(status().isOk())
                .andExpect(jsonPath("$.order.awaitingPayment").value(true))
                .andExpect(jsonPath("$.order.statementId").isNumber());
        at(d("2027-01-06").atTime(13, 0));
        as(supplier, post("/api/supplier/orders/{id}/complete", b)).andExpect(status().isOk());
        List<Map<String, Object>> rows = jdbc.queryForList("select s.statement_no, s.status, s.due_date, s.total_amount, "
                + "s.created_by_id, s.sent_by_id, s.period_start from statement s join meal_order o on o.statement_id = s.id "
                + "where o.id in (?, ?) order by s.id", a, b);
        assertThat(rows).hasSize(2);
        assertThat(rows.get(0)).containsEntry("statement_no", "BK-2027-00001").containsEntry("status", "UNPAID")
                .containsEntry("due_date", java.sql.Date.valueOf("2027-01-06")).containsEntry("created_by_id", null)
                .containsEntry("period_start", java.sql.Date.valueOf("2027-01-05"));
        assertThat(rows.get(1)).containsEntry("statement_no", "BK-2027-00002");
        assertThat(mails()).hasSize(2);
        jdbc.update("update contract set billing_cycle = 'MONTH' where id = ?", contractId);
        long c = delivered("2027-01-07");
        send(company, post("/api/company/orders/{id}/receive", c), Map.of()).andExpect(status().isOk())
                .andExpect(jsonPath("$.order.statementId").isEmpty());
    }

    @Test
    @DisplayName("T8-23 lập theo kỳ cho hợp đồng chu kỳ Ngày: danh sách rỗng, 400")
    void dayCycleNoManual() throws Exception {
        jdbc.update("update contract set billing_cycle = 'DAY' where id = ?", contractId);
        completed("2027-01-05", 2);
        now("2027-02-02");
        as(supplier, get("/api/supplier/contracts/{c}/billable-periods", contractId)).andExpect(jsonPath("$.length()").value(0));
        create(supplier, "2027-01-05").andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(NO_PERIOD));
    }

    @Test
    @DisplayName("T8-24 khung kỳ chờ lập: kỳ chưa lập và bảng kê nháp; lập, gửi xong thì mất khỏi khung")
    void pending() throws Exception {
        completed("2027-01-05", 2);
        completed("2027-02-03", 1);
        now("2027-03-02");
        as(supplier, get("/api/supplier/statements/pending")).andExpect(jsonPath("$.periods.length()").value(2))
                .andExpect(jsonPath("$.periods[0].contractNo").value(CONTRACT_NO))
                .andExpect(jsonPath("$.periods[0].partnerName").value("Công ty An Phát"))
                .andExpect(jsonPath("$.drafts.length()").value(0));
        long s = draft("2027-01-01");
        as(supplier, get("/api/supplier/statements/pending")).andExpect(jsonPath("$.periods.length()").value(1))
                .andExpect(jsonPath("$.drafts[0].id").value(s));
        sendStatement(s, "2027-03-10").andExpect(status().isOk());
        as(supplier, get("/api/supplier/statements/pending")).andExpect(jsonPath("$.drafts.length()").value(0));
    }

    @Test
    @DisplayName("T8-25 danh sách lọc theo trạng thái, chi tiết gom theo đơn và gói")
    void listsAndDetail() throws Exception {
        long o = completed("2027-01-05", 2, 1);
        completed("2027-02-03", 1);
        now("2027-03-02");
        long jan = draft("2027-01-01");
        long feb = draft("2027-02-01");
        sendStatement(feb, "2027-03-10").andExpect(status().isOk());
        as(supplier, get("/api/supplier/statements")).andExpect(jsonPath("$.length()").value(2));
        as(supplier, get("/api/supplier/statements").param("status", "DRAFT"))
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].id").value(jan));
        as(supplier, get("/api/supplier/statements").param("status", "OPEN"))
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].id").value(feb));
        as(supplier, get("/api/supplier/statements").param("partnerId", "999999")).andExpect(jsonPath("$.length()").value(0));
        as(supplier, get("/api/supplier/statements/{id}", jan)).andExpect(status().isOk())
                .andExpect(jsonPath("$.billingCycle").value("MONTH"))
                .andExpect(jsonPath("$.lines.length()").value(2))
                .andExpect(jsonPath("$.lines[0].orderId").value(o))
                .andExpect(jsonPath("$.lines[0].mealTypeName").value("Trưa"))
                .andExpect(jsonPath("$.lines[0].packageCode").value("P01"))
                .andExpect(jsonPath("$.lines[0].acceptedQty").value(2))
                .andExpect(jsonPath("$.lines[0].amount").value(70000))
                .andExpect(jsonPath("$.lines[1].packageCode").value("P02"))
                .andExpect(jsonPath("$.lines[1].amount").value(45000))
                .andExpect(jsonPath("$.summary.totalAmount").value(115000));
    }

    @Test
    @DisplayName("T8-70, T8-71, T8-72 bảng kê: không token 401, sai vai trò 403, tổ chức khác 404")
    void access() throws Exception {
        completed("2027-01-05", 2);
        now("2027-02-02");
        long s = draft("2027-01-01");
        mvc.perform(get("/api/supplier/statements")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/company/statements")).andExpect(status().isUnauthorized());
        as(company, get("/api/supplier/statements")).andExpect(status().isForbidden());
        as(supplier, get("/api/company/statements")).andExpect(status().isForbidden());
        as(employee, get("/api/company/statements")).andExpect(status().isForbidden());
        as(otherSupplier, get("/api/supplier/statements/{id}", s)).andExpect(status().isNotFound());
        send(otherSupplier, put("/api/supplier/statements/{id}/due-date", s), Map.of("dueDate", "2027-02-20"))
                .andExpect(status().isNotFound());
        send(otherSupplier, post("/api/supplier/statements/{id}/send", s), Map.of("dueDate", "2027-02-20"))
                .andExpect(status().isNotFound());
        as(otherSupplier, get("/api/supplier/contracts/{c}/billable-periods", contractId)).andExpect(status().isNotFound());
        create(otherSupplier, "2027-01-01").andExpect(status().isNotFound());
        as(otherSupplier, get("/api/supplier/statements")).andExpect(jsonPath("$.length()").value(0));
        sendStatement(s, "2027-02-10").andExpect(status().isOk());
        String otherCompany = bearer(companyAccount("binh@khac.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        as(otherCompany, get("/api/company/statements/{id}", s)).andExpect(status().isNotFound());
        as(otherCompany, get("/api/company/statements")).andExpect(jsonPath("$.length()").value(0));
    }
}
