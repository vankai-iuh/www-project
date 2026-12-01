package www.n14.supplier;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import www.n14.service.supplier.SupplierEmbeddingText;

/** Tìm kiếm ngữ nghĩa, bước 4: văn bản chỉ có dữ liệu công khai, bản băm ổn định và đổi theo mô hình. */
class SupplierEmbeddingTextTests {

    static SupplierEmbeddingText sample(String displayName) {
        return new SupplierEmbeddingText(1L, displayName, "Công ty TNHH Bếp Xanh", List.of("Trưa", "Tối"),
                true, true, 100, 500, 2000, List.of("Phường Linh Trung, TP. Hồ Chí Minh"),
                List.of("Suất thường: Phần mặn: Món mặn (chọn 1/2), Canh"));
    }

    @Test
    void textDescribesPublicProfileInVietnamese() {
        String text = sample("Bếp Xanh").text();

        assertThat(text).contains("Bếp Xanh", "Có suất chay.", "Trưa, Tối", "từ 100 đến 500 suất",
                "Phường Linh Trung", "Gói suất mẫu Suất thường");
    }

    @Test
    void hashIsStableAndChangesWithTextOrModel() {
        assertThat(sample("Bếp Xanh").hash("bge-m3")).isEqualTo(sample("Bếp Xanh").hash("bge-m3")).hasSize(64);
        assertThat(sample("Bếp Xanh").hash("bge-m3")).isNotEqualTo(sample("Bếp Lá").hash("bge-m3"));
        assertThat(sample("Bếp Xanh").hash("bge-m3")).isNotEqualTo(sample("Bếp Xanh").hash("qwen3-embedding"));
    }
}
