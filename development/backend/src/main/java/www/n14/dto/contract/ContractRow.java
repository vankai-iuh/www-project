package www.n14.dto.contract;

import java.time.LocalDate;
import www.n14.entity.contract.Contract;
import www.n14.entity.contract.ContractStatus;

/** Thiết kế đợt 5 mục 9.3. partnerName là tên của bên kia; sentEver: đã từng gửi. */
public record ContractRow(Long id, String contractNo, ContractStatus status, LocalDate startDate, LocalDate endDate,
        Long partnershipId, String partnerName, boolean sentEver) {

    public static ContractRow of(Contract c, String partnerName) {
        return new ContractRow(c.getId(), c.getContractNo(), c.getStatus(), c.getStartDate(), c.getEndDate(),
                c.getPartnership().getId(), partnerName, c.getSentAt() != null);
    }
}
