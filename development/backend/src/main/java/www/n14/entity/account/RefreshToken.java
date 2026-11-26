package www.n14.entity.account;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Bảng kỹ thuật (ADR-004): chỉ lưu SHA-256 của refresh token, không lưu token gốc. */
@Entity
@Table(name = "refresh_token")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tokenHash;
    private Instant expiresAt;
    private Instant lastUsedAt;
    private Instant revokedAt;

    /** Token cấp khi xoay vòng token này; null nếu token bị thu hồi vì lý do khác (đăng xuất, đổi mật khẩu, khóa). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "replaced_by_id")
    private RefreshToken replacedBy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_account_id")
    private UserAccount userAccount;

    public RefreshToken(String tokenHash, UserAccount userAccount, Instant now, Instant expiresAt) {
        this.tokenHash = tokenHash;
        this.userAccount = userAccount;
        this.lastUsedAt = now;
        this.expiresAt = expiresAt;
    }
}
