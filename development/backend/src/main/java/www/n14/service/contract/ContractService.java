package www.n14.service.contract;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import www.n14.dto.contract.ContractDetail;
import www.n14.dto.contract.ContractEligibility;
import www.n14.dto.contract.ContractRequest;
import www.n14.dto.contract.ContractResult;
import www.n14.dto.contract.ContractRow;
import www.n14.entity.account.AccountStatus;
import www.n14.entity.account.OrganizationType;
import www.n14.entity.account.Address;
import www.n14.entity.account.Company;
import www.n14.entity.account.CompanyStatus;
import www.n14.entity.account.UserAccount;
import www.n14.entity.account.Ward;
import www.n14.entity.contract.BillingCycle;
import www.n14.entity.contract.Contract;
import www.n14.entity.contract.ContractScope;
import www.n14.entity.contract.ContractStatus;
import www.n14.entity.contract.DeliveryAddress;
import www.n14.entity.contract.PriceListStatus;
import www.n14.entity.contract.PriceListVersion;
import www.n14.entity.menu.MealType;
import www.n14.entity.supplier.Kitchen;
import www.n14.entity.supplier.Partnership;
import www.n14.entity.supplier.PartnershipStatus;
import www.n14.entity.supplier.Supplier;
import www.n14.exception.BusinessException;
import www.n14.exception.GlobalExceptionHandler;
import www.n14.file.FileStorage;
import www.n14.file.StoredFile;
import www.n14.repository.account.CompanyRepository;
import www.n14.repository.account.UserAccountRepository;
import www.n14.repository.account.WardRepository;
import www.n14.repository.contract.ContractRepository;
import www.n14.repository.contract.ContractTerminationRequestRepository;
import www.n14.repository.contract.ContractTemplateRepository;
import www.n14.repository.contract.PriceListVersionRepository;
import www.n14.repository.menu.MealTypeRepository;
import www.n14.repository.supplier.KitchenRepository;
import www.n14.repository.supplier.PartnershipRepository;
import www.n14.service.menu.DishCategoryService;
import www.n14.service.notification.EmailService;
import www.n14.service.order.BookingCancellation;
import www.n14.service.supplier.SupplierProfileService;

/**
 * UC-18 Tạo và gửi hợp đồng (nhà cung cấp), UC-19 Xác nhận hợp đồng (doanh nghiệp); thiết kế đợt 5 mục 9.6, 9.7.
 * supplierId, companyId luôn lấy từ người đang đăng nhập; hợp đồng của tổ chức khác trả 404, doanh nghiệp không thấy
 * hợp đồng chưa từng gửi. Thao tác đổi trạng thái khóa dòng hợp đồng; tạo khóa dòng quan hệ hợp tác (BR-18.2, NFR-14).
 * shortcut: chỉ báo qua email; thông báo trong hệ thống (chuông) làm ở UC-41 (thiết kế đợt 5 mục 8, đề xuất 2).
 */
@Service
@RequiredArgsConstructor
public class ContractService {

    static final String NOT_FOUND = "Không tìm thấy hợp đồng.";
    static final String TEMPLATE_NOT_FOUND = "Không tìm thấy mẫu hợp đồng.";
    static final String STATE_CHANGED = PriceListService.STATE_CHANGED;                                 // UC-18 1b.2.1
    static final String NOT_ELIGIBLE = "Cần có quan hệ hợp tác đang hoạt động và bảng giá đã được doanh nghiệp "
            + "xác nhận trước khi tạo hợp đồng.";                                                         // UC-18 2.1
    static final String OPEN_EXISTS = "Đã có hợp đồng đang soạn hoặc chờ xác nhận với doanh nghiệp này."; // UC-18 2.2
    static final String OVERLAP = "Thời hạn giao với %s (từ %s đến %s). Ngày bắt đầu phải sau %s.";        // UC-18 6.2
    static final String START_PAST = "Ngày bắt đầu không được ở quá khứ.";                                // UC-18 10.1
    static final String OUT_OF_AREA = "Địa chỉ giao nằm ngoài khu vực giao đã khai báo.";                 // UC-18 bước 6
    static final String PRICE_LATER = "Bảng giá có hiệu lực từ %s, sau ngày bắt đầu hợp đồng.";            // UC-18 bước 6
    public static final String PRICE_CLAUSE =
            "Đơn giá áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ.";      // BR-18.4
    static final String CREATED = "Đã tạo hợp đồng %s.";
    static final String SENT = "Đã gửi hợp đồng %s.";                                                     // UC-18 bước 10
    static final String WITHDRAWN = "Đã thu hồi hợp đồng %s về nháp.";
    static final String CANCELLED = "Đã hủy hợp đồng %s.";                                                // UC-18 1c.2
    static final String CANCEL_REASON_REQUIRED = "Vui lòng nhập lý do hủy.";                             // UC-18 1c.2.1
    static final String CANCEL_REASON_TOO_LONG = "Lý do hủy tối đa 1000 ký tự.";
    static final String NOT_SENT = "Hợp đồng không còn chờ xác nhận.";                                    // UC-19 3.1
    static final String EXPIRED = "Hợp đồng đã quá ngày kết thúc. Vui lòng đề nghị nhà cung cấp lập lại."; // UC-19 4.2
    static final String SCAN_INVALID = SupplierProfileService.FILE_INVALID;                               // UC-19 4.1
    static final String CONFIRMED = "Hợp đồng %s đã được xác nhận, hiệu lực từ %s.";                      // UC-19 bước 5
    static final String ACTIVATED = "Hợp đồng %s đã có hiệu lực.";                                        // UC-19 5a.1
    static final String REJECTED = "Đã từ chối hợp đồng %s.";
    static final String REJECT_REASON_REQUIRED = "Vui lòng nhập lý do từ chối.";                          // UC-19 3a.2.1
    static final String REJECT_REASON_TOO_LONG = "Lý do từ chối tối đa 1000 ký tự.";
    static final String NOT_YET = "Chưa tới ngày bắt đầu %s.";

