package www.n14.service.contract;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.contract.PriceListDetail;
import www.n14.dto.contract.PriceListDetail.PackageLine;
import www.n14.dto.contract.PriceListRequest;
import www.n14.dto.contract.PriceListResult;
import www.n14.dto.contract.PriceListRow;
import www.n14.dto.menu.PackageRequest;
import www.n14.dto.menu.PackageResponse;
import www.n14.dto.menu.PackageSummary;
import www.n14.entity.account.AccountStatus;
import www.n14.entity.account.UserAccount;
import www.n14.entity.contract.PriceListPackage;
import www.n14.entity.contract.PriceListStatus;
import www.n14.entity.contract.PriceListVersion;
import www.n14.entity.contract.TemplatePriceItem;
import www.n14.entity.menu.DishStructureItem;
import www.n14.entity.menu.MealPackage;
import www.n14.entity.menu.RecordStatus;
import www.n14.entity.supplier.Partnership;
import www.n14.entity.supplier.PartnershipStatus;
import www.n14.exception.BusinessException;
import www.n14.exception.GlobalExceptionHandler;
import www.n14.repository.account.UserAccountRepository;
import www.n14.repository.contract.PriceListPackageRepository;
import www.n14.repository.contract.PriceListVersionRepository;
import www.n14.repository.contract.TemplatePriceItemRepository;
import www.n14.repository.menu.MealPackageRepository;
import www.n14.repository.menu.ServingMenuRepository;
import www.n14.repository.menu.ShiftDayRepository;
import www.n14.repository.supplier.PartnershipRepository;
import www.n14.service.menu.MealPackageService;
import www.n14.service.menu.WeeklyMenuService;
import www.n14.service.notification.EmailService;

/**
 * UC-16 phiên bản bảng giá (nhà cung cấp) và UC-17 xác nhận (doanh nghiệp). supplierId, companyId luôn lấy từ người
 * đang đăng nhập; phiên bản của tổ chức khác trả 404, doanh nghiệp không thấy bản nháp (thiết kế đợt 5 mục 9).
 * Thao tác đổi trạng thái khóa dòng phiên bản; tạo, gửi, áp dụng khóa thêm dòng quan hệ hợp tác (BR-16.6, NFR-14).
 * shortcut: chỉ báo qua email; thông báo trong hệ thống (chuông) làm ở UC-41 (thiết kế đợt 5 mục 8, đề xuất 2).
 */
@Service
@RequiredArgsConstructor
public class PriceListService {

