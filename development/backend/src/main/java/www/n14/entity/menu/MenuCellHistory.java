package www.n14.entity.menu;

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
import www.n14.entity.account.UserAccount;

/** Lịch sử đổi món sau khi công bố (UC-29 luồng 4a; thiết kế đợt 6 mục 8, đề xuất 7). */
@Entity
@Table(name = "menu_cell_history")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MenuCellHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "menu_cell_id")
    private MenuCell menuCell;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "old_dish_id")
    private Dish oldDish;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "new_dish_id")
    private Dish newDish;

    /** Để trống khi hệ thống tự lấp ô lúc mở ca (BR-29.9). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by_id")
    private UserAccount changedBy;

    private Instant changedAt;

    public MenuCellHistory(MenuCell menuCell, Dish oldDish, Dish newDish, UserAccount changedBy, Instant changedAt) {
        this.menuCell = menuCell;
        this.oldDish = oldDish;
        this.newDish = newDish;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
    }
}
