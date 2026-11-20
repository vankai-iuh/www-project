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

    /** Tài khoản chờ kích hoạt của người đăng ký nhà cung cấp (UC-02 bước 5); chưa gắn nhà cung cấp. */
    public static SupplierUserAccount pendingAdmin(String email, String passwordHash, String fullName, String phone) {
        SupplierUserAccount a = new SupplierUserAccount();
        a.setEmail(email);
        a.setPasswordHash(passwordHash);
        a.setFullName(fullName);
        a.setPhone(phone);
        a.setStatus(AccountStatus.PENDING_ACTIVATION);
        return a;
    }

    /** Kích hoạt: gắn nhà cung cấp, trở thành Admin NCC (UC-02 bước 7, BR-02.5). */
    public void activateAsAdmin(Supplier supplier) {
        this.supplier = supplier;
        setStatus(AccountStatus.ACTIVE);
    }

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
