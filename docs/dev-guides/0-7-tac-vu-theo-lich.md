# 0.7 Tác vụ theo lịch

> Giai đoạn 0. Cần có trước: 0.2. Mục sau dùng kết quả này: 0.6 (gửi email), UC-17, UC-19, UC-21, UC-22, UC-34 (mở ca, chốt đơn), dọn token (0.4).

## 1. Mục tiêu

Một khuôn dùng chung cho mọi tác vụ tự chạy theo giờ, bảo đảm ba tính chất của NFR-06: chạy đúng giờ; chạy lại không tạo trùng (idempotent); tự chạy bù khi server khởi động lại sau sự cố. Mọi chỗ lấy giờ hiện tại đổi được trong kiểm thử.

## 2. Tổng quan

Hệ thống có ba nhóm tác vụ (NFR-06):

| Tác vụ | Khi nào | UC |
|---|---|---|
| Chuyển ngày, chạy tuần tự theo thứ tự: chuyển trạng thái hợp đồng; chuyển trạng thái bảng giá tới ngày hiệu lực; tạo bảng kê; đánh dấu quá hạn và gửi nhắc | 00:00 mỗi ngày | UC-19, UC-21, UC-17, UC-22 |
| Mở ca: lấp ô trống (Q-55) rồi đặt cờ `OPENED` cho các ngày và ca tới giờ mở | Quét mỗi phút | UC-29, UC-32 |
| Chốt đơn các ngày và ca tới giờ đóng | Quét mỗi phút | UC-34 |
| Kỹ thuật: gửi email (0.6), dọn token (0.4) | Mỗi phút, mỗi ngày | |

Múi giờ nghiệp vụ là Asia/Ho_Chi_Minh, kiểm tra phía server (BR-26.6, NFR-08).

## 3. Các vấn đề cần giải quyết

1. **Chạy lại tạo trùng.** Tác vụ tạo bảng kê chạy hai lần (do khởi động lại, do hai lần quét chồng nhau) không được tạo hai bảng kê.
2. **Bỏ lỡ mốc giờ.** Server tắt lúc 23:50, bật lại 00:30: tác vụ 00:00 phải chạy bù. Server tắt từ 08:55 tới 09:10: chốt đơn ca Trưa (đóng 09:00) phải chạy bù.
3. **Thứ tự trong tác vụ chuyển ngày.** Bảng kê tính theo trạng thái hợp đồng; nếu tạo bảng kê trước khi chuyển hợp đồng thì sai.
4. **Kiểm thử phụ thuộc giờ thật.** Không thể chờ tới 09:00 để thử chốt đơn.
5. **Lỗi ở một đối tượng làm hỏng cả lô.** Một ca lỗi khi chốt không được chặn các ca khác (BR-34.7).

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Bảng nhật ký lần chạy có ràng buộc duy nhất theo bộ (tên tác vụ, ngày nghiệp vụ, khóa đối tượng); ghi nhật ký trong cùng giao dịch với việc làm; ngoài ra nghiệp vụ cũng tự kiểm (ví dụ đơn đã có cho ca thì không tạo) |
| 2 | Tác vụ không hỏi "bây giờ có đúng 09:00 không" mà hỏi "những ca nào đã qua giờ đóng mà chưa chốt"; tác vụ ngày thì chạy cho mọi ngày từ lần chạy thành công cuối tới hôm nay |
| 3 | Một tác vụ chuyển ngày gọi lần lượt các bước theo thứ tự NFR-06 (1); quy tắc nghiệp vụ tra theo ngày, không dựa vào việc trạng thái đã kịp đổi |
| 4 | Mọi chỗ lấy giờ dùng một bean `Clock`; kiểm thử thay bằng đồng hồ cố định |
| 5 | Mỗi đối tượng (mỗi ca, mỗi hợp đồng) xử lý trong giao dịch riêng; lỗi thì ghi nhật ký lỗi, đối tượng đó được thử lại ở lần quét sau |

## 5. Các bước thực hiện

### Bước 1. `Clock` và múi giờ

```java
@Bean
Clock clock() { return Clock.system(ZoneId.of("Asia/Ho_Chi_Minh")); }
```

Quy ước cho cả nhóm: không gọi `LocalDate.now()`, `Instant.now()` không có tham số; luôn `LocalDate.now(clock)`, `Instant.now(clock)`. Người duyệt pull request kiểm điều này.

