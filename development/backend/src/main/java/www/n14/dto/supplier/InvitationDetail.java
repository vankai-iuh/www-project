package www.n14.dto.supplier;

import java.time.Instant;
import www.n14.entity.supplier.InvitationStatus;

/** UC-14 bước 4; partnershipId là quan hệ ACTIVE của hai bên khi lời mời đã được chấp nhận. */
public record InvitationDetail(Long id, InvitationStatus status, Instant createdAt, Instant respondedAt,
        String declineReason, DetailCompany company, ContactInfo contact, boolean requestSampleMenu,
        boolean requestPriceList, String message, Long partnershipId) {

    public record DetailCompany(String legalName, String taxCode, String address, Integer workforceSize) {
    }
}
