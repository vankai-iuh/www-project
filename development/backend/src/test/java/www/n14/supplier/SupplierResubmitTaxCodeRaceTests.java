package www.n14.supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import www.n14.config.StorageProperties;
import www.n14.repository.supplier.SupplierRepository;
import www.n14.support.IntegrationTest;

/**
 * UC-11 ngoại lệ 1a.2.1 khi hai nhà cung cấp đổi sang cùng mã số thuế gần như cùng lúc: bước kiểm của service đã qua
 * (spy trả false, giả lập nhà cung cấp kia commit ngay sau đó) nên chỉ mục ux_supplier_tax_code chặn ở CSDL.
 * Phải trả 400 kèm errors.taxCode, không phải 409 câu chung, và không ghi gì.
 */
class SupplierResubmitTaxCodeRaceTests extends IntegrationTest {

    private static final byte[] PDF = "%PDF-1.4\n%giay\n".getBytes(StandardCharsets.US_ASCII);

    @Autowired StorageProperties storage;
    @MockitoSpyBean SupplierRepository suppliers;

    long supplierId;
    String supplier;

    @BeforeEach
    void setUp() {
        supplierId = jdbc.queryForObject("insert into supplier (legal_name, tax_code, status) values "
                + "('Công ty Phúc Lộc', '0301234567', 'PENDING_VERIFICATION') returning id", Long.class);
        long account = jdbc.queryForObject("insert into user_account (account_type, email, full_name, status, "
                + "supplier_id) values ('SUPPLIER', 'tam@phucloc.vn', 'Trần Văn Tâm', 'ACTIVE', ?) returning id",
                Long.class, supplierId);
        supplier = bearer(account);
        jdbc.update("insert into verification_submission (supplier_id, status, submitted_at, reason, "
                + "business_license_file_key, business_license_file_name) values (?, 'NEEDS_INFO', ?, 'Mờ', "
                + "'registration/x.pdf', 'gp.pdf')", supplierId, Timestamp.from(clock.instant()));
        jdbc.update("insert into supplier (legal_name, tax_code, status) values "
                + "('Bếp Xanh', '0307654321', 'PENDING_VERIFICATION')");
        doReturn(false).when(suppliers).existsByTaxCodeAndIdNot(anyString(), anyLong());
    }

    private long storedFiles() throws IOException {
        Path dir = storage.root().resolve("verification");
        if (!Files.isDirectory(dir)) {
            return 0;
        }
        try (Stream<Path> s = Files.list(dir)) {
            return s.count();
        }
    }

    @Test
    void taxCodeTakenAtCommitGivesFieldErrorAndWritesNothing() throws Exception {
        long filesBefore = storedFiles();
        mvc.perform(multipart("/api/supplier/verification/resubmit")
                        .file(new MockMultipartFile("businessLicense", "moi.pdf", "application/pdf", PDF))
                        .param("legalName", "Công ty Phúc Lộc mới").param("taxCode", "0307654321")
                        .header(HttpHeaders.AUTHORIZATION, supplier))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Vui lòng kiểm tra lại các trường được đánh dấu."))
                .andExpect(jsonPath("$.errors.taxCode").value("Mã số thuế đã được đăng ký."));

        assertThat(jdbc.queryForMap("select legal_name, tax_code from supplier where id = ?", supplierId))
                .containsEntry("legal_name", "Công ty Phúc Lộc").containsEntry("tax_code", "0301234567");
        assertThat(jdbc.queryForObject("select count(*) from verification_submission", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from notification_outbox", Integer.class)).isZero();
        assertThat(storedFiles()).isEqualTo(filesBefore);
    }
}
