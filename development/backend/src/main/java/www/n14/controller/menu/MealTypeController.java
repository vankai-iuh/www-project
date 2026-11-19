package www.n14.controller.menu;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.menu.MealTypeRequest;
import www.n14.dto.menu.MealTypeResponse;
import www.n14.service.menu.MealTypeService;

@Tag(name = "menu")
@RestController
@RequiredArgsConstructor
public class MealTypeController {

    private final MealTypeService service;

    @Operation(summary = "Danh mục loại bữa")
    @GetMapping("/api/public/meal-types")
    public List<MealTypeResponse> list() {
        return service.findAll();
    }

    @Operation(summary = "Thêm loại bữa (quản trị nền tảng)")
    @PostMapping("/api/admin/meal-types")
    @ResponseStatus(HttpStatus.CREATED)
    public MealTypeResponse create(@Valid @RequestBody MealTypeRequest request) {
        return service.create(request);
    }
}
