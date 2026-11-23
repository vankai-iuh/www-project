package www.n14.entity.account;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Danh mục Tỉnh/Thành phố, nạp từ danh mục Phường/Xã (V11, DS-02); id thay thế 1..n theo tên. */
@Entity
@Table(name = "province")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Province {

    @Id
    private Long id;

    private String name;
}
