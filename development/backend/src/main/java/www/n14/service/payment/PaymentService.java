package www.n14.service.payment;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.payment.PaymentViews.PaymentCreated;
import www.n14.dto.payment.PaymentViews.PaymentInstruction;
import www.n14.dto.payment.PaymentViews.RecordRequest;
import www.n14.dto.payment.StatementViews.StatementResult;
import www.n14.entity.account.UserAccount;
import www.n14.entity.payment.Payment;
import www.n14.entity.payment.PaymentMethod;
import www.n14.entity.payment.PaymentMethodStatus;
import www.n14.entity.payment.PaymentMethodType;
import www.n14.entity.payment.PaymentSource;
import www.n14.entity.payment.PaymentStatus;
import www.n14.entity.payment.Statement;
import www.n14.entity.payment.StatementStatus;
import www.n14.exception.BusinessException;
import www.n14.repository.account.UserAccountRepository;
import www.n14.repository.payment.PaymentMethodRepository;
import www.n14.repository.payment.PaymentRepository;
import www.n14.repository.payment.StatementRepository;
import www.n14.service.notification.EmailService;

/**
 * UC-22 bước 7 đến 10, luồng 8a, 10a (thiết kế đợt 8 mục 5): phiếu thanh toán, VietQR, xác nhận, mô phỏng, hủy lần thu.
 * Mọi thao tác khóa dòng bảng kê rồi mới kiểm; phiếu có @Version nên hai thao tác cùng lúc trên một phiếu, người sau 409.
 */
@Service
@RequiredArgsConstructor
public class PaymentService {

    static final String NOT_FOUND = "Không tìm thấy phiếu thanh toán.";
    static final String STATE_CHANGED = "Trạng thái đã thay đổi, vui lòng tải lại.";
    static final String METHOD_INVALID = "Phương thức thanh toán không còn sử dụng.";                            // đề xuất
    static final String PENDING_EXISTS = "Bảng kê đang có phiếu thanh toán chờ nhà cung cấp xác nhận.";          // 8.1
    static final String PAID = "Bảng kê đã được thanh toán đủ.";                                                 // 8.2
    static final String AMOUNT = "Số tiền ghi nhận không hợp lệ. Số còn phải thu là %s.";                         // 10.1
    static final String REF_REQUIRED = "Vui lòng nhập mã giao dịch.";                                           // đề xuất
    static final String DATE_FUTURE = "Ngày nhận không được sau hôm nay.";                                       // đề xuất
    static final String REASON = "Vui lòng nhập lý do hủy lần thu.";                                            // 10a.2.1
    static final String CREATED = "Đã tạo phiếu thanh toán %s.";                                                // đề xuất
    static final String RECORDED = "Đã ghi nhận %s cho bảng kê %s.";                                            // đề xuất
    static final String SIMULATED = "Đã ghi nhận thanh toán mô phỏng.";                                          // đề xuất
    static final String VOIDED = "Đã hủy lần thu %s ngày %s.";                                                  // 10a.2
    static final String MAIL_CREATED = "Doanh nghiệp %s đã tạo phiếu thanh toán %s cho bảng kê %s.";             // thiết kế 5.1
    static final String MAIL_RECORDED = "Nhà cung cấp đã ghi nhận %s cho bảng kê %s.";                           // đề xuất
    static final String MAIL_SIMULATED = "Doanh nghiệp %s đã thanh toán mô phỏng phiếu %s, %s.";                  // đề xuất
    static final String MAIL_VOIDED = "Nhà cung cấp đã hủy lần thu %s ngày %s của bảng kê %s. Lý do: %s";         // đề xuất
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final StatementRepository statements;
    private final PaymentRepository payments;
    private final PaymentMethodRepository methods;
    private final UserAccountRepository accounts;
    private final StatementService statementService;
    private final DocumentNumbers numbers;
    private final EmailService email;
    private final Clock clock;

    @Value("${app.payment.demo-mode:false}")
    private boolean demoMode;

    // ---- doanh nghiệp (bước 7, 8, luồng 8a) ----

