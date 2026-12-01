package www.n14.service.contract;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.contract.TemplatePriceRequest;
import www.n14.dto.contract.TemplatePriceRow;
import www.n14.dto.contract.TemplatePriceSaved;
import www.n14.dto.menu.PackageSummary;
import www.n14.entity.contract.TemplatePriceItem;
import www.n14.entity.menu.MealPackage;
import www.n14.entity.menu.RecordStatus;
import www.n14.exception.BusinessException;
import www.n14.exception.GlobalExceptionHandler;
import www.n14.repository.contract.TemplatePriceItemRepository;
import www.n14.repository.menu.MealPackageRepository;
import www.n14.repository.supplier.SupplierRepository;
import www.n14.service.menu.MealPackageService;
import www.n14.service.supplier.SupplierSearchDataChanged;

/**
 * UC-16 luồng 1a, BR-16.10: bảng giá mẫu của nhà cung cấp đang đăng nhập. Hồ sơ công khai (UC-11, UC-12) đọc thẳng
 * template_price_item nên đổi theo ngay sau khi lưu.
 */
@Service
@RequiredArgsConstructor
public class TemplatePriceService {

    static final String SAVED = "Đã lưu bảng giá mẫu.";                       // 1a.4
    static final String PRICE_INVALID = "Giá mẫu phải lớn hơn 0.";            // 1a.4.1
    static final String INACTIVE = "Gói %s đang ngừng dùng.";
    static final BigDecimal MAX_PRICE = BigDecimal.valueOf(10_000_000);

    private final TemplatePriceItemRepository items;
    private final MealPackageRepository packages;
    private final SupplierRepository suppliers;
    private final ApplicationEventPublisher events;

    @Transactional(readOnly = true)
    public List<TemplatePriceRow> list(long supplierId) {
        Map<Long, BigDecimal> prices = items.findBySupplierIdOrderById(supplierId).stream()
                .collect(Collectors.toMap(i -> i.getMealPackage().getId(), TemplatePriceItem::getSamplePrice));
        return packages.findBySupplierIdAndDeletedAtIsNullOrderById(supplierId).stream()
                .map(p -> new TemplatePriceRow(p.getId(), p.getCode(), p.getName(), p.getStatus(),
                        PackageSummary.from(p, false, null).portions(), prices.get(p.getId()),
                        prices.containsKey(p.getId())))
                .toList();
    }

    /** 1a.3, 1a.4: kiểm gói (404, trùng), giá (1a.4.1), gói ngừng dùng mới thêm; rồi thay cả tập. */
    @Transactional
    public TemplatePriceSaved save(long supplierId, TemplatePriceRequest r) {
        Map<Long, MealPackage> own = packages.findBySupplierIdAndDeletedAtIsNullOrderById(supplierId).stream()
                .collect(Collectors.toMap(MealPackage::getId, Function.identity()));
        Map<Long, TemplatePriceItem> existing = items.findBySupplierIdOrderById(supplierId).stream()
                .collect(Collectors.toMap(i -> i.getMealPackage().getId(), Function.identity()));
        Set<Long> seen = new HashSet<>();
        Map<String, String> priceErrors = new LinkedHashMap<>();
        for (int i = 0; i < r.items().size(); i++) {
            TemplatePriceRequest.TemplatePriceEntry item = r.items().get(i);
            if (!own.containsKey(item.packageId())) {
                throw new BusinessException(HttpStatus.NOT_FOUND, MealPackageService.NOT_FOUND);
            }
            if (!seen.add(item.packageId())) {
                throw invalid("items[" + i + "].packageId", GlobalExceptionHandler.INVALID_VALUE);
            }
            if (!validPrice(item.samplePrice())) {
                priceErrors.put("items[" + i + "].samplePrice", PRICE_INVALID);
            }
        }
        if (!priceErrors.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, PRICE_INVALID, Map.of("errors", priceErrors));
        }
        for (int i = 0; i < r.items().size(); i++) {
            MealPackage p = own.get(r.items().get(i).packageId());
            if (p.getStatus() == RecordStatus.INACTIVE && !existing.containsKey(p.getId())) {
                throw invalid("items[" + i + "].packageId", INACTIVE.formatted(p.getCode()));
            }
        }
        existing.values().stream().filter(t -> !seen.contains(t.getMealPackage().getId())).forEach(items::delete);
        for (TemplatePriceRequest.TemplatePriceEntry item : r.items()) {
            TemplatePriceItem t = existing.get(item.packageId());
            if (t != null) {
                t.setSamplePrice(item.samplePrice());
            } else {
                items.save(new TemplatePriceItem(suppliers.getReferenceById(supplierId), own.get(item.packageId()),
                        item.samplePrice()));
            }
        }
        items.flush();
        TemplatePriceSaved result = new TemplatePriceSaved(list(supplierId), SAVED);
        // Phát sự kiện update vector db
        events.publishEvent(new SupplierSearchDataChanged(supplierId));
        return result;
    }

    /** Số nguyên đồng, lớn hơn 0, tối đa 10.000.000 (thiết kế đợt 5 mục 2, 8 đề xuất 12). */
    static boolean validPrice(BigDecimal price) {
        return price != null && price.signum() > 0 && price.compareTo(MAX_PRICE) <= 0
                && price.stripTrailingZeros().scale() <= 0;
    }

    private static BusinessException invalid(String path, String message) {
        return new BusinessException(HttpStatus.BAD_REQUEST, message, Map.of("errors", Map.of(path, message)));
    }
}
