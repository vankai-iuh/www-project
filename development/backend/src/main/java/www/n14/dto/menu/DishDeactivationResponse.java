package www.n14.dto.menu;

/** UC-25 luồng 3b: món đã ngừng sử dụng kèm các chỗ đang dùng món (mọi nhóm, ô từ hôm nay). */
public record DishDeactivationResponse(DishResponse dish, DishUsage usage) {
}
