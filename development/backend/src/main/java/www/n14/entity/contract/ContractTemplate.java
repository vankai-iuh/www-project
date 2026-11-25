package www.n14.entity.contract;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Mẫu hợp đồng của nền tảng (BR-18.3); giai đoạn 1 chỉ có mẫu mặc định gieo trong V13. */
@Entity
@Table(name = "contract_template")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ContractTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(name = "part_b_text")
    private String partBText;
}