    @Transactional
    public PaymentCreated create(long companyId, long accountId, long statementId, long methodId) {
        Statement s = statements.lockById(statementId).filter(x -> ofCompany(x, companyId)
                && x.getStatus() != StatementStatus.DRAFT).orElseThrow(PaymentService::statementNotFound);
        if (s.getStatus() == StatementStatus.PAID) {
            throw new BusinessException(HttpStatus.CONFLICT, PAID);
        }
        if (payments.existsByStatementIdAndStatus(s.getId(), PaymentStatus.PENDING)) {
            throw new BusinessException(HttpStatus.CONFLICT, PENDING_EXISTS);
        }
        PaymentMethod m = methods.findForSupplier(methodId, s.getSupplier().getId())
                .filter(x -> x.getStatus() == PaymentMethodStatus.ACTIVE)
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, METHOD_INVALID));
        String code = numbers.next(s.getSupplier().getId(), DocumentNumbers.PAYMENT, LocalDate.now(clock).getYear());
        Payment p = payments.save(new Payment(s, m, code, s.remaining(), accounts.getReferenceById(accountId), clock.instant()));
        notifySupplier(s, "PAYMENT_CREATED", MAIL_CREATED.formatted(companyName(s), code, s.getStatementNo()), p);
        return new PaymentCreated(instruction(p), CREATED.formatted(code));
    }

    @Transactional(readOnly = true)
    public PaymentInstruction instruction(long companyId, long paymentId) {
        return instruction(payments.findById(paymentId).filter(p -> ofCompany(p.getStatement(), companyId))
                .orElseThrow(PaymentService::notFound));
    }

    /** Luồng 8a (BR-22.17): chỉ ở chế độ demo, phiếu Chuyển khoản còn chờ; tắt thì 404 như không có endpoint. */
    @Transactional
    public StatementResult simulate(long companyId, long accountId, long paymentId) {
        if (!demoMode) {
            throw notFound();
        }
        Payment p = payments.findById(paymentId).filter(x -> ofCompany(x.getStatement(), companyId))
                .orElseThrow(PaymentService::notFound);
        Statement s = statements.lockById(p.getStatement().getId()).orElseThrow();
        if (p.getStatus() != PaymentStatus.PENDING || p.getMethod().getType() != PaymentMethodType.BANK_TRANSFER) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        p.record(p.getRequestedAmount(), LocalDate.now(clock), p.getMethod(), null, PaymentSource.SIMULATED,
                accounts.getReferenceById(accountId), clock.instant());
        settle(s);
        notifySupplier(s, "PAYMENT_SIMULATED", MAIL_SIMULATED.formatted(companyName(s), p.getCode(),
                StatementService.money(p.getAmount())), p);
        return new StatementResult(statementService.detail(s, false), SIMULATED);
    }

    // ---- nhà cung cấp (bước 9, 10, luồng 10a) ----

    @Transactional
    public StatementResult record(long supplierId, long accountId, long paymentId, RecordRequest r) {
        Payment p = forSupplier(supplierId, paymentId);
        Statement s = statements.lockById(p.getStatement().getId()).orElseThrow();
        if (p.getStatus() != PaymentStatus.PENDING) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        BigDecimal remaining = s.remaining();
        if (r.amount().signum() <= 0 || r.amount().compareTo(remaining) > 0 || r.amount().stripTrailingZeros().scale() > 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, AMOUNT.formatted(StatementService.money(remaining)));
        }
        if (r.paidDate().isAfter(LocalDate.now(clock))) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, DATE_FUTURE);
        }
        PaymentMethod received = methods.findForSupplier(r.methodId(), supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, METHOD_INVALID));
        String ref = r.transactionRef() == null || r.transactionRef().isBlank() ? null : r.transactionRef().trim();
        if (received.getType() == PaymentMethodType.BANK_TRANSFER && ref == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, REF_REQUIRED);
        }
        p.record(r.amount(), r.paidDate(), received, ref, PaymentSource.MANUAL, accounts.getReferenceById(accountId),
                clock.instant());
        settle(s);
        String amount = StatementService.money(r.amount());
        notifyCompany(s, "PAYMENT_RECORDED", MAIL_RECORDED.formatted(amount, s.getStatementNo()), p);
        return new StatementResult(statementService.detail(s, true), RECORDED.formatted(amount, s.getStatementNo()));
    }

    @Transactional
    public StatementResult voidPayment(long supplierId, long accountId, long paymentId, String reason) {
        String text = reason == null ? "" : reason.trim();
        if (text.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, REASON);
        }
        Payment p = forSupplier(supplierId, paymentId);
        Statement s = statements.lockById(p.getStatement().getId()).orElseThrow();
        if (p.getStatus() != PaymentStatus.RECORDED) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        p.voidWith(text, accounts.getReferenceById(accountId), clock.instant());
        settle(s);
        String amount = StatementService.money(p.getAmount());
        String day = DATE.format(p.getPaidDate());
        notifyCompany(s, "PAYMENT_VOIDED", MAIL_VOIDED.formatted(amount, day, s.getStatementNo(), text), p);
        return new StatementResult(statementService.detail(s, true), VOIDED.formatted(amount, day));
    }

    // ---- dùng chung ----

    /** BR-22.7, BR-22.11: tính lại số đã thu từ các lần thu RECORDED và trạng thái bảng kê. */
    private void settle(Statement s) {
        payments.flush();
        s.settle(payments.recordedTotal(s.getId()));
    }

    PaymentInstruction instruction(Payment p) {
        PaymentMethod m = p.getMethod();
        boolean transfer = m.getType() == PaymentMethodType.BANK_TRANSFER;
        String content = VietQr.transferContent(p.getCode(), p.getStatement().getContract().getContractNo());
        return new PaymentInstruction(p.getId(), p.getCode(), p.getStatus(), p.getRequestedAmount(), m.getType(),
                transfer ? m.getBank().getShortName() : null, transfer ? m.getBank().getBin() : null, m.getAccountNo(),
                m.getAccountHolder(), transfer ? content : null,
                transfer ? VietQr.payload(m.getBank().getBin(), m.getAccountNo(), p.getRequestedAmount(), content) : null,
                demoMode && transfer && p.getStatus() == PaymentStatus.PENDING);
    }

    private Payment forSupplier(long supplierId, long paymentId) {
        return payments.findById(paymentId).filter(p -> p.getStatement().getSupplier().getId() == supplierId)
                .orElseThrow(PaymentService::notFound);
    }

    private static boolean ofCompany(Statement s, long companyId) {
        return s.getContract().getPartnership().getCompany().getId() == companyId;
    }

    private static String companyName(Statement s) {
        return s.getContract().getPartnership().getCompany().getLegalName();
    }

    private void notifySupplier(Statement s, String event, String text, Payment p) {
        accounts.findSupplierAccounts(s.getSupplier().getId()).stream()
                .filter(a -> a.getStatus() == www.n14.entity.account.AccountStatus.ACTIVE)
                .forEach(a -> mail(a, event, text, "/supplier/statements/" + s.getId(), p));
    }

    private void notifyCompany(Statement s, String event, String text, Payment p) {
        accounts.findActiveCompanyAdmins(s.getContract().getPartnership().getCompany().getId())
                .forEach(a -> mail(a, event, text, "/company/statements/" + s.getId(), p));
    }

    private void mail(UserAccount to, String event, String text, String path, Payment p) {
        email.enqueue(event, to, text, "menu-notice", Map.of("message", text, "lines", List.of(), "link", email.page(path)),
                event + ":" + p.getId() + ":" + p.getVersion() + ":" + to.getId());
    }

    private static BusinessException notFound() {
        return new BusinessException(HttpStatus.NOT_FOUND, NOT_FOUND);
    }

    private static BusinessException statementNotFound() {
        return new BusinessException(HttpStatus.NOT_FOUND, StatementService.NOT_FOUND);
    }
}
