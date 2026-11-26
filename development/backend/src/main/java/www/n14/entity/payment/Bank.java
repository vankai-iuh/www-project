package www.n14.entity.payment;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Danh mục ngân hàng kèm mã BIN theo NAPAS (BR-22.12, Q-93), nạp sẵn bằng V20, chỉ đọc. */
@Entity
@Table(name = "bank")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Bank {

    @Id
    private Long id;

    private String bin;
    private String shortName;
    private String name;
}
