package www.n14.dto.menu;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import www.n14.entity.contract.ContractStatus;

/** UC-26 bước 2: khung thực đơn của một hợp đồng. editable là ContractRules.isSetupOpen (BR-26.1). */
public record MenuSetup(Long contractId, String contractNo, String companyName, ContractStatus status,
        LocalDate startDate, LocalDate endDate, boolean editable, List<SetupScope> scopes,
        List<SetupMealType> mealTypeOptions, List<ShiftView> shifts) {

    public record SetupScope(Long mealTypeId, String mealTypeName, List<String> weekdays) {}

    /** Loại bữa trong phạm vi hợp đồng chưa có ca, kèm giờ mẫu (BR-26.10). */
    public record SetupMealType(Long id, String name, LocalTime defaultOpenTime, LocalTime defaultCloseTime,
            LocalTime defaultDeliveryTime) {}
}
