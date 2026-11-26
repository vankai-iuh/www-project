package www.n14.service.payment;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.payment.StatementViews.BillablePeriod;
import www.n14.dto.payment.StatementViews.PendingPeriod;
import www.n14.dto.payment.StatementViews.PendingStatements;
import www.n14.dto.payment.StatementViews.StatementDetail;
import www.n14.dto.payment.StatementViews.StatementLine;
import www.n14.dto.payment.StatementViews.StatementResult;
import www.n14.dto.payment.StatementViews.StatementRow;
import www.n14.entity.account.UserAccount;
import www.n14.entity.contract.BillingCycle;
import www.n14.entity.contract.Contract;
import www.n14.entity.order.MealOrder;
import www.n14.entity.order.OrderLine;
import www.n14.entity.payment.Statement;
import www.n14.entity.payment.StatementStatus;
import www.n14.exception.BusinessException;
import www.n14.repository.account.UserAccountRepository;
import www.n14.repository.contract.ContractRepository;
import www.n14.repository.order.MealOrderRepository;
import www.n14.repository.payment.PaymentMethodRepository;
import www.n14.repository.payment.PaymentRepository;
import www.n14.repository.payment.StatementRepository;
import www.n14.dto.payment.PaymentMethodViews.PaymentMethodView;
import www.n14.dto.payment.PaymentViews.PaymentView;
import www.n14.entity.payment.Payment;
import www.n14.entity.payment.PaymentMethodStatus;
import www.n14.entity.payment.PaymentStatus;
import www.n14.service.notification.EmailService;
import www.n14.service.payment.BillingPeriods.Period;

/**
 * UC-22 lập, gửi và xem bảng kê (Q-94; thiết kế đợt 8 mục 3, 4). Chu kỳ Tuần, Tháng, Quý: nhà cung cấp lập nháp rồi gửi;
 * chu kỳ Ngày: hệ thống lập và gửi khi đơn hoàn thành (onOrderCompleted, gọi trong giao dịch của DeliveryService).
 * Lập bảng kê khóa dòng hợp đồng; sửa hạn và gửi khóa dòng bảng kê. shortcut: ngày phục vụ cuối là ngày kết thúc hợp
 * đồng, đổi sang ngày chấm dứt khi làm UC-21.
 */
@Service
@RequiredArgsConstructor
public class StatementService {

    static final String NOT_FOUND = "Không tìm thấy bảng kê.";
    static final String CONTRACT_NOT_FOUND = "Không tìm thấy hợp đồng.";
    static final String NO_PERIOD = "Không có kỳ thanh toán nào cần lập bảng kê.";                                // 2.1
    static final String TAKEN = "Các đơn của kỳ này đã được lập bảng kê.";                                       // 2.2
    static final String DUE_BEFORE_CREATED = "Hạn thanh toán không được trước ngày lập bảng kê.";                // 4.1
    static final String DUE_AFTER_MAX = "Hạn thanh toán không được sau %s, là ngày kết thúc hợp đồng cộng %d ngày thanh toán."; // 4.2
    static final String DUE_BEFORE_SENT = "Hạn thanh toán không được trước ngày gửi bảng kê.";                   // 4.3
    static final String STATE_CHANGED = "Trạng thái đã thay đổi, vui lòng tải lại.";
    static final String CREATED = "Đã lập bảng kê nháp kỳ %s đến %s.";                                          // đề xuất
    static final String DUE_SAVED = "Đã lưu hạn thanh toán.";                                                     // 3a.2
    static final String SENT = "Đã gửi bảng kê %s cho doanh nghiệp.";                                            // đề xuất
    static final String MAIL_SUBJECT = "Bảng kê %s của hợp đồng %s";                                             // thiết kế 3.6
    static final String EVENT = "STATEMENT_SENT";
    static final String OVERDUE_EVENT = "STATEMENT_OVERDUE";
    static final String MAIL_OVERDUE = "Bảng kê %s đã quá hạn thanh toán (hạn %s). Còn phải thu %s.";             // BR-22.8, đề xuất
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final StatementRepository statements;
    private final PaymentRepository payments;
    private final PaymentMethodRepository methods;
    private final PaymentMethodService methodViews;
    private final MealOrderRepository orders;
    private final ContractRepository contracts;
    private final UserAccountRepository accounts;
    private final DocumentNumbers numbers;
    private final EmailService email;
    private final Clock clock;

