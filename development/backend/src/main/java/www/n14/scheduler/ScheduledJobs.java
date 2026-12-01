package www.n14.scheduler;

import java.util.List;
import java.util.function.LongConsumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import www.n14.service.contract.ContractService;
import www.n14.service.contract.PriceListService;
import www.n14.service.menu.MenuScheduleService;
import www.n14.service.order.DeliveryService;
import www.n14.service.order.OrderCloseService;
import www.n14.service.payment.StatementService;
import www.n14.service.supplier.SupplierEmbeddingService;

/**
 * Tác vụ theo lịch của đợt 7 (design/ui/dot-7-dat-mon-giao-nhan.md mục 2, mục 8 đề xuất 3): quét mỗi phút theo mốc đã
 * lưu, nên chạy trễ tối đa một chu kỳ và tự chạy bù khi khởi động lại (NFR-06). Mỗi bản ghi một giao dịch; lỗi ở một
 * bản ghi chỉ ghi nhật ký, lần quét sau thử lại. shortcut: một tiến trình (ADR-004), fixedDelay không chạy chồng; chạy
 * nhiều tiến trình thì thêm khóa tác vụ (ShedLock).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledJobs {

    private final ContractService contracts;
    private final PriceListService priceLists;
    private final MenuScheduleService menus;
    private final OrderCloseService orders;
    private final DeliveryService deliveries;
    private final StatementService statements;
    private final SupplierEmbeddingService embeddings;


    /**
     * BR-17.4, BR-19.3, BR-21.2: chuyển trạng thái hợp đồng và bảng giá theo ngày.
     */
    @Scheduled(fixedDelayString = "${app.jobs.scan-delay:PT1M}", initialDelayString = "${app.jobs.initial-delay:PT20S}")
    public void transitionStatuses() {
        each("contract", contracts.dueTransitions(), contracts::transitionScheduled);
        each("price list version", priceLists.dueActivations(), priceLists::activateScheduled);
    }

    /**
     * BR-29.5, BR-29.9: mở ca tới giờ mở.
     */
    @Scheduled(fixedDelayString = "${app.jobs.scan-delay:PT1M}", initialDelayString = "${app.jobs.initial-delay:PT20S}")
    public void openShifts() {
        each("shift day", menus.dueToOpen(), menus::open);
    }

    /**
     * BR-34.1, BR-34.7: chốt đơn các ca tới giờ đóng, chạy bù ca đã quá giờ; ca lỗi chạy lại ở lần quét sau.
     */
    @Scheduled(fixedDelayString = "${app.jobs.scan-delay:PT1M}", initialDelayString = "${app.jobs.initial-delay:PT20S}")
    public void closeShifts() {
        each("shift day close", orders.dueToClose(), orders::close);
    }

    /**
     * BR-29.4: nhắc công bố thực đơn tuần từ 17:00 Thứ Sáu.
     */
    @Scheduled(fixedDelayString = "${app.jobs.scan-delay:PT1M}", initialDelayString = "${app.jobs.initial-delay:PT20S}")
    public void remindWeeklyMenus() {
        try {
            menus.remindDue();
        } catch (RuntimeException e) {
            log.error("Weekly menu reminder failed", e);
        }
    }

    /**
     * BR-37.9: nhắc đơn chưa hoàn thành sau ngày phục vụ, từ 08:00 mỗi ngày một lần cho mỗi người nhận.
     */
    @Scheduled(fixedDelayString = "${app.jobs.scan-delay:PT1M}", initialDelayString = "${app.jobs.initial-delay:PT20S}")
    public void remindOverdueOrders() {
        try {
            deliveries.remindOverdue();
        } catch (RuntimeException e) {
            log.error("Overdue order reminder failed", e);
        }
    }

    /**
     * BR-22.8: đánh dấu bảng kê quá hạn và nhắc doanh nghiệp, ngày đầu quá hạn rồi cứ 7 ngày một lần.
     */
    @Scheduled(fixedDelayString = "${app.jobs.scan-delay:PT1M}", initialDelayString = "${app.jobs.initial-delay:PT20S}")
    public void remindOverdueStatements() {
        try {
            statements.remindOverdue();
        } catch (RuntimeException e) {
            log.error("Overdue statement reminder failed", e);
        }
    }

    private static void each(String what, List<Long> ids, LongConsumer action) {
        for (long id : ids) {
            try {
                action.accept(id);
            } catch (RuntimeException e) {
                log.error("Scheduled job failed for {} {}", what, id, e);
            }
        }
    }

    /**
     * Đồng bộ vector nhà cung cấp; Spring AI tắt thì sync() thoát ngay.
     */
    @Scheduled(fixedDelayString = "${app.ai.semantic-search.sync-delay:PT5M}",
            initialDelayString = "${app.jobs.initial-delay:PT20S}")
    public void syncSupplierEmbeddings() {
        try {
            embeddings.sync();
        } catch (RuntimeException e) {
            log.warn("Supplier embedding sync failed, retry next scan", e);
        }
    }
}