    static final String NOT_FOUND = "Không tìm thấy bảng giá.";
    static final String PARTNER_NOT_FOUND = "Không tìm thấy quan hệ hợp tác.";
    static final String STATE_CHANGED = "Trạng thái đã thay đổi, vui lòng tải lại.";
    static final String NOT_PARTNER = "Chưa có quan hệ hợp tác đang hoạt động với doanh nghiệp này.";      // UC-16 2.1
    static final String PENDING_EXISTS =
            "Đã có phiên bản %d đang chờ xác nhận. Vui lòng thu hồi phiên bản đó để sửa.";                  // UC-16 3.1
    static final String TEMPLATE_EMPTY = "Bảng giá mẫu chưa có gói nào. Vui lòng lập bảng giá mẫu trước."; // UC-16 4.1
    static final String CHECK_PACKAGES = "Vui lòng kiểm tra giá và cơ cấu của các gói được đánh dấu.";     // UC-16 6.1
    static final String PRICE_REQUIRED = "Vui lòng nhập đơn giá lớn hơn 0.";
    static final String NO_PACKAGE = "Phiên bản phải có ít nhất một gói.";
    static final String DATE_REQUIRED = "Vui lòng nhập ngày áp dụng.";
    static final String DATE_PAST = "Ngày áp dụng không được ở quá khứ.";                                  // UC-16 6.2
    static final String REASON_REQUIRED = "Vui lòng nhập lý do điều chỉnh.";                               // UC-16 6.3
    static final String WAIT_CONFIRMED = "Phiên bản %d đã được xác nhận và có hiệu lực từ %s. "
            + "Bạn gửi được phiên bản mới từ ngày đó.";                                                     // UC-16 6.4
    static final String DROPPED = "Gói %s đang gắn với thực đơn phục vụ %s. Từ ngày hiệu lực, thực đơn phục vụ này "
            + "không còn xuất hiện trong thực đơn tuần.";                                                   // UC-16 5b.2
    static final String SENT = "Đã gửi bảng giá phiên bản %d cho %s.";                                      // UC-16 bước 6
    static final String WITHDRAWN = "Đã thu hồi phiên bản %d về nháp.";
    static final String PACKAGE_EXISTS = "Gói %s đã có trong phiên bản.";
    static final String NOT_PENDING = "Bảng giá không còn chờ xác nhận.";                                  // UC-17 3.1
    static final String REJECT_REASON_REQUIRED = "Vui lòng nhập lý do từ chối.";                           // UC-17 3a.2.1
    static final String REJECT_REASON_TOO_LONG = "Lý do từ chối tối đa 1000 ký tự.";
    static final String CONFIRMED = "Bảng giá phiên bản %d có hiệu lực từ %s.";                            // UC-17 bước 4
    static final String REJECTED = "Đã từ chối bảng giá phiên bản %d.";
    static final String ACTIVATED = "Bảng giá phiên bản %d đang được áp dụng.";
    static final String NOT_YET = "Chưa tới ngày hiệu lực %s.";
    static final int MAX_REASON = 1000;
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    static final String RESTRUCTURED_EVENT = "WEEKLY_MENU_RESTRUCTURED";
    static final String RESTRUCTURED_SUBJECT = "Bảng giá phiên bản %d đổi cơ cấu: %d ô thực đơn tuần cần điền";
    static final String SENT_EVENT = "PRICE_LIST_SENT";
    static final String WITHDRAWN_EVENT = "PRICE_LIST_WITHDRAWN";
    static final String CONFIRMED_EVENT = "PRICE_LIST_CONFIRMED";
    static final String REJECTED_EVENT = "PRICE_LIST_REJECTED";

    /** Trên trang đối tác và danh sách: nháp trước, rồi số phiên bản giảm dần. */
    public static final Comparator<PriceListVersion> NEWEST_FIRST = Comparator
            .comparing((PriceListVersion v) -> v.getStatus() != PriceListStatus.DRAFT)
            .thenComparing(PriceListVersion::getVersionNo, Comparator.nullsFirst(Comparator.reverseOrder()))
            .thenComparing(PriceListVersion::getId, Comparator.reverseOrder());

    public record Created(PriceListDetail detail, boolean created) {}

    public record Dropped(String code, String servingMenuName) {}

    private final PriceListVersionRepository versions;
    private final PriceListPackageRepository lines;
    private final TemplatePriceItemRepository templateItems;
    private final MealPackageRepository packages;
    private final PartnershipRepository partnerships;
    private final UserAccountRepository accounts;
    private final MealPackageService packageService;
    private final ServingMenuRepository servingMenus;
    private final ShiftDayRepository shiftDays;
    private final WeeklyMenuService weeklyMenus;
    private final EmailService email;
    private final Clock clock;

    // ---- nhà cung cấp (UC-16) ----

    @Transactional(readOnly = true)
    public List<PriceListRow> supplierList(long supplierId, String status) {
        return versions.findForSupplier(supplierId, status(status)).stream()
                .map(v -> PriceListRow.of(v, v.getPartnership().getCompany().getLegalName())).toList();
    }

