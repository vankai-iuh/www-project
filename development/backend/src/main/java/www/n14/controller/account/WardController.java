package www.n14.controller.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.account.ProvinceResponse;
import www.n14.dto.account.WardResponse;
import www.n14.repository.account.ProvinceRepository;
import www.n14.repository.account.WardRepository;

/** Danh mục chỉ đọc (BR-01.2): controller gọi thẳng repository vì không có nghiệp vụ. */
@Tag(name = "account")
@RestController
@RequiredArgsConstructor
public class WardController {

    private final ProvinceRepository provinces;
    private final WardRepository wards;

    @Operation(summary = "Danh sách Tỉnh/Thành phố")
    @GetMapping("/api/public/provinces")
    public List<ProvinceResponse> provinces() {
        return provinces.findAllByOrderByName().stream().map(ProvinceResponse::from).toList();
    }

    @Operation(summary = "Phường/Xã của một Tỉnh/Thành phố")
    @GetMapping("/api/public/wards")
    public List<WardResponse> wards(@RequestParam Long provinceId) {
        return wards.findByProvinceIdOrderByName(provinceId).stream().map(WardResponse::from).toList();
    }
}
