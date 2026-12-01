package www.n14.entity.supplier;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.text.Normalizer;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import www.n14.entity.account.Ward;
import www.n14.entity.menu.MealType;
import www.n14.file.StoredFile;

/**
 * Nhà cung cấp: thông tin pháp lý (UC-02, UC-06) và hồ sơ công khai tự khai (UC-11, BR-11.9).
 */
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
    private Instant verifiedAt;

    private String avatarFileKey;
    private String avatarFileName;
    private String businessContact;
    private Integer minCapacity;
    private Integer maxCapacity;
    private boolean servesSavory;
    private boolean servesVegetarian;
    private Integer dailyOutput;
    private Integer preparationLeadTimeHours;

    private String embeddingHash;
    private Instant embeddedAt;
    private String embeddingError;

    /**
     * BR-12.7: searchKey(tên hiển thị) và searchKey(tên pháp lý); tính lại mỗi khi đổi tên.
     */
    private String searchText;

    /**
     * Khu vực giao (BR-11.2).
     */
    @ManyToMany
    @JoinTable(name = "supplier_ward", joinColumns = @JoinColumn(name = "supplier_id"),
            inverseJoinColumns = @JoinColumn(name = "ward_id"))
    private Set<Ward> deliveryWards = new HashSet<>();

    /**
     * Ca phục vụ được (BR-11.2).
     */
    @ManyToMany
    @JoinTable(name = "supplier_meal_type", joinColumns = @JoinColumn(name = "supplier_id"),
            inverseJoinColumns = @JoinColumn(name = "meal_type_id"))
    private Set<MealType> mealTypes = new HashSet<>();

    /**
     * UC-02 bước 7: nhà cung cấp mới chờ xác minh (BR-02.4); giấy an toàn thực phẩm tùy chọn (BR-02.3).
     */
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
        refreshSearchText();
    }

    /**
     * BR-11.6, BR-11.11: các mục bắt buộc (BR-11.9) còn thiếu để hiện trên trang tìm kiếm, theo thứ tự trên
     * màn hình; rỗng là đủ. UC-12 dùng lại để lọc hồ sơ.
     */
    public List<String> missingProfileFields() {
        List<String> missing = new ArrayList<>();
        if (displayName == null || displayName.isBlank()) {
            missing.add("Tên hiển thị");
        }
        if (deliveryWards.isEmpty()) {
            missing.add("Khu vực giao");
        }
        if (minCapacity == null || maxCapacity == null) {
            missing.add("Năng lực");
        }
        if (mealTypes.isEmpty()) {
            missing.add("Ca phục vụ");
        }
        return missing;
    }

    /**
     * UC-11 bước 6: lưu phần tự khai; danh sách khu vực giao và ca phục vụ thay toàn bộ.
     */
    public void updateProfile(String displayName, String businessContact, Integer minCapacity, Integer maxCapacity,
                              boolean servesSavory, boolean servesVegetarian, Integer dailyOutput, Integer preparationLeadTimeHours,
                              Collection<Ward> deliveryWards, Collection<MealType> mealTypes) {
        this.displayName = displayName;
        this.businessContact = businessContact;
        this.minCapacity = minCapacity;
        this.maxCapacity = maxCapacity;
        this.servesSavory = servesSavory;
        this.servesVegetarian = servesVegetarian;
        this.dailyOutput = dailyOutput;
        this.preparationLeadTimeHours = preparationLeadTimeHours;
        this.deliveryWards.clear();
        this.deliveryWards.addAll(deliveryWards);
        this.mealTypes.clear();
        this.mealTypes.addAll(mealTypes);
        refreshSearchText();
    }

    /**
     * Thay ảnh đại diện; trả khóa ảnh cũ (null nếu chưa có) để xóa sau commit.
     */
    public String changeAvatar(StoredFile avatar) {
        String old = avatarFileKey;
        this.avatarFileKey = avatar.key();
        this.avatarFileName = avatar.originalName();
        return old;
    }

    /**
     * UC-11 luồng 3a: thay giấy chứng nhận an toàn thực phẩm; trả khóa file cũ (null nếu chưa có).
     */
    public String changeFoodSafetyCert(StoredFile cert, LocalDate issuedOn, LocalDate expiresOn) {
        String old = foodSafetyCertFileKey;
        this.foodSafetyCertFileKey = cert.key();
        this.foodSafetyCertFileName = cert.originalName();
        this.foodSafetyCertIssuedOn = issuedOn;
        this.foodSafetyCertExpiry = expiresOn;
        return old;
    }

    /**
     * UC-11 luồng 1a: sửa thông tin pháp lý khi gửi xác minh lại (BR-11.10).
     */
    public void changeLegalInfo(String legalName, String taxCode) {
        this.legalName = legalName;
        this.taxCode = taxCode;
        refreshSearchText();
    }

    /**
     * Điền search_text cho dữ liệu có trước V12 và mọi lần đổi tên.
     */
    public void refreshSearchText() {
        String display = displayName == null ? "" : searchKey(displayName);
        String legal = legalName == null ? "" : searchKey(legalName);
        this.searchText = (display + " " + legal).strip();
    }

    /**
     * Bỏ dấu tiếng Việt, đ thành d, chữ thường, gộp khoảng trắng (BR-12.7); dùng cho cả từ khóa tìm kiếm.
     */
    public static String searchKey(String text) {
        String noMarks = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return noMarks.replace('đ', 'd').replace('Đ', 'D').toLowerCase(Locale.ROOT).strip().replaceAll("\\s+", " ");
    }

    /**
     * UC-06 bước 6: hiện trên trang tìm kiếm (BR-06.1); người xác minh ghi ở lần gửi.
     */
    void verify(Instant now) {
        this.status = SupplierStatus.VERIFIED;
        this.verifiedAt = now;
    }

    /** Đánh dấu đã ghi vector cho văn bản có bản băm này. */
    public void markEmbedded(String hash, Instant at) {
        this.embeddingHash = hash;
        this.embeddedAt = at;
        this.embeddingError = null;
    }

    /** Ghi vector lỗi; giữ bản băm cũ để lượt sau thấy lệch và làm lại. */
    public void markEmbeddingFailed(String error) {
        String e = error == null ? "Unknown error" : error;
        this.embeddingError = e.length() > 500 ? e.substring(0, 500) : e;
    }

    /** Không còn trong Qdrant. */
    public void clearEmbedding() {
        this.embeddingHash = null;
        this.embeddedAt = null;
        this.embeddingError = null;
    }
}