### Bước 2. Bảng nhật ký lần chạy

Thêm bảng kỹ thuật vào `TECH_TABLES` trong `domain_model.py` (ví dụ `job_run`: `job_name`, `business_date`, `object_key`, `status`, `started_at`, `finished_at`, `error`), ràng buộc duy nhất trên `(job_name, business_date, object_key)`; sinh lại ERD và thêm migration.

`object_key` là chuỗi định danh đối tượng (ví dụ `shift_day:123`, `contract:45`), để chạy lại chỉ bỏ qua đúng đối tượng đã xong.

### Bước 3. Lớp nền

```java
@Component
public class JobRunner {
    private final TransactionTemplate tx;

    /** Chạy work cho một đối tượng đúng một lần cho (tác vụ, ngày, đối tượng). Trả false nếu đã chạy trước đó. */
    public boolean runOnce(String job, LocalDate businessDate, String objectKey, Runnable work) {
        try {
            return Boolean.TRUE.equals(tx.execute(s -> {
                if (!jobRuns.tryInsert(job, businessDate, objectKey)) return false;   // đã có dòng: bỏ qua
                work.run();
                return true;
            }));
        } catch (RuntimeException e) {
            jobRuns.recordFailure(job, businessDate, objectKey, e);                  // giao dịch riêng
            return false;
        }
    }
}
```

Giải thích: chèn dòng nhật ký và làm việc trong cùng giao dịch. Việc lỗi thì giao dịch rollback, dòng nhật ký cũng mất, lần quét sau thử lại (đúng BR-34.7). Hai lần chạy chồng nhau thì một bên chèn được, bên kia vi phạm ràng buộc duy nhất và bỏ qua.

### Bước 4. Các tác vụ dùng `@Scheduled`

Bật `@EnableScheduling`. Khung:

```java
@Scheduled(cron = "0 * * * * *", zone = "Asia/Ho_Chi_Minh")   // mỗi phút
void closeDueShifts() {
    for (ShiftDay sd : shiftDays.findDueForClosing(Instant.now(clock))) {
        jobRunner.runOnce("close-shift", sd.getServiceDate(), "shift_day:" + sd.getId(),
                () -> orderClosing.close(sd.getId()));
    }
}

@Scheduled(cron = "0 0 0 * * *", zone = "Asia/Ho_Chi_Minh")   // 00:00
void dayRollover() { rollover.runUpTo(LocalDate.now(clock)); }
```

`findDueForClosing` tìm mọi ngày và ca đã qua giờ đóng mà chưa có cờ chốt, nên lỡ mốc vẫn được bắt (chạy bù tự nhiên).

### Bước 5. Chạy bù khi khởi động

Một `ApplicationRunner` gọi ngay các tác vụ quét (mở ca, chốt đơn) và `rollover.runUpTo(hôm nay)` khi ứng dụng khởi động. `runUpTo` duyệt từ ngày chạy thành công cuối cùng tới hôm nay, mỗi ngày chạy lần lượt các bước theo thứ tự NFR-06 (1).

### Bước 6. Tác vụ chạy một tiến trình

Giai đoạn này ứng dụng chạy một tiến trình, nên không cần thư viện khóa phân tán (ShedLock). Nếu sau này chạy nhiều tiến trình, ràng buộc duy nhất của bảng nhật ký vẫn chặn được trùng; chỉ tốn thêm truy vấn.

## 6. Kiểm thử và điều kiện hoàn thành

1. Gọi `runOnce` hai lần cùng bộ khóa: việc chỉ chạy một lần.
2. Việc ném lỗi: không có dòng nhật ký thành công; gọi lại thì chạy.
3. Đặt `Clock` ở 09:05 với một ca đóng lúc 09:00 chưa chốt: tác vụ quét chốt ca đó (chạy bù).
4. Tác vụ chuyển ngày chạy cho ba ngày bị lỡ, theo đúng thứ tự bước.

Hoàn thành khi bốn kiểm thử trên đạt và khung được dùng cho tác vụ gửi email (0.6).

## 7. Tài liệu liên quan

- `analysis/nfr.md` NFR-03, NFR-05 (3), NFR-06, NFR-08
- `analysis/uc/uc-specs.md` BR-26.6, BR-34.1, BR-34.7, BR-34.10
