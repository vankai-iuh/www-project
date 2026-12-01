package www.n14.service.supplier;

/**
 * Dữ liệu dùng cho tìm kiếm ngữ nghĩa của nhà cung cấp vừa đổi. Phát trong giao dịch đang lưu;
 * chỉ mang mã, người nhận tự đọc trạng thái mới nhất.
 */
public record SupplierSearchDataChanged(long supplierId) {
}
