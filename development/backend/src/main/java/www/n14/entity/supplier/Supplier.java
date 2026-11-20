package www.n14.entity.supplier;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import www.n14.file.StoredFile;

/** Nhà cung cấp; chỉ ánh xạ các cột UC-02, UC-03 cần, UC-11 bổ sung phần hồ sơ còn lại. */
@Entity
@Table(name = "supplier")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String legalName;
    private String taxCode;
    private String displayName;

    @Enumerated(EnumType.STRING)
    private SupplierStatus status;

    private LocalDate foodSafetyCertIssuedOn;
    private LocalDate foodSafetyCertExpiry;
    private String foodSafetyCertFileKey;
    private String foodSafetyCertFileName;

    /** UC-02 bước 7: nhà cung cấp mới chờ xác minh (BR-02.4); giấy an toàn thực phẩm tùy chọn (BR-02.3). */
    public Supplier(String legalName, String taxCode, StoredFile foodSafetyCert, LocalDate issuedOn, LocalDate expiresOn) {
        this.legalName = legalName;
        this.taxCode = taxCode;
        this.status = SupplierStatus.PENDING_VERIFICATION;
        this.foodSafetyCertIssuedOn = issuedOn;
        this.foodSafetyCertExpiry = expiresOn;
        if (foodSafetyCert != null) {
            this.foodSafetyCertFileKey = foodSafetyCert.key();
            this.foodSafetyCertFileName = foodSafetyCert.originalName();
        }
    }
}
