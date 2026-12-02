package www.n14.controller.order;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.account.MessageResponse;
import www.n14.dto.order.BookingResults.BookingRequest;
import www.n14.dto.order.BookingResults.BookingResult;
import www.n14.dto.order.BookingResults.MyBooking;
import www.n14.dto.order.EmployeeMenu;
import www.n14.security.CurrentUser;
import www.n14.service.menu.DishService;
import www.n14.service.order.BookingService;

/** UC-32 Đặt món (thiết kế đợt 7 mục 10.2); vai trò EMPLOYEE, Admin doanh nghiệp kế thừa (SecurityConfig). */
@Tag(name = "order")
@RestController
@RequestMapping("/api/employee")
@RequiredArgsConstructor
public class EmployeeMenuController {

    private final BookingService service;
    private final DishService dishes;

    @Operation(summary = "UC-32 bước 1, 2 Thực đơn tuần của nhân viên")
    @GetMapping("/menu")
    public EmployeeMenu menu(@RequestParam(required = false) LocalDate from) {
        CurrentUser user = CurrentUser.get();
        return service.menu(user.companyId(), user.accountId(), from);
    }

    @Operation(summary = "UC-32 Ảnh món trong thực đơn của công ty")
    @GetMapping("/dishes/{id}/image")
    public ResponseEntity<Resource> dishImage(@PathVariable long id) {
        return dishes.menuImage(CurrentUser.get().companyId(), id);
    }

    @Operation(summary = "UC-32 luồng 1a Suất đã đặt của nhân viên")
    @GetMapping("/bookings")
    public List<MyBooking> bookings(@RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to) {
        return service.bookings(CurrentUser.get().accountId(), from, to);
    }

    @Operation(summary = "UC-32 bước 5 đến 7 Đặt món")
    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResult place(@Valid @RequestBody BookingRequest request) {
        CurrentUser user = CurrentUser.get();
        return service.place(user.companyId(), user.accountId(), request);
    }

    @Operation(summary = "UC-32 luồng 3a Đổi lựa chọn")
    @PutMapping("/bookings/{id}")
    public BookingResult change(@PathVariable long id, @Valid @RequestBody BookingRequest request) {
        CurrentUser user = CurrentUser.get();
        return service.change(user.companyId(), user.accountId(), id, request);
    }

    @Operation(summary = "UC-32 luồng 3b Hủy đặt món")
    @DeleteMapping("/bookings/{id}")
    public MessageResponse cancel(@PathVariable long id) {
        CurrentUser user = CurrentUser.get();
        return service.cancel(user.companyId(), user.accountId(), id);
    }
}
