package www.n14.dto.contract;

import java.util.List;

/** UC-18 bước 2: mẫu hợp đồng chọn được. */
public record ContractEligibility(List<Template> templates) {

    public record Template(Long id, String name) {}
}
