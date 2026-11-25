package www.n14.entity.contract;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import www.n14.entity.menu.MealType;

/** Một dòng phạm vi phục vụ theo loại bữa (BR-18.7); servingWeekdays dạng "MON,TUE,...". */
@Entity
@Table(name = "contract_scope")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ContractScope {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String servingWeekdays;
    private Integer expectedMin;
    private Integer expectedMax;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id")
    private Contract contract;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meal_type_id")
    private MealType mealType;

    public ContractScope(Contract contract, MealType mealType, String servingWeekdays, Integer expectedMin,
            Integer expectedMax) {
        this.contract = contract;
        this.mealType = mealType;
        this.servingWeekdays = servingWeekdays;
        this.expectedMin = expectedMin;
        this.expectedMax = expectedMax;
    }
}
