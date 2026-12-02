package www.n14.service.order;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.config.SchedulingConfig;
import www.n14.dto.order.OrderViews.DeliverLine;
import www.n14.dto.order.OrderViews.DeliverRequest;
import www.n14.dto.order.OrderViews.DishCount;
import www.n14.dto.order.OrderViews.OrderDetail;
import www.n14.dto.order.OrderViews.OrderRegistration;
import www.n14.dto.order.OrderViews.OrderResult;
import www.n14.dto.order.OrderViews.OrderRow;
import www.n14.dto.order.OrderViews.PortionLine;
import www.n14.dto.order.OrderViews.ReceiveLine;
import www.n14.dto.order.OrderViews.ReceiveRequest;
import www.n14.dto.order.OrderViews.SupplierOrders;
import www.n14.entity.account.AccountStatus;
import www.n14.entity.account.UserAccount;
import www.n14.entity.contract.BillingCycle;
import www.n14.entity.contract.Contract;
import www.n14.entity.order.MealOrder;
import www.n14.entity.order.OrderCompletedBy;
import www.n14.entity.order.OrderLine;
import www.n14.entity.order.OrderLineType;
import www.n14.entity.order.OrderStatus;
import www.n14.exception.BusinessException;
import www.n14.repository.account.UserAccountRepository;
import www.n14.repository.order.MealOrderRepository;
import www.n14.repository.order.MealRegistrationRepository;
import www.n14.entity.payment.StatementStatus;
import www.n14.service.notification.EmailService;
import www.n14.service.payment.StatementService;

/**
 * UC-37 Giao hàng, UC-38 Xác nhận nhận hàng, nhắc đơn tồn BR-37.9 (thiết kế đợt 7 mục 5, 6, 10.3, 10.4). Mọi thao tác
 * khóa dòng đơn rồi mới kiểm trạng thái (mục 8 đề xuất 11); đơn của tổ chức khác trả 404.
 */
@Service
@RequiredArgsConstructor
public class DeliveryService {

    static final String NOT_FOUND = "Không tìm thấy đơn hàng.";
    static final String STATE_CHANGED = "Trạng thái đã thay đổi, vui lòng tải lại.";
    static final String DELIVERED_QTY = "Số giao không được lớn hơn số suất của đơn; giao thiếu thì ghi lý do.";   // 37: 6.1
    static final String COMPANY_CONFIRMED = "Doanh nghiệp đã xác nhận nhận hàng cho đơn này.";                    // 37: 6.2
    static final String TOO_EARLY = "Chỉ được đánh dấu hoàn thành sau %s.";                                       // 37: 3a.2.1
    static final String SUPPLIER_COMPLETED =
            "Đơn đã được nhà cung cấp đánh dấu hoàn thành; số suất đã giao được coi là số suất chấp nhận.";       // 38: 2.1
    static final String ACCEPTED_QTY = "Số suất thực nhận không được lớn hơn số suất đã giao.";                   // 38: 4.1
    static final String REASON = "Vui lòng ghi lý do chênh lệch.";                                               // 38: 4.2
    static final String BAD_LINE = "Dòng đơn không thuộc đơn hàng này.";                                         // đề xuất
    static final String DISPATCHED = "Đã xuất giao đơn %s.";                                                     // đề xuất
    static final String DELIVERED = "Đã ghi giao đơn %s lúc %s.";                                                // đề xuất
    static final String COMPLETED = "Đã đánh dấu hoàn thành đơn %s.";                                            // đề xuất
    static final String RECEIVED = "Đã xác nhận nhận %d suất của đơn %s.";                                       // đề xuất
    static final String MAIL_DISPATCHED = "Đơn %s %s đang được giao.";                                           // 37: bước 4
    static final String MAIL_DELIVERED = "Đơn %s %s đã giao, vui lòng xác nhận nhận hàng.";                      // 37: bước 6, đề xuất
    static final String MAIL_COMPLETED = "Đơn %s %s đã được đánh dấu hoàn thành.";                               // 37: 3a.2
    static final String MAIL_RECEIVED = "Doanh nghiệp đã xác nhận nhận %d suất của đơn %s %s.";                  // 38: bước 5
    static final String MAIL_OVERDUE = "Còn %d đơn chưa hoàn thành: %s.";                                        // BR-37.9, đề xuất
    static final Duration COMPLETE_AFTER = Duration.ofHours(2);                                                  // BR-37.5
    static final LocalTime OVERDUE_AT = LocalTime.of(8, 0);
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm").withZone(SchedulingConfig.ZONE);

