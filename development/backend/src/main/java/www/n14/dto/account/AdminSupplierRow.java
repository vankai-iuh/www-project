package www.n14.dto.account;

import java.time.Instant;
import www.n14.entity.supplier.Supplier;
import www.n14.entity.supplier.SupplierStatus;

/** Một dòng trang Nhà cung cấp của quản trị nền tảng; verifiedAt null khi chưa xác minh. */
public record AdminSupplierRow(long id, String legalName, String taxCode, Instant verifiedAt, SupplierStatus status) {

    public static AdminSupplierRow from(Supplier s) {
        return new AdminSupplierRow(s.getId(), s.getLegalName(), s.getTaxCode(), s.getVerifiedAt(), s.getStatus());
    }
}
