package www.n14.service.payment;

import java.math.BigDecimal;
import java.text.Normalizer;

/**
 * Chuỗi mã VietQR theo chuẩn EMVCo của NAPAS (Q-93, BR-22.14): QR động có số tiền, dịch vụ chuyển tới tài khoản
 * (QRIBFTTA), nội dung ở trường 62.08, CRC16-CCITT (đa thức 0x1021, khởi tạo 0xFFFF). Tạo tại máy chủ, không gọi dịch
 * vụ ngoài; frontend vẽ ảnh QR từ chuỗi này.
 */
public final class VietQr {

    private VietQr() {}

    public static String payload(String bin, String accountNo, BigDecimal amount, String content) {
        String account = tlv("00", "A000000727") + tlv("01", tlv("00", bin) + tlv("01", accountNo)) + tlv("02", "QRIBFTTA");
        String body = tlv("00", "01") + tlv("01", "12") + tlv("38", account) + tlv("53", "704")
                + tlv("54", amount.toBigInteger().toString()) + tlv("58", "VN") + tlv("62", tlv("08", content)) + "6304";
        return body + "%04X".formatted(crc16(body));
    }

    /** BR-22.14: <mã phiếu> <số hợp đồng không dấu, không gạch>, vd PM-2026-00008 HD20260015. */
    public static String transferContent(String paymentCode, String contractNo) {
        String ascii = Normalizer.normalize(contractNo.replace('Đ', 'D').replace('đ', 'd'), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replaceAll("[^A-Za-z0-9]", "");
        return paymentCode + " " + ascii;
    }

    static String tlv(String id, String value) {
        return id + "%02d".formatted(value.length()) + value;
    }

    static int crc16(String s) {
        int crc = 0xFFFF;
        for (byte b : s.getBytes(java.nio.charset.StandardCharsets.UTF_8)) {
            crc ^= (b & 0xFF) << 8;
            for (int i = 0; i < 8; i++) {
                crc = (crc & 0x8000) != 0 ? (crc << 1) ^ 0x1021 : crc << 1;
            }
        }
        return crc & 0xFFFF;
    }
}
