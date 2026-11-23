package www.n14.dto.supplier;

import java.util.List;
import www.n14.dto.account.WardResponse;

/** UC-12: một trang kết quả; defaultWard là Phường/Xã công ty với Admin doanh nghiệp, null với người khác (BR-12.2). */
public record SupplierSearchResponse(List<SupplierCard> items, int page, int totalPages, long totalItems,
        WardResponse defaultWard) {
}
