package www.n14.dto.menu;

import java.time.LocalTime;
import www.n14.entity.menu.MealType;

public record MealTypeResponse(Long id, String name, LocalTime defaultOpenTime, LocalTime defaultCloseTime,
        LocalTime defaultDeliveryTime) {

    public static MealTypeResponse from(MealType m) {
        return new MealTypeResponse(m.getId(), m.getName(), m.getDefaultOpenTime(), m.getDefaultCloseTime(),
                m.getDefaultDeliveryTime());
    }
}
