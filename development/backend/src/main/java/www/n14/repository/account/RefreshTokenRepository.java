package www.n14.repository.account;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.account.RefreshToken;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    /** Khóa dòng: hai yêu cầu làm mới cùng một token thì yêu cầu sau thấy token đã bị thu hồi. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    /** Vô hiệu hóa tài khoản thu hồi mọi phiên đang mở (UC-04 luồng 3c, BR-04.11). */
    @Modifying
    @Query("update RefreshToken t set t.revokedAt = :now where t.userAccount.id = :accountId and t.revokedAt is null")
    void revokeAll(Long accountId, Instant now);

    /** UC-41 đổi mật khẩu: thu hồi mọi phiên khác, giữ phiên có bản băm keepHash (null là thu hồi hết). */
    @Modifying
    @Query("""
            update RefreshToken t set t.revokedAt = :now where t.userAccount.id = :accountId and t.revokedAt is null
              and (:keepHash is null or t.tokenHash <> :keepHash)""")
    void revokeOthers(Long accountId, String keepHash, Instant now);

    /** UC-42 bước 7 (BR-42.4): thu hồi mọi phiên của mọi tài khoản thuộc doanh nghiệp. */
    @Modifying
    @Query("""
            update RefreshToken t set t.revokedAt = :now where t.revokedAt is null and t.userAccount.id in
              (select a.id from CompanyUserAccount a where a.employee.company.id = :companyId)""")
    int revokeCompany(Long companyId, Instant now);
}
