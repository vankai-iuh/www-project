package www.n14.entity.order;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;
import www.n14.entity.account.Employee;
import www.n14.entity.menu.Dish;
import www.n14.entity.menu.MealType;
import www.n14.entity.menu.Portion;
import www.n14.entity.menu.ServingMenu;
import www.n14.entity.menu.ShiftDay;

/**
 * Lượt đặt món của nhân viên cho một ngày của ca (UC-32). Phần là phần của bản chép gói trong phiên bản bảng giá áp
 * dụng ngày phục vụ; món gồm món đã chọn và món của nhóm đi kèm. serviceDate, mealType chép từ ngày của ca để chỉ mục
 * duy nhất chặn suất thứ hai cùng loại bữa (BR-32.4).
 */
@Entity
@Table(name = "meal_registration")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MealRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private RegistrationStatus status;

    private Instant placedAt;
    private Instant updatedAt;
    private LocalDate serviceDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meal_type_id")
    private MealType mealType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shift_day_id")
    private ShiftDay shiftDay;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "serving_menu_id")
    private ServingMenu servingMenu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "portion_id")
    private Portion portion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "meal_order_id")
    private MealOrder mealOrder;

    /** meal_registration_dish không có cột thứ tự; Set không cần vì món đã khử trùng ở service. */
    @ManyToMany
    @JoinTable(name = "meal_registration_dish", joinColumns = @JoinColumn(name = "meal_registration_id"),
            inverseJoinColumns = @JoinColumn(name = "dish_id"))
    @BatchSize(size = 50)
    private List<Dish> dishes = new ArrayList<>();

    public MealRegistration(Employee employee, ShiftDay day, Instant now) {
        this.employee = employee;
        this.shiftDay = day;
        this.serviceDate = day.getServiceDate();
        this.mealType = day.getMealShift().getMealType();
        this.status = RegistrationStatus.PLACED;
        this.placedAt = now;
    }

    /** Bước 7 và luồng 3a: ghi gói, phần, món; đổi lựa chọn thì cập nhật thời điểm đặt. */
    public void choose(ServingMenu servingMenu, Portion portion, Collection<Dish> dishes, Instant now) {
        this.servingMenu = servingMenu;
        this.portion = portion;
        this.dishes.clear();
        this.dishes.addAll(dishes);
        this.placedAt = now;
        this.updatedAt = now;
    }

    /** Luồng 3b. */
    public void cancel(Instant now) {
        this.status = RegistrationStatus.CANCELLED;
        this.updatedAt = now;
    }

    /** UC-34 bước 3, 4. */
    public void lock(MealOrder order) {
        this.status = RegistrationStatus.LOCKED;
        this.mealOrder = order;
    }
}
