package www.n14.entity.account;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

/**
 * Lịch sử khóa, mở khóa doanh nghiệp (BR-42.8). Trang tổng quan quản trị chỉ đọc;
 * UC-42 ánh xạ thêm người thao tác (user_account_id) và hàm tạo khi ghi.
 */
@Entity
@Table(name = "company_lock_log")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CompanyLockLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private CompanyStatus newStatus;

    private Instant occurredAt;
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id")
    private Company company;
}
