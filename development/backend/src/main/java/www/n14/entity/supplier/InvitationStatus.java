package www.n14.entity.supplier;

import java.util.Set;

/** Trạng thái lời mời hợp tác (UC-13, UC-14). */
public enum InvitationStatus {
    SENT, VIEWED, ACCEPTED, DECLINED, CANCELLED;

    /** Đang chờ phản hồi: khớp điều kiện của chỉ mục ux_invitation_pending (BR-13.2). */
    public static final Set<InvitationStatus> PENDING = Set.of(SENT, VIEWED);
}
