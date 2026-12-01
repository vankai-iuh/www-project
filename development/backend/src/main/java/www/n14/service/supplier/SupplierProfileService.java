package www.n14.service.supplier;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import lombok.RequiredArgsConstructor;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import www.n14.dto.account.MessageResponse;
import www.n14.dto.account.WardResponse;
import www.n14.dto.supplier.FoodSafetyCertRequest;
import www.n14.dto.supplier.SupplierProfileRequest;
import www.n14.dto.supplier.SupplierProfileResponse;
import www.n14.dto.supplier.SupplierProfileResponse.FoodSafetyCert;
import www.n14.dto.supplier.SupplierProfileResponse.KitchenInfo;
import www.n14.dto.supplier.SupplierProfileResponse.LatestSubmission;
import www.n14.dto.supplier.SupplierProfileResponse.MealTypeItem;
import www.n14.dto.supplier.SupplierProfileResponse.MenuPhoto;
import www.n14.entity.account.Ward;
import www.n14.entity.menu.MealType;
import www.n14.entity.supplier.Kitchen;
import www.n14.entity.supplier.SubmissionStatus;
import www.n14.entity.supplier.Supplier;
import www.n14.entity.supplier.SupplierMenuPhoto;
import www.n14.exception.BusinessException;
import www.n14.exception.GlobalExceptionHandler;
import www.n14.file.FileStorage;
import www.n14.file.FileStorage.FileType;
import www.n14.file.StoredFile;
import www.n14.repository.account.WardRepository;
import www.n14.repository.menu.MealTypeRepository;
import www.n14.repository.supplier.KitchenRepository;
import www.n14.repository.supplier.SupplierMenuPhotoRepository;
import www.n14.repository.supplier.SupplierRepository;
import www.n14.repository.supplier.VerificationSubmissionRepository;

/**
 * UC-11 Quản lý hồ sơ công khai nhà cung cấp. supplierId luôn là nhà cung cấp của tài khoản đang đăng nhập
 * (controller lấy từ CurrentUser), kể cả khi đang PENDING_VERIFICATION (BR-02.4). Các thao tác ghi khóa dòng
 * nhà cung cấp (findForUpdate) để hai yêu cầu cùng lúc chạy lần lượt.
 */
@Service
@RequiredArgsConstructor
public class SupplierProfileService {

    public static final String IMAGE_INVALID = "Chỉ chấp nhận ảnh JPG, PNG, tối đa 5 MB.";
    public static final String FILE_INVALID = "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB.";   // ngoại lệ 3a.2.1
    static final String UPDATED = "Đã cập nhật hồ sơ công khai.";
    static final String AVATAR_UPDATED = "Đã cập nhật ảnh đại diện.";
    static final String CERT_UPDATED = "Đã cập nhật giấy chứng nhận an toàn thực phẩm.";
    static final String CAPACITY_RANGE = "Năng lực tối thiểu không được lớn hơn năng lực tối đa.";   // ngoại lệ 6.2
    static final String EXPIRY_BEFORE_ISSUE = "Ngày hết hạn phải sau ngày cấp.";                      // ngoại lệ 3a.2.2
    static final String TOO_MANY_PHOTOS = "Tối đa 10 ảnh thực đơn mẫu.";
    static final int MAX_MENU_PHOTOS = 10;
    static final long MAX_FILE_BYTES = 5L * 1024 * 1024;
    private static final Set<FileType> IMAGE_TYPES = EnumSet.of(FileType.JPG, FileType.PNG);
    private static final Set<FileType> DOCUMENT_TYPES = EnumSet.of(FileType.PDF, FileType.JPG, FileType.PNG);
    private static final String FILE_CATEGORY = "supplier-profile";

    private final SupplierRepository suppliers;
    private final KitchenRepository kitchens;
    private final WardRepository wards;
    private final MealTypeRepository mealTypes;
    private final SupplierMenuPhotoRepository menuPhotos;
    private final VerificationSubmissionRepository submissions;
    private final FileStorage files;
    private final Clock clock;
    private final ApplicationEventPublisher events;

