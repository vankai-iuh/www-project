package www.n14.entity.account;

import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Tài khoản đăng nhập (DS-04): ba lớp con lưu chung bảng user_account, cột account_type phân loại.
 * Giá trị account_type: COMPANY, SUPPLIER, PLATFORM_ADMIN.
 */
@Entity
@Table(name = "user_account")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "account_type")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;
    private String passwordHash;
    private String fullName;
    private String phone;

    @Enumerated(EnumType.STRING)
    private AccountStatus status;

    private int failedLoginCount;
    private Instant lockedUntil;

    protected UserAccount(String email, String passwordHash, String fullName, AccountStatus status) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.status = status;
    }

    /** Quyền Spring Security, không có tiền tố ROLE_. */
    public abstract List<String> roles();

    /** Tên tổ chức hiển thị trên giao diện. */
    public abstract String organizationName();

    /** Tổ chức của tài khoản đang bị khóa (BR-03.7, UC-42). */
    public boolean organizationDisabled() {
        return false;
    }
}
