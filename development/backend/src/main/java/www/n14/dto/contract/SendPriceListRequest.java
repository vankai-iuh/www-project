package www.n14.dto.contract;

/** UC-16 luồng 5b: confirmDroppedPackages đúng khi nhà cung cấp đã đồng ý cảnh báo câu 5b.2. */
public record SendPriceListRequest(boolean confirmDroppedPackages) {
}
