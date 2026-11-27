package www.n14.entity.account;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Nội dung trang giới thiệu cho khách, một dòng duy nhất (V26, design/ui/cong-thong-tin-khach.md mục 10). */
@Entity
@Table(name = "portal_content")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PortalContent {

    public static final short ID = 1;

    @Id
    private Short id;

    @JdbcTypeCode(SqlTypes.JSON)
    private PortalTexts content;

    @Version
    private long version;

    private Instant updatedAt;

    private String updatedByName;

    public void update(PortalTexts content, Instant now, String byName) {
        this.content = content;
        this.updatedAt = now;
        this.updatedByName = byName;
    }
}