    /**
     * UC-11 bước 2.
     */
    @Transactional(readOnly = true)
    public SupplierProfileResponse profile(long supplierId) {
        Supplier s = suppliers.findById(supplierId).orElseThrow();
        KitchenInfo kitchen = kitchens.findBySupplierIdAndCode(supplierId, Kitchen.FIRST_CODE)
                .map(k -> {
                    Ward w = k.getAddress().getWard();
                    return new KitchenInfo(k.getCode(), k.getName(), k.getAddress().getStreet(), w.getId(),
                            w.getName(), w.getProvince().getId(), w.getProvince().getName());
                })
                .orElse(null);
        // BR-11.5: còn hiệu lực hết ngày hết hạn, theo ngày của đồng hồ ứng dụng (giờ Việt Nam).
        FoodSafetyCert cert = s.getFoodSafetyCertFileKey() == null ? null : new FoodSafetyCert(
                s.getFoodSafetyCertFileName(), s.getFoodSafetyCertIssuedOn(), s.getFoodSafetyCertExpiry(),
                !s.getFoodSafetyCertExpiry().isBefore(LocalDate.now(clock)));
        LatestSubmission latest = submissions.findFirstBySupplierIdOrderBySubmittedAtDescIdDesc(supplierId)
                .map(v -> new LatestSubmission(v.getStatus(), v.getSubmittedAt(),
                        v.getStatus() == SubmissionStatus.NEEDS_INFO ? v.getReason() : null))
                .orElse(null);
        List<WardResponse> deliveryWards = s.getDeliveryWards().stream()
                .sorted(Comparator.comparing((Ward w) -> w.getProvince().getName()).thenComparing(Ward::getName))
                .map(WardResponse::from).toList();
        List<MealTypeItem> served = s.getMealTypes().stream().sorted(Comparator.comparing(MealType::getId))
                .map(m -> new MealTypeItem(m.getId(), m.getName())).toList();
        List<MenuPhoto> photos = menuPhotos.findBySupplierIdOrderBySortOrderAscIdAsc(supplierId).stream()
                .map(MenuPhoto::from).toList();
        // shortcut: priceRange, samplePackages để null và rỗng tới khi có UC-16, UC-28.
        return new SupplierProfileResponse(s.getId(), s.getLegalName(), s.getTaxCode(), s.getStatus(),
                s.getVerifiedAt(), s.getDisplayName(), s.getAvatarFileName(), s.getBusinessContact(),
                s.getMinCapacity(), s.getMaxCapacity(), s.isServesSavory(), s.isServesVegetarian(), s.getDailyOutput(),
                s.getPreparationLeadTimeHours(), deliveryWards, served, kitchen, cert, photos,
                s.missingProfileFields(), latest, null, List.of());
    }

    /**
     * UC-11 bước 6: bốn trường bắt buộc và định dạng đã kiểm ở DTO (6.1); ở đây kiểm 6.2 và id danh mục.
     */
    @Transactional
    public MessageResponse update(long supplierId, SupplierProfileRequest r) {
        Map<String, String> errors = new LinkedHashMap<>();
        List<Ward> delivery = findAll(r.deliveryWardIds(), wards::findAllById);
        if (delivery == null) {
            errors.put("deliveryWardIds", GlobalExceptionHandler.INVALID_VALUE);
        }
        List<MealType> served = findAll(r.mealTypeIds(), mealTypes::findAllById);
        if (served == null) {
            errors.put("mealTypeIds", GlobalExceptionHandler.INVALID_VALUE);
        }
        Ward kitchenWard = wards.findById(r.kitchen().wardId()).orElse(null);
        if (kitchenWard == null) {
            errors.put("kitchen.wardId", "Vui lòng chọn Phường/Xã.");
        }
        if (r.minCapacity() > r.maxCapacity()) {
            errors.put("minCapacity", CAPACITY_RANGE);
        }
        if (!errors.isEmpty()) {
            String detail = errors.size() == 1 && errors.containsKey("minCapacity")
                    ? CAPACITY_RANGE : GlobalExceptionHandler.INVALID_FIELDS;
            throw new BusinessException(HttpStatus.BAD_REQUEST, detail, Map.of("errors", errors));
        }
        Supplier s = lock(supplierId);
        s.updateProfile(r.displayName(), r.businessContact(), r.minCapacity(), r.maxCapacity(), r.servesSavory(),
                r.servesVegetarian(), r.dailyOutput(), r.preparationLeadTimeHours(), delivery, served);
        kitchens.findBySupplierIdAndCode(supplierId, Kitchen.FIRST_CODE).orElseThrow()
                .update(r.kitchen().name(), r.kitchen().address(), kitchenWard);
        // Phát sự kiện update vector db
        events.publishEvent(new SupplierSearchDataChanged(supplierId));
        return new MessageResponse(UPDATED);
    }

