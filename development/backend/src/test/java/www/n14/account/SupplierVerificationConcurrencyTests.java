package www.n14.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Timestamp;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import www.n14.repository.supplier.VerificationSubmissionRepository;
import www.n14.service.account.SupplierVerificationService;
import www.n14.support.IntegrationTest;

/**
 * NFR-14 qua khóa lạc quan (@Version trên verification_submission): hai quản trị cùng đọc một lần gửi đang chờ,
 * người commit sau thất bại. Thứ tự đọc và ghi được dàn dựng nên kết quả không phụ thuộc may rủi của luồng.
 */
class SupplierVerificationConcurrencyTests extends IntegrationTest {

    private static final String STATE_CHANGED = "Trạng thái đã thay đổi, vui lòng tải lại.";

    @Autowired SupplierVerificationService service;
    @Autowired PlatformTransactionManager txManager;
    @MockitoSpyBean VerificationSubmissionRepository submissions;

    long adminId;
    long supplierId;
    long submissionId;

    @BeforeEach
    void setUp() {
        adminId = platformAdmin("admin@nentang.vn");
        supplierId = jdbc.queryForObject("insert into supplier (legal_name, tax_code, status) values "
                + "('Công ty Phúc Lộc', '0301234567', 'PENDING_VERIFICATION') returning id", Long.class);
        jdbc.update("insert into user_account (account_type, email, full_name, status, supplier_id) values "
                + "('SUPPLIER', 'tam@phucloc.vn', 'Trần Văn Tâm', 'ACTIVE', ?)", supplierId);
        submissionId = jdbc.queryForObject("insert into verification_submission (supplier_id, status, submitted_at) "
                + "values (?, 'SUBMITTED', ?) returning id", Long.class, supplierId, Timestamp.from(clock.instant()));
    }

    private TransactionTemplate newTransaction() {
        TransactionTemplate t = new TransactionTemplate(txManager);
        t.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        return t;
    }

    /** Giao dịch B đọc trước, giao dịch A xác minh và commit, B từ chối trên dữ liệu đã cũ: B phải thất bại. */
    @Test
    void laterCommitOnStaleSubmissionFailsWithOptimisticLock() {
        assertThatThrownBy(() -> newTransaction().executeWithoutResult(b -> {
            // B nạp lần gửi và nhà cung cấp vào persistence context của mình (còn SUBMITTED, version 0).
            submissions.findById(submissionId).orElseThrow().getSupplier().getStatus();
            newTransaction().executeWithoutResult(a -> service.verify(supplierId, submissionId, adminId));
            // B vẫn thấy SUBMITTED nên qua bước kiểm trạng thái; chỉ cột version chặn được lần ghi đè.
            service.requestInfo(supplierId, submissionId, "Thiếu trang 2", adminId);
        })).isInstanceOf(ObjectOptimisticLockingFailureException.class);

        Map<String, Object> row = jdbc.queryForMap("select status, reason, version from verification_submission");
        assertThat(row).containsEntry("status", "VERIFIED").containsEntry("reason", null).containsEntry("version", 1L);
        assertThat(jdbc.queryForObject("select status from supplier", String.class)).isEqualTo("VERIFIED");
        assertThat(jdbc.queryForList("select event_type from notification_outbox", String.class))
                .containsExactly("SUPPLIER_VERIFIED");
    }

    /** Mức API: quản trị khác xác minh xen vào sau khi yêu cầu này đã đọc lần gửi; yêu cầu nhận 409 câu NFR-14. */
    @Test
    void optimisticLockFailureReturns409WithNfr14Message() throws Exception {
        // Spy trên proxy giao diện không gọi được hàm thật: đọc bằng findById (không bị stub) cùng giao dịch.
        doAnswer(invocation -> {
            Object read = submissions.findById(submissionId);
            newTransaction().executeWithoutResult(other -> jdbc.update("update verification_submission "
                    + "set status = 'NEEDS_INFO', reason = 'Thiếu', version = version + 1 where id = ?", submissionId));
            return read;
        }).when(submissions).findFirstBySupplierIdOrderBySubmittedAtDescIdDesc(anyLong());

        mvc.perform(post("/api/admin/supplier-verifications/{s}/submissions/{v}/verify", supplierId, submissionId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(STATE_CHANGED));

        assertThat(jdbc.queryForMap("select status, version from verification_submission"))
                .containsEntry("status", "NEEDS_INFO").containsEntry("version", 1L);
        assertThat(jdbc.queryForObject("select status from supplier", String.class)).isEqualTo("PENDING_VERIFICATION");
        assertThat(jdbc.queryForObject("select count(*) from notification_outbox", Integer.class)).isZero();
    }
}
