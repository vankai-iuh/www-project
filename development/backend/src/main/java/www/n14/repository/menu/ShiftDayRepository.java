package www.n14.repository.menu;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.menu.ShiftDay;

public interface ShiftDayRepository extends JpaRepository<ShiftDay, Long> {

    /** BR-29.5, BR-29.9 (tác vụ mở ca): ngày đã tới giờ mở, chưa tới giờ đóng, chưa mở. */
    @Query("select d.id from ShiftDay d where d.opened = false and d.openAt <= :now and d.closeAt > :now order by d.openAt, d.id")
    List<Long> findDueToOpen(Instant now);

    /** BR-34.1 (tác vụ chốt đơn): ngày đã mở, chưa chốt, đã tới giờ đóng; chạy bù các ngày quá giờ. */
    @Query("select d.id from ShiftDay d where d.opened = true and d.closed = false and d.closeAt <= :now order by d.closeAt, d.id")
    List<Long> findDueToClose(Instant now);

    /**
     * BR-32.1, BR-32.13: ngày của ca thuộc thực đơn tuần đã công bố của hợp đồng đã xác nhận, chưa kết thúc của doanh
     * nghiệp, ngày phục vụ trong khoảng và trong thời hạn hợp đồng.
     */
    @Query("""
            select d from ShiftDay d join fetch d.weeklyMenu w join fetch w.contract c join fetch d.mealShift s
            join fetch s.mealType
            where c.partnership.company.id = :companyId and w.status = www.n14.entity.menu.WeeklyMenuStatus.PUBLISHED
              and c.status in :statuses and d.serviceDate between :from and :to
              and d.serviceDate between c.startDate and c.endDate
            order by d.serviceDate, d.deliveryAt, d.id""")
    List<ShiftDay> findForCompany(Long companyId, java.util.Collection<www.n14.entity.contract.ContractStatus> statuses,
            LocalDate from, LocalDate to);

    /** Tác vụ mở ca, chốt đơn và giao dịch đặt món cùng khóa dòng ngày của ca (BR-34.10). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from ShiftDay d where d.id = :id")
    Optional<ShiftDay> lockById(Long id);

    /** BR-17.5, BR-29.8: các ngày chưa tới giờ mở đặt món của mọi hợp đồng thuộc cặp, từ ngày from. */
    @Query("""
            select d from ShiftDay d
            where d.weeklyMenu.contract.partnership.id = :partnershipId and d.serviceDate >= :from and d.openAt > :now
            order by d.serviceDate, d.id""")
    List<ShiftDay> findUnopened(Long partnershipId, LocalDate from, Instant now);

    /**
     * BR-17.3: ngày muộn nhất từ from trở đi có ca đã mở đặt món (thuộc thực đơn tuần đã công bố, đã tới giờ mở).
     * shortcut: đọc theo open_at vì tác vụ mở ca (đặt cờ opened) làm ở đợt 7.
     */
    @Query(value = """
            select max(sd.service_date) from shift_day sd
            join weekly_menu wm on wm.id = sd.weekly_menu_id
            join contract c on c.id = wm.contract_id
            where c.partnership_id = :partnershipId and wm.status = 'PUBLISHED'
              and sd.service_date >= :from and sd.open_at <= :now""", nativeQuery = true)
    LocalDate lastOpenedDate(Long partnershipId, LocalDate from, Instant now);
}
