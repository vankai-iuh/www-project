package www.n14.service.menu;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.menu.MealTypeRequest;
import www.n14.dto.menu.MealTypeResponse;
import www.n14.entity.menu.MealType;
import www.n14.exception.BusinessException;
import www.n14.repository.menu.MealTypeRepository;

/** Mẫu một service theo khuôn 0.3: kiểm nghiệp vụ, ném BusinessException với câu thông báo, trả DTO. */
@Service
@RequiredArgsConstructor
public class MealTypeService {

    private final MealTypeRepository repository;

    @Transactional(readOnly = true)
    public List<MealTypeResponse> findAll() {
        return repository.findAll().stream().map(MealTypeResponse::from).toList();
    }

    @Transactional
    public MealTypeResponse create(MealTypeRequest request) {
        String name = request.name().strip();
        if (repository.existsByNameIgnoreCase(name)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Loại bữa " + name + " đã tồn tại.");
        }
        MealType saved = repository.save(new MealType(name, request.defaultOpenTime(),
                request.defaultCloseTime(), request.defaultDeliveryTime()));
        return MealTypeResponse.from(saved);
    }
}
