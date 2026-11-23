package www.n14.entity.account;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Địa chỉ của đúng một chủ (công ty, bếp hoặc điểm giao), DS-02; sửa địa chỉ là sửa dòng của chủ đó. */
@Entity
@Table(name = "address")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Số nhà và đường. */
    private String street;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ward_id")
    private Ward ward;

    public Address(String street, Ward ward) {
        this.street = street;
        this.ward = ward;
    }

    public void update(String street, Ward ward) {
        this.street = street;
        this.ward = ward;
    }

    /** "Số nhà và đường, Phường/Xã, Tỉnh/Thành phố", dùng cho hiển thị và ảnh chụp địa chỉ trên đơn (BR-34.6). */
    public String fullText() {
        return street + ", " + ward.getName() + ", " + ward.getProvince().getName();
    }
}
