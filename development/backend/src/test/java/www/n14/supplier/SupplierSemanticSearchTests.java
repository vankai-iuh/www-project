package www.n14.supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.contains;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import www.n14.service.menu.MealPackageService;
import www.n14.service.supplier.SupplierSearchDataChanged;
import www.n14.entity.supplier.Supplier;
import www.n14.service.supplier.SemanticResultCache;
import www.n14.service.supplier.SupplierEmbeddingService;
import www.n14.service.supplier.SupplierEmbeddingService.SyncResult;
import www.n14.support.IntegrationTest;

/**
 * Tìm kiếm ngữ nghĩa (hướng dẫn, bước 6 đến 9) với VectorStore giả: không cần Ollama, Qdrant. @MockitoBean tạo một
 * bean VectorStore nên SupplierVectorIndex.available() là true dù cấu hình test tắt Spring AI.
 */
@RecordApplicationEvents
class SupplierSemanticSearchTests extends IntegrationTest {

    static final String SEARCH = "/api/public/suppliers";
    static final String ADMIN = "/api/admin/supplier-embeddings";

    @MockitoBean VectorStore store;
    @Autowired SupplierEmbeddingService embeddings;
    @Autowired SemanticResultCache resultCache;
    @Autowired MealPackageService packageService;
    @Autowired ApplicationEvents events;

    long ward;
    long dinner;

    @BeforeEach
    void setUp() {
        resultCache.clear();                          // bean dùng chung giữa các test
        ward = ward("Phường Linh Trung", "TP. Hồ Chí Minh");
        dinner = jdbc.queryForObject("insert into meal_type (name) values ('Tối') returning id", Long.class);
    }

    long supplier(String displayName, boolean vegetarian) {
        long id = jdbc.queryForObject("insert into supplier (legal_name, display_name, status, min_capacity, "
                + "max_capacity, serves_savory, serves_vegetarian, search_text) values (?, ?, 'VERIFIED', 10, 500, "
                + "true, ?, ?) returning id", Long.class, "Công ty " + displayName, displayName, vegetarian,
                Supplier.searchKey(displayName) + " " + Supplier.searchKey("Công ty " + displayName));
        jdbc.update("insert into supplier_ward (supplier_id, ward_id) values (?, ?)", id, ward);
        jdbc.update("insert into supplier_meal_type (supplier_id, meal_type_id) values (?, ?)", id, dinner);
        return id;
    }

    static Document hit(long supplierId, double score) {
        return Document.builder().id(UUID.randomUUID().toString()).text("x")
                .metadata(Map.of("supplierId", String.valueOf(supplierId))).score(score).build();
    }

    @Test
    void nameMatchesComeFirstThenMeaningAndHiddenSuppliersAreDropped() throws Exception {
        long byName = supplier("Bếp Chay Tối", true);
        long byMeaning = supplier("An Lạc", true);
        long hidden = supplier("Chờ Xác Minh", true);
        jdbc.update("update supplier set status = 'PENDING_VERIFICATION' where id = ?", hidden);
        when(store.similaritySearch(any(SearchRequest.class)))
                .thenReturn(List.of(hit(hidden, 0.9), hit(byMeaning, 0.8), hit(byName, 0.7)));

        mvc.perform(get(SEARCH).param("q", "chay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].id").value(contains((int) byName, (int) byMeaning)))
                .andExpect(jsonPath("$.totalItems").value(2));
    }

    @Test
    void interpretFalseMatchesTextOnlyWithoutMeaningCandidates() throws Exception {
        long byName = supplier("Bếp Chay Tối", true);
        long byMeaning = supplier("An Lạc", true);
        when(store.similaritySearch(any(SearchRequest.class))).thenReturn(List.of(hit(byMeaning, 0.9)));

        mvc.perform(get(SEARCH).param("q", "chay").param("interpret", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].id").value(contains((int) byName)));
        verify(store, never()).similaritySearch(any(SearchRequest.class));
    }

    @Test
    void vectorStoreFailureFallsBackToNameMatch() throws Exception {
        long byName = supplier("Bếp Chay Tối", true);
        supplier("An Lạc", true);
        when(store.similaritySearch(any(SearchRequest.class))).thenThrow(new IllegalStateException("Qdrant down"));

        mvc.perform(get(SEARCH).param("q", "chay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].id").value(contains((int) byName)));
    }

    @Test
    void syncEmbedsOnceThenSkipsAndDeletesWhenHidden() {
        long id = supplier("Bếp Xanh", true);

        assertThat(embeddings.syncIds(List.of(id))).isEqualTo(new SyncResult(1, 0, 0, 0));
        assertThat(jdbc.queryForObject("select embedding_hash is not null from supplier where id = ?",
                Boolean.class, id)).isTrue();
        assertThat(embeddings.syncIds(List.of(id))).isEqualTo(new SyncResult(0, 0, 1, 0));

        jdbc.update("update supplier set status = 'PENDING_VERIFICATION' where id = ?", id);
        assertThat(embeddings.syncIds(List.of(id))).isEqualTo(new SyncResult(0, 1, 0, 0));
        verify(store).delete(anyList());
        assertThat(jdbc.queryForObject("select embedding_hash from supplier where id = ?", String.class, id))
                .isNull();
    }

    @Test
    void failedWriteIsRecordedAndRetried() {
        long id = supplier("Bếp Xanh", true);
        doThrow(new IllegalStateException("Ollama down")).when(store).add(anyList());

        assertThatThrownBy(() -> embeddings.syncIds(List.of(id))).hasMessage("Ollama down");
        assertThat(jdbc.queryForObject("select embedding_error from supplier where id = ?", String.class, id))
                .isEqualTo("Ollama down");

        org.mockito.Mockito.reset(store);
        assertThat(embeddings.syncIds(List.of(id)).embedded()).isEqualTo(1);
        assertThat(jdbc.queryForObject("select embedding_error from supplier where id = ?", String.class, id))
                .isNull();
    }

    @Test
    void adminSeesStatusAndOthersAreForbidden() throws Exception {
        long id = supplier("Bếp Xanh", true);
        supplier("An Lạc", true);
        embeddings.syncIds(List.of(id));
        String admin = bearer(platformAdmin("admin@n14.vn"));
        String company = bearer(companyAccount("lan@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));

        mvc.perform(get(ADMIN).header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(true))
                .andExpect(jsonPath("$.visible").value(2))
                .andExpect(jsonPath("$.upToDate").value(1))
                .andExpect(jsonPath("$.pending").value(1));
        mvc.perform(get(ADMIN + "/" + id).header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(jsonPath("$.upToDate").value(true));
        mvc.perform(post(ADMIN + "/sync").param("supplierId", String.valueOf(id))
                        .header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skipped").value(1));
        mvc.perform(get(ADMIN).header(HttpHeaders.AUTHORIZATION, company)).andExpect(status().isForbidden());
        verify(store, never()).similaritySearch(any(SearchRequest.class));
    }

    @Test
    void deletingSamplePackagePublishesEventAfterCommit() {
        long id = supplier("Bếp Xanh", true);
        long pkg = jdbc.queryForObject("insert into meal_package (code, name, status, supplier_id) values "
                + "('G01', 'Gói G01', 'ACTIVE', ?) returning id", Long.class, id);

        packageService.delete(id, pkg);

        assertThat(events.stream(SupplierSearchDataChanged.class)).containsExactly(new SupplierSearchDataChanged(id));
    }
}
