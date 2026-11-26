package www.n14.payment;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import www.n14.service.payment.VietQr;

/** Đợt 8 T8-36, T8-37: chuỗi VietQR theo EMVCo của NAPAS và nội dung chuyển khoản (BR-22.14, Q-93). */
class VietQrTests {

    @Test
    @DisplayName("T8-36 chuỗi VietQR đủ trường 00, 01, 38, 53, 54, 58, 62, 63; CRC16-CCITT đúng")
    void payload() {
        String qr = VietQr.payload("970436", "0123456789", new BigDecimal("11034000"), "PM-2026-00008 HD20260015");
        assertThat(qr).startsWith("000201010212");
        assertThat(qr).contains("38540010A00000072701240006970436011001234567890208QRIBFTTA");
        assertThat(qr).contains("5303704").contains("540811034000").contains("5802VN")
                .contains("62280824PM-2026-00008 HD20260015");
        String body = qr.substring(0, qr.length() - 4);
        assertThat(body).endsWith("6304");
        assertThat(qr.substring(qr.length() - 4)).isEqualTo("%04X".formatted(crc(body)));
        assertThat("%04X".formatted(crc("123456789"))).isEqualTo("29B1");
    }

    @Test
    @DisplayName("T8-37 nội dung chuyển khoản từ số hợp đồng HĐ-2026-0015")
    void content() {
        assertThat(VietQr.transferContent("PM-2026-00008", "HĐ-2026-0015")).isEqualTo("PM-2026-00008 HD20260015");
    }

    /** CRC16-CCITT (FALSE) tính độc lập để đối chiếu; giá trị kiểm chuẩn của "123456789" là 29B1. */
    private static int crc(String s) {
        int crc = 0xFFFF;
        for (char ch : s.toCharArray()) {
            for (int i = 0; i < 8; i++) {
                boolean bit = ((ch >> (7 - i)) & 1) == 1;
                boolean c15 = (crc >> 15 & 1) == 1;
                crc <<= 1;
                if (c15 ^ bit) {
                    crc ^= 0x1021;
                }
            }
        }
        return crc & 0xFFFF;
    }
}
