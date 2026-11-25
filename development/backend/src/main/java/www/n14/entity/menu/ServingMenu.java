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
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Thực đơn phục vụ (UC-27): một mã gói trong ca, ngày áp dụng dạng "MON,TUE,...", món mặc định theo cơ cấu món.
 * Lưu mã gói, không lưu gói của một phiên bản: cơ cấu và giá tra theo ngày phục vụ (BR-27.1, Q-77). Xóa mềm để thực
 * đơn tuần đã khởi tạo vẫn hiện tên (thiết kế đợt 6 mục 8, đề xuất 4).
 */
@Entity
@Table(name = "serving_menu")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ServingMenu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String packageCode;
    private String applicableWeekdays;
    private Instant deletedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meal_shift_id")
    private MealShift mealShift;

    @OneToMany(mappedBy = "servingMenu", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<DefaultDish> defaults = new ArrayList<>();

    public ServingMenu(MealShift mealShift, String packageCode) {
        this.mealShift = mealShift;
        this.packageCode = packageCode;
    }

    public void update(String name, String applicableWeekdays) {
        this.name = name;
        this.applicableWeekdays = applicableWeekdays;
    }

    public void delete(Instant now) {
        this.deletedAt = now;
    }

    public List<String> weekdays() {
        return List.of(applicableWeekdays.split(","));
    }
}
