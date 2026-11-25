package www.n14.dto.menu;

import java.time.LocalDate;
import www.n14.entity.menu.WeeklyMenuStatus;

public record WeeklyMenuRow(Long id, LocalDate weekStart, int weekNo, int weekYear, WeeklyMenuStatus status,
        int emptyCount) {}
