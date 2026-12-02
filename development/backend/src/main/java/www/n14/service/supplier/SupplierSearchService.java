package www.n14.service.supplier;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.config.AiProperties;
import www.n14.dto.account.WardResponse;
import www.n14.dto.supplier.PublicSupplierProfile;
import www.n14.dto.supplier.PublicSupplierProfile.PublicKitchen;
import www.n14.dto.supplier.PublicSupplierProfile.PublicSamplePackage;
import www.n14.dto.supplier.PublicSupplierProfile.Relation;
import www.n14.dto.supplier.SearchInterpretation;
import www.n14.dto.supplier.SupplierCard;
import www.n14.dto.supplier.SupplierSearchResponse;
import www.n14.entity.account.Ward;
import www.n14.entity.menu.MealPackage;
import www.n14.entity.menu.MealType;
import www.n14.entity.menu.Portion;
import www.n14.entity.menu.PortionDishGroup;
import www.n14.entity.supplier.Invitation;
import www.n14.entity.supplier.InvitationStatus;
import www.n14.entity.supplier.Kitchen;
import www.n14.entity.supplier.PartnershipStatus;
import www.n14.entity.supplier.Supplier;
import www.n14.entity.supplier.SupplierMenuPhoto;
import www.n14.entity.supplier.SupplierStatus;
import www.n14.exception.BusinessException;
import www.n14.exception.GlobalExceptionHandler;
import www.n14.file.FileStorage;
import www.n14.file.StoredFile;
import www.n14.repository.account.CompanyRepository;
import www.n14.repository.menu.MealPackageRepository;
import www.n14.repository.menu.MealTypeRepository;
import www.n14.repository.menu.MealPackageRepository.SamplePriceRow;
import www.n14.repository.supplier.InvitationRepository;
import www.n14.repository.supplier.KitchenRepository;
import www.n14.repository.supplier.PartnershipRepository;
import www.n14.repository.supplier.SupplierMenuPhotoRepository;
import www.n14.repository.supplier.SupplierRepository;
import www.n14.repository.supplier.SupplierRepository.NameRow;
import www.n14.repository.supplier.SupplierRepository.SearchRow;
import www.n14.security.CurrentUser;