    private final MealOrderRepository orders;
    private final MealRegistrationRepository registrations;
    private final UserAccountRepository accounts;
    private final EmailService email;
    private final StatementService statements;
    private final Clock clock;

    // ---- xem ----

    /** UC-37 bước 1, 2 (BR-37.8, BR-37.9): đơn của ngày, đơn hoàn thành ở cuối; hôm nay thêm đơn tồn ngày trước. */
    @Transactional(readOnly = true)
    public SupplierOrders supplierOrders(long supplierId, LocalDate requested) {
        LocalDate today = LocalDate.now(clock);
        LocalDate date = requested == null ? today : requested;
        List<OrderRow> overdue = date.equals(today) ? rows(orders.findOverdueForSupplier(supplierId, today)) : List.of();
        return new SupplierOrders(rows(orders.findForSupplier(supplierId, date)), overdue);
    }

    /** UC-38 bước 1. */
    @Transactional(readOnly = true)
    public List<OrderRow> companyOrders(long companyId, LocalDate requested) {
        return rows(orders.findForCompany(companyId, requested == null ? LocalDate.now(clock) : requested));
    }

    @Transactional(readOnly = true)
    public OrderDetail supplierOrder(long supplierId, long id) {
        return detail(orders.findById(id).filter(o -> ofSupplier(o, supplierId)).orElseThrow(DeliveryService::notFound));
    }

    @Transactional(readOnly = true)
    public OrderDetail companyOrder(long companyId, long id) {
        return detail(orders.findById(id).filter(o -> ofCompany(o, companyId)).orElseThrow(DeliveryService::notFound));
    }

    /** Luồng 2a, BR-38.7: đơn của doanh nghiệp khác là 404. */
    @Transactional(readOnly = true)
    public List<OrderRegistration> companyOrderRegistrations(long companyId, long id) {
        orders.findById(id).filter(o -> ofCompany(o, companyId)).orElseThrow(DeliveryService::notFound);
        return registrations.findForOrder(id).stream()
                .map(r -> new OrderRegistration(r.getEmployee().getEmployeeCode(), r.getEmployee().getFullName(),
                        r.getEmployee().getDepartment().getName(), r.getPortion().getMealPackage().getCode(),
                        r.getPortion().getMealPackage().getName(),
                        r.getPortion().getName(), r.getDishes().stream().map(d -> d.getName()).toList()))
                .toList();
    }

    // ---- UC-37 ----

    /** Bước 3, 4 (BR-37.2). */
    @Transactional
    public OrderResult dispatch(long supplierId, long id) {
        MealOrder o = lockForSupplier(supplierId, id);
        if (o.getStatus() != OrderStatus.CLOSED) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        o.dispatch(clock.instant());
        notifyCompany(o, "ORDER_DISPATCHED", MAIL_DISPATCHED.formatted(meal(o), DAY.format(o.getServiceDate())));
        return new OrderResult(detail(o), DISPATCHED.formatted(o.getOrderCode()));
    }

