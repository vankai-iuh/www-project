package www.n14.repository.account;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.account.AccountToken;
import www.n14.entity.account.TokenPurpose;

public interface AccountTokenRepository extends JpaRepository<AccountToken, Long> {

    /** Khóa dòng: bấm link hai lần cùng lúc thì lần sau thấy token đã dùng. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AccountToken> findByTokenHashAndPurpose(String tokenHash, TokenPurpose purpose);

    /** Gửi lại link thì các link cũ hết hiệu lực (UC-01 luồng 6a). */
    @Modifying
    @Query("update AccountToken t set t.usedAt = :now where t.userAccount.id = :accountId "
            + "and t.purpose = :purpose and t.usedAt is null")
    void expireAll(Long accountId, TokenPurpose purpose, Instant now);

    @Query("select count(t) from AccountToken t where t.userAccount.id = :accountId and t.purpose = :purpose "
            + "and t.expiresAt > :after")
    long countExpiringAfter(Long accountId, TokenPurpose purpose, Instant after);

    /** Hạn của link mới nhất; trừ thời hạn link ra lúc gửi (UC-01 luồng 6a, chống gửi lại dồn dập). */
    @Query("select max(t.expiresAt) from AccountToken t where t.userAccount.id = :accountId and t.purpose = :purpose")
    Optional<Instant> latestExpiry(Long accountId, TokenPurpose purpose);

    @Modifying
    @Query("delete from AccountToken t where t.userAccount.id = :accountId")
    void deleteByAccount(Long accountId);
}
