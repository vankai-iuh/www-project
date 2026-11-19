package www.n14.entity.account;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Danh mục Phường/Xã, dữ liệu khởi tạo sẵn (BR-01.2); tỉnh, thành phố lưu ở cột province. */
@Entity
@Table(name = "ward")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ward {

    @Id
    private Long id;

    private String name;
    private String province;
}