    @Transactional
    public MessageResponse changeAvatar(long supplierId, MultipartFile file) {
        requireFile(file, IMAGE_TYPES, IMAGE_INVALID);
        Supplier s = lock(supplierId);
        String old = s.changeAvatar(files.save(file, FILE_CATEGORY));
        deleteAfterCommit(old);
        return new MessageResponse(AVATAR_UPDATED);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Resource> avatar(long supplierId) {
        Supplier s = suppliers.findById(supplierId).orElseThrow();
        if (s.getAvatarFileKey() == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, FileStorage.NOT_FOUND);
        }
        return files.inline(new StoredFile(s.getAvatarFileKey(), s.getAvatarFileName()));
    }

    @Transactional
    public MenuPhoto addMenuPhoto(long supplierId, MultipartFile file) {
        requireFile(file, IMAGE_TYPES, IMAGE_INVALID);
        Supplier s = lock(supplierId);
        long count = menuPhotos.countBySupplierId(supplierId);
        if (count >= MAX_MENU_PHOTOS) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, TOO_MANY_PHOTOS);
        }
        SupplierMenuPhoto photo = menuPhotos.save(new SupplierMenuPhoto(s, files.save(file, FILE_CATEGORY),
                (int) count, clock.instant()));
        return MenuPhoto.from(photo);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Resource> menuPhoto(long supplierId, long photoId) {
        SupplierMenuPhoto p = ownPhoto(supplierId, photoId);
        return files.inline(new StoredFile(p.getFileKey(), p.getFileName()));
    }

    @Transactional
    public void deleteMenuPhoto(long supplierId, long photoId) {
        lock(supplierId);
        SupplierMenuPhoto p = ownPhoto(supplierId, photoId);
        menuPhotos.delete(p);
        deleteAfterCommit(p.getFileKey());
    }

    /**
     * UC-11 luồng 3a: kiểm file (3a.2.1) rồi ngày (3a.2.2); thay file cũ.
     */
    @Transactional
    public MessageResponse changeFoodSafetyCert(long supplierId, FoodSafetyCertRequest r) {
        requireFile(r.file(), DOCUMENT_TYPES, FILE_INVALID);
        if (!r.expiresOn().isAfter(r.issuedOn())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, EXPIRY_BEFORE_ISSUE,
                    Map.of("errors", Map.of("expiresOn", EXPIRY_BEFORE_ISSUE)));
        }
        Supplier s = lock(supplierId);
        String old = s.changeFoodSafetyCert(files.save(r.file(), FILE_CATEGORY), r.issuedOn(), r.expiresOn());
        deleteAfterCommit(old);
        return new MessageResponse(CERT_UPDATED);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Resource> foodSafetyCert(long supplierId) {
        Supplier s = suppliers.findById(supplierId).orElseThrow();
        if (s.getFoodSafetyCertFileKey() == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, FileStorage.NOT_FOUND);
        }
        return files.download(new StoredFile(s.getFoodSafetyCertFileKey(), s.getFoodSafetyCertFileName()));
    }

    private Supplier lock(long supplierId) {
        return suppliers.findForUpdate(supplierId).orElseThrow();
    }

    private SupplierMenuPhoto ownPhoto(long supplierId, long photoId) {
        return menuPhotos.findByIdAndSupplierId(photoId, supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, FileStorage.NOT_FOUND));
    }

    /**
     * File có, đúng loại theo byte đầu, không quá 5 MB; sai thì 400 kèm errors.file.
     */
    private void requireFile(MultipartFile file, Set<FileType> types, String message) {
        if (file == null || file.isEmpty() || file.getSize() > MAX_FILE_BYTES || !types.contains(files.detect(file))) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, message, Map.of("errors", Map.of("file", message)));
        }
    }

    private void deleteAfterCommit(String key) {
        if (key != null) {
            files.deleteAfterCommit(List.of(key));
        }
    }

    /**
     * Mọi id phải có trong danh mục; thiếu id nào (hoặc id null) thì trả null.
     */
    private static <T> List<T> findAll(List<Long> ids, Function<Set<Long>, List<T>> loader) {
        if (ids.contains(null)) {
            return null;
        }
        Set<Long> distinct = new HashSet<>(ids);
        List<T> found = loader.apply(distinct);
        return found.size() == distinct.size() ? found : null;
    }
}
