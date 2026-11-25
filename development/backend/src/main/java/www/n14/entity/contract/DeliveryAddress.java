package www.n14.entity.contract;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import www.n14.entity.account.Address;
import www.n14.entity.account.Ward;

/** Địa chỉ giao hàng của một hợp đồng (BR-18.5): bản sao riêng, sửa không ảnh hưởng địa chỉ công ty. */
@Entity
@Table(name = "delivery_address")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DeliveryAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String pointName;
    private String receiverName;
    private String receiverPhone;
    private String note;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id")
    private Contract contract;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "address_id")
    private Address address;

    /** "Giao tại: ..." của thực đơn nhân viên (BR-32.1) và bản sao địa chỉ của đơn (BR-34.6). */
    public String fullText() {
        return pointName == null || pointName.isBlank() ? address.fullText() : pointName + ", " + address.fullText();
    }

    /** Mục 8, đề xuất 13: chép số nhà, đường, Phường/Xã của công ty; người nhận, số điện thoại để trống. */
    DeliveryAddress(Contract contract, String pointName, Address companyAddress) {
        this.contract = contract;
        this.pointName = pointName;
        this.address = new Address(companyAddress.getStreet(), companyAddress.getWard());
    }

    void update(String pointName, String street, Ward ward, String receiverName, String receiverPhone, String note) {
        this.pointName = pointName;
        this.address.update(street, ward);
        this.receiverName = receiverName;
        this.receiverPhone = receiverPhone;
        this.note = note;
    }
}
