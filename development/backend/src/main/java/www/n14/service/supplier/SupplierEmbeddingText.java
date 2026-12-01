package www.n14.service.supplier;

import www.n14.security.SecureTokens;

import java.util.List;


/**
 * Đoạn mô tả một nhà cung cấp đem đi embedding. Chỉ dữ liệu đã công khai trên
 * hồ sơ (UC-12 bước 6); không thêm liên hệ, mã số thuế, ngân hàng món.
 */
public record SupplierEmbeddingText(
        long supplierId, String displayName, String legalName, List<String> mealTypes,
        boolean servesSavory, boolean servesVegetarian, Integer minCapacity, Integer maxCapacity,
        Integer dailyOutput, List<String> deliveryWards, List<String> samplePackages) {

    public String text() {
        StringBuilder b = new StringBuilder();
        b.append("Nhà cung cấp suất ăn công nghiệp ").append(displayName).append('.');
        if (legalName != null)
            b.append(" Tên pháp lý: ").append(legalName).append('.');
        b.append(" Phục vụ các ca: ").append(String.join(", ", mealTypes)).append('.');
        b.append(servesVegetarian ? " Có suất chay." : " Không có suất chay.");
        if (servesSavory)
            b.append(" Có suất mặn.");
        b.append(" Quy mô phục vụ từ ").append(minCapacity).append(" đến ").append(maxCapacity).append(" suất.");
        if (dailyOutput != null)
            b.append(" Sản lượng bếp ").append(dailyOutput).append(" suất mỗi ngày.");
        b.append(" Giao hàng tới: ").append(String.join(", ", deliveryWards)).append('.');
        samplePackages.forEach(p -> b.append(" Gói suất mẫu ").append(p).append('.'));
        return b.toString();
    }

    /** Bản băm để xác định khi đổi mô hình thì mọi bản băm cũ đều lệch và được ghi lại. */
    public String hash(String model) {
        return SecureTokens.sha256(model + "\n" + text());
    }
}
