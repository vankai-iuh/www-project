package www.n14.entity.menu;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import www.n14.entity.contract.Contract;

/** Thực đơn tuần của một hợp đồng, xác định bằng hợp đồng và ngày Thứ Hai (BR-29.1, G-14). */
@Entity
@Table(name = "weekly_menu")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WeeklyMenu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate weekStartDate;

    @Enumerated(EnumType.STRING)
    private WeeklyMenuStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id")
    private Contract contract;

    @OneToMany(mappedBy = "weeklyMenu", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("serviceDate, id")
    private List<ShiftDay> days = new ArrayList<>();

    @Version
    private long version;

    private Instant createdAt;
    private Instant publishedAt;

    public WeeklyMenu(Contract contract, LocalDate weekStartDate, Instant now) {
        this.contract = contract;
        this.weekStartDate = weekStartDate;
        this.status = WeeklyMenuStatus.DRAFT;
        this.createdAt = now;
    }

    public void publish(Instant now) {
        this.status = WeeklyMenuStatus.PUBLISHED;
        this.publishedAt = now;
    }
}
