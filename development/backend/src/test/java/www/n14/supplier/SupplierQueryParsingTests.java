package www.n14.supplier;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import www.n14.entity.supplier.Supplier;
import www.n14.service.supplier.ParsedQuery;
import www.n14.service.supplier.SearchQueryParser;
import www.n14.support.IntegrationTest;

/** Tìm kiếm ngữ nghĩa, bước 11: bộ lọc model chat tách được áp như bộ lọc trên form; form được ưu tiên. */
class SupplierQueryParsingTests extends IntegrationTest {

    static final String SEARCH = "/api/public/suppliers";
    static final String QUERY = "suất chay cho 300 người ca tối";

    @MockitoBean SearchQueryParser parser;

    long ward;
    long dinner;
    long lunch;

    @BeforeEach
    void setUp() {
        ward = ward("Phường Linh Trung", "TP. Hồ Chí Minh");
        lunch = jdbc.queryForObject("insert into meal_type (name) values ('Trưa') returning id", Long.class);
        dinner = jdbc.queryForObject("insert into meal_type (name) values ('Tối') returning id", Long.class);
        when(parser.available()).thenReturn(true);
    }

    long supplier(String name, int maxCapacity, boolean vegetarian, long mealType) {
        long id = jdbc.queryForObject("insert into supplier (legal_name, display_name, status, min_capacity, "
                + "max_capacity, serves_savory, serves_vegetarian, search_text) values (?, ?, 'VERIFIED', 10, ?, "
                + "true, ?, ?) returning id", Long.class, "Công ty " + name, name, maxCapacity, vegetarian,
                Supplier.searchKey(name));
        jdbc.update("insert into supplier_ward (supplier_id, ward_id) values (?, ?)", id, ward);
        jdbc.update("insert into supplier_meal_type (supplier_id, meal_type_id) values (?, ?)", id, mealType);
        return id;
    }

    @Test
    void parsedFiltersAreAppliedAndReturned() throws Exception {
        long match = supplier("Bếp Xanh", 500, true, dinner);
        supplier("Bếp Mặn", 500, false, dinner);
        supplier("Bếp Nhỏ", 100, true, dinner);
        supplier("Bếp Trưa", 500, true, lunch);
        when(parser.parse(eq(QUERY), anyList())).thenReturn(new ParsedQuery(300, null, true, "Tối", ""));

        mvc.perform(get(SEARCH).param("q", QUERY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].id").value(contains((int) match)))
                .andExpect(jsonPath("$.interpreted.minCapacity").value(300))
                .andExpect(jsonPath("$.interpreted.vegetarian").value(true))
                .andExpect(jsonPath("$.interpreted.mealTypeName").value("Tối"))
                .andExpect(jsonPath("$.interpreted.keywords").value(nullValue()));
    }

    @Test
    void formValueWinsOverParsedValue() throws Exception {
        long big = supplier("Bếp Xanh", 500, true, dinner);
        long small = supplier("Bếp Nhỏ", 100, true, dinner);
        when(parser.parse(eq(QUERY), anyList())).thenReturn(new ParsedQuery(300, null, true, "Tối", ""));

        // Chưa có giá mẫu nên sắp theo tên: "Bếp Nhỏ" trước "Bếp Xanh".
        mvc.perform(get(SEARCH).param("q", QUERY).param("minCapacity", "50").param("sort", "price_asc"))
                .andExpect(jsonPath("$.items[*].id").value(contains((int) small, (int) big)));
    }

    @Test
    void interpretFalseSkipsModelAndImplausibleValuesAreIgnored() throws Exception {
        long byName = supplier("Bếp Chay Tối", 500, true, dinner);

        mvc.perform(get(SEARCH).param("q", "chay").param("interpret", "false"))
                .andExpect(jsonPath("$.items[*].id").value(contains((int) byName)))
                .andExpect(jsonPath("$.interpreted").value(nullValue()));
        verify(parser, never()).parse(anyString(), anyList());

        when(parser.parse(eq("chay"), anyList())).thenReturn(new ParsedQuery(35000, null, null, null, "chay"));
        mvc.perform(get(SEARCH).param("q", "chay"))
                .andExpect(jsonPath("$.items[*].id").value(contains((int) byName)))
                .andExpect(jsonPath("$.interpreted").value(nullValue()));
    }
}
