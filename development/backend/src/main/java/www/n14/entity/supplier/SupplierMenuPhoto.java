package www.n14.entity.supplier;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import www.n14.file.StoredFile;

/** Ảnh thực đơn mẫu trên hồ sơ công khai (UC-11, BR-11.9). */
@Entity
@Table(name = "supplier_menu_photo")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SupplierMenuPhoto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    private String fileKey;
    private String fileName;
    private int sortOrder;
    private Instant createdAt;

    public SupplierMenuPhoto(Supplier supplier, StoredFile file, int sortOrder, Instant createdAt) {
        this.supplier = supplier;
        this.fileKey = file.key();
        this.fileName = file.originalName();
        this.sortOrder = sortOrder;
        this.createdAt = createdAt;
    }
}
