package www.n14.dto.supplier;

import java.util.List;
import www.n14.dto.account.WardResponse;

/**
 * UC-12: một trang kết quả; defaultWard là Phường/Xã công ty với Admin doanh nghiệp, null với người khác (BR-12.2).
 * interpreted là cách model chat hiểu câu tìm kiếm (hướng dẫn tìm kiếm ngữ nghĩa, bước 11), null khi không dùng.
 */
public record SupplierSearchResponse(List<SupplierCard> items, int page, int totalPages, long totalItems,
        WardResponse defaultWard, SearchInterpretation interpreted) {
}
