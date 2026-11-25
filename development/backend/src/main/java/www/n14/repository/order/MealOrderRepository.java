package www.n14.repository.order;

import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.order.MealOrder;

public interface MealOrderRepository extends JpaRepository<MealOrder, Long> {

    /** BR-34.9: số thứ tự lớn nhất đã cấp cho hợp đồng trong ngày phục vụ; số không tái sử dụng. */
    @Query("select coalesce(max(o.seqNo), 0) from MealOrder o where o.contract.id = :contractId and o.serviceDate = :date")
    int maxSeq(Long contractId, LocalDate date);
}
