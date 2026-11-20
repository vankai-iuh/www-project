package www.n14.entity.account;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Danh mục Phường/Xã, dữ liệu khởi tạo sẵn (BR-01.2); id là mã Phường/Xã của nhà nước. */
@Entity
@Table(name = "ward")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ward {

    @Id
    private Long id;

    private String name;
    /** Danh mục nhỏ (34 dòng) và luôn hiển thị kèm Phường/Xã nên nạp ngay. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "province_id")
    private Province province;
}
