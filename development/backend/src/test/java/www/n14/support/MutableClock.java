package www.n14.support;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import www.n14.config.SchedulingConfig;

/** Đồng hồ tua được để kiểm các quy tắc theo thời gian (khóa 15 phút, hết phiên 30 phút). */
public class MutableClock extends Clock {

    private Instant now = Instant.now();

    public void advance(Duration d) {
        now = now.plus(d);
    }

    public void reset() {
        now = Instant.now();
    }

    @Override
    public ZoneId getZone() {
        return SchedulingConfig.ZONE;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return now;
    }
}
