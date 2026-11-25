package www.n14.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.ResultActions;
import www.n14.scheduler.ScheduledJobs;
import www.n14.service.payment.PaymentService;

/**
 * Đợt 8 lượt 8b: UC-22 phiếu thanh toán, xác nhận, mô phỏng, hủy lần thu, quá hạn, sổ đối soát (ma trận mục 10.3 đến 10.5).
 * Bảng kê BK-2027-00001 kỳ tháng 1/2027 gửi ngày 02/02/2027, hạn 10/02/2027.
 */
class PaymentTests extends StatementFixture {

    private static final String STATE = "Trạng thái đã thay đổi, vui lòng tải lại.";
    private static final String PENDING = "Bảng kê đang có phiếu thanh toán chờ nhà cung cấp xác nhận.";

    @Autowired PaymentService paymentService;
    @Autowired ScheduledJobs scheduledJobs;

    long vcb, cash;

    @BeforeEach
    void methods() throws Exception {
        long bank = jdbc.queryForObject("select id from bank where bin = '970436'", Long.class);
        vcb = id(send(supplier, post("/api/supplier/payment-methods"), Map.of("type", "BANK_TRANSFER", "bankId", bank,
                "accountNo", "0123456789", "accountHolder", "Phúc Lộc")).andExpect(status().isCreated()), "$.method.id");
        cash = id(send(supplier, post("/api/supplier/payment-methods"), Map.of("type", "CASH"))
                .andExpect(status().isCreated()), "$.method.id");
    }

    @AfterEach
    void demoOff() {
        ReflectionTestUtils.setField(paymentService, "demoMode", false);
    }

    private ResultActions pay(String token, long statement, long method) throws Exception {
        return send(token, post("/api/company/statements/{id}/payments", statement), Map.of("methodId", method));
    }

    private long payment(long statement, long method) throws Exception {
        return id(pay(company, statement, method).andExpect(status().isCreated()), "$.payment.paymentId");
    }

    private ResultActions record(long payment, long amount, String date, long method, String ref) throws Exception {
        Map<String, Object> body = new HashMap<>(Map.of("amount", amount, "paidDate", date, "methodId", method));
        if (ref != null) {
            body.put("transactionRef", ref);
        }
        return send(supplier, post("/api/supplier/payments/{id}/record", payment), body);
    }

    private ResultActions voidIt(long payment, String reason) throws Exception {
        return send(supplier, post("/api/supplier/payments/{id}/void", payment), Map.of("reason", reason));
    }

    private Map<String, Object> statementRow(long id) {
        return jdbc.queryForMap("select status, paid_amount, overdue from statement where id = ?", id);
    }

    @Test
    @DisplayName("T8-30 tạo phiếu Chuyển khoản: PENDING, mã PM, số yêu cầu bằng còn phải thu, nội dung chuyển khoản, VietQR, email")
    void createTransfer() throws Exception {
        long s = sentJanuary(2);
        pay(company, s, vcb).andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Đã tạo phiếu thanh toán PM-2027-00001."))
                .andExpect(jsonPath("$.payment.code").value("PM-2027-00001"))
                .andExpect(jsonPath("$.payment.status").value("PENDING"))
                .andExpect(jsonPath("$.payment.amount").value(70000))
                .andExpect(jsonPath("$.payment.bankShortName").value("Vietcombank"))
                .andExpect(jsonPath("$.payment.accountHolder").value("PHUC LOC"))
                .andExpect(jsonPath("$.payment.transferContent").value("PM-2027-00001 HD20260001"))
                .andExpect(jsonPath("$.payment.qrPayload").value(org.hamcrest.Matchers.startsWith("000201010212")))
                .andExpect(jsonPath("$.payment.simulationEnabled").value(false));
        assertThat(mails("PAYMENT_CREATED"))
                .containsExactly("Doanh nghiệp Công ty An Phát đã tạo phiếu thanh toán PM-2027-00001 cho bảng kê BK-2027-00001.");
        as(company, get("/api/company/statements/{id}", s)).andExpect(jsonPath("$.pendingPaymentId").isNumber())
                .andExpect(jsonPath("$.payments[0].status").value("PENDING"))
                .andExpect(jsonPath("$.activeMethods.length()").value(2));
    }

