package www.n14.entity.supplier;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Chỉ ánh xạ các cột UC-03 cần; UC-02, UC-11 bổ sung phần còn lại. */
@Entity
@Table(name = "supplier")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Supplier {

    @Id
    private Long id;

    private String legalName;
    private String displayName;
}
