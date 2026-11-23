package www.n14.entity.supplier;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import www.n14.entity.account.Address;
import www.n14.entity.account.Ward;

/** Bếp của nhà cung cấp; giai đoạn 1 mỗi nhà cung cấp có đúng một bếp B01 (BR-02.8, Q-63). */
@Entity
@Table(name = "kitchen")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Kitchen {

    public static final String FIRST_CODE = "B01";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private String name;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "address_id")
    private Address address;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    /** Bếp đầu tiên lấy từ địa chỉ bếp khai khi đăng ký; tên bếp để trống, NCC sửa ở UC-11. */
    public static Kitchen first(String street, Ward ward, Supplier supplier) {
        Kitchen k = new Kitchen();
        k.code = FIRST_CODE;
        k.address = new Address(street, ward);
        k.supplier = supplier;
        return k;
    }

    /** UC-11 bước 6: nhà cung cấp sửa tên, địa chỉ bếp (BR-11.8). */
    public void update(String name, String street, Ward ward) {
        this.name = name;
        this.address.update(street, ward);
    }
}
