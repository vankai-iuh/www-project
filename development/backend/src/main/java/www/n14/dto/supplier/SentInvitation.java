package www.n14.dto.supplier;

import java.time.Instant;
import www.n14.entity.supplier.InvitationStatus;

/** UC-13 luồng 1a: dòng trong "Lời mời đã gửi". */
public record SentInvitation(Long id, Long supplierId, String supplierName, Instant createdAt,
        InvitationStatus status, Instant respondedAt, String declineReason) {
}
