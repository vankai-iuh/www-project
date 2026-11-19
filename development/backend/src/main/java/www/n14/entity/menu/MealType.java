package www.n14.entity.menu;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Loại bữa (danh mục của nền tảng). Bảng meal_type trong design/database/schema.sql. */
@Entity
@Table(name = "meal_type")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MealType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private LocalTime defaultOpenTime;
    private LocalTime defaultCloseTime;
    private LocalTime defaultDeliveryTime;

    public MealType(String name, LocalTime defaultOpenTime, LocalTime defaultCloseTime, LocalTime defaultDeliveryTime) {
        this.name = name;
        this.defaultOpenTime = defaultOpenTime;
        this.defaultCloseTime = defaultCloseTime;
        this.defaultDeliveryTime = defaultDeliveryTime;
    }
}
