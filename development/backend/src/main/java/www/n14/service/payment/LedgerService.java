package www.n14.service.payment;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.payment.PaymentViews.Ledger;
import www.n14.dto.payment.PaymentViews.LedgerDay;
import www.n14.entity.contract.Contract;
import www.n14.entity.order.MealOrder;
import www.n14.entity.order.OrderLine;
import www.n14.entity.order.OrderStatus;
import www.n14.entity.payment.Payment;
import www.n14.exception.BusinessException;
import www.n14.repository.contract.ContractRepository;
import www.n14.repository.order.MealOrderRepository;
import www.n14.repository.payment.PaymentRepository;

/**
 * UC-22 luồng 5a sổ đối soát (thiết kế đợt 8 mục 7.1): mỗi ngày phục vụ có đơn hoặc có lần thu một dòng; số đặt, giao,
 * nhận cộng theo dòng suất; giá trị là đơn COMPLETED; đã thu theo ngày nhận; còn nợ lũy kế từ đầu hợp đồng.
 */
@Service
@RequiredArgsConstructor
public class LedgerService {

    static final String RANGE = "Khoảng ngày không hợp lệ (tối đa 93 ngày).";                                    // đề xuất
    static final String CONTRACT_NOT_FOUND = "Không tìm thấy hợp đồng.";
    static final int MAX_DAYS = 93;

    private final ContractRepository contracts;
    private final MealOrderRepository orders;
    private final PaymentRepository payments;
    private final Clock clock;

    @Transactional(readOnly = true)
    public Ledger forSupplier(long supplierId, long contractId, LocalDate from, LocalDate to) {
        return build(contracts.findForSupplier(contractId, supplierId).orElseThrow(LedgerService::notFound), from, to);
    }

    @Transactional(readOnly = true)
    public Ledger forCompany(long companyId, long contractId, LocalDate from, LocalDate to) {
        return build(contracts.findForCompany(contractId, companyId).orElseThrow(LedgerService::notFound), from, to);
    }

    private Ledger build(Contract c, LocalDate fromParam, LocalDate toParam) {
        LocalDate today = LocalDate.now(clock);
        LocalDate from = fromParam == null ? today.withDayOfMonth(1) : fromParam;
        LocalDate to = toParam == null ? today.withDayOfMonth(today.lengthOfMonth()) : toParam;
        if (to.isBefore(from) || ChronoUnit.DAYS.between(from, to) + 1 > MAX_DAYS) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, RANGE);
        }
        List<MealOrder> all = orders.findForLedger(c.getId(), to);
        List<Payment> paid = payments.findRecordedForContract(c.getId(), to);
        Map<LocalDate, List<MealOrder>> byDay = all.stream().collect(Collectors.groupingBy(MealOrder::getServiceDate, TreeMap::new,
                Collectors.toList()));
        Map<LocalDate, BigDecimal> receivedByDay = paid.stream().collect(Collectors.toMap(Payment::getPaidDate,
                Payment::getAmount, BigDecimal::add, TreeMap::new));
        TreeSet<LocalDate> days = new TreeSet<>(byDay.keySet());
        days.addAll(receivedByDay.keySet());
        BigDecimal billed = BigDecimal.ZERO;
        BigDecimal received = BigDecimal.ZERO;
        int[] sums = new int[3];
        BigDecimal amountSum = BigDecimal.ZERO;
        BigDecimal receivedSum = BigDecimal.ZERO;
        List<LedgerDay> rows = new java.util.ArrayList<>();
        for (LocalDate day : days) {
            List<MealOrder> dayOrders = byDay.getOrDefault(day, List.of());
            BigDecimal amount = dayOrders.stream().filter(o -> o.getStatus() == OrderStatus.COMPLETED)
                    .map(MealOrder::getTotalAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal got = receivedByDay.getOrDefault(day, BigDecimal.ZERO);
            billed = billed.add(amount);
            received = received.add(got);
            if (day.isBefore(from)) {
                continue;
            }
            List<OrderLine> lines = dayOrders.stream().flatMap(o -> o.portionLines().stream()).toList();
            int ordered = lines.stream().mapToInt(OrderLine::getOrderedQty).sum();
            int delivered = lines.stream().mapToInt(l -> l.getDeliveredQty() == null ? 0 : l.getDeliveredQty()).sum();
            int accepted = lines.stream().mapToInt(l -> l.getAcceptedQty() == null ? 0 : l.getAcceptedQty()).sum();
            sums[0] += ordered;
            sums[1] += delivered;
            sums[2] += accepted;
            amountSum = amountSum.add(amount);
            receivedSum = receivedSum.add(got);
            rows.add(new LedgerDay(day, ordered, delivered, accepted, amount, got, billed.subtract(received)));
        }
        return new Ledger(c.getId(), c.getContractNo(), from, to, rows,
                new LedgerDay(null, sums[0], sums[1], sums[2], amountSum, receivedSum, billed.subtract(received)));
    }

    private static BusinessException notFound() {
        return new BusinessException(HttpStatus.NOT_FOUND, CONTRACT_NOT_FOUND);
    }
}
