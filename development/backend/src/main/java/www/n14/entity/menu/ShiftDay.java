package www.n14.entity.menu;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Một ngày của một ca trong thực đơn tuần. Ba mốc giờ là bản chép từ ca lúc khởi tạo, để sửa ca không đổi các tuần đã
 * khởi tạo (BR-26.8, thiết kế đợt 6 mục 8, đề xuất 3). opened, closed do tác vụ mở và chốt ca ghi (đợt 7).
 */
@Entity
@Table(name = "shift_day")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShiftDay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate serviceDate;
    private boolean opened;
    private boolean closed;
    private Instant openAt;
    private Instant closeAt;
    private Instant deliveryAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "weekly_menu_id")
    private WeeklyMenu weeklyMenu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meal_shift_id")
    private MealShift mealShift;

    @OneToMany(mappedBy = "shiftDay", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<MenuCell> cells = new ArrayList<>();

    public ShiftDay(WeeklyMenu weeklyMenu, MealShift mealShift, LocalDate serviceDate) {
        this.weeklyMenu = weeklyMenu;
        this.mealShift = mealShift;
        this.serviceDate = serviceDate;
    }

    public void setTimes(Instant openAt, Instant closeAt, Instant deliveryAt) {
        this.openAt = openAt;
        this.closeAt = closeAt;
        this.deliveryAt = deliveryAt;
    }

    /** BR-29.5, BR-29.9: tác vụ mở ca (hoặc công bố muộn) đã lấp ô trống và mở đặt món. */
    public void markOpened() {
        this.opened = true;
    }

    /** BR-34.10: tác vụ chốt đơn đặt cờ trước khi đọc lượt đặt. */
    public void markClosed() {
        this.closed = true;
    }

    /** Đã tới giờ mở đặt món thì món của ngày không đổi được (BR-29.6). */
    public boolean lockedAt(Instant now) {
        return !openAt.isAfter(now);
    }
}
