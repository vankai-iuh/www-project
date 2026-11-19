package www.n14.entity.account;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import www.n14.entity.supplier.Supplier;

/** Giai đoạn 1 mỗi NCC có một tài khoản Admin NCC (ADR-006); cột role dùng ở giai đoạn 2. */
@Entity
@DiscriminatorValue("SUPPLIER")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SupplierUserAccount extends UserAccount {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Override
    public List<String> roles() {
        return List.of("SUPPLIER_ADMIN");
    }

    @Override
    public String organizationName() {
        String name = supplier.getDisplayName();
        return name != null ? name : supplier.getLegalName();
    }
}