    @Test
    @DisplayName("T8-31 tạo phiếu Tiền mặt: không có chuỗi QR")
    void createCash() throws Exception {
        long s = sentJanuary(2);
        long p = payment(s, cash);
        as(company, get("/api/company/payments/{id}/instruction", p)).andExpect(status().isOk())
                .andExpect(jsonPath("$.methodType").value("CASH"))
                .andExpect(jsonPath("$.qrPayload").isEmpty())
                .andExpect(jsonPath("$.code").value("PM-2027-00001"));
    }

    @Test
    @DisplayName("T8-32 T8-33 tạo phiếu khi đang có phiếu chờ, khi bảng kê đã thu đủ: 409")
    void createConflicts() throws Exception {
        long s = sentJanuary(2);
        long p = payment(s, vcb);
        pay(company, s, cash).andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(PENDING));
        record(p, 70000, "2027-02-02", vcb, "FT123").andExpect(status().isOk());
        pay(company, s, cash).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Bảng kê đã được thanh toán đủ."));
    }

    @Test
    @DisplayName("T8-34 phương thức đã ngưng hoặc của nhà cung cấp khác: 400; doanh nghiệp chỉ thấy phương thức đang dùng")
    void invalidMethod() throws Exception {
        long s = sentJanuary(2);
        as(supplier, post("/api/supplier/payment-methods/{id}/deactivate", cash)).andExpect(status().isOk());
        pay(company, s, cash).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Phương thức thanh toán không còn sử dụng."));
        long other = id(send(otherSupplier, post("/api/supplier/payment-methods"), Map.of("type", "CASH"))
                .andExpect(status().isCreated()), "$.method.id");
        pay(company, s, other).andExpect(status().isBadRequest());
        as(company, get("/api/company/statements/{id}", s)).andExpect(jsonPath("$.activeMethods.length()").value(1));
    }

    @Test
    @DisplayName("T8-35 hai yêu cầu tạo phiếu cùng lúc: một 201, một 409")
    void concurrentCreate() throws Exception {
        long s = sentJanuary(2);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> results = new ArrayList<>();
        for (long m : List.of(vcb, cash)) {
            Callable<Integer> task = () -> {
                start.await();
                return pay(company, s, m).andReturn().getResponse().getStatus();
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
        assertThat(jdbc.queryForObject("select count(*) from payment", Integer.class)).isEqualTo(1);
    }

    @Test
    @DisplayName("T8-38 xác nhận đủ tiền: RECORDED, bảng kê PAID, email Admin doanh nghiệp")
    void recordFull() throws Exception {
        long s = sentJanuary(2);
        long p = payment(s, vcb);
        record(p, 70000, "2027-02-02", vcb, "FT123").andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã ghi nhận 70.000đ cho bảng kê BK-2027-00001."))
                .andExpect(jsonPath("$.statement.summary.status").value("PAID"))
                .andExpect(jsonPath("$.statement.payments[0].status").value("RECORDED"))
                .andExpect(jsonPath("$.statement.payments[0].recordedByName").value("Trần Văn Tâm"));
        assertThat(mails("PAYMENT_RECORDED")).containsExactly("Nhà cung cấp đã ghi nhận 70.000đ cho bảng kê BK-2027-00001.");
    }

    @Test
    @DisplayName("T8-39 xác nhận thiếu tiền: PARTIALLY_PAID; phiếu mới có số yêu cầu bằng số còn lại")
    void recordPartial() throws Exception {
        long s = sentJanuary(2);
        record(payment(s, cash), 30000, "2027-02-02", cash, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.statement.summary.status").value("PARTIALLY_PAID"))
                .andExpect(jsonPath("$.statement.summary.remainingAmount").value(40000));
        pay(company, s, vcb).andExpect(status().isCreated()).andExpect(jsonPath("$.payment.amount").value(40000))
                .andExpect(jsonPath("$.payment.code").value("PM-2027-00002"));
    }

    @Test
    @DisplayName("T8-40 số tiền bằng 0, âm, vượt số còn phải thu: 400")
    void recordAmount() throws Exception {
        long p = payment(sentJanuary(2), cash);
        String msg = "Số tiền ghi nhận không hợp lệ. Số còn phải thu là 70.000đ.";
        for (long amount : List.of(0L, -1L, 70001L)) {
            record(p, amount, "2027-02-02", cash, null).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail").value(msg));
        }
    }

    @Test
    @DisplayName("T8-41 phương thức thực tế khác phiếu; Chuyển khoản thiếu mã giao dịch; ngày nhận sau hôm nay")
    void recordMethod() throws Exception {
        long p = payment(sentJanuary(2), vcb);
        record(p, 70000, "2027-02-02", vcb, " ").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Vui lòng nhập mã giao dịch."));
        record(p, 70000, "2027-02-03", cash, null).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Ngày nhận không được sau hôm nay."));
        record(p, 70000, "2027-02-02", cash, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.statement.payments[0].receivedMethod.type").value("CASH"))
                .andExpect(jsonPath("$.statement.payments[0].method.type").value("BANK_TRANSFER"));
    }

    @Test
    @DisplayName("T8-42 xác nhận phiếu không còn PENDING: 409")
    void recordTwice() throws Exception {
        long p = payment(sentJanuary(2), cash);
        record(p, 30000, "2027-02-02", cash, null).andExpect(status().isOk());
        record(p, 30000, "2027-02-02", cash, null).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(STATE));
    }

    @Test
    @DisplayName("T8-43 T8-44 hủy lần thu có lý do: VOIDED, tính lại; thiếu lý do 400; phiếu chưa ghi nhận 409")
    void voidPayment() throws Exception {
        long s = sentJanuary(2);
        long p = payment(s, cash);
        voidIt(p, "Nhầm").andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(STATE));
        record(p, 70000, "2027-02-02", cash, null).andExpect(status().isOk());
        voidIt(p, "  ").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Vui lòng nhập lý do hủy lần thu."));
        voidIt(p, "Ghi nhầm số tiền").andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã hủy lần thu 70.000đ ngày 02/02/2027."))
                .andExpect(jsonPath("$.statement.summary.status").value("UNPAID"))
                .andExpect(jsonPath("$.statement.payments[0].status").value("VOIDED"))
                .andExpect(jsonPath("$.statement.payments[0].voidReason").value("Ghi nhầm số tiền"));
        assertThat(mails("PAYMENT_VOIDED")).hasSize(1);
        assertThat(statementRow(s)).containsEntry("status", "UNPAID");
    }

    @Test
    @DisplayName("T8-45 chế độ demo: mô phỏng ghi nhận RECORDED nguồn SIMULATED, email nhà cung cấp, vẫn hủy được")
    void simulate() throws Exception {
        ReflectionTestUtils.setField(paymentService, "demoMode", true);
        long s = sentJanuary(2);
        long p = payment(s, vcb);
        as(company, get("/api/company/payments/{id}/instruction", p)).andExpect(jsonPath("$.simulationEnabled").value(true));
        as(company, post("/api/company/payments/{id}/simulate", p)).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã ghi nhận thanh toán mô phỏng."))
                .andExpect(jsonPath("$.statement.summary.status").value("PAID"))
                .andExpect(jsonPath("$.statement.payments[0].source").value("SIMULATED"))
                .andExpect(jsonPath("$.statement.payments[0].amount").value(70000));
        assertThat(mails("PAYMENT_SIMULATED")).hasSize(1);
        as(company, post("/api/company/payments/{id}/simulate", p)).andExpect(status().isConflict());
        voidIt(p, "Thử nghiệm").andExpect(status().isOk());
    }

    @Test
    @DisplayName("T8-46 chế độ demo tắt: simulationEnabled false, mô phỏng 404")
    void simulateOff() throws Exception {
        long p = payment(sentJanuary(2), vcb);
        as(company, get("/api/company/payments/{id}/instruction", p)).andExpect(jsonPath("$.simulationEnabled").value(false));
        as(company, post("/api/company/payments/{id}/simulate", p)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("T8-47 ngày nhận bằng hạn không gắn nhãn; sau hạn một ngày gắn nhãn Trễ hạn")
    void late() throws Exception {
        long s = sentJanuary(2);
        now("2027-02-11");
        record(payment(s, cash), 30000, "2027-02-10", cash, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.statement.payments[0].late").value(false));
        record(payment(s, cash), 40000, "2027-02-11", cash, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.statement.payments[1].late").value(true));
    }

    @Test
    @DisplayName("T8-50 T8-51 quá hạn: ngày hạn chưa; ngày kế tiếp đánh dấu và nhắc; quét lại không gửi thêm; cứ 7 ngày một lần; nháp không bị đánh dấu")
    void overdue() throws Exception {
        long s = sentJanuary(2);
        completed("2027-02-05", 1);
        now("2027-03-02");
        long draftFeb = draft("2027-02-01");
        changeDue(draftFeb, "2027-03-02").andExpect(status().isOk());
        jdbc.update("delete from notification_outbox");
        now("2027-02-10");
        scheduledJobs.remindOverdueStatements();
        assertThat(statementRow(s)).containsEntry("overdue", false);
        now("2027-02-11");
        scheduledJobs.remindOverdueStatements();
        scheduledJobs.remindOverdueStatements();
        assertThat(statementRow(s)).containsEntry("overdue", true);
        assertThat(mails("STATEMENT_OVERDUE"))
                .containsExactly("Bảng kê BK-2027-00001 đã quá hạn thanh toán (hạn 10/02/2027). Còn phải thu 70.000đ.");
        now("2027-02-17");
        scheduledJobs.remindOverdueStatements();
        assertThat(mails("STATEMENT_OVERDUE")).hasSize(1);
        now("2027-02-18");
        scheduledJobs.remindOverdueStatements();
        now("2027-02-25");
        scheduledJobs.remindOverdueStatements();
        assertThat(mails("STATEMENT_OVERDUE")).hasSize(3);
        now("2027-03-10");
        scheduledJobs.remindOverdueStatements();
        assertThat(statementRow(draftFeb)).containsEntry("overdue", false);
    }

    @Test
    @DisplayName("T8-52 thu đủ khi đang quá hạn thì bỏ cờ; hủy lần thu làm thiếu lại thì lần quét sau bật lại")
    void overdueSettled() throws Exception {
        long s = sentJanuary(2);
        now("2027-02-11");
        scheduledJobs.remindOverdueStatements();
        long p = payment(s, cash);
        record(p, 70000, "2027-02-11", cash, null).andExpect(status().isOk());
        assertThat(statementRow(s)).containsEntry("overdue", false).containsEntry("status", "PAID");
        voidIt(p, "Nhầm").andExpect(status().isOk());
        scheduledJobs.remindOverdueStatements();
        assertThat(statementRow(s)).containsEntry("overdue", true);
    }

    @Test
    @DisplayName("T8-53 sổ đối soát: mỗi ngày một dòng, đã thu theo ngày nhận, còn nợ lũy kế, dòng tổng")
    void ledger() throws Exception {
        long s = sentJanuary(2, 1, 3);
        record(payment(s, cash), 100000, "2027-02-02", cash, null).andExpect(status().isOk());
        for (String token : List.of(supplier, company)) {
            String base = token.equals(supplier) ? "/api/supplier/ledger" : "/api/company/ledger";
            as(token, get(base).param("contractId", String.valueOf(contractId)).param("from", "2027-01-06")
                    .param("to", "2027-02-28")).andExpect(status().isOk())
                    .andExpect(jsonPath("$.days.length()").value(3))
                    .andExpect(jsonPath("$.days[0].serviceDate").value("2027-01-06"))
                    .andExpect(jsonPath("$.days[0].orderedQty").value(1))
                    .andExpect(jsonPath("$.days[0].amount").value(35000))
                    .andExpect(jsonPath("$.days[0].outstanding").value(105000))
                    .andExpect(jsonPath("$.days[1].outstanding").value(210000))
                    .andExpect(jsonPath("$.days[2].serviceDate").value("2027-02-02"))
                    .andExpect(jsonPath("$.days[2].received").value(100000))
                    .andExpect(jsonPath("$.days[2].outstanding").value(110000))
                    .andExpect(jsonPath("$.totals.acceptedQty").value(4))
                    .andExpect(jsonPath("$.totals.amount").value(140000))
                    .andExpect(jsonPath("$.totals.received").value(100000))
                    .andExpect(jsonPath("$.totals.outstanding").value(110000));
        }
    }

    @Test
    @DisplayName("T8-54 khoảng ngày quá 93 ngày, từ sau đến: 400")
    void ledgerRange() throws Exception {
        String msg = "Khoảng ngày không hợp lệ (tối đa 93 ngày).";
        as(supplier, get("/api/supplier/ledger").param("contractId", String.valueOf(contractId)).param("from", "2027-01-01")
                .param("to", "2027-04-04")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(msg));
        as(supplier, get("/api/supplier/ledger").param("contractId", String.valueOf(contractId)).param("from", "2027-01-01")
                .param("to", "2027-04-03")).andExpect(status().isOk());
        as(company, get("/api/company/ledger").param("contractId", String.valueOf(contractId)).param("from", "2027-02-01")
                .param("to", "2027-01-01")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(msg));
    }

    @Test
    @DisplayName("T8-55 đơn chu kỳ Ngày: chờ thanh toán tới khi bảng kê PAID")
    void dayCycleAwaiting() throws Exception {
        jdbc.update("update contract set billing_cycle = 'DAY' where id = ?", contractId);
        long o = delivered("2027-01-05");
        now("2027-01-05");
        long s = id(send(company, post("/api/company/orders/{id}/receive", o), Map.of()).andExpect(status().isOk())
                .andExpect(jsonPath("$.order.awaitingPayment").value(true)), "$.order.statementId");
        record(payment(s, cash), 70000, "2027-01-05", cash, null).andExpect(status().isOk());
        as(company, get("/api/company/orders/{id}", o)).andExpect(jsonPath("$.awaitingPayment").value(false));
        as(supplier, get("/api/supplier/orders/{id}", o)).andExpect(jsonPath("$.awaitingPayment").value(false));
    }

    @Test
    @DisplayName("T8-70, T8-71, T8-72 thanh toán: không token 401, sai vai trò 403, tổ chức khác 404")
    void access() throws Exception {
        long s = sentJanuary(2);
        long p = payment(s, cash);
        mvc.perform(get("/api/company/payments/{id}/instruction", p)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/supplier/payments/{id}/void", p)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/supplier/ledger").param("contractId", "1")).andExpect(status().isUnauthorized());
        pay(supplier, s, cash).andExpect(status().isForbidden());
        record(p, 1, "2027-02-02", cash, null).andExpect(status().isOk());
        send(company, post("/api/supplier/payments/{id}/void", p), Map.of("reason", "x")).andExpect(status().isForbidden());
        as(employee, get("/api/company/ledger").param("contractId", String.valueOf(contractId))).andExpect(status().isForbidden());
        String otherCompany = bearer(companyAccount("binh@khac.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        pay(otherCompany, s, cash).andExpect(status().isNotFound());
        as(otherCompany, get("/api/company/payments/{id}/instruction", p)).andExpect(status().isNotFound());
        ReflectionTestUtils.setField(paymentService, "demoMode", true);
        as(otherCompany, post("/api/company/payments/{id}/simulate", p)).andExpect(status().isNotFound());
        as(otherCompany, get("/api/company/ledger").param("contractId", String.valueOf(contractId)))
                .andExpect(status().isNotFound());
        send(otherSupplier, post("/api/supplier/payments/{id}/void", p), Map.of("reason", "x")).andExpect(status().isNotFound());
        send(otherSupplier, post("/api/supplier/payments/{id}/record", p), Map.of("amount", 1, "paidDate", "2027-02-02",
                "methodId", cash)).andExpect(status().isNotFound());
        as(otherSupplier, get("/api/supplier/ledger").param("contractId", String.valueOf(contractId)))
                .andExpect(status().isNotFound());
    }
}