    // Câu lỗi từng trường (thiết kế đợt 5 mục 5.2); câu chung là câu 6.1.
    static final String REQUIRED = "Vui lòng nhập thông tin này.";
    static final String TOO_LONG = "Tối đa %d ký tự.";
    static final String INVALID_CHARS = "Nội dung chứa ký tự không hợp lệ.";
    private static final Pattern CONTROL = Pattern.compile("[\\p{Cntrl}&&[^\\r\\n\\t]]");
    static final String SCOPES_REQUIRED = "Vui lòng thêm ít nhất một loại bữa.";
    static final String MEAL_TYPE_REQUIRED = "Vui lòng chọn loại bữa.";
    static final String MEAL_TYPE_NOT_SERVED = "Loại bữa không có trong ca phục vụ của nhà cung cấp.";
    static final String MEAL_TYPE_DUPLICATE = "Loại bữa bị trùng.";
    static final String WEEKDAYS_REQUIRED = "Vui lòng chọn ít nhất một ngày phục vụ.";
    static final String EXPECTED_RANGE = "Số suất dự kiến từ 1 đến 100.000.";
    static final String EXPECTED_ORDER = "Số suất tối đa không được nhỏ hơn số suất tối thiểu.";
    static final String WARD_REQUIRED = "Vui lòng chọn Phường/Xã.";
    static final String PHONE_INVALID = "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0.";                  // Q-90
    static final String END_AFTER_START = "Ngày kết thúc phải sau ngày bắt đầu.";                         // BR-18.8
    static final String CYCLE_REQUIRED = "Vui lòng chọn chu kỳ thanh toán.";
    static final String DUE_DAYS_RANGE = "Hạn thanh toán từ 1 đến 90 ngày.";
    static final String NOTICE_DAYS_RANGE = "Số ngày báo trước từ 1 đến 365 ngày.";

    static final int MAX_TEXT = 255;
    static final int MAX_NOTE = 1000;
    static final int MAX_PART_B = 50_000;
    static final int MAX_REASON = 1000;
    static final int MAX_EXPECTED = 100_000;
    static final long MAX_SCAN_BYTES = 5L * 1024 * 1024;
    static final List<String> WEEKDAYS = List.of("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN");
    private static final Pattern PHONE = Pattern.compile("0\\d{9}");
    private static final Set<ContractStatus> OPEN =
            EnumSet.of(ContractStatus.DRAFT, ContractStatus.SENT, ContractStatus.REJECTED);
    private static final Set<PriceListStatus> PRICE_CONFIRMED =
            EnumSet.of(PriceListStatus.CONFIRMED, PriceListStatus.ACTIVE);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    static final String SENT_EVENT = "CONTRACT_SENT";
    static final String WITHDRAWN_EVENT = "CONTRACT_WITHDRAWN";
    static final String CANCELLED_EVENT = "CONTRACT_CANCELLED";
    static final String CONFIRMED_EVENT = "CONTRACT_CONFIRMED";
    static final String REJECTED_EVENT = "CONTRACT_REJECTED";
    static final String ACTIVATED_EVENT = "CONTRACT_ACTIVATED";
    static final String EXPIRY_REMINDER_EVENT = "CONTRACT_EXPIRY_REMINDER";
    static final String EXPIRED_EVENT = "CONTRACT_EXPIRED";
    static final String TERMINATED_EVENT = "CONTRACT_TERMINATED";
    static final int REMIND_DAYS = 30;                                                                     // BR-21.1

    private final ContractRepository contracts;
    private final ContractTemplateRepository templates;
    private final PartnershipRepository partnerships;
    private final CompanyRepository companies;
    private final PriceListVersionRepository versions;
    private final KitchenRepository kitchens;
    private final WardRepository wards;
    private final MealTypeRepository mealTypes;
    private final UserAccountRepository accounts;
    private final PriceLookup priceLookup;
    private final ContractPdf pdf;
    private final FileStorage files;
    private final EmailService email;
    private final JdbcTemplate jdbc;
    private final ContractTerminationRequestRepository terminations;
    private final ContractNotices notices;
    private final BookingCancellation bookings;
    private final Clock clock;

    // ---- nhà cung cấp (UC-18) ----

    @Transactional(readOnly = true)
    public List<ContractRow> supplierList(long supplierId, String status) {
        return contracts.findForSupplier(supplierId, status(status)).stream()
                .map(c -> ContractRow.of(c, c.getPartnership().getCompany().getLegalName())).toList();
    }

