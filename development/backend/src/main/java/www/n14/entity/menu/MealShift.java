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
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import www.n14.entity.contract.Contract;

/**
 * Ca ăn của một hợp đồng (UC-26): loại bữa và ba mốc giờ tính theo ngày phục vụ D; ngày tương đối -1 là ngày hôm trước
 * (BR-26.3). Thực đơn phục vụ gồm cả bản đã xóa mềm; xóa ca thì xóa hẳn cả thực đơn phục vụ (BR-26.9).
 */
@Entity
@Table(name = "meal_shift")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MealShift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int openDayOffset;
    private LocalTime openTime;
    private int closeDayOffset;
    private LocalTime closeTime;
    private LocalTime deliveryTime;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id")
    private Contract contract;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meal_type_id")
    private MealType mealType;

    @OneToMany(mappedBy = "mealShift", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<ServingMenu> servingMenus = new ArrayList<>();

    public MealShift(Contract contract, MealType mealType) {
        this.contract = contract;
        this.mealType = mealType;
    }

    public void setTimes(int openDayOffset, LocalTime openTime, int closeDayOffset, LocalTime closeTime,
            LocalTime deliveryTime) {
        this.openDayOffset = openDayOffset;
        this.openTime = openTime;
        this.closeDayOffset = closeDayOffset;
        this.closeTime = closeTime;
        this.deliveryTime = deliveryTime;
    }

    /** Thực đơn phục vụ chưa xóa, theo thứ tự thêm. */
    public List<ServingMenu> activeMenus() {
        return servingMenus.stream().filter(m -> m.getDeletedAt() == null).toList();
    }
}