    /** Bước 5, 6 (BR-37.2, Q-81): số giao mặc định bằng số suất, chỉ được giảm và phải có lý do khi giảm. */
    @Transactional
    public OrderResult deliver(long supplierId, long id, DeliverRequest request) {
        MealOrder o = lockForSupplier(supplierId, id);
        if (o.getStatus() == OrderStatus.COMPLETED && o.getCompletedBy() == OrderCompletedBy.COMPANY) {
            throw new BusinessException(HttpStatus.CONFLICT, COMPANY_CONFIRMED);
        }
        if (o.getStatus() != OrderStatus.DELIVERING) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        String note = trim(request.note());
        Map<Long, Integer> given = quantities(o, request.lines(), DeliverLine::lineId, DeliverLine::deliveredQty);
        Map<Long, Integer> delivered = new HashMap<>();
        for (OrderLine l : o.portionLines()) {
            int qty = given.getOrDefault(l.getId(), l.getOrderedQty());
            if (qty > l.getOrderedQty() || (qty < l.getOrderedQty() && note == null)) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, DELIVERED_QTY);
            }
            delivered.put(l.getId(), qty);
        }
        Instant now = clock.instant();
        o.deliver(delivered, note, now, false);
        notifyCompany(o, "ORDER_DELIVERED", MAIL_DELIVERED.formatted(meal(o), DAY.format(o.getServiceDate())));
        return new OrderResult(detail(o), DELIVERED.formatted(o.getOrderCode(), TIME.format(now)));
    }

    /** Luồng 3a (BR-37.5): sau 2 giờ kể từ giờ giao thực tế, số chấp nhận bằng số giao. */
    @Transactional
    public OrderResult complete(long supplierId, long id) {
        MealOrder o = lockForSupplier(supplierId, id);
        if (o.getStatus() != OrderStatus.DELIVERED) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        Instant now = clock.instant();
        Instant after = o.getDeliveredAt().plus(COMPLETE_AFTER);
        if (now.isBefore(after)) {
            throw new BusinessException(HttpStatus.CONFLICT, TOO_EARLY.formatted(TIME.format(after)));
        }
        Map<Long, Integer> accepted = o.portionLines().stream()
                .collect(Collectors.toMap(OrderLine::getId, OrderLine::getDeliveredQty));
        o.complete(OrderCompletedBy.SUPPLIER, null, accepted, null, now);
        statements.onOrderCompleted(o);                        // UC-22 luồng 1a: chu kỳ Ngày tự lập bảng kê
        notifyCompany(o, "ORDER_COMPLETED", MAIL_COMPLETED.formatted(meal(o), DAY.format(o.getServiceDate())));
        return new OrderResult(detail(o), COMPLETED.formatted(o.getOrderCode()));
    }

    // ---- UC-38 ----

    /** Bước 3 đến 5, luồng 1a (BR-38.2 đến BR-38.4). */
    @Transactional
    public OrderResult receive(long companyId, long accountId, long id, ReceiveRequest request) {
        MealOrder o = orders.lockById(id).filter(x -> ofCompany(x, companyId)).orElseThrow(DeliveryService::notFound);
        if (o.getStatus() == OrderStatus.COMPLETED && o.getCompletedBy() == OrderCompletedBy.SUPPLIER) {
            throw new BusinessException(HttpStatus.CONFLICT, SUPPLIER_COMPLETED);
        }
        if (o.getStatus() != OrderStatus.DELIVERED && o.getStatus() != OrderStatus.DELIVERING) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        Instant now = clock.instant();
        if (o.getStatus() == OrderStatus.DELIVERING) {        // 1a: giờ giao do doanh nghiệp ghi, số giao bằng số suất
            o.deliver(o.portionLines().stream().collect(Collectors.toMap(OrderLine::getId, OrderLine::getOrderedQty)),
                    null, now, true);
        }
        String note = trim(request.note());
        Map<Long, Integer> given = quantities(o, request.lines(), ReceiveLine::lineId, ReceiveLine::acceptedQty);
        Map<Long, Integer> accepted = new HashMap<>();
        boolean shortage = false;
        for (OrderLine l : o.portionLines()) {
            int qty = given.getOrDefault(l.getId(), l.getDeliveredQty());
            if (qty > l.getDeliveredQty()) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, ACCEPTED_QTY);
            }
            shortage |= qty < l.getDeliveredQty();
            accepted.put(l.getId(), qty);
        }
        if (shortage && note == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, REASON);
        }
        o.complete(OrderCompletedBy.COMPANY, accounts.getReferenceById(accountId), accepted, note, now);
        statements.onOrderCompleted(o);                        // UC-22 luồng 1a
        int n = o.acceptedPortions();
        notifySupplier(o, "ORDER_RECEIVED", MAIL_RECEIVED.formatted(n, meal(o), DAY.format(o.getServiceDate())));
        return new OrderResult(detail(o), RECEIVED.formatted(n, o.getOrderCode()));
    }

    // ---- nhắc đơn tồn ----

    /**
     * BR-37.9: từ 08:00 mỗi ngày, mỗi tài khoản nhà cung cấp và Admin doanh nghiệp có đơn chưa hoàn thành sau ngày phục
     * vụ nhận một email tổng hợp (khóa chống trùng theo ngày và người nhận). Không tự hoàn thành đơn.
     */
    @Transactional
    public int remindOverdue() {
        LocalDateTime local = LocalDateTime.now(clock);
        if (local.toLocalTime().isBefore(OVERDUE_AT)) {
            return 0;
        }
        LocalDate today = local.toLocalDate();
        List<MealOrder> overdue = orders.findOverdue(today);
        Map<Long, List<MealOrder>> bySupplier = new LinkedHashMap<>();
        Map<Long, List<MealOrder>> byCompany = new LinkedHashMap<>();
        overdue.forEach(o -> {
            bySupplier.computeIfAbsent(o.getContract().getPartnership().getSupplier().getId(), k -> new java.util.ArrayList<>()).add(o);
            byCompany.computeIfAbsent(o.getContract().getPartnership().getCompany().getId(), k -> new java.util.ArrayList<>()).add(o);
        });
        int sent = 0;
        for (var e : bySupplier.entrySet()) {
            for (UserAccount a : activeSupplierAccounts(e.getKey())) {
                sent += overdueMail(a, e.getValue(), "/supplier/orders", today);
            }
        }
        for (var e : byCompany.entrySet()) {
            for (UserAccount a : accounts.findActiveCompanyAdmins(e.getKey())) {
                sent += overdueMail(a, e.getValue(), "/company/orders", today);
            }
        }
        return sent;
    }

    private int overdueMail(UserAccount to, List<MealOrder> list, String path, LocalDate today) {
        String text = MAIL_OVERDUE.formatted(list.size(),
                list.stream().map(MealOrder::getOrderCode).collect(Collectors.joining(", ")));
        email.enqueue("ORDER_OVERDUE", to, text, "menu-notice",
                Map.of("message", text, "lines", List.of(), "link", email.page(path)),
                "ORDER_OVERDUE:" + today + ":" + to.getId());
        return 1;
    }

    // ---- dùng chung ----

    private MealOrder lockForSupplier(long supplierId, long id) {
        return orders.lockById(id).filter(o -> ofSupplier(o, supplierId)).orElseThrow(DeliveryService::notFound);
    }

    private static boolean ofSupplier(MealOrder o, long supplierId) {
        return o.getContract().getPartnership().getSupplier().getId() == supplierId;
    }

    private static boolean ofCompany(MealOrder o, long companyId) {
        return o.getContract().getPartnership().getCompany().getId() == companyId;
    }

    private static BusinessException notFound() {
        return new BusinessException(HttpStatus.NOT_FOUND, NOT_FOUND);
    }

    /** Số theo id dòng suất của đơn; id không phải dòng suất của đơn thì 400. */
    private static <T> Map<Long, Integer> quantities(MealOrder o, List<T> lines, Function<T, Long> id,
            Function<T, Integer> qty) {
        Map<Long, Integer> given = new HashMap<>();
        if (lines == null) {
            return given;
        }
        var ids = o.portionLines().stream().map(OrderLine::getId).collect(Collectors.toSet());
        for (T line : lines) {
            if (!ids.contains(id.apply(line))) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, BAD_LINE);
            }
            given.put(id.apply(line), qty.apply(line));
        }
        return given;
    }

    private static String trim(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private static String meal(MealOrder o) {
        return o.getShiftDay().getMealShift().getMealType().getName();
    }

    private List<? extends UserAccount> activeSupplierAccounts(long supplierId) {
        return accounts.findSupplierAccounts(supplierId).stream().filter(a -> a.getStatus() == AccountStatus.ACTIVE).toList();
    }

    private void notifyCompany(MealOrder o, String event, String text) {
        accounts.findActiveCompanyAdmins(o.getContract().getPartnership().getCompany().getId())
                .forEach(a -> mail(a, o, event, text, "/company/orders/" + o.getId()));
    }

    private void notifySupplier(MealOrder o, String event, String text) {
        activeSupplierAccounts(o.getContract().getPartnership().getSupplier().getId())
                .forEach(a -> mail(a, o, event, text, "/supplier/orders/" + o.getId()));
    }

    private void mail(UserAccount to, MealOrder o, String event, String text, String path) {
        email.enqueue(event, to, text, "menu-notice",
                Map.of("message", text, "lines", List.of("Mã đơn: " + o.getOrderCode()), "link", email.page(path)),
                event + ":" + o.getId() + ":" + to.getId());
    }

    private static List<OrderRow> rows(List<MealOrder> list) {
        return list.stream()
                .sorted(Comparator.comparing((MealOrder o) -> o.getStatus() == OrderStatus.COMPLETED)
                        .thenComparing(MealOrder::getExpectedDeliveryAt, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(MealOrder::getOrderCode))
                .map(o -> new OrderRow(o.getId(), o.getOrderCode(), o.getServiceDate(), meal(o), companyName(o.getContract()),
                        BookingService.supplierName(o.getContract()), o.getDeliveryAddressSnapshot(),
                        o.getExpectedDeliveryAt(), o.totalPortions(), o.getStatus()))
                .toList();
    }

    private static String companyName(Contract c) {
        return c.getPartnership().getCompany().getLegalName();
    }

    private static OrderDetail detail(MealOrder o) {
        Contract c = o.getContract();
        List<OrderLine> dishes = o.getLines().stream().filter(l -> l.getLineType() == OrderLineType.DISH).toList();
        List<PortionLine> portions = o.portionLines().stream().map(p -> new PortionLine(p.getId(), p.getPackageCode(),
                p.getPackageName(), p.getPortionName(), p.getOrderedQty(), p.getDeliveredQty(), p.getAcceptedQty(),
                p.getUnitPrice(), dishes.stream()
                        .filter(d -> d.getPackageCode().equals(p.getPackageCode()) && d.getPortionName().equals(p.getPortionName()))
                        .map(d -> new DishCount(d.getDishCode(), d.getDishName(), d.getOrderedQty())).toList()))
                .toList();
        // BR-37.7: chu kỳ Ngày chờ thanh toán tới khi bảng kê tự lập của đơn đã thu đủ (thiết kế đợt 8 mục 7.2)
        boolean awaitingPayment = o.getStatus() == OrderStatus.COMPLETED && c.getBillingCycle() == BillingCycle.DAY
                && (o.getStatement() == null || o.getStatement().getStatus() != StatementStatus.PAID);
        return new OrderDetail(o.getId(), o.getOrderCode(), o.getServiceDate(), meal(o), companyName(c),
                BookingService.supplierName(c), o.getDeliveryAddressSnapshot(), o.getExpectedDeliveryAt(),
                o.totalPortions(), o.getStatus(), o.getReceiverName(), o.getReceiverPhone(), o.getDeliveryInstruction(),
                o.getDispatchedAt(), o.getDeliveredAt(), Boolean.TRUE.equals(o.getDeliveredTimeByCompany()),
                o.getCompletedAt(), o.getCompletedBy(),
                o.getConfirmedBy() == null ? null : o.getConfirmedBy().getFullName(), o.getDeliveryNote(),
                o.getReceiptNote(), c.getBillingCycle(), awaitingPayment, o.getTotalAmount(),
                o.getDeliveredAt() == null ? null : o.getDeliveredAt().plus(COMPLETE_AFTER), portions,
                o.getStatement() == null ? null : o.getStatement().getId());
    }
}