    /** Bước 2: kiểm điều kiện lập hợp đồng, trả mẫu chọn được. */
    @Transactional(readOnly = true)
    public ContractEligibility eligibility(long supplierId, long partnershipId) {
        checkEligible(ownPartnership(supplierId, partnershipId));
        return new ContractEligibility(templates.findAll().stream()
                .sorted(Comparator.comparing(t -> t.getId()))
                .map(t -> new ContractEligibility.Template(t.getId(), t.getName())).toList());
    }

    /** Bước 3, 4: kiểm lại trong giao dịch (khóa quan hệ hợp tác), cấp số, điền sẵn Phần A, chép Phần B. */
    @Transactional
    public ContractResult create(long supplierId, long partnershipId, long templateId) {
        ownPartnership(supplierId, partnershipId);
        Partnership p = partnerships.lockById(partnershipId).orElseThrow();
        // BR-42.2: khóa dòng doanh nghiệp như CompanyLockService.lock, nên hợp đồng không lọt khi đang bị khóa.
        if (companies.findForUpdate(p.getCompany().getId()).orElseThrow().getStatus() != CompanyStatus.ACTIVE) {
            throw new BusinessException(HttpStatus.CONFLICT, NOT_ELIGIBLE);
        }
        checkEligible(p);
        var template = templates.findById(templateId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, TEMPLATE_NOT_FOUND));
        Kitchen kitchen = kitchens.findBySupplierIdAndCode(supplierId, Kitchen.FIRST_CODE).orElseThrow();
        List<Contract> all = contracts.findByPartnershipIdOrderByIdDesc(partnershipId);
        Contract c = new Contract(nextNumber(supplierId), p, template, kitchen, all.isEmpty() ? null : all.get(0),
                clock.instant());
        try {
            contracts.saveAndFlush(c);
        } catch (DataIntegrityViolationException e) {
            if (DishCategoryService.violates(e, "ux_contract_open")) {
                throw new BusinessException(HttpStatus.CONFLICT, OPEN_EXISTS);
            }
            throw e;
        }
        return new ContractResult(detail(c), CREATED.formatted(c.getContractNo()), null);
    }

    @Transactional(readOnly = true)
    public ContractDetail supplierGet(long supplierId, long id) {
        return detail(own(supplierId, id));
    }

    /** Bước 5, 6: kiểm đủ theo mục 5.2, giao thời hạn (6.2), cảnh báo không chặn. */
    @Transactional
    public ContractResult update(long supplierId, long id, ContractRequest r) {
        Contract c = lockedEditable(supplierId, id);
        Ward ward = validate(r, c.getPartnership().getSupplier());
        apply(c, r, ward);
        checkOverlap(c);
        return new ContractResult(detail(c), null, warnings(c));
    }

    /** Bước 7, 8: sinh tại chỗ từ dữ liệu đã lưu, không lưu file (mục 8, đề xuất 14). */
    @Transactional(readOnly = true)
    public byte[] preview(long supplierId, long id) {
        return pdf.render(detail(own(supplierId, id)));
    }

    /** Bước 9, 10, luồng 1a: kiểm lại bản đã lưu, sinh và lưu PDF, SENT, email kèm file cho từng Admin doanh nghiệp. */
    @Transactional
    public ContractResult send(long supplierId, long id) {
        Contract c = lockedEditable(supplierId, id);
        if (c.getPartnership().getStatus() != PartnershipStatus.ACTIVE) {
            throw new BusinessException(HttpStatus.CONFLICT, NOT_ELIGIBLE);
        }
        validate(toRequest(c), c.getPartnership().getSupplier());
        if (c.getStartDate().isBefore(LocalDate.now(clock))) {
            throw field(START_PAST, "startDate");
        }
        checkOverlap(c);
        String key = files.save(pdf.render(detail(c)), FileStorage.FileType.PDF, "contract-pdf");
        c.send(key, clock.instant());
        Partnership p = c.getPartnership();
        notifyCompany(c, SENT_EVENT, "Hợp đồng " + c.getContractNo() + " từ " + p.getSupplier().getDisplayName(),
                "contract-sent", Map.of(), key);
        return new ContractResult(detail(c), SENT.formatted(c.getContractNo()), warnings(c));
    }

    /** Luồng 1b, BR-18.12: chỉ khi doanh nghiệp chưa phản hồi; file đã gửi giữ trên đĩa cho email đã xếp hàng. */
    @Transactional
    public ContractResult withdraw(long supplierId, long id) {
        own(supplierId, id);
        Contract c = contracts.lockById(id).orElseThrow();
        if (c.getStatus() != ContractStatus.SENT) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        c.withdraw();
        notifyCompany(c, WITHDRAWN_EVENT, "Hợp đồng " + c.getContractNo() + " đã được thu hồi", "contract-withdrawn",
                Map.of(), null);
        return new ContractResult(detail(c), WITHDRAWN.formatted(c.getContractNo()), null);
    }

    /** Luồng 1c: kiểm lý do trước (1c.2.1), rồi trạng thái; báo doanh nghiệp nếu đã từng gửi. */
    @Transactional
    public ContractResult cancel(long supplierId, long id, String rawReason) {
        String reason = reason(rawReason, CANCEL_REASON_REQUIRED, CANCEL_REASON_TOO_LONG);
        Contract c = lockedEditable(supplierId, id);
        c.cancel(reason);
        if (c.getSentAt() != null) {
            notifyCompany(c, CANCELLED_EVENT, "Hợp đồng " + c.getContractNo() + " đã bị hủy", "contract-cancelled",
                    Map.of("reason", reason), null);
        }
        return new ContractResult(detail(c), CANCELLED.formatted(c.getContractNo()), null);
    }

    @Transactional(readOnly = true)
    public Contract supplierContract(long supplierId, long id) {
        return own(supplierId, id);
    }

    @Transactional(readOnly = true)
    public long sentCount(long supplierId) {
        return contracts.countByPartnershipSupplierIdAndStatus(supplierId, ContractStatus.SENT);
    }

    // ---- doanh nghiệp (UC-19) ----

    @Transactional(readOnly = true)
    public List<ContractRow> companyList(long companyId, String status) {
        return contracts.findForCompany(companyId, status(status)).stream()
                .map(c -> ContractRow.of(c, c.getPartnership().getSupplier().getDisplayName())).toList();
    }

    @Transactional(readOnly = true)
    public ContractDetail companyGet(long companyId, long id) {
        return detail(ownByCompany(companyId, id));
    }

    @Transactional(readOnly = true)
    public Contract companyContract(long companyId, long id) {
        return ownByCompany(companyId, id);
    }

    /** Bước 3 đến 5, luồng 5a: thứ tự lỗi 3.1, 4.2, 4.1 (thiết kế đợt 5 mục 9.7). */
    @Transactional
    public ContractResult confirm(long companyId, long accountId, long id, MultipartFile scan) {
        Contract c = sentForCompany(companyId, id);
        LocalDate today = LocalDate.now(clock);
        if (c.getEndDate().isBefore(today)) {
            throw new BusinessException(HttpStatus.CONFLICT, EXPIRED);
        }
        StoredFile stored = null;
        if (scan != null && !scan.isEmpty()) {
            if (scan.getSize() > MAX_SCAN_BYTES || files.detect(scan) == null) {
                throw field(SCAN_INVALID, "scan");
            }
            stored = files.save(scan, "contract-scan");
        }
        boolean active = !c.getStartDate().isAfter(today);
        c.confirm(accounts.getReferenceById(accountId), clock.instant(), stored, active);
        String start = DATE.format(c.getStartDate());
        notifySupplier(c, CONFIRMED_EVENT, " đã xác nhận hợp đồng ", "contract-confirmed", Map.of("startDate", start));
        if (active) {
            notifyActivated(c);
        }
        return new ContractResult(detail(c),
                active ? ACTIVATED.formatted(c.getContractNo()) : CONFIRMED.formatted(c.getContractNo(), start), null);
    }

    /** Luồng 3a, BR-19.5: kiểm lý do trước (3a.2.1), rồi trạng thái. */
    @Transactional
    public ContractResult reject(long companyId, long id, String rawReason) {
        String reason = reason(rawReason, REJECT_REASON_REQUIRED, REJECT_REASON_TOO_LONG);
        Contract c = sentForCompany(companyId, id);
        c.reject(reason);
        notifySupplier(c, REJECTED_EVENT, " đã từ chối hợp đồng ", "contract-rejected", Map.of("reason", reason));
        return new ContractResult(detail(c), REJECTED.formatted(c.getContractNo()), null);
    }

    /**
     * BR-19.3: nút dự phòng "Chuyển hiệu lực" khi tác vụ (transitionScheduled) chưa chạy hoặc lỗi (thiết kế đợt 7 mục
     * 2.2). Thiết lập và đặt món xét theo thời hạn (ContractRules) nên trạng thái chỉ để hiển thị.
     */
    @Transactional
    public ContractResult activate(long companyId, long id) {
        ownByCompany(companyId, id);
        Contract c = contracts.lockById(id).orElseThrow();
        String message = ACTIVATED.formatted(c.getContractNo());
        if (c.getStatus() == ContractStatus.ACTIVE) {
            return new ContractResult(detail(c), message, null);
        }
        if (c.getStatus() != ContractStatus.CONFIRMED) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        LocalDate today = LocalDate.now(clock);
        if (c.getStartDate().isAfter(today)) {
            throw new BusinessException(HttpStatus.CONFLICT, NOT_YET.formatted(DATE.format(c.getStartDate())));
        }
        if (c.getEndDate().isBefore(today)) {
            throw new BusinessException(HttpStatus.CONFLICT, EXPIRED);
        }
        c.activate();
        notifyActivated(c);
        return new ContractResult(detail(c), message, null);
    }

    @Transactional(readOnly = true)
    public long pendingCount(long companyId) {
        return contracts.countByPartnershipCompanyIdAndStatus(companyId, ContractStatus.SENT);
    }

    // ---- tác vụ theo lịch (thiết kế đợt 7 mục 2.2) ----

    @Transactional(readOnly = true)
    public List<Long> dueTransitions() {
        LocalDate today = LocalDate.now(clock);
        return contracts.findDueTransitions(today, today.plusDays(REMIND_DAYS));
    }

    /**
     * BR-19.3, BR-21.2: tới ngày bắt đầu thì ACTIVE và báo hai bên; quá ngày kết thúc thì EXPIRED (cả hợp đồng chưa từng
     * ACTIVE vì tác vụ không chạy suốt thời hạn). Khóa dòng rồi kiểm lại nên chạy lại hay trùng với nút dự phòng không
     * đổi gì thêm (NFR-06).
     */
    @Transactional
    public void transitionScheduled(long id) {
        Contract c = contracts.lockById(id).orElseThrow();
        LocalDate today = LocalDate.now(clock);
        ContractStatus status = c.getStatus();
        boolean confirmed = status == ContractStatus.CONFIRMED;
        if (status == ContractStatus.TERMINATING && c.getTerminationDate().isBefore(today)) {
            c.terminate();
            ended(c, TERMINATED_EVENT, "Hợp đồng " + c.getContractNo() + " đã chấm dứt sau ngày "
                    + DATE.format(c.getTerminationDate()), "đã chấm dứt");
        } else if ((confirmed || status == ContractStatus.ACTIVE) && c.getEndDate().isBefore(today)) {
            c.expire();
            ended(c, EXPIRED_EVENT, "Hợp đồng " + c.getContractNo() + " đã hết hạn", "đã hết hạn");
        } else if (confirmed && !c.getStartDate().isAfter(today)) {
            c.activate();
            notifyActivated(c);
        }
        // BR-21.1 (thiết kế mục 9, đề xuất 4): một lần khi còn từ 1 đến 30 ngày, kể cả chạy bù khi lỡ ngày.
        if (c.getStatus() == ContractStatus.ACTIVE && c.getExpiryRemindedAt() == null
                && !c.getEndDate().isAfter(today.plusDays(REMIND_DAYS))) {
            c.markExpiryReminded(clock.instant());
            notices.toBoth(c, EXPIRY_REMINDER_EVENT, "Hợp đồng " + c.getContractNo() + " sẽ hết hạn sau ngày "
                    + DATE.format(c.getEndDate()), List.of("Hệ thống không tự gia hạn. Muốn hợp tác tiếp, hai bên lập "
                    + "hợp đồng mới."), EXPIRY_REMINDER_EVENT + ":" + c.getId());
        }
    }

    /** BR-21.7: hủy lượt đặt sau ngày phục vụ cuối, báo nhân viên rồi hai bên; đơn đã chốt giữ nguyên. */
    private void ended(Contract c, String event, String subject, String why) {
        int cancelled = bookings.cancelAfter(c, c.lastServiceDate(), why);
        List<String> lines = new ArrayList<>(List.of("Các đơn đã chốt vẫn giao nhận và thanh toán bình thường.",
                "Nhà cung cấp lập bảng kê cho kỳ cuối."));
        if (cancelled > 0) {
            lines.add("Đã hủy " + cancelled + " lượt đặt chưa chốt của các ngày sau ngày phục vụ cuối.");
        }
        notices.toBoth(c, event, subject, lines, event + ":" + c.getId());
    }

    // ---- kiểm tra ----

    /** Câu 2.1, 2.2 (BR-18.1, BR-18.2). */
    private void checkEligible(Partnership p) {
        boolean priceConfirmed = versions.findByPartnershipId(p.getId()).stream()
                .anyMatch(v -> PRICE_CONFIRMED.contains(v.getStatus()));
        if (p.getStatus() != PartnershipStatus.ACTIVE || !priceConfirmed) {
            throw new BusinessException(HttpStatus.CONFLICT, NOT_ELIGIBLE);
        }
        contracts.findByPartnershipIdOrderByIdDesc(p.getId()).stream().filter(c -> OPEN.contains(c.getStatus()))
                .findFirst().ifPresent(c -> {
                    throw new BusinessException(HttpStatus.CONFLICT, OPEN_EXISTS, Map.of("contractId", c.getId()));
                });
    }

    /** Câu 6.2 (BR-18.2, Q-10, Q-67): giao với hợp đồng đã xác nhận, chưa kết thúc của cùng cặp. */
    private void checkOverlap(Contract c) {
        for (Contract o : contracts.findByPartnershipIdOrderByIdDesc(c.getPartnership().getId())) {
            if (!o.getId().equals(c.getId()) && ContractRules.CONFIRMED_UNFINISHED.contains(o.getStatus())
                    && ContractRules.overlaps(c.getStartDate(), c.getEndDate(), o.getStartDate(), o.getEndDate())) {
                String last = DATE.format(o.getEndDate());
                String message = OVERLAP.formatted(o.getContractNo(), DATE.format(o.getStartDate()), last, last);
                throw new BusinessException(HttpStatus.CONFLICT, message, Map.of("errors", Map.of("startDate", message)));
            }
        }
    }

    /** Bảng mục 5.2; lỗi theo đường dẫn, câu chung 6.1. Trả Phường/Xã giao hàng đã kiểm. */
    private Ward validate(ContractRequest r, Supplier supplier) {
        Map<String, String> e = new LinkedHashMap<>();
        text(e, "representativeA", r.representativeA(), MAX_TEXT, true);
        text(e, "representativeATitle", r.representativeATitle(), MAX_TEXT, true);
        text(e, "representativeB", r.representativeB(), MAX_TEXT, true);
        text(e, "representativeBTitle", r.representativeBTitle(), MAX_TEXT, true);
        text(e, "servingTarget", r.servingTarget(), MAX_TEXT, true);
        if (r.scopes() == null || r.scopes().isEmpty()) {
            e.put("scopes", SCOPES_REQUIRED);
        } else {
            Set<Long> served = new HashSet<>(supplier.getMealTypes().stream().map(MealType::getId).toList());
            Set<Long> seen = new HashSet<>();
            for (int i = 0; i < r.scopes().size(); i++) {
                ContractRequest.ScopeInput s = r.scopes().get(i) != null ? r.scopes().get(i)
                        : new ContractRequest.ScopeInput(null, null, null, null);
                String at = "scopes[" + i + "].";
                if (s.mealTypeId() == null) {
                    e.put(at + "mealTypeId", MEAL_TYPE_REQUIRED);
                } else if (!served.contains(s.mealTypeId())) {
                    e.put(at + "mealTypeId", MEAL_TYPE_NOT_SERVED);
                } else if (!seen.add(s.mealTypeId())) {
                    e.put(at + "mealTypeId", MEAL_TYPE_DUPLICATE);
                }
                if (s.weekdays() == null || s.weekdays().isEmpty()
                        || s.weekdays().stream().anyMatch(x -> x == null || !WEEKDAYS.contains(x))) {
                    e.put(at + "weekdays", WEEKDAYS_REQUIRED);
                }
                if (!inRange(s.expectedMin(), 1, MAX_EXPECTED)) {
                    e.put(at + "expectedMin", EXPECTED_RANGE);
                }
                if (!inRange(s.expectedMax(), 1, MAX_EXPECTED)) {
                    e.put(at + "expectedMax", EXPECTED_RANGE);
                } else if (s.expectedMin() != null && s.expectedMax() < s.expectedMin()) {
                    e.put(at + "expectedMax", EXPECTED_ORDER);
                }
            }
        }
        ContractRequest.DeliveryInput d = r.delivery() != null ? r.delivery()
                : new ContractRequest.DeliveryInput(null, null, null, null, null, null);
        text(e, "delivery.pointName", d.pointName(), MAX_TEXT, true);
        text(e, "delivery.street", d.street(), MAX_TEXT, true);
        Ward ward = d.wardId() == null ? null : wards.findById(d.wardId()).orElse(null);
        if (ward == null) {
            e.put("delivery.wardId", WARD_REQUIRED);
        }
        text(e, "delivery.receiverName", d.receiverName(), MAX_TEXT, true);
        if (blank(d.receiverPhone())) {
            e.put("delivery.receiverPhone", REQUIRED);
        } else if (!PHONE.matcher(d.receiverPhone()).matches()) {
            e.put("delivery.receiverPhone", PHONE_INVALID);
        }
        text(e, "delivery.note", d.note(), MAX_NOTE, false);
        if (r.startDate() == null) {
            e.put("startDate", REQUIRED);
        }
        if (r.endDate() == null) {
            e.put("endDate", REQUIRED);
        } else if (r.startDate() != null && !r.endDate().isAfter(r.startDate())) {
            e.put("endDate", END_AFTER_START);
        }
        if (r.billingCycle() == null) {
            e.put("billingCycle", CYCLE_REQUIRED);
        } else if (r.billingCycle() != BillingCycle.DAY && !inRange(r.paymentDueDays(), 1, 90)) {
            e.put("paymentDueDays", DUE_DAYS_RANGE);
        }
        if (!inRange(r.noticeDays(), 1, 365)) {
            e.put("noticeDays", NOTICE_DAYS_RANGE);
        }
        text(e, "partBText", r.partBText(), MAX_PART_B, true);
        if (!e.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, GlobalExceptionHandler.INVALID_FIELDS,
                    Map.of("errors", e));
        }
        return ward;
    }

    private void apply(Contract c, ContractRequest r, Ward ward) {
        c.edit(r.representativeA().strip(), r.representativeATitle().strip(), r.representativeB().strip(),
                r.representativeBTitle().strip(), r.servingTarget().strip(), r.startDate(), r.endDate(),
                r.billingCycle(), r.paymentDueDays(), r.noticeDays(), r.partBText().strip());
        ContractRequest.DeliveryInput d = r.delivery();
        c.editDelivery(d.pointName().strip(), d.street().strip(), ward, d.receiverName().strip(), d.receiverPhone(),
                blank(d.note()) ? null : d.note().strip());
        // Xóa dòng cũ trước khi chèn: Hibernate chèn trước khi xóa, sẽ vướng UNIQUE (contract_id, meal_type_id).
        c.getScopes().clear();
        contracts.flush();
        for (ContractRequest.ScopeInput s : r.scopes()) {
            String days = String.join(",", WEEKDAYS.stream().filter(s.weekdays()::contains).toList());
            c.getScopes().add(new ContractScope(c, mealTypes.getReferenceById(s.mealTypeId()), days, s.expectedMin(),
                    s.expectedMax()));
        }
        contracts.flush();
    }

    /** Bản đã lưu dưới dạng request, để gửi kiểm lại bằng cùng hàm validate. */
    private static ContractRequest toRequest(Contract c) {
        DeliveryAddress d = c.getDelivery();
        return new ContractRequest(c.getRepresentativeA(), c.getRepresentativeATitle(), c.getRepresentativeB(),
                c.getRepresentativeBTitle(), c.getServingTarget(),
                c.getScopes().stream().map(s -> new ContractRequest.ScopeInput(s.getMealType().getId(), weekdays(s),
                        s.getExpectedMin(), s.getExpectedMax())).toList(),
                new ContractRequest.DeliveryInput(d.getPointName(), d.getAddress().getStreet(),
                        d.getAddress().getWard().getId(), d.getReceiverName(), d.getReceiverPhone(), d.getNote()),
                c.getStartDate(), c.getEndDate(), c.getBillingCycle(), c.getPaymentDueDays(), c.getNoticeDays(),
                c.getPartBText());
    }

    /** Cảnh báo mục 5.2 (không chặn): Phường/Xã ngoài khu vực giao; bảng giá chưa có hiệu lực tại ngày bắt đầu. */
    private List<String> warnings(Contract c) {
        List<String> w = new ArrayList<>();
        Partnership p = c.getPartnership();
        Long wardId = c.getDelivery().getAddress().getWard().getId();
        if (p.getSupplier().getDeliveryWards().stream().noneMatch(x -> x.getId().equals(wardId))) {
            w.add(OUT_OF_AREA);
        }
        if (c.getStartDate() != null && priceLookup.versionFor(p.getId(), c.getStartDate()).isEmpty()) {
            versions.findByPartnershipId(p.getId()).stream()
                    .filter(v -> v.getEffectiveDate() != null && v.getStatus() != PriceListStatus.CANCELLED)
                    .map(PriceListVersion::getEffectiveDate).min(Comparator.naturalOrder())
                    .ifPresent(d -> w.add(PRICE_LATER.formatted(DATE.format(d))));
        }
        return w;
    }

    // ---- dùng chung ----

    /**
     * shortcut: tên pháp lý, mã số thuế, địa chỉ hai bên đọc trực tiếp từ hồ sơ (file PDF đã gửi là bản cố định);
     * chép vào hợp đồng khi có UC đổi hồ sơ cần giữ lịch sử (thiết kế đợt 5 mục 8, đề xuất 9).
     */
    ContractDetail detail(Contract c) {
        Partnership p = c.getPartnership();
        Company company = p.getCompany();
        Supplier s = p.getSupplier();
        Kitchen k = c.getKitchen();
        String kitchenAddress = k.getAddress().fullText();
        DeliveryAddress d = c.getDelivery();
        Address a = d.getAddress();
        Ward w = a.getWard();
        UserAccount by = c.getConfirmedBy();
        return new ContractDetail(c.getId(), c.getContractNo(), c.getStatus(), p.getId(),
                c.getContractTemplate().getName(),
                new ContractDetail.PartyA(company.getLegalName(), company.getTaxCode(), company.getAddress().fullText(),
                        c.getRepresentativeA(), c.getRepresentativeATitle()),
                new ContractDetail.PartyB(s.getLegalName(), s.getTaxCode(), kitchenAddress, c.getRepresentativeB(),
                        c.getRepresentativeBTitle(), new ContractDetail.Kitchen(k.getCode(), k.getName(), kitchenAddress)),
                c.getServingTarget(),
                c.getScopes().stream().map(x -> new ContractDetail.Scope(x.getMealType().getId(),
                        x.getMealType().getName(), weekdays(x), x.getExpectedMin(), x.getExpectedMax())).toList(),
                new ContractDetail.Delivery(d.getPointName(), a.getStreet(), w.getId(), w.getName(),
                        w.getProvince().getId(), w.getProvince().getName(), d.getReceiverName(), d.getReceiverPhone(),
                        d.getNote()),
                c.getStartDate(), c.getEndDate(), c.getBillingCycle(), c.getPaymentDueDays(), c.getNoticeDays(),
                PRICE_CLAUSE, c.getPartBText(), c.getSentAt(), c.getSentPdfKey() != null, c.getConfirmedAt(),
                by == null ? null : by.getFullName(), c.getScanFileKey() != null, c.getScanFileName(),
                c.getRejectReason(), c.getCancelReason(),
                s.getMealTypes().stream().sorted(Comparator.comparing(MealType::getId))
                        .map(m -> new ContractDetail.MealTypeOption(m.getId(), m.getName())).toList(),
                c.getTerminationDate(), c.lastServiceDate(),
                c.getStatus() == ContractStatus.ACTIVE && c.getNoticeDays() != null
                        ? LocalDate.now(clock).plusDays(c.getNoticeDays()) : null,
                terminations.findByContractIdOrderByIdDesc(c.getId()).stream()
                        .map(t -> new ContractDetail.Termination(t.getId(), t.getKind(), t.getRequestedBy(),
                                t.getReason(), t.getTerminationDate(), t.getStatus(), t.getResponseReason(),
                                t.getCreatedAt(), t.getRespondedAt())).toList());
    }

    /** BR-18.9: HĐ-năm-số thứ tự theo dãy riêng của nhà cung cấp và năm; số không tái sử dụng. */
    private String nextNumber(long supplierId) {
        int year = LocalDate.now(clock).getYear();
        Integer no = jdbc.queryForObject("""
                insert into contract_number_counter (supplier_id, year, last_no) values (?, ?, 1)
                on conflict (supplier_id, year) do update set last_no = contract_number_counter.last_no + 1
                returning last_no""", Integer.class, supplierId, year);
        return "HĐ-%d-%04d".formatted(year, no);
    }

    private Partnership ownPartnership(long supplierId, long partnershipId) {
        return partnerships.findByIdAndSupplierId(partnershipId, supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, PriceListService.PARTNER_NOT_FOUND));
    }

    private Contract own(long supplierId, long id) {
        return contracts.findForSupplier(id, supplierId).orElseThrow(ContractService::notFound);
    }

    private Contract ownByCompany(long companyId, long id) {
        return contracts.findForCompany(id, companyId).orElseThrow(ContractService::notFound);
    }

    private Contract lockedEditable(long supplierId, long id) {
        own(supplierId, id);
        Contract c = contracts.lockById(id).orElseThrow();
        if (c.getStatus() != ContractStatus.DRAFT && c.getStatus() != ContractStatus.REJECTED) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        return c;
    }

    /** UC-19 3.1: thu hồi, hủy, hoặc Admin khác đã phản hồi (khóa dòng nên người sau đọc trạng thái mới). */
    private Contract sentForCompany(long companyId, long id) {
        ownByCompany(companyId, id);
        Contract c = contracts.lockById(id).orElseThrow();
        if (c.getStatus() != ContractStatus.SENT) {
            throw new BusinessException(HttpStatus.CONFLICT, NOT_SENT);
        }
        return c;
    }

    private void notifyCompany(Contract c, String event, String subject, String template, Map<String, Object> extra,
            String attachmentKey) {
        Map<String, Object> variables = new HashMap<>(extra);
        variables.put("supplierName", c.getPartnership().getSupplier().getDisplayName());
        variables.put("contractNo", c.getContractNo());
        variables.put("link", email.page("/company/contracts/" + c.getId()));
        for (UserAccount to : accounts.findActiveCompanyAdmins(c.getPartnership().getCompany().getId())) {
            email.enqueue(event, to, subject, template, variables, dedupe(event, c, to), attachmentKey,
                    attachmentKey == null ? null : c.getContractNo() + ".pdf");
        }
    }

    private void notifySupplier(Contract c, String event, String subjectMiddle, String template,
            Map<String, Object> extra) {
        String companyName = c.getPartnership().getCompany().getLegalName();
        Map<String, Object> variables = new HashMap<>(extra);
        variables.put("companyName", companyName);
        variables.put("contractNo", c.getContractNo());
        variables.put("link", email.page("/supplier/contracts/" + c.getId()));
        for (UserAccount to : accounts.findSupplierAccounts(c.getPartnership().getSupplier().getId())) {
            if (to.getStatus() == AccountStatus.ACTIVE) {
                email.enqueue(event, to, companyName + subjectMiddle + c.getContractNo(), template, variables,
                        dedupe(event, c, to));
            }
        }
    }

    /** BR-19.3: chuyển ACTIVE thì báo hai bên. */
    private void notifyActivated(Contract c) {
        Partnership p = c.getPartnership();
        String subject = "Hợp đồng " + c.getContractNo() + " đã có hiệu lực";
        Map<String, Object> extra = Map.of("companyName", p.getCompany().getLegalName());
        notifyCompany(c, ACTIVATED_EVENT, subject, "contract-activated", extra, null);
        Map<String, Object> variables = new HashMap<>();
        variables.put("companyName", p.getCompany().getLegalName());
        variables.put("supplierName", p.getSupplier().getDisplayName());
        variables.put("contractNo", c.getContractNo());
        variables.put("link", email.page("/supplier/contracts/" + c.getId()));
        for (UserAccount to : accounts.findSupplierAccounts(p.getSupplier().getId())) {
            if (to.getStatus() == AccountStatus.ACTIVE) {
                email.enqueue(ACTIVATED_EVENT, to, subject, "contract-activated", variables, dedupe(ACTIVATED_EVENT, c, to));
            }
        }
    }

    /** Gửi, thu hồi rồi gửi lại cùng hợp đồng là các sự kiện khác nhau: khóa kèm số @Version lúc đọc. */
    private static String dedupe(String event, Contract c, UserAccount to) {
        return event + ":" + c.getId() + ":" + c.getVersion() + ":" + to.getId();
    }

    private static List<String> weekdays(ContractScope s) {
        return s.getServingWeekdays() == null || s.getServingWeekdays().isEmpty() ? List.of()
                : Arrays.asList(s.getServingWeekdays().split(","));
    }

    private static void text(Map<String, String> e, String path, String value, int max, boolean required) {
        if (blank(value)) {
            if (required) {
                e.put(path, REQUIRED);
            }
        } else if (value.strip().length() > max) {
            e.put(path, TOO_LONG.formatted(max));
        } else if (CONTROL.matcher(value).find()) {
            e.put(path, INVALID_CHARS);   // openhtmltopdf ném lỗi với ký tự điều khiển
        }
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    private static boolean inRange(Integer v, int min, int max) {
        return v != null && v >= min && v <= max;
    }

    static String reason(String raw, String requiredMessage, String tooLongMessage) {
        String reason = raw == null ? "" : raw.strip();
        if (reason.isEmpty() || reason.length() > MAX_REASON) {
            throw field(reason.isEmpty() ? requiredMessage : tooLongMessage, "reason");
        }
        return reason;
    }

    static BusinessException field(String message, String path) {
        return new BusinessException(HttpStatus.BAD_REQUEST, message, Map.of("errors", Map.of(path, message)));
    }

    private static ContractStatus status(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return ContractStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, GlobalExceptionHandler.INVALID_VALUE);
        }
    }

    private static BusinessException notFound() {
        return new BusinessException(HttpStatus.NOT_FOUND, NOT_FOUND);
    }
}
