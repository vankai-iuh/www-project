package www.n14.repository.supplier;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.supplier.SupplierMenuPhoto;

public interface SupplierMenuPhotoRepository extends JpaRepository<SupplierMenuPhoto, Long> {

    List<SupplierMenuPhoto> findBySupplierIdOrderBySortOrderAscIdAsc(Long supplierId);

    long countBySupplierId(Long supplierId);

    /** Ảnh chỉ đọc, xóa được qua đúng nhà cung cấp sở hữu (chống IDOR). */
    Optional<SupplierMenuPhoto> findByIdAndSupplierId(Long id, Long supplierId);
}
