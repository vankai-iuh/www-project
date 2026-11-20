package www.n14.dto.supplier;

import java.time.Instant;
import www.n14.entity.supplier.InvitationStatus;

/** UC-14 bước 2. */
public record ReceivedInvitation(Long id, String companyName, Instant createdAt, InvitationStatus status) {
}