    // ---- lập (bước 1, 2) ----

    /** Bước 1: các kỳ đã kết thúc còn đơn hoàn thành chưa vào bảng kê (BR-22.1, BR-22.2). Chu kỳ Ngày: rỗng. */
    @Transactional(readOnly = true)
    public List<BillablePeriod> billablePeriods(long supplierId, long contractId) {
        Contract c = contract(supplierId, contractId);
        return periods(c, orders.findUnbilled(c.getId())).entrySet().stream()
                .map(e -> new BillablePeriod(e.getKey().start(), e.getKey().end(), e.getValue().size(), sum(e.getValue())))
                .toList();
    }

    /** Thiết kế mục 3.5: kỳ chờ lập của mọi hợp đồng và bảng kê nháp chưa gửi. */
    @Transactional(readOnly = true)
    public PendingStatements pending(long supplierId) {
        Map<Contract, List<MealOrder>> byContract = new LinkedHashMap<>();
        orders.findUnbilledForSupplier(supplierId).forEach(o -> byContract.computeIfAbsent(o.getContract(), k -> new ArrayList<>()).add(o));
        List<PendingPeriod> periods = new ArrayList<>();
        byContract.forEach((c, list) -> periods(c, list).forEach((p, os) -> periods.add(new PendingPeriod(c.getId(),
                c.getContractNo(), c.getPartnership().getCompany().getLegalName(), p.start(), p.end(), os.size(), sum(os)))));
        List<StatementRow> drafts = statements.findForSupplier(supplierId).stream()
                .filter(s -> s.getStatus() == StatementStatus.DRAFT).map(s -> row(s, true)).toList();
        return new PendingStatements(periods, drafts);
    }

    /** Bước 2: gom đơn của kỳ, tạo bảng kê DRAFT với hạn đề xuất (BR-22.2, BR-22.5); ngoại lệ 2.1, 2.2. */
    @Transactional
    public StatementResult create(long supplierId, long accountId, long contractId, LocalDate periodStart) {
        contract(supplierId, contractId);
        Contract c = contracts.lockById(contractId).orElseThrow();
        List<MealOrder> due = periods(c, orders.findUnbilled(c.getId())).entrySet().stream()
                .filter(e -> e.getKey().start().equals(periodStart)).map(Map.Entry::getValue).findFirst().orElse(null);
        if (due == null) {
            boolean taken = c.getBillingCycle() != BillingCycle.DAY
                    && statements.existsByContractIdAndPeriodStart(c.getId(), periodStart);
            throw new BusinessException(taken ? HttpStatus.CONFLICT : HttpStatus.BAD_REQUEST, taken ? TAKEN : NO_PERIOD);
        }
        Period p = period(c, due.get(0).getServiceDate());
        LocalDate today = today();
        Statement s = statements.save(new Statement(c, p.start(), p.end(), sum(due),
                BillingPeriods.suggestedDue(p.end(), today, lastDay(c), dueDays(c)), accounts.getReferenceById(accountId),
                clock.instant()));
        due.forEach(o -> o.assignTo(s));
        return new StatementResult(detail(s, true), CREATED.formatted(DATE.format(p.start()), DATE.format(p.end())));
    }

    // ---- nháp: sửa hạn, gửi (bước 3, 4, luồng 3a) ----

    @Transactional
    public StatementResult changeDueDate(long supplierId, long id, LocalDate dueDate) {
        Statement s = lockDraft(supplierId, id);
        checkDue(s, dueDate);
        s.changeDueDate(dueDate);
        return new StatementResult(detail(s, true), DUE_SAVED);
    }