/**
 * UC-12 Tìm kiếm và xem hồ sơ nhà cung cấp (API công khai). user là null với khách; với Admin doanh nghiệp,
 * doanh nghiệp lấy từ tài khoản đang đăng nhập (ADR-001).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierSearchService {

    public static final String NOT_PUBLIC = "Nhà cung cấp hiện không công khai.";   // ngoại lệ 6.1
    static final String SUPPLIER_NOT_FOUND = "Không tìm thấy nhà cung cấp.";
    static final int PAGE_SIZE = 20;                                               // thiết kế đợt 4, đề xuất 3
    static final String SORT_ASC = "price_asc";
    static final int MAX_QUERY = 255;   // tên hiển thị, tên pháp lý tối đa 255
    static final String SORT_DESC = "price_desc";
    static final String SORT_RELEVANCE = "relevance";   // tìm kiếm ngữ nghĩa, bước 9; không có từ khóa thì như price_asc

    private final SupplierRepository suppliers;
    private final KitchenRepository kitchens;
    private final SupplierMenuPhotoRepository menuPhotos;
    private final MealPackageRepository packages;
    private final PartnershipRepository partnerships;
    private final InvitationRepository invitations;
    private final CompanyRepository companies;
    private final FileStorage files;
    private final Clock clock;
    private final SupplierVectorIndex index;
    private final SemanticResultCache resultCache;
    private final AiProperties ai;
    private final SearchQueryParser parser;
    private final MealTypeRepository mealTypes;

    /**
     * UC-12 bước 4, luồng 3a, 3b. wardId: null là không gửi (Admin doanh nghiệp không có từ khóa thì dùng Phường/Xã
     * công ty, BR-12.2), chuỗi rỗng là mọi khu vực.
     */
    @Transactional(readOnly = true)
    public SupplierSearchResponse search(CurrentUser user, String q, String wardId, Long provinceId, Integer minCapacity,
            Boolean vegetarian, Long mealTypeId, BigDecimal maxPrice, String sort, Boolean interpret, int page) {
        boolean badSort = sort != null && !sort.equals(SORT_ASC) && !sort.equals(SORT_DESC)
                && !sort.equals(SORT_RELEVANCE);
        if (page < 0 || badSort || (q != null && q.length() > MAX_QUERY)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, GlobalExceptionHandler.INVALID_VALUE);
        }
        boolean typed = q != null && !q.isBlank();
        // Tìm kiếm ngữ nghĩa, bước 11: tách số suất, giá, suất chay, ca ăn bằng model chat; giá trị trên form được ưu tiên.
        SearchInterpretation interpreted = typed && !Boolean.FALSE.equals(interpret) && parser.available()
                ? interpret(q.strip()) : null;
        if (interpreted != null) {
            minCapacity = minCapacity != null ? minCapacity : interpreted.minCapacity();
            maxPrice = maxPrice != null ? maxPrice : interpreted.maxPrice();
            vegetarian = Boolean.TRUE.equals(vegetarian) ? vegetarian : interpreted.vegetarian();
            mealTypeId = mealTypeId != null ? mealTypeId : interpreted.mealTypeId();
            q = interpreted.keywords();
        }
        String key = q == null || q.isBlank() ? null : likeEscape(Supplier.searchKey(q));
        WardResponse defaultWard = companyAdmin(user) ? WardResponse.from(companyWard(user.companyId())) : null;
        Long ward;
        if (wardId == null) {
            ward = defaultWard != null && !typed ? defaultWard.id() : null;   // BR-12.7: có từ khóa thì bỏ
        } else if (wardId.isBlank()) {
            ward = null;
        } else {
            ward = parseId(wardId);
        }
        // "Tìm đúng nguyên văn" (interpret=false) chỉ khớp chữ, không lấy thêm kết quả gần nghĩa.
        Page<SearchRow> rows = key != null && index.available() && !Boolean.FALSE.equals(interpret)
                ? semanticPage(key, q.strip(), ward, provinceId, minCapacity, vegetarian, mealTypeId, maxPrice, sort, page)
                : suppliers.search(key, ward, provinceId, minCapacity, vegetarian, mealTypeId, maxPrice,
                        SORT_DESC.equals(sort), PageRequest.of(page, PAGE_SIZE));
        List<Long> ids = rows.map(SearchRow::getId).toList();
        Map<Long, List<String>> wardNames = group(ids.isEmpty() ? List.of() : suppliers.findDeliveryWardNames(ids));
        Map<Long, List<String>> mealNames = group(ids.isEmpty() ? List.of() : suppliers.findMealTypeNames(ids));
        List<SupplierCard> cards = rows.map(r -> new SupplierCard(r.getId(), r.getDisplayName(), r.getHasAvatar(),
                true, wardNames.getOrDefault(r.getId(), List.of()), r.getMinCapacity(), r.getMaxCapacity(),
                r.getServesVegetarian(), mealNames.getOrDefault(r.getId(), List.of()), r.getMinPrice(),
                r.getMaxPrice())).toList();
        return new SupplierSearchResponse(cards, page, rows.getTotalPages(), rows.getTotalElements(), defaultWard,
                interpreted);
    }

    /** Bước 11: null khi model lỗi hoặc không tách được bộ lọc nào. */
    private SearchInterpretation interpret(String query) {
        List<MealType> types = mealTypes.findAll();
        ParsedQuery parsed = parser.parse(query, types.stream().map(MealType::getName).toList());
        return parsed == null ? null : SearchQueryParser.interpret(parsed, types);
    }

    /**
     * Tìm kiếm ngữ nghĩa, bước 9: ứng viên là khớp tên (thứ tự như tìm kiếm cũ) rồi gần nghĩa (điểm giảm dần), lọc
     * bằng cùng SEARCH_WHERE, phân trang trong bộ nhớ. Tối đa 2 x candidateLimit ứng viên.
     */
    private Page<SearchRow> semanticPage(String key, String query, Long ward, Long provinceId, Integer minCapacity, Boolean vegetarian,
            Long mealTypeId, BigDecimal maxPrice, String sort, int page) {
        List<Long> byName = suppliers.search(key, ward, provinceId, minCapacity, vegetarian, mealTypeId, maxPrice, false,
                PageRequest.of(0, ai.candidateLimit())).map(SearchRow::getId).toList();
        Map<Long, Double> byMeaning = semanticCandidates(query);
        List<Long> order = Stream.concat(byName.stream(), byMeaning.keySet().stream()).distinct().toList();
        Map<Long, SearchRow> found = order.isEmpty() ? Map.of()
                : suppliers.searchAmong(order, null, ward, provinceId, minCapacity, vegetarian, mealTypeId, maxPrice).stream()
                        .collect(Collectors.toMap(SearchRow::getId, Function.identity()));
        List<SearchRow> ranked = new ArrayList<>(order.stream().map(found::get).filter(Objects::nonNull).toList());
        if (SORT_ASC.equals(sort) || SORT_DESC.equals(sort)) {
            ranked.sort(byPrice(SORT_DESC.equals(sort)));
        }
        int from = Math.min(page * PAGE_SIZE, ranked.size());
        List<SearchRow> slice = ranked.subList(from, Math.min(from + PAGE_SIZE, ranked.size()));
        return new PageImpl<>(slice, PageRequest.of(page, PAGE_SIZE), ranked.size());
    }

    /** Ollama hoặc Qdrant lỗi thì trả rỗng: chỉ còn kết quả khớp tên, người dùng không thấy lỗi. */
    private Map<Long, Double> semanticCandidates(String query) {
        try {
            return resultCache.get(query, text -> index.nearest(text, ai.candidateLimit(), ai.minScore()));
        } catch (RuntimeException e) {
            log.warn("Semantic search unavailable, falling back to name match", e);
            return Map.of();
        }
    }

    /** Như ORDER BY của SupplierRepository.search: giá mẫu thấp nhất, chưa có giá xếp cuối, rồi tên, rồi mã. */
    private static Comparator<SearchRow> byPrice(boolean desc) {
        Comparator<BigDecimal> price = desc ? Comparator.reverseOrder() : Comparator.naturalOrder();
        return Comparator.comparing(SearchRow::getMinPrice, Comparator.nullsLast(price))
                .thenComparing(SearchRow::getDisplayName)
                .thenComparing(SearchRow::getId);
    }

    /** UC-12 bước 6 và ngoại lệ 6.1 (BR-12.8). */
    @Transactional(readOnly = true)
    public PublicSupplierProfile profile(CurrentUser user, long supplierId) {
        Supplier s = suppliers.findById(supplierId).orElseThrow(SupplierSearchService::notPublic);
        Relation relation = requireReadable(user, s);
        Long pendingId = null;
        if (relation == Relation.NONE) {
            pendingId = invitations.findFirstByCompanyIdAndSupplierIdAndStatusIn(user.companyId(), supplierId,
                    InvitationStatus.PENDING).map(Invitation::getId).orElse(null);
            relation = pendingId == null ? Relation.NONE : Relation.PENDING_INVITATION;
        }
        return toProfile(s, relation, pendingId);
    }

    /** UC-06: quản trị nền tảng xem hồ sơ như "Xem trước hồ sơ" (UC-11), kể cả khi chưa công khai. */
    @Transactional(readOnly = true)
    public PublicSupplierProfile adminProfile(long supplierId) {
        return toProfile(adminFind(supplierId), Relation.GUEST, null);
    }

    private PublicSupplierProfile toProfile(Supplier s, Relation relation, Long pendingId) {
        long supplierId = s.getId();
        PublicKitchen kitchen = kitchens.findBySupplierIdAndCode(supplierId, Kitchen.FIRST_CODE)
                .map(k -> new PublicKitchen(k.getName(), k.getAddress().fullText(), k.getAddress().getWard().getName(),
                        s.getDailyOutput(), s.getPreparationLeadTimeHours() == null ? null
                                : s.getPreparationLeadTimeHours() + " giờ"))
                .orElse(null);
        List<WardResponse> deliveryWards = s.getDeliveryWards().stream()
                .sorted(Comparator.comparing((Ward w) -> w.getProvince().getName()).thenComparing(Ward::getName))
                .map(WardResponse::from).toList();
        List<String> served = s.getMealTypes().stream().sorted(Comparator.comparing(MealType::getId))
                .map(MealType::getName).toList();
        List<Long> photoIds = menuPhotos.findBySupplierIdOrderBySortOrderAscIdAsc(supplierId).stream()
                .map(SupplierMenuPhoto::getId).toList();
        boolean certValid = s.getFoodSafetyCertFileKey() != null && s.getFoodSafetyCertExpiry() != null
                && !s.getFoodSafetyCertExpiry().isBefore(LocalDate.now(clock));   // BR-11.5
        List<SamplePriceRow> prices = packages.findSamplePrices(supplierId);
        Map<Long, MealPackage> byId = packages.findAllById(prices.stream().map(SamplePriceRow::getId).toList())
                .stream().collect(Collectors.toMap(MealPackage::getId, Function.identity()));
        List<PublicSamplePackage> samples = prices.stream().map(r -> {
            MealPackage p = byId.get(r.getId());
            return new PublicSamplePackage(p.getCode(), p.getName(), summary(p), r.getSamplePrice());
        }).toList();
        BigDecimal minPrice = prices.stream().map(SamplePriceRow::getSamplePrice).min(Comparator.naturalOrder())
                .orElse(null);
        BigDecimal maxPrice = prices.stream().map(SamplePriceRow::getSamplePrice).max(Comparator.naturalOrder())
                .orElse(null);
        return new PublicSupplierProfile(s.getId(), s.getDisplayName(), s.getAvatarFileKey() != null,
                s.getBusinessContact(), deliveryWards, s.getMinCapacity(), s.getMaxCapacity(), s.isServesSavory(),
                s.isServesVegetarian(),
                served, kitchen, photoIds, s.getVerifiedAt(), certValid, samples, minPrice, maxPrice, relation,
                pendingId);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Resource> avatar(CurrentUser user, long supplierId) {
        Supplier s = suppliers.findById(supplierId).orElseThrow(SupplierSearchService::notPublic);
        requireReadable(user, s);
        return avatarOf(s);
    }

    /** UC-06: ảnh đại diện cho quản trị nền tảng, không cần hồ sơ công khai. */
    @Transactional(readOnly = true)
    public ResponseEntity<Resource> adminAvatar(long supplierId) {
        return avatarOf(adminFind(supplierId));
    }

    private ResponseEntity<Resource> avatarOf(Supplier s) {
        if (s.getAvatarFileKey() == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, FileStorage.NOT_FOUND);
        }
        return files.inline(new StoredFile(s.getAvatarFileKey(), s.getAvatarFileName()));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Resource> menuPhoto(CurrentUser user, long supplierId, long photoId) {
        Supplier s = suppliers.findById(supplierId).orElseThrow(SupplierSearchService::notPublic);
        requireReadable(user, s);
        return menuPhotoOf(supplierId, photoId);
    }

    /** UC-06: ảnh thực đơn mẫu cho quản trị nền tảng. */
    @Transactional(readOnly = true)
    public ResponseEntity<Resource> adminMenuPhoto(long supplierId, long photoId) {
        adminFind(supplierId);
        return menuPhotoOf(supplierId, photoId);
    }

    private ResponseEntity<Resource> menuPhotoOf(long supplierId, long photoId) {
        SupplierMenuPhoto p = menuPhotos.findByIdAndSupplierId(photoId, supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, FileStorage.NOT_FOUND));
        return files.inline(new StoredFile(p.getFileKey(), p.getFileName()));
    }

    /** Nhà cung cấp có trước V12 chưa có search_text (thiết kế đợt 4 mục 9.1). */
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void fillMissingSearchText() {
        suppliers.findBySearchTextIsNull().forEach(Supplier::refreshSearchText);
    }

    /** BR-12.1, BR-12.8: hiển thị công khai, hoặc người gọi là Admin doanh nghiệp đang hợp tác. Trả quan hệ. */
    private Relation requireReadable(CurrentUser user, Supplier s) {
        boolean partner = companyAdmin(user) && partnerships.existsByCompanyIdAndSupplierIdAndStatus(
                user.companyId(), s.getId(), PartnershipStatus.ACTIVE);
        if (!partner && !visible(s)) {
            throw notPublic();
        }
        return partner ? Relation.PARTNER : companyAdmin(user) ? Relation.NONE : Relation.GUEST;
    }

    /** BR-12.1, cùng điều kiện với SupplierRepository.VISIBLE. */
    static boolean visible(Supplier s) {
        return s.getStatus() == SupplierStatus.VERIFIED && s.missingProfileFields().isEmpty();
    }

    private Ward companyWard(long companyId) {
        return companies.findById(companyId).orElseThrow().getAddress().getWard();
    }

    private static boolean companyAdmin(CurrentUser user) {
        return user != null && user.companyAdmin() && user.companyId() != null;
    }

    /** Mỗi phần một dòng: "Phần mặn: Món mặn (chọn 1/2), Canh"; nhóm đi kèm cả nhóm thì chỉ ghi tên. */
    static List<String> summary(MealPackage p) {
        return p.getPortions().stream().map((Portion o) -> o.getName() + ": " + o.getGroups().stream()
                .map((PortionDishGroup g) -> {
                    int items = g.getItems().size();
                    String name = g.getDishCategory().getName();
                    return g.getSelectionQuantity() < items
                            ? name + " (chọn " + g.getSelectionQuantity() + "/" + items + ")" : name;
                })
                .collect(Collectors.joining(", "))).toList();
    }

    private static Map<Long, List<String>> group(List<NameRow> rows) {
        return rows.stream().collect(Collectors.groupingBy(NameRow::getSupplierId,
                Collectors.mapping(NameRow::getName, Collectors.toList())));
    }

    private static Long parseId(String raw) {
        try {
            return Long.valueOf(raw.strip());
        } catch (NumberFormatException e) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, GlobalExceptionHandler.INVALID_VALUE);
        }
    }

    /** Ký tự đại diện của LIKE trong từ khóa được so như chữ thường (thoát mặc định của PostgreSQL là \). */
    private static String likeEscape(String key) {
        return key.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private Supplier adminFind(long supplierId) {
        return suppliers.findById(supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, SUPPLIER_NOT_FOUND));
    }

    private static BusinessException notPublic() {
        return new BusinessException(HttpStatus.NOT_FOUND, NOT_PUBLIC);
    }
}