    /** Bước 3, 4, luồng 3b, BR-16.12: chép từ CONFIRMED, ACTIVE, REJECTED gần nhất, hoặc bảng giá mẫu. */
    @Transactional
    public Created create(long supplierId, long partnershipId) {
        partnerships.findByIdAndSupplierId(partnershipId, supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, PARTNER_NOT_FOUND));
        Partnership p = partnerships.lockById(partnershipId).orElseThrow();
        if (p.getStatus() != PartnershipStatus.ACTIVE) {
            throw new BusinessException(HttpStatus.CONFLICT, NOT_PARTNER);
        }
        List<PriceListVersion> all = versions.findByPartnershipId(partnershipId);
        for (PriceListVersion v : all) {
            if (v.getStatus() == PriceListStatus.PENDING) {
                throw new BusinessException(HttpStatus.CONFLICT, PENDING_EXISTS.formatted(v.getVersionNo()),
                        Map.of("priceListId", v.getId()));
            }
        }
        PriceListVersion draft = latest(all, PriceListStatus.DRAFT);
        if (draft != null) {
            return new Created(detail(draft, true), false);
        }
        PriceListVersion source = latest(all, PriceListStatus.CONFIRMED);
        source = source != null ? source : latest(all, PriceListStatus.ACTIVE);
        source = source != null ? source : latest(all, PriceListStatus.REJECTED);
        List<TemplatePriceItem> template = source != null ? List.of()
                : templateItems.findBySupplierIdOrderById(supplierId).stream()
                        .filter(t -> t.getMealPackage().getDeletedAt() == null).toList();
        if (source == null && template.isEmpty()) {
            throw new BusinessException(HttpStatus.CONFLICT, TEMPLATE_EMPTY);
        }
        PriceListVersion v = versions.save(new PriceListVersion(p, source, clock.instant()));
        if (source != null) {
            packages.findCopies(source.getId()).forEach(c -> addCopy(v, c, c.getPriceListPackage().getUnitPrice()));
        } else {
            template.forEach(t -> addCopy(v, t.getMealPackage(), t.getSamplePrice()));
        }
        packages.flush();
        return new Created(detail(v, true), true);
    }

    @Transactional(readOnly = true)
    public PriceListDetail supplierGet(long supplierId, long id) {
        return detail(own(supplierId, id), true);
    }

    /** Luồng 5a: lưu nháp chỉ kiểm định dạng (thiết kế đợt 5 mục 8, đề xuất 5). */
    @Transactional
    public PriceListDetail update(long supplierId, long id, PriceListRequest r) {
        PriceListVersion v = lockedDraft(supplierId, id);
        for (PriceListRequest.Price price : r.prices()) {
            line(v, price.itemId()).setUnitPrice(price.unitPrice());
        }
        v.edit(r.proposedEffectiveDate(), r.note(), r.adjustmentReason());
        lines.flush();
        return detail(v, true);
    }

    /** Thêm gói: chép gói mẫu đang dùng kèm cơ cấu, đơn giá điền sẵn giá mẫu (thiết kế đợt 5 mục 4.2). */
    @Transactional
    public PriceListDetail addPackage(long supplierId, long id, long templatePackageId) {
        PriceListVersion v = lockedDraft(supplierId, id);
        MealPackage template = packages.findByIdAndSupplierIdAndDeletedAtIsNull(templatePackageId, supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, MealPackageService.NOT_FOUND));
        if (packages.findCopies(id).stream().anyMatch(c -> c.getCode().equals(template.getCode()))) {
            throw new BusinessException(HttpStatus.CONFLICT, PACKAGE_EXISTS.formatted(template.getCode()));
        }
        if (template.getStatus() == RecordStatus.INACTIVE) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, TemplatePriceService.INACTIVE.formatted(template.getCode()));
        }
        addCopy(v, template, templateItems.findBySupplierIdAndMealPackageId(supplierId, templatePackageId)
                .map(TemplatePriceItem::getSamplePrice).orElse(null));
        packages.flush();
        return detail(v, true);
    }

    /** Bỏ gói: xóa hẳn bản chép trong bản nháp (thiết kế đợt 5 mục 8, đề xuất 4). */
    @Transactional
    public PriceListDetail removePackage(long supplierId, long id, long itemId) {
        PriceListVersion v = lockedDraft(supplierId, id);
        PriceListPackage line = line(v, itemId);
        packages.findByPriceListPackageId(itemId).ifPresent(packages::delete);
        packages.flush();
        lines.delete(line);
        lines.flush();
        return detail(v, true);
    }

    @Transactional(readOnly = true)
    public PackageResponse getPackage(long supplierId, long id, long itemId) {
        PriceListVersion v = own(supplierId, id);
        return PackageResponse.from(copy(line(v, itemId)), true, null);
    }

    /** BR-16.8: kiểm như UC-28, mã gói giữ nguyên; thay cả cây của bản chép (bản nháp chưa gắn lượt đặt nào). */
    @Transactional
    public PackageResponse updatePackage(long supplierId, long id, long itemId, PackageRequest r) {
        PriceListVersion v = lockedDraft(supplierId, id);
        MealPackage copy = copy(line(v, itemId));
        return PackageResponse.from(packageService.replaceStructure(supplierId, copy, r), true, null);
    }

    /** Bước 5, 6: kiểm theo thứ tự của thiết kế đợt 5 mục 9.4, cấp số phiên bản, PENDING, email. */
    @Transactional
    public PriceListResult send(long supplierId, long id, boolean confirmDroppedPackages) {
        PriceListVersion owned = own(supplierId, id);
        Partnership p = partnerships.lockById(owned.getPartnership().getId()).orElseThrow();
        PriceListVersion v = versions.lockById(id).orElseThrow();
        if (v.getStatus() != PriceListStatus.DRAFT) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        if (p.getStatus() != PartnershipStatus.ACTIVE) {
            throw new BusinessException(HttpStatus.CONFLICT, NOT_PARTNER);
        }
        List<MealPackage> copies = packages.findCopies(id);
        Map<String, String> errors = new LinkedHashMap<>();
        if (copies.isEmpty()) {
            errors.put("packages", NO_PACKAGE);
        }
        for (MealPackage c : copies) {
            String key = "packages." + c.getPriceListPackage().getId();
            if (!TemplatePriceService.validPrice(c.getPriceListPackage().getUnitPrice())) {
                errors.put(key, PRICE_REQUIRED);
            } else {
                String structure = MealPackageService.structureError(c);
                if (structure != null) {
                    errors.put(key, structure);
                }
            }
        }
        if (!errors.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, CHECK_PACKAGES, Map.of("errors", errors));
        }
        LocalDate today = LocalDate.now(clock);
        if (v.getProposedEffectiveDate() == null) {
            throw field(DATE_REQUIRED, "proposedEffectiveDate");
        }
        if (v.getProposedEffectiveDate().isBefore(today)) {
            throw field(DATE_PAST, "proposedEffectiveDate");
        }
        List<PriceListVersion> all = versions.findByPartnershipId(p.getId());
        if (requiresReason(v, all) && v.getAdjustmentReason() == null) {
            throw field(REASON_REQUIRED, "adjustmentReason");
        }
        for (PriceListVersion o : all) {
            if (o.getStatus() == PriceListStatus.CONFIRMED && o.getEffectiveDate().isAfter(today)) {
                throw new BusinessException(HttpStatus.CONFLICT,
                        WAIT_CONFIRMED.formatted(o.getVersionNo(), DATE.format(o.getEffectiveDate())));
            }
        }
        List<Dropped> dropped = droppedPackages(v, copies);
        if (!dropped.isEmpty() && !confirmDroppedPackages) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    String.join(" ", dropped.stream().map(d -> DROPPED.formatted(d.code(), d.servingMenuName())).toList()),
                    Map.of("droppedPackages", dropped));
        }
        int no = v.getVersionNo() != null ? v.getVersionNo() : versions.maxVersionNo(p.getId()) + 1;
        Instant now = clock.instant();
        v.send(no, now);
        String supplierName = p.getSupplier().getDisplayName();
        notifyCompany(v, SENT_EVENT, supplierName + " gửi bảng giá phiên bản " + no, "price-list-sent", Map.of());
        return new PriceListResult(detail(v, true), SENT.formatted(no, p.getCompany().getLegalName()));
    }

    /** Luồng 3a, BR-16.7: chỉ khi doanh nghiệp chưa phản hồi; giữ số phiên bản. */
    @Transactional
    public PriceListResult withdraw(long supplierId, long id) {
        own(supplierId, id);
        PriceListVersion v = versions.lockById(id).orElseThrow();
        if (v.getStatus() != PriceListStatus.PENDING) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        v.withdraw();
        Partnership p = v.getPartnership();
        notifyCompany(v, WITHDRAWN_EVENT, p.getSupplier().getDisplayName() + " đã thu hồi bảng giá phiên bản "
                + v.getVersionNo(), "price-list-withdrawn", Map.of());
        return new PriceListResult(detail(v, true), WITHDRAWN.formatted(v.getVersionNo()));
    }

    /** BR-16.9: UC-21 gọi khi quan hệ hợp tác kết thúc, trong giao dịch của UC-21. Trả số phiên bản đã hủy. */
    @Transactional
    public int cancelPendingByPartnership(long partnershipId) {
        return versions.cancelPending(partnershipId);
    }

    @Transactional(readOnly = true)
    public long rejectedPairs(long supplierId) {
        return versions.countRejectedPairs(supplierId);
    }

    // ---- doanh nghiệp (UC-17) ----

    @Transactional(readOnly = true)
    public List<PriceListRow> companyList(long companyId, String status) {
        return versions.findForCompany(companyId, status(status)).stream()
                .map(v -> PriceListRow.of(v, v.getPartnership().getSupplier().getDisplayName())).toList();
    }

    /** Bước 2; bản nháp (kể cả bản thu hồi) trả 404. */
    @Transactional(readOnly = true)
    public PriceListDetail companyGet(long companyId, long id) {
        return versions.findForCompany(id, companyId).filter(v -> v.getStatus() != PriceListStatus.DRAFT)
                .map(v -> detail(v, false)).orElseThrow(PriceListService::notFound);
    }

    /** Bước 3, 4: ngày hiệu lực (BR-17.2, BR-17.3), cờ đổi cơ cấu, BR-17.5, email. */
    @Transactional
    public PriceListResult confirm(long companyId, long accountId, long id) {
        PriceListVersion v = pendingForCompany(companyId, id);
        PriceListDiff diff = diff(v, versions.findByPartnershipId(v.getPartnership().getId()));
        boolean structureChanged = diff == null || diff.structureChanged();
        LocalDate proposed = PriceListRules.effectiveDate(v.getProposedEffectiveDate(), LocalDate.now(clock));
        // BR-17.3: chỉ phiên bản đổi cơ cấu bị lùi ngày; phiên bản chỉ đổi giá thì không (Q-53).
        LocalDate effective = structureChanged ? afterOpenShifts(v, proposed) : proposed;
        Instant now = clock.instant();
        v.confirm(effective, structureChanged, accounts.getReferenceById(accountId), now);
        if (structureChanged) {
            updateWeeklyMenus(v);
        }
        String date = DATE.format(effective);
        notifySupplier(v, CONFIRMED_EVENT, " đã xác nhận bảng giá phiên bản ", "price-list-confirmed",
                Map.of("effectiveDate", date));
        return new PriceListResult(detail(v, false), CONFIRMED.formatted(v.getVersionNo(), date));
    }

    /** Luồng 3a, BR-17.6: kiểm lý do trước (3a.2.1), rồi trạng thái. */
    @Transactional
    public PriceListResult reject(long companyId, long id, String rawReason) {
        String reason = rawReason == null ? "" : rawReason.strip();
        if (reason.isEmpty() || reason.length() > MAX_REASON) {
            throw field(reason.isEmpty() ? REJECT_REASON_REQUIRED : REJECT_REASON_TOO_LONG, "reason");
        }
        PriceListVersion v = pendingForCompany(companyId, id);
        Instant now = clock.instant();
        v.reject(reason, now);
        notifySupplier(v, REJECTED_EVENT, " đã từ chối bảng giá phiên bản ", "price-list-rejected",
                Map.of("reason", reason));
        return new PriceListResult(detail(v, false), REJECTED.formatted(v.getVersionNo()));
    }

    /**
     * BR-17.4: nút dự phòng "Áp dụng bảng giá" khi tác vụ (activateScheduled) chưa chạy hoặc lỗi (thiết kế đợt 7 mục
     * 2.2). Giá luôn tra theo ngày phục vụ (PriceLookup) nên trạng thái chỉ để hiển thị.
     */
    @Transactional
    public PriceListResult activate(long companyId, long id) {
        PriceListVersion owned = ownedVisible(companyId, id);
        partnerships.lockById(owned.getPartnership().getId()).orElseThrow();
        PriceListVersion v = versions.lockById(id).orElseThrow();
        if (v.getStatus() == PriceListStatus.ACTIVE) {
            return new PriceListResult(detail(v, false), ACTIVATED.formatted(v.getVersionNo()));
        }
        if (v.getStatus() != PriceListStatus.CONFIRMED) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        if (v.getEffectiveDate().isAfter(LocalDate.now(clock))) {
            throw new BusinessException(HttpStatus.CONFLICT, NOT_YET.formatted(DATE.format(v.getEffectiveDate())));
        }
        versions.supersedeBefore(v.getPartnership().getId(), v.getId(), v.getEffectiveDate());
        v.activate();
        return new PriceListResult(detail(v, false), ACTIVATED.formatted(v.getVersionNo()));
    }

    @Transactional(readOnly = true)
    public long pendingCount(long companyId) {
        return versions.countByPartnershipCompanyIdAndStatus(companyId, PriceListStatus.PENDING);
    }

    // ---- tác vụ theo lịch (thiết kế đợt 7 mục 2.2) ----

    @Transactional(readOnly = true)
    public List<Long> dueActivations() {
        return versions.findDueActivations(LocalDate.now(clock));
    }

    /** BR-17.4: như nút dự phòng; khóa cặp rồi phiên bản, kiểm lại nên chạy lại không đổi gì (NFR-06). */
    @Transactional
    public void activateScheduled(long id) {
        PriceListVersion found = versions.findById(id).orElseThrow();
        partnerships.lockById(found.getPartnership().getId()).orElseThrow();
        PriceListVersion v = versions.lockById(id).orElseThrow();
        if (v.getStatus() == PriceListStatus.CONFIRMED && !v.getEffectiveDate().isAfter(LocalDate.now(clock))) {
            versions.supersedeBefore(v.getPartnership().getId(), v.getId(), v.getEffectiveDate());
            v.activate();
        }
    }

    // ---- quy tắc chờ module thực đơn ----

    /** BR-16.13, câu 5b.2: thực đơn phục vụ chưa xóa của hợp đồng đang thiết lập được mà gói không còn trong phiên bản. */
    List<Dropped> droppedPackages(PriceListVersion v, List<MealPackage> copies) {
        Set<String> codes = copies.stream().map(MealPackage::getCode).collect(Collectors.toSet());
        return servingMenus.findActiveForPartnership(v.getPartnership().getId(), ContractRules.CONFIRMED_UNFINISHED).stream()
                .filter(m -> !codes.contains(m.getPackageCode()))
                .map(m -> new Dropped(m.getPackageCode(), m.getName())).distinct().toList();
    }

    /** BR-17.3: có ca đã mở đặt món từ ngày hiệu lực trở đi thì ngày hiệu lực lùi sang ngày sau ngày mở muộn nhất. */
    LocalDate afterOpenShifts(PriceListVersion v, LocalDate effectiveDate) {
        LocalDate last = shiftDays.lastOpenedDate(v.getPartnership().getId(), effectiveDate, clock.instant());
        return last == null ? effectiveDate : last.plusDays(1);
    }

    /** BR-17.5, BR-29.8: cập nhật cơ cấu thực đơn tuần từ ngày hiệu lực; còn ô mới cần điền thì báo nhà cung cấp. */
    void updateWeeklyMenus(PriceListVersion v) {
        WeeklyMenuService.Restructured r = weeklyMenus.restructure(v.getPartnership().getId(), v.getEffectiveDate());
        if (r.emptyCells() > 0) {
            notifySupplier(v, RESTRUCTURED_EVENT, "weekly-menu-restructured",
                    Map.of("emptyCells", r.emptyCells(), "weeks", r.weeks(), "link", email.page("/supplier/weekly-menus")),
                    RESTRUCTURED_SUBJECT.formatted(v.getVersionNo(), r.emptyCells()));
        }
    }

    // ---- dùng chung ----

    /** supplierSide: tên đối tác là doanh nghiệp (nhà cung cấp xem) hay nhà cung cấp (doanh nghiệp xem). */
    PriceListDetail detail(PriceListVersion v, boolean supplierSide) {
        Partnership p = v.getPartnership();
        List<PriceListVersion> all = versions.findByPartnershipId(p.getId());
        List<PackageLine> packageLines = packages.findCopies(v.getId()).stream()
                .map(c -> new PackageLine(c.getPriceListPackage().getId(), c.getId(), c.getCode(), c.getName(),
                        c.getPriceListPackage().getUnitPrice(), PackageSummary.from(c, true, null).portions()))
                .toList();
        PriceListVersion source = v.getSourceVersion();
        String previousRejectReason = source != null && source.getStatus() == PriceListStatus.REJECTED
                ? source.getRejectReason() : null;
        UserAccount by = v.getConfirmedBy();
        return new PriceListDetail(v.getId(), p.getId(),
                supplierSide ? p.getCompany().getLegalName() : p.getSupplier().getDisplayName(), v.getVersionNo(),
                v.getStatus(), v.getProposedEffectiveDate(), v.getEffectiveDate(), v.getNote(),
                v.getAdjustmentReason(), v.getRejectReason(), previousRejectReason, requiresReason(v, all),
                v.getSentAt(), v.getRespondedAt(), by == null ? null : by.getFullName(), packageLines, diff(v, all));
    }

    /** So với phiên bản đã xác nhận mới nhất trước phiên bản này (thiết kế đợt 5 mục 8, đề xuất 6); null khi chưa có. */
    private PriceListDiff diff(PriceListVersion v, List<PriceListVersion> all) {
        PriceListVersion base = all.stream()
                .filter(o -> !o.getId().equals(v.getId()) && o.getVersionNo() != null
                        && (o.getStatus() == PriceListStatus.CONFIRMED || o.getStatus() == PriceListStatus.ACTIVE)
                        && (v.getVersionNo() == null || o.getVersionNo() < v.getVersionNo()))
                .max(Comparator.comparing(PriceListVersion::getVersionNo)).orElse(null);
        if (base == null) {
            return null;
        }
        return PriceListDiff.compare(base.getVersionNo(), snapshot(base.getId()), snapshot(v.getId()));
    }

    private List<PriceListDiff.Pkg> snapshot(long versionId) {
        return packages.findCopies(versionId).stream().map(c -> new PriceListDiff.Pkg(c.getCode(), c.getName(),
                c.getPriceListPackage().getUnitPrice(), c.getPortions().stream()
                        .flatMap(o -> o.getGroups().stream().map(g -> new PriceListDiff.Group(o.getName(),
                                g.getDishCategory().getName(), g.getRole(), g.getSelectionQuantity(),
                                g.getItems().stream().sorted(Comparator.comparing(DishStructureItem::getId))
                                        .map(DishStructureItem::getDisplayName).toList())))
                        .toList()))
                .toList();
    }

    /** BR-16.5: từ phiên bản 2, tức cặp đã có phiên bản khác được cấp số. */
    private static boolean requiresReason(PriceListVersion v, List<PriceListVersion> all) {
        return all.stream().anyMatch(o -> !o.getId().equals(v.getId()) && o.getVersionNo() != null);
    }

    private static PriceListVersion latest(List<PriceListVersion> all, PriceListStatus status) {
        return all.stream().filter(v -> v.getStatus() == status).min(NEWEST_FIRST).orElse(null);
    }

    private void addCopy(PriceListVersion v, MealPackage source, BigDecimal unitPrice) {
        PriceListPackage line = lines.save(new PriceListPackage(v, unitPrice));
        packages.save(MealPackage.copyOf(source, line));
    }

    /**
     * Bản nháp chưa từng gửi (chưa có số phiên bản) không lộ với doanh nghiệp: 404. Bản đã gửi rồi thu hồi vẫn trả
     * câu "không còn chờ xác nhận" của UC-17 3.1 vì doanh nghiệp đã thấy nó.
     */
    private PriceListVersion ownedVisible(long companyId, long id) {
        return versions.findForCompany(id, companyId)
                .filter(v -> v.getStatus() != PriceListStatus.DRAFT || v.getVersionNo() != null)
                .orElseThrow(PriceListService::notFound);
    }

    private PriceListVersion own(long supplierId, long id) {
        return versions.findForSupplier(id, supplierId).orElseThrow(PriceListService::notFound);
    }

    private PriceListVersion lockedDraft(long supplierId, long id) {
        own(supplierId, id);
        PriceListVersion v = versions.lockById(id).orElseThrow();
        // Quan hệ đã kết thúc (UC-21 luồng 1d) thì bản nháp chỉ còn là lịch sử (thiết kế đợt 9 mục 9, đề xuất 6).
        if (v.getStatus() != PriceListStatus.DRAFT || v.getPartnership().getStatus() != PartnershipStatus.ACTIVE) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        return v;
    }

    /** UC-17 3.1: thu hồi, hủy, hoặc Admin khác đã phản hồi (khóa dòng nên người sau đọc trạng thái mới). */
    private PriceListVersion pendingForCompany(long companyId, long id) {
        ownedVisible(companyId, id);
        PriceListVersion v = versions.lockById(id).orElseThrow();
        if (v.getStatus() != PriceListStatus.PENDING) {
            throw new BusinessException(HttpStatus.CONFLICT, NOT_PENDING);
        }
        return v;
    }

    private PriceListPackage line(PriceListVersion v, Long itemId) {
        return lines.findByIdAndPriceListVersionId(itemId, v.getId()).orElseThrow(PriceListService::notFound);
    }

    private MealPackage copy(PriceListPackage line) {
        return packages.findByPriceListPackageId(line.getId()).orElseThrow(PriceListService::notFound);
    }

    private void notifyCompany(PriceListVersion v, String event, String subject, String template,
            Map<String, Object> extra) {
        Map<String, Object> variables = new HashMap<>(extra);
        variables.put("supplierName", v.getPartnership().getSupplier().getDisplayName());
        variables.put("versionNo", v.getVersionNo());
        variables.put("link", email.page("/company/price-lists/" + v.getId()));
        for (UserAccount to : accounts.findActiveCompanyAdmins(v.getPartnership().getCompany().getId())) {
            email.enqueue(event, to, subject, template, variables, dedupe(event, v, to));
        }
    }

    private void notifySupplier(PriceListVersion v, String event, String subjectMiddle, String template,
            Map<String, Object> extra) {
        notifySupplier(v, event, template, extra,
                v.getPartnership().getCompany().getLegalName() + subjectMiddle + v.getVersionNo());
    }

    /** extra có "link" thì giữ link đó, không thì link tới trang phiên bản bảng giá. */
    private void notifySupplier(PriceListVersion v, String event, String template, Map<String, Object> extra,
            String subject) {
        Map<String, Object> variables = new HashMap<>(extra);
        variables.put("companyName", v.getPartnership().getCompany().getLegalName());
        variables.put("versionNo", v.getVersionNo());
        variables.putIfAbsent("link", email.page("/supplier/price-lists/" + v.getId()));
        for (UserAccount to : accounts.findSupplierAccounts(v.getPartnership().getSupplier().getId())) {
            if (to.getStatus() == AccountStatus.ACTIVE) {
                email.enqueue(event, to, subject, template, variables, dedupe(event, v, to));
            }
        }
    }

    /** Gửi, thu hồi rồi gửi lại cùng một phiên bản là các sự kiện khác nhau: khóa kèm số @Version lúc đọc. */
    private static String dedupe(String event, PriceListVersion v, UserAccount to) {
        return event + ":" + v.getId() + ":" + v.getVersion() + ":" + to.getId();
    }

    private static BusinessException field(String message, String path) {
        return new BusinessException(HttpStatus.BAD_REQUEST, message, Map.of("errors", Map.of(path, message)));
    }

    private static PriceListStatus status(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return PriceListStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, GlobalExceptionHandler.INVALID_VALUE);
        }
    }

    private static BusinessException notFound() {
        return new BusinessException(HttpStatus.NOT_FOUND, NOT_FOUND);
    }
}
