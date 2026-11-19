package www.n14.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Khi demo, frontend build vào static/ của backend (hướng dẫn 9). Làm mới trang ở route của React
 * (vd /meal-types) thì trả index.html thay vì 404. Đường dẫn có dấu chấm (file tĩnh) và /api, /v3,
 * /swagger-ui, /actuator không khớp các mẫu dưới đây.
 */
@Controller
public class SpaController {

    @GetMapping({"/{path:^(?!api|v3|swagger-ui|actuator)[^.]*}", "/{path:^(?!api|v3|swagger-ui|actuator)[^.]*}/**"})
    public String forward() {
        return "forward:/index.html";
    }
}
