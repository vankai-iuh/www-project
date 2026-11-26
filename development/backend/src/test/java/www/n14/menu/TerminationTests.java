package www.n14.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** Đợt 9b UC-21 (design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md mục 7): chấm dứt, hủy hợp đồng, kết thúc quan hệ hợp tác. */
class TerminationTests extends OrderFixture {

    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    static final String OPEN_REQUEST = "Hợp đồng đang có một yêu cầu chấm dứt chưa xử lý. Bạn chỉ gửi được yêu cầu khác "
            + "khi yêu cầu đó đã được rút hoặc bị từ chối.";
    static final String STATE_CHANGED = "Trạng thái đã thay đổi, vui lòng tải lại.";

    @BeforeEach
    void sentContract() {
        jdbc.update("update contract set sent_at = now(), notice_days = 30 where id = ?", contractId);
        jdbc.update("delete from notification_outbox");
    }

    String path(String side) {
        return "/api/" + side + "/contracts/" + contractId + "/termination-requests";
    }

    ResultActions request(String token, String side, String kind, String reason, LocalDate date) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("kind", kind);
        body.put("reason", reason);
        body.put("terminationDate", date == null ? null : date.toString());
        return send(token, post(path(side)), body);
    }

    long requestId(ResultActions r) throws Exception {
        return id(r.andExpect(status().isOk()), "$.contract.terminationRequests[0].id");
    }

    ResultActions act(String token, String side, long requestId, String action) throws Exception {
        return send(token, post(path(side) + "/" + requestId + "/" + action), Map.of("reason", "Không đồng ý ngày đề xuất"));
    }

    String contractStatus() {
        return jdbc.queryForObject("select status from contract where id = ?", String.class, contractId);
    }

    List<String> events(String event) {
        return jdbc.queryForList("select recipient_email from notification_outbox where event_type = ? order by id",
                String.class, event);
    }

    String endDate() {
        return DATE.format(today().plusYears(1));
    }

    @Test
    @DisplayName("T9-20 đơn phương đủ ngày báo trước: TERMINATING, ngày chấm dứt, nhà cung cấp nhận thông báo")
    void unilateral() throws Exception {
        LocalDate date = today().plusDays(40);
        request(company, "company", "UNILATERAL", "Chuyển văn phòng", date).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hợp đồng HĐ-2026-0001 sẽ chấm dứt sau ngày " + DATE.format(date) + "."))
                .andExpect(jsonPath("$.contract.status").value("TERMINATING"))
                .andExpect(jsonPath("$.contract.terminationDate").value(date.toString()))
                .andExpect(jsonPath("$.contract.lastServiceDate").value(date.toString()))
                .andExpect(jsonPath("$.contract.terminationRequests[0].status").value("ACCEPTED"))
                .andExpect(jsonPath("$.contract.terminationRequests[0].side").value("COMPANY"));
        assertThat(events("CONTRACT_TERMINATION_NOTICE")).containsExactly("tam@phucloc.vn");
        as(supplier, get("/api/supplier/contracts/{id}", contractId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.terminationRequests[0].kind").value("UNILATERAL"));
    }

    @Test
    @DisplayName("T9-21 T9-22 T9-23 đơn phương chưa đủ ngày báo trước; thiếu lý do, lý do quá dài; ngày chấm dứt sai")
    void requestValidation() throws Exception {
        request(company, "company", "UNILATERAL", "Lý do", today().plusDays(10)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Hợp đồng quy định báo trước 30 ngày. Ngày chấm dứt sớm nhất là "
                        + DATE.format(today().plusDays(30)) + "."));
        request(company, "company", "AGREEMENT", "  ", today().plusDays(10)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Vui lòng nhập lý do chấm dứt."));
        request(company, "company", "AGREEMENT", "x".repeat(1001), today().plusDays(10)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Lý do tối đa 1000 ký tự."));
        String range = "Ngày chấm dứt phải từ ngày mai trở đi và trước ngày kết thúc hợp đồng (" + endDate() + ").";
        for (LocalDate bad : List.of(today(), today().plusYears(1), today().plusYears(2))) {
            request(company, "company", "AGREEMENT", "Lý do", bad).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail").value(range));
        }
        request(company, "company", "AGREEMENT", "Lý do", null).andExpect(status().isBadRequest());
        request(company, "company", null, "Lý do", today().plusDays(10)).andExpect(status().isBadRequest());
        assertThat(contractStatus()).isEqualTo("ACTIVE");
    }

    @Test
    @DisplayName("T9-24 đã có đề xuất đang mở hoặc hợp đồng đã TERMINATING: 409 câu 4.4")
    void oneOpenRequest() throws Exception {
        requestId(request(supplier, "supplier", "AGREEMENT", "Lý do", today().plusDays(5)));
        request(company, "company", "UNILATERAL", "Lý do", today().plusDays(40)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(OPEN_REQUEST));
        jdbc.update("update contract_termination_request set status = 'WITHDRAWN'");
        request(company, "company", "UNILATERAL", "Lý do", today().plusDays(40)).andExpect(status().isOk());
        request(supplier, "supplier", "AGREEMENT", "Lý do", today().plusDays(5)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(OPEN_REQUEST));
    }

    @Test
    @DisplayName("T9-25 T9-26 đề xuất thỏa thuận không xét ngày báo trước, bên kia xác nhận thì TERMINATING")
    void agreement() throws Exception {
        LocalDate date = today().plusDays(5);
        long r = requestId(request(supplier, "supplier", "AGREEMENT", "Đổi bếp", date)
                .andExpect(jsonPath("$.message").value("Đã gửi đề xuất chấm dứt hợp đồng HĐ-2026-0001."))
                .andExpect(jsonPath("$.contract.status").value("ACTIVE")));
        assertThat(events("CONTRACT_TERMINATION_PROPOSED")).containsExactly("lan@anphat.vn");
        act(company, "company", r, "accept").andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hợp đồng HĐ-2026-0001 sẽ chấm dứt sau ngày " + DATE.format(date) + "."))
                .andExpect(jsonPath("$.contract.status").value("TERMINATING"))
                .andExpect(jsonPath("$.contract.terminationRequests[0].status").value("ACCEPTED"));
        assertThat(events("CONTRACT_TERMINATION_ACCEPTED")).containsExactly("tam@phucloc.vn");
    }

    @Test
    @DisplayName("T9-27 T9-30 xác nhận khi ngày đề xuất đã qua: 409 câu 3a.4.1; bên đề xuất tự xác nhận: 409")
    void acceptChecks() throws Exception {
        long r = requestId(request(supplier, "supplier", "AGREEMENT", "Đổi bếp", today().plusDays(2)));
        act(supplier, "supplier", r, "accept").andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(STATE_CHANGED));
        act(supplier, "supplier", r, "reject").andExpect(status().isConflict());
        at(today().plusDays(2).atTime(8, 0));
        act(company, "company", r, "accept").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ngày chấm dứt đề xuất đã qua. Bên đề xuất cần rút và gửi đề xuất mới."));
        assertThat(contractStatus()).isEqualTo("ACTIVE");
    }

    @Test
    @DisplayName("T9-28 bên kia từ chối có lý do: REJECTED, hợp đồng ACTIVE, bên đề xuất nhận thông báo; thiếu lý do: 400")
    void reject() throws Exception {
        long r = requestId(request(supplier, "supplier", "AGREEMENT", "Đổi bếp", today().plusDays(5)));
        send(company, post(path("company") + "/" + r + "/reject"), Map.of("reason", " ")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Vui lòng nhập lý do từ chối."));
        act(company, "company", r, "reject").andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã từ chối đề xuất."))
                .andExpect(jsonPath("$.contract.status").value("ACTIVE"))
                .andExpect(jsonPath("$.contract.terminationRequests[0].status").value("REJECTED"))
                .andExpect(jsonPath("$.contract.terminationRequests[0].responseReason").value("Không đồng ý ngày đề xuất"));
        assertThat(events("CONTRACT_TERMINATION_REJECTED")).containsExactly("tam@phucloc.vn");
        request(supplier, "supplier", "UNILATERAL", "Đổi bếp", today().plusDays(31)).andExpect(status().isOk());
    }

    @Test
    @DisplayName("T9-29 bên đề xuất rút đề xuất; bên kia gọi rút: 409")
    void withdrawProposal() throws Exception {
        long r = requestId(request(supplier, "supplier", "AGREEMENT", "Đổi bếp", today().plusDays(5)));
        act(company, "company", r, "withdraw").andExpect(status().isConflict());
        act(supplier, "supplier", r, "withdraw").andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã rút đề xuất."))
                .andExpect(jsonPath("$.contract.terminationRequests[0].status").value("WITHDRAWN"));
        assertThat(events("CONTRACT_TERMINATION_WITHDRAWN")).containsExactly("lan@anphat.vn");
        act(company, "company", r, "accept").andExpect(status().isConflict());
    }

    @Test
    @DisplayName("T9-31 T9-32 rút lại thông báo đơn phương trước ngày chấm dứt; bên kia rút hoặc rút vào ngày chấm dứt: 409")
    void withdrawNotice() throws Exception {
        LocalDate date = today().plusDays(40);
        long r = requestId(request(company, "company", "UNILATERAL", "Chuyển văn phòng", date));
        act(supplier, "supplier", r, "withdraw").andExpect(status().isConflict());
        act(company, "company", r, "withdraw").andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã rút lại thông báo chấm dứt. Hợp đồng HĐ-2026-0001 tiếp tục hiệu lực."))
                .andExpect(jsonPath("$.contract.status").value("ACTIVE"))
                .andExpect(jsonPath("$.contract.terminationDate").isEmpty());
        assertThat(events("CONTRACT_TERMINATION_WITHDRAWN")).containsExactly("tam@phucloc.vn");
        long again = requestId(request(company, "company", "UNILATERAL", "Chuyển văn phòng", date));
        at(date.atTime(8, 0));
        act(company, "company", again, "withdraw").andExpect(status().isConflict());
    }

    @Test
    @DisplayName("T9-33 tác vụ: TERMINATING sang TERMINATED từ ngày sau ngày chấm dứt, hủy lượt đặt sau ngày đó, báo nhân viên và hai bên")
    void terminatedByJob() throws Exception {
        LocalDate tuesday = monday.plusDays(1);
        openFor(tuesday);
        book(employee, tuesday, dishM01).andExpect(status().isCreated());
        jdbc.update("update contract set status = 'TERMINATING', termination_date = ? where id = ?", monday, contractId);
        at(tuesday.atTime(0, 1));
        jobs.transitionStatuses();
        jobs.transitionStatuses();
        assertThat(contractStatus()).isEqualTo("TERMINATED");
        assertThat(jdbc.queryForObject("select status from meal_registration where service_date = ?", String.class, tuesday))
                .isEqualTo("CANCELLED");
        assertThat(events("BOOKING_CANCELLED_BY_CONTRACT")).containsExactly("minh@anphat.vn");
        assertThat(events("CONTRACT_TERMINATED")).containsExactlyInAnyOrder("lan@anphat.vn", "tam@phucloc.vn");
    }

    @Test
    @DisplayName("T9-34 từ lúc TERMINATING: ca của ngày sau ngày chấm dứt không mở, không đặt được món")
    void noServiceAfterTermination() throws Exception {
        LocalDate tuesday = monday.plusDays(1);
        jdbc.update("update contract set status = 'TERMINATING', termination_date = ? where id = ?", monday, contractId);
        openFor(tuesday);
        assertThat(jdbc.queryForObject("select opened from shift_day where id = ?", Boolean.class, day(tuesday, lunchShift)))
                .isFalse();
        book(employee, tuesday, dishM01).andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("T9-35 chốt đơn khi hợp đồng đã CANCELLED: không tạo đơn, lượt đặt bị hủy")
    void closeSkipsCancelledContract() throws Exception {
        LocalDate tuesday = monday.plusDays(1);
        openFor(tuesday);
        book(employee, tuesday, dishM01).andExpect(status().isCreated());
        jdbc.update("update contract set status = 'CANCELLED' where id = ?", contractId);
        at(tuesday.atTime(9, 1));
        jobs.closeShifts();
        assertThat(jdbc.queryForObject("select count(*) from meal_order where service_date = ?", Integer.class, tuesday)).isZero();
        assertThat(jdbc.queryForObject("select status from meal_registration where service_date = ?", String.class, tuesday))
                .isEqualTo("CANCELLED");
        assertThat(events("BOOKING_CANCELLED_BY_CONTRACT")).containsExactly("minh@anphat.vn");
    }

    @Test
    @DisplayName("T9-36 nhắc hết hạn một lần khi còn từ 1 đến 30 ngày, kể cả chạy bù; còn 31 ngày thì chưa nhắc")
    void expiryReminder() {
        jdbc.update("update contract set end_date = ? where id = ?", today().plusDays(31), contractId);
        jobs.transitionStatuses();
        assertThat(events("CONTRACT_EXPIRY_REMINDER")).isEmpty();
        jdbc.update("update contract set end_date = ? where id = ?", today().plusDays(30), contractId);
        jobs.transitionStatuses();
        jobs.transitionStatuses();
        assertThat(events("CONTRACT_EXPIRY_REMINDER")).containsExactlyInAnyOrder("lan@anphat.vn", "tam@phucloc.vn");
        jdbc.update("update contract set end_date = ?, expiry_reminded_at = null where id = ?", today().plusDays(10), contractId);
        jdbc.update("delete from notification_outbox");
        jobs.transitionStatuses();
        assertThat(events("CONTRACT_EXPIRY_REMINDER")).hasSize(2);
    }

    @Test
    @DisplayName("T9-37 ACTIVE quá ngày kết thúc: EXPIRED, hai bên nhận thông báo")
    void expired() {
        jdbc.update("update contract set end_date = ?, expiry_reminded_at = now() where id = ?", today().minusDays(1), contractId);
        jobs.transitionStatuses();
        assertThat(contractStatus()).isEqualTo("EXPIRED");
        assertThat(events("CONTRACT_EXPIRED")).containsExactlyInAnyOrder("lan@anphat.vn", "tam@phucloc.vn");
    }

    @Test
    @DisplayName("T9-38 đề xuất hủy hợp đồng CONFIRMED, bên kia xác nhận: CANCELLED, lượt đặt bị hủy, hai bên nhận thông báo")
    void cancelConfirmed() throws Exception {
        LocalDate tuesday = monday.plusDays(1);
        openFor(tuesday);
        book(employee, tuesday, dishM01).andExpect(status().isCreated());
        jdbc.update("update contract set status = 'CONFIRMED' where id = ?", contractId);
        send(company, post(path("company")), Map.of("kind", "CANCEL", "reason", " ")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Vui lòng nhập lý do hủy."));
        long r = requestId(send(company, post(path("company")), Map.of("kind", "CANCEL", "reason", "Ghi nhầm địa chỉ"))
                .andExpect(jsonPath("$.message").value("Đã gửi đề xuất hủy hợp đồng HĐ-2026-0001.")));
        assertThat(events("CONTRACT_CANCEL_PROPOSED")).containsExactly("tam@phucloc.vn");
        act(supplier, "supplier", r, "accept").andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã hủy hợp đồng HĐ-2026-0001."))
                .andExpect(jsonPath("$.contract.status").value("CANCELLED"))
                .andExpect(jsonPath("$.contract.cancelReason").value("Ghi nhầm địa chỉ"));
        assertThat(jdbc.queryForObject("select status from meal_registration where service_date = ?", String.class, tuesday))
                .isEqualTo("CANCELLED");
        assertThat(events("BOOKING_CANCELLED_BY_CONTRACT")).containsExactly("minh@anphat.vn");
        assertThat(events("CONTRACT_CANCELLED")).containsExactlyInAnyOrder("lan@anphat.vn", "tam@phucloc.vn");
    }

    @Test
    @DisplayName("T9-39 T9-40 từ chối đề xuất hủy giữ CONFIRMED; xác nhận hủy khi đã ACTIVE: 409; sai loại theo trạng thái: 409")
    void cancelChecks() throws Exception {
        request(company, "company", "CANCEL", "Lý do", null).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(STATE_CHANGED));
        jdbc.update("update contract set status = 'CONFIRMED' where id = ?", contractId);
        request(company, "company", "AGREEMENT", "Lý do", today().plusDays(5)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(STATE_CHANGED));
        long r = requestId(request(supplier, "supplier", "CANCEL", "Lý do", null));
        act(company, "company", r, "reject").andExpect(status().isOk());
        assertThat(contractStatus()).isEqualTo("CONFIRMED");
        long again = requestId(request(supplier, "supplier", "CANCEL", "Lý do", null));
        jdbc.update("update contract set status = 'ACTIVE' where id = ?", contractId);
        act(company, "company", again, "accept").andExpect(status().isConflict()).andExpect(jsonPath("$.detail")
                .value("Hợp đồng đã có hiệu lực nên không hủy được. Vui lòng dùng chức năng chấm dứt hợp đồng."));
    }

    @Test
    @DisplayName("T9-42 T9-43 T9-44 kết thúc quan hệ: còn hợp đồng chưa kết thúc thì 409; xong thì ENDED, bảng giá PENDING bị hủy, nháp không sửa được")
    void endPartnership() throws Exception {
        String end = "/api/company/partners/" + partnershipId + "/end";
        as(company, post(end)).andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value("Hai bên còn hợp đồng "
                + "chưa kết thúc (HĐ-2026-0001). Chỉ kết thúc quan hệ hợp tác khi không còn hợp đồng nào đang soạn, chờ xác "
                + "nhận, chờ hiệu lực hoặc hiệu lực."));
        jdbc.update("update contract set status = 'EXPIRED' where id = ?", contractId);
        long pending = version(3, null, "PENDING");
        long draft = version(4, null, "DRAFT");
        String name = jdbc.queryForObject("select display_name from supplier where id = ?", String.class, supplierId);
        as(company, post(end)).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã kết thúc quan hệ hợp tác với " + name + "."));
        assertThat(jdbc.queryForObject("select status from partnership where id = ?", String.class, partnershipId)).isEqualTo("ENDED");
        assertThat(jdbc.queryForObject("select status from price_list_version where id = ?", String.class, pending))
                .isEqualTo("CANCELLED");
        assertThat(events("PARTNERSHIP_ENDED")).containsExactly("tam@phucloc.vn");
        as(company, get("/api/company/partners")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        send(supplier, put("/api/supplier/price-lists/{id}", draft), Map.of("prices", List.of()))
                .andExpect(status().isConflict());
        as(supplier, post("/api/supplier/partners/{p}/end", partnershipId)).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("T9-71 endpoint của 9b: không token 401, nhân viên 403, nhà cung cấp khác 404")
    void access() throws Exception {
        mvc.perform(post(path("company"))).andExpect(status().isUnauthorized());
        request(employee, "company", "AGREEMENT", "Lý do", today().plusDays(5)).andExpect(status().isForbidden());
        request(otherSupplier, "supplier", "AGREEMENT", "Lý do", today().plusDays(5)).andExpect(status().isNotFound());
        long r = requestId(request(supplier, "supplier", "AGREEMENT", "Lý do", today().plusDays(5)));
        act(otherSupplier, "supplier", r, "withdraw").andExpect(status().isNotFound());
        as(otherSupplier, post("/api/supplier/partners/{p}/end", partnershipId)).andExpect(status().isNotFound());
        as(company, post(path("company") + "/999999/accept")).andExpect(status().isNotFound());
    }
}
