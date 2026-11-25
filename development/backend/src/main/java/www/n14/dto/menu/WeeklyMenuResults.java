package www.n14.dto.menu;

import java.time.LocalDate;
import java.util.List;

/** Phản hồi các thao tác của UC-29 (thiết kế đợt 6 mục 10.4). */
public final class WeeklyMenuResults {

    private WeeklyMenuResults() {}

    public record CreateWeeklyMenuRequest(LocalDate weekStart) {}

    public record CellRequest(Long dishId) {}

    /** Thực đơn phục vụ bị bỏ qua ở một ngày vì gói không có trong bảng giá áp dụng ngày đó (BR-29.12). */
    public record SkippedMenu(LocalDate date, String servingMenuName) {}

    public record WeeklyMenuCreated(WeeklyMenuDetail weeklyMenu, List<SkippedMenu> skipped, String message) {}

    public record WeeklyMenuResult(WeeklyMenuDetail weeklyMenu, String message) {}

    public record CellResult(WeeklyMenuDetail.CellView cell, int emptyCount, String warning) {}

    public record SyncEntry(LocalDate date, String name) {}

    /** BR-29.10: bản xem trước "Cập nhật cấu hình mới nhất". */
    public record SyncPreview(List<SyncEntry> added, List<SyncEntry> removed, List<SyncEntry> timeChanged,
            int lostCells, boolean unchanged) {}

    public record MissingCell(Long cellId, LocalDate date, String mealTypeName, String servingMenuName,
            String displayName) {}
}
