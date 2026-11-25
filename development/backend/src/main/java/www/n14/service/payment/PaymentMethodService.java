package www.n14.service.payment;

import java.text.Normalizer;
import java.time.Clock;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.payment.PaymentMethodViews.BankView;
import www.n14.dto.payment.PaymentMethodViews.PaymentMethodRequest;
import www.n14.dto.payment.PaymentMethodViews.PaymentMethodResult;
import www.n14.dto.payment.PaymentMethodViews.PaymentMethodView;
import www.n14.entity.payment.Bank;
import www.n14.entity.payment.PaymentMethod;
import www.n14.entity.payment.PaymentMethodStatus;
import www.n14.entity.payment.PaymentMethodType;
import www.n14.exception.BusinessException;
import www.n14.repository.payment.BankRepository;
import www.n14.repository.payment.PaymentMethodRepository;
import www.n14.repository.supplier.SupplierRepository;

/** UC-22 luồng 5b, BR-22.12 (thiết kế đợt 8 mục 2.2, mục 9 đề xuất 7). */
@Service
@RequiredArgsConstructor
public class PaymentMethodService {

    static final String SAVED = "Đã lưu phương thức thanh toán.";                                                 // 5b.2
    static final String MISSING = "Vui lòng nhập ngân hàng, số tài khoản và chủ tài khoản.";                       // 5b.2.1
    static final String ACCOUNT_FORMAT = "Số tài khoản chỉ gồm 6 đến 19 chữ số.";                                 // đề xuất
    static final String CASH_EXISTS = "Nhà cung cấp đã có phương thức Tiền mặt.";                                  // đề xuất
    static final String ACCOUNT_EXISTS = "Tài khoản này đã được khai.";                                           // đề xuất
    static final String USED = "Phương thức đã dùng cho lần thu, không sửa hay xóa được. "
            + "Hãy thêm phương thức mới và ngưng dùng phương thức này.";                                          // đề xuất
    static final String NOT_FOUND = "Không tìm thấy phương thức thanh toán.";

    private final PaymentMethodRepository methods;
    private final BankRepository banks;
    private final SupplierRepository suppliers;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<BankView> banks() {
        return banks.findAllByOrderByShortName().stream().map(PaymentMethodService::bank).toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentMethodView> list(long supplierId) {
        return methods.findForSupplier(supplierId).stream().map(this::view).toList();
    }

    @Transactional
    public PaymentMethodResult create(long supplierId, PaymentMethodRequest request) {
        PaymentMethod m = new PaymentMethod(suppliers.getReferenceById(supplierId), clock.instant());
        apply(supplierId, m, request);
        return new PaymentMethodResult(view(methods.save(m)), SAVED);
    }

    @Transactional
    public PaymentMethodResult update(long supplierId, long id, PaymentMethodRequest request) {
        PaymentMethod m = find(supplierId, id);
        if (methods.used(id)) {
            throw new BusinessException(HttpStatus.CONFLICT, USED);
        }
        apply(supplierId, m, request);
        return new PaymentMethodResult(view(m), SAVED);
    }

    @Transactional
    public PaymentMethodResult setStatus(long supplierId, long id, PaymentMethodStatus status) {
        PaymentMethod m = find(supplierId, id);
        m.setStatus(status);
        return new PaymentMethodResult(view(m), SAVED);
    }

    @Transactional
    public void delete(long supplierId, long id) {
        PaymentMethod m = find(supplierId, id);
        if (methods.used(id)) {
            throw new BusinessException(HttpStatus.CONFLICT, USED);
        }
        methods.delete(m);
    }

    private void apply(long supplierId, PaymentMethod m, PaymentMethodRequest r) {
        Long except = m.getId() == null ? -1L : m.getId();
        if (r.type() == PaymentMethodType.CASH) {
            if (m.getType() != PaymentMethodType.CASH && methods.existsBySupplierIdAndType(supplierId, PaymentMethodType.CASH)) {
                throw new BusinessException(HttpStatus.CONFLICT, CASH_EXISTS);
            }
            m.edit(PaymentMethodType.CASH, null, null, null);
            return;
        }
        String accountNo = blankToNull(r.accountNo());
        String holder = blankToNull(r.accountHolder());
        Bank bank = r.bankId() == null ? null : banks.findById(r.bankId()).orElse(null);
        if (bank == null || accountNo == null || holder == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, MISSING);
        }
        if (!accountNo.matches("\\d{6,19}")) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, ACCOUNT_FORMAT);
        }
        if (methods.accountTaken(supplierId, bank.getId(), accountNo, except)) {
            throw new BusinessException(HttpStatus.CONFLICT, ACCOUNT_EXISTS);
        }
        m.edit(PaymentMethodType.BANK_TRANSFER, bank, accountNo, upperNoMarks(holder));
    }

    private PaymentMethod find(long supplierId, long id) {
        return methods.findForSupplier(id, supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, NOT_FOUND));
    }

    PaymentMethodView view(PaymentMethod m) {
        return new PaymentMethodView(m.getId(), m.getType(), m.getBank() == null ? null : bank(m.getBank()),
                m.getAccountNo(), m.getAccountHolder(), m.getStatus(), m.getId() != null && methods.used(m.getId()));
    }

    static BankView bank(Bank b) {
        return new BankView(b.getId(), b.getBin(), b.getShortName(), b.getName());
    }

    /** Chủ tài khoản viết hoa không dấu như ứng dụng ngân hàng hiển thị (thiết kế mục 2.2). */
    static String upperNoMarks(String s) {
        String noMarks = Normalizer.normalize(s.replace('đ', 'd').replace('Đ', 'D'), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return noMarks.trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
