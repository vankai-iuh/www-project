package www.n14.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Hiệu năng trước demo (docs/development-plan.md mục 11 bước 3): NFR-04, BR-32.11 (100 người đặt cùng lúc, phản hồi dưới
 * 2 giây) và tác vụ chốt đơn (UC-34) với vài trăm lượt đặt trong một ca. Chạy trên PostgreSQL thật của profile test, qua
 * MockMvc nên không tính mạng; số đo in ra dòng "PERF" để ghi vào báo cáo.
 */
class PerformanceTests extends OrderFixture {

    private static final int EMPLOYEES = 300;
    private static final int CONCURRENT = 100;

    private static long p95(List<Long> ms) {
        List<Long> sorted = new ArrayList<>(ms);
        Collections.sort(sorted);
        return sorted.get((int) Math.ceil(sorted.size() * 0.95) - 1);
    }

    private long timedBook(String token) throws Exception {
        long start = System.nanoTime();
        book(token, monday, dishM01).andExpect(status().isCreated());
        return (System.nanoTime() - start) / 1_000_000;
    }

    @Test
    @DisplayName("NFR-04 100 lượt đặt đồng thời p95 dưới 2 giây; chốt ca 300 lượt dưới 10 giây")
    void bookingAndClosingUnderLoad() throws Exception {
        List<String> tokens = new ArrayList<>();
        for (int i = 0; i < EMPLOYEES; i++) {
            tokens.add(bearer(employeeAccount("perf" + i + "@anphat.vn", "PF%03d".formatted(i))));
        }
        openFor(monday);

        ExecutorService pool = Executors.newFixedThreadPool(CONCURRENT);
        List<Long> latencies = new ArrayList<>();
        try {
            for (int batch = 0; batch < EMPLOYEES; batch += CONCURRENT) {
                List<Callable<Long>> calls = new ArrayList<>();
                for (String t : tokens.subList(batch, batch + CONCURRENT)) {
                    calls.add(() -> timedBook(t));
                }
                for (Future<Long> f : pool.invokeAll(calls)) {
                    latencies.add(f.get());
                }
            }
        } finally {
            pool.shutdown();
        }
        long p95 = p95(latencies);
        long max = Collections.max(latencies);

        at(monday.atTime(9, 0));
        long start = System.nanoTime();
        jobs.closeShifts();
        long closeMs = (System.nanoTime() - start) / 1_000_000;

        System.out.printf("PERF booking n=%d concurrent=%d p95=%dms max=%dms; close %d registrations in %dms%n",
                latencies.size(), CONCURRENT, p95, max, EMPLOYEES, closeMs);
        assertThat(p95).isLessThan(2_000);
        assertThat(closeMs).isLessThan(10_000);
        assertThat(jdbc.queryForObject("select sum(ordered_qty) from order_line where line_type = 'PORTION'", Integer.class))
                .isEqualTo(EMPLOYEES);
    }
}
