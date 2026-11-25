package www.n14.controller.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.notification.NotificationViews.NotificationList;
import www.n14.dto.notification.NotificationViews.UnreadCount;
import www.n14.security.CurrentUser;
import www.n14.service.notification.NotificationService;

/** UC-41 luồng 1b, 1c (thiết kế đợt 9 mục 4, 8); mọi người đã đăng nhập, chỉ thông báo của chính mình. */
@Tag(name = "account")
@RestController
@RequestMapping("/api/account/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService service;

    @Operation(summary = "UC-41 luồng 1b Danh sách thông báo và số chưa đọc")
    @GetMapping
    public NotificationList list() {
        return service.list(CurrentUser.get().accountId());
    }

    @Operation(summary = "UC-41 luồng 1b Đánh dấu một thông báo đã đọc")
    @PostMapping("/{id}/read")
    public UnreadCount read(@PathVariable long id) {
        return service.read(CurrentUser.get().accountId(), id);
    }

    @Operation(summary = "UC-41 luồng 1c Đánh dấu tất cả đã đọc")
    @PostMapping("/read-all")
    public UnreadCount readAll() {
        return service.readAll(CurrentUser.get().accountId());
    }
}
