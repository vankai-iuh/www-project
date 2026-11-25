package www.n14.dto.contract;

import java.util.List;

/** Kết quả thao tác hợp đồng; message hoặc warnings rỗng khi thao tác không có (thiết kế đợt 5 mục 9.6, 9.7). */
public record ContractResult(ContractDetail contract, String message, List<String> warnings) {
}
