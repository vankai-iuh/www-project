package www.n14.supplier;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import www.n14.dto.supplier.SearchInterpretation;
import www.n14.entity.menu.MealType;
import www.n14.service.supplier.ParsedQuery;
import www.n14.service.supplier.SearchQueryParser;

/** Tìm kiếm ngữ nghĩa, bước 11: kiểm lại đầu ra của model chat trước khi dùng làm bộ lọc. */
class SearchQueryParserTests {

    static final List<MealType> TYPES = List.of(type(2L, "Trưa"), type(3L, "Tối"));

    static MealType type(long id, String name) {
        MealType t = new MealType(name, LocalTime.of(8, 0), LocalTime.of(10, 0), LocalTime.of(11, 0));
        t.setId(id);
        return t;
    }

    @Test
    void keepsSensibleValuesAndMapsMealTypeByName() {
        SearchInterpretation i = SearchQueryParser.interpret(
                new ParsedQuery(300, 40000, true, "tối", " công nhân "), TYPES);

        assertThat(i).isEqualTo(new SearchInterpretation(300, BigDecimal.valueOf(40000), true, 3L, "Tối",
                "công nhân"));
    }

    @Test
    void dropsImplausibleNumbersUnknownMealTypeAndFalseVegetarian() {
        // "35 nghìn một phần" hiểu nhầm thành 35000 suất: bị bỏ, và không còn bộ lọc nào nên trả null.
        assertThat(SearchQueryParser.interpret(new ParsedQuery(35000, null, false, "Khuya", "cơm"), TYPES)).isNull();
        assertThat(SearchQueryParser.interpret(new ParsedQuery(null, 500, null, null, null), TYPES)).isNull();

        SearchInterpretation i = SearchQueryParser.interpret(new ParsedQuery(50, 5000000, null, null, ""), TYPES);
        assertThat(i.minCapacity()).isEqualTo(50);
        assertThat(i.maxPrice()).isNull();
        assertThat(i.keywords()).isNull();
    }
}
