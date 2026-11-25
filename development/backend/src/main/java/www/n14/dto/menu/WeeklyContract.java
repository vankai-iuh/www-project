package www.n14.dto.menu;

import java.time.LocalDate;

/** Hợp đồng lập được thực đơn tuần (CONFIRMED, ACTIVE, TERMINATING). */
public record WeeklyContract(Long id, String contractNo, String companyName, LocalDate startDate, LocalDate endDate) {}