    @Transactional
    public StatementResult send(long supplierId, long accountId, long id, LocalDate dueDate) {
        Statement s = lockDraft(supplierId, id);
        checkDue(s, dueDate);
        if (dueDate.isBefore(today())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, DUE_BEFORE_SENT);
        }
        s.changeDueDate(dueDate);
        issue(s, accounts.getReferenceById(accountId));
        return new StatementResult(detail(s, true), SENT.formatted(s.getStatementNo()));
    }

    // ---- chu kỳ Ngày (luồng 1a) ----

    /** Gọi trong giao dịch chuyển đơn sang COMPLETED; chỉ chu kỳ Ngày tạo bảng kê, hạn là ngày hoàn thành (BR-22.5). */
    public void onOrderCompleted(MealOrder o) {
        Contract c = o.getContract();
        if (c.getBillingCycle() != BillingCycle.DAY || o.getStatement() != null) {
            return;
        }
        Statement s = statements.save(new Statement(c, o.getServiceDate(), o.getServiceDate(), o.getTotalAmount(), today(),
                null, clock.instant()));
        o.assignTo(s);
        issue(s, null);
    }

    // ---- xem (bước 5, 6) ----

    /** status: DRAFT, OPEN (chưa thu đủ), OVERDUE, PAID; partnerId là id doanh nghiệp. */
    @Transactional(readOnly = true)
    public List<StatementRow> supplierList(long supplierId, String status, Long partnerId) {
        return statements.findForSupplier(supplierId).stream()
                .filter(s -> partnerId == null || s.getContract().getPartnership().getCompany().getId().equals(partnerId))
                .filter(s -> matches(s, status)).map(s -> row(s, true)).toList();
    }

    /** partnerId là id nhà cung cấp; không có bảng kê nháp (BR-22.4). */
    @Transactional(readOnly = true)
    public List<StatementRow> companyList(long companyId, String status, Long partnerId) {
        return statements.findForCompany(companyId).stream()
                .filter(s -> partnerId == null || s.getSupplier().getId().equals(partnerId))
                .filter(s -> matches(s, status)).map(s -> row(s, false)).toList();
    }

    @Transactional(readOnly = true)
    public StatementDetail supplierDetail(long supplierId, long id) {
        return detail(statements.findById(id).filter(s -> s.getSupplier().getId() == supplierId)
                .orElseThrow(StatementService::notFound), true);
    }

    @Transactional(readOnly = true)
    public StatementDetail companyDetail(long companyId, long id) {
        return detail(statements.findById(id)
                .filter(s -> s.getStatus() != StatementStatus.DRAFT
                        && s.getContract().getPartnership().getCompany().getId() == companyId)
                .orElseThrow(StatementService::notFound), false);
    }

    // ---- quá hạn (luồng 1d) ----

    /**
     * BR-22.8: bảng kê đã gửi chưa thu đủ mà hạn trước hôm nay thì bật cờ quá hạn và nhắc Admin doanh nghiệp vào ngày đầu
     * quá hạn, sau đó cứ 7 ngày một lần; khóa chống trùng theo số tuần (EmailService) nên quét mỗi phút không gửi lặp.
     */
    @Transactional
    public int remindOverdue() {
        LocalDate today = today();
        int sent = 0;
        for (Statement s : statements.findOverdue(today)) {
            s.markOverdue();
            long week = java.time.temporal.ChronoUnit.DAYS.between(s.getDueDate().plusDays(1), today) / 7;
            String text = MAIL_OVERDUE.formatted(s.getStatementNo(), DATE.format(s.getDueDate()), money(s.remaining()));
            for (UserAccount a : accounts.findActiveCompanyAdmins(s.getContract().getPartnership().getCompany().getId())) {
                email.enqueue(OVERDUE_EVENT, a, text, "menu-notice", Map.of("message", text, "lines", List.of(),
                        "link", email.page("/company/statements/" + s.getId())),
                        OVERDUE_EVENT + ":" + s.getId() + ":" + week + ":" + a.getId());
                sent++;
            }
        }
        return sent;
    }

    // ---- dùng chung ----

    private Contract contract(long supplierId, long contractId) {
        return contracts.findForSupplier(contractId, supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, CONTRACT_NOT_FOUND));
    }

    private Statement lockDraft(long supplierId, long id) {
        Statement s = statements.lockById(id).filter(x -> x.getSupplier().getId() == supplierId)
                .orElseThrow(StatementService::notFound);
        if (s.getStatus() != StatementStatus.DRAFT) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        return s;
    }

    /** BR-22.5: không trước ngày lập, không sau mốc trần (ngày kết thúc hợp đồng cộng số ngày thanh toán). */
    private void checkDue(Statement s, LocalDate dueDate) {
        LocalDate created = createdOn(s);
        Contract c = s.getContract();
        if (dueDate.isBefore(created)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, DUE_BEFORE_CREATED);
        }
        LocalDate max = BillingPeriods.maxDue(lastDay(c), dueDays(c), created);
        if (dueDate.isAfter(max)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, DUE_AFTER_MAX.formatted(DATE.format(max), dueDays(c)));
        }
    }

    /** Bước 4, luồng 1a: cấp số theo năm gửi, chuyển UNPAID, email Admin doanh nghiệp (BR-22.15, BR-22.16). */
    private void issue(Statement s, UserAccount by) {
        Instant now = clock.instant();
        s.send(numbers.next(s.getSupplier().getId(), DocumentNumbers.STATEMENT, today().getYear()), by, now);
        Contract c = s.getContract();
        String subject = MAIL_SUBJECT.formatted(s.getStatementNo(), c.getContractNo());
        List<String> lines = List.of("Kỳ: " + DATE.format(s.getPeriodStart()) + " đến " + DATE.format(s.getPeriodEnd()),
                "Tổng tiền: " + money(s.getTotalAmount()), "Hạn thanh toán: " + DATE.format(s.getDueDate()));
        for (UserAccount a : accounts.findActiveCompanyAdmins(c.getPartnership().getCompany().getId())) {
            email.enqueue(EVENT, a, subject, "menu-notice", Map.of("message", subject, "lines", lines,
                    "link", email.page("/company/statements/" + s.getId())), EVENT + ":" + s.getId() + ":" + a.getId());
        }
    }

    /** Nhóm đơn theo kỳ đã kết thúc (ngày cuối kỳ trước hôm nay), sắp theo ngày bắt đầu. Chu kỳ Ngày không có kỳ để lập. */
    private Map<Period, List<MealOrder>> periods(Contract c, List<MealOrder> unbilled) {
        Map<Period, List<MealOrder>> result = new TreeMap<>((a, b) -> a.start().compareTo(b.start()));
        if (c.getBillingCycle() == BillingCycle.DAY) {
            return result;
        }
        LocalDate today = today();
        for (MealOrder o : unbilled) {
            Period p = period(c, o.getServiceDate());
            if (p.end().isBefore(today)) {
                result.computeIfAbsent(p, k -> new ArrayList<>()).add(o);
            }
        }
        return result;
    }

    private static Period period(Contract c, LocalDate date) {
        return BillingPeriods.of(c.getBillingCycle(), date, c.getStartDate(), lastDay(c));
    }

    /** BR-21.8: kỳ cuối kết thúc ở ngày phục vụ cuối (ngày chấm dứt nếu chấm dứt trước hạn). */
    private static LocalDate lastDay(Contract c) {
        return c.lastServiceDate();
    }

    private static int dueDays(Contract c) {
        return c.getPaymentDueDays() == null ? 0 : c.getPaymentDueDays();
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private LocalDate createdOn(Statement s) {
        return LocalDate.ofInstant(s.getCreatedAt(), clock.getZone());
    }

    private static boolean matches(Statement s, String status) {
        if (status == null || status.isBlank()) {
            return true;
        }
        return switch (status) {
            case "DRAFT" -> s.getStatus() == StatementStatus.DRAFT;
            case "OPEN" -> s.getStatus() == StatementStatus.UNPAID || s.getStatus() == StatementStatus.PARTIALLY_PAID;
            case "OVERDUE" -> s.isOverdue();
            case "PAID" -> s.getStatus() == StatementStatus.PAID;
            default -> true;
        };
    }

    private static BigDecimal sum(List<MealOrder> list) {
        return list.stream().map(MealOrder::getTotalAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    static String money(BigDecimal v) {
        return "%,d".formatted(v.longValue()).replace(',', '.') + "đ";
    }

    private static BusinessException notFound() {
        return new BusinessException(HttpStatus.NOT_FOUND, NOT_FOUND);
    }

    private static StatementRow row(Statement s, boolean forSupplier) {
        Contract c = s.getContract();
        String partner = forSupplier ? c.getPartnership().getCompany().getLegalName()
                : www.n14.service.order.BookingService.supplierName(c);
        return new StatementRow(s.getId(), s.getStatementNo(), partner, c.getId(), c.getContractNo(), s.getPeriodStart(),
                s.getPeriodEnd(), s.getTotalAmount(), s.getPaidAmount(), s.remaining(), s.getDueDate(), s.getStatus(),
                s.isOverdue());
    }

    StatementDetail detail(Statement s, boolean forSupplier) {
        List<StatementLine> lines = new ArrayList<>();
        for (MealOrder o : orders.findByStatement(s.getId())) {
            Map<String, List<OrderLine>> byPackage = new LinkedHashMap<>();
            o.portionLines().forEach(l -> byPackage.computeIfAbsent(l.getPackageCode(), k -> new ArrayList<>()).add(l));
            String meal = o.getShiftDay().getMealShift().getMealType().getName();
            byPackage.forEach((code, ls) -> {
                int qty = ls.stream().mapToInt(l -> l.getAcceptedQty() == null ? 0 : l.getAcceptedQty()).sum();
                BigDecimal amount = ls.stream().map(l -> l.getUnitPrice().multiply(BigDecimal.valueOf(
                        l.getAcceptedQty() == null ? 0 : l.getAcceptedQty()))).reduce(BigDecimal.ZERO, BigDecimal::add);
                lines.add(new StatementLine(o.getServiceDate(), o.getId(), o.getOrderCode(), meal, code,
                        ls.get(0).getPackageName(), qty, ls.get(0).getUnitPrice(), amount));
            });
        }
        boolean draft = s.getStatus() == StatementStatus.DRAFT;
        List<Payment> list = payments.findForStatement(s.getId());
        LocalDate created = createdOn(s);
        Contract c = s.getContract();
        return new StatementDetail(row(s, forSupplier), c.getBillingCycle(), s.getCreatedAt(),
                s.getCreatedBy() == null ? null : s.getCreatedBy().getFullName(), s.getSentAt(),
                s.getSentBy() == null ? null : s.getSentBy().getFullName(), draft ? created : null,
                draft ? BillingPeriods.maxDue(lastDay(c), dueDays(c), created) : null, lines, list.stream().map(this::view).toList(),
                forSupplier ? List.of() : methods.findForSupplier(s.getSupplier().getId()).stream()
                        .filter(m -> m.getStatus() == PaymentMethodStatus.ACTIVE).map(methodViews::view).toList(),
                list.stream().filter(p -> p.getStatus() == PaymentStatus.PENDING).map(Payment::getId).findFirst().orElse(null));
    }

    PaymentView view(Payment p) {
        return new PaymentView(p.getId(), p.getCode(), p.getStatus(), p.getSource(), p.late(), p.getRequestedAmount(),
                methodViews.view(p.getMethod()), p.getAmount(), p.getPaidDate(),
                p.getReceivedMethod() == null ? null : methodViews.view(p.getReceivedMethod()), p.getTransactionRef(),
                p.getVoidReason(), p.getCreatedAt(), name(p.getCreatedBy()), p.getRecordedAt(), name(p.getRecordedBy()),
                p.getVoidedAt(), name(p.getVoidedBy()));
    }

    private static String name(UserAccount a) {
        return a == null ? null : a.getFullName();
    }
}
