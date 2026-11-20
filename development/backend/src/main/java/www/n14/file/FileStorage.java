package www.n14.file;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.function.IntPredicate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import www.n14.config.StorageProperties;

/**
 * Lưu file tải lên trên ổ đĩa (0.8, ADR-004). Loại file nhận theo byte đầu, không tin đuôi hay Content-Type;
 * tên lưu là UUID nên tên gốc không thành đường dẫn. Loại cho phép, dung lượng và câu thông báo do UC kiểm.
 */
@Component
public class FileStorage {

    public enum FileType {
        PDF(".pdf", '%', 'P', 'D', 'F', '-'),
        PNG(".png", 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A),
        JPG(".jpg", 0xFF, 0xD8, 0xFF);

        private final String extension;
        private final byte[] signature;

        FileType(String extension, int... signature) {
            this.extension = extension;
            this.signature = new byte[signature.length];
            for (int i = 0; i < signature.length; i++) {
                this.signature[i] = (byte) signature[i];
            }
        }

        boolean matches(byte[] head) {
            return head.length >= signature.length
                    && Arrays.equals(head, 0, signature.length, signature, 0, signature.length);
        }
    }

    private static final int HEAD_BYTES = 8;
    private static final int MAX_NAME_LENGTH = 255;
    private static final String DEFAULT_NAME = "file";

    private final Path root;

    public FileStorage(StorageProperties properties) {
        this.root = properties.root().toAbsolutePath().normalize();
    }

    /** Loại file theo chữ ký đầu file; null nếu không phải PDF, PNG, JPG. */
    public FileType detect(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            byte[] head = in.readNBytes(HEAD_BYTES);
            return Arrays.stream(FileType.values()).filter(t -> t.matches(head)).findFirst().orElse(null);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Lưu file đã được UC kiểm hợp lệ vào thư mục category. Gọi trong giao dịch: giao dịch rollback thì file bị xóa,
     * để không nằm lại file không bản ghi nào tham chiếu.
     */
    public StoredFile save(MultipartFile file, String category) {
        FileType type = detect(file);
        if (type == null) {
            throw new IllegalArgumentException("Unsupported file type");
        }
        String key = category + "/" + UUID.randomUUID() + type.extension;
        Path target = resolve(key);
        try {
            Files.createDirectories(target.getParent());
            file.transferTo(target);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        afterCompletion(status -> status == TransactionSynchronization.STATUS_ROLLED_BACK, List.of(key));
        return new StoredFile(key, displayName(file));
    }

    /** Xóa file khi giao dịch hiện tại commit, để rollback không làm mất file còn được tham chiếu. */
    public void deleteAfterCommit(List<String> keys) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            keys.forEach(this::delete);
            return;
        }
        afterCompletion(status -> status == TransactionSynchronization.STATUS_COMMITTED, keys);
    }

    Path resolve(String key) {
        Path path = root.resolve(key).normalize();
        if (!path.startsWith(root)) {
            throw new IllegalArgumentException("Storage key outside root");   // chặn path traversal
        }
        return path;
    }

    private void afterCompletion(IntPredicate when, List<String> keys) {
        if (keys.isEmpty() || !TransactionSynchronizationManager.isSynchronizationActive()) {
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (when.test(status)) {
                    keys.forEach(FileStorage.this::delete);
                }
            }
        });
    }

    private void delete(String key) {
        try {
            Files.deleteIfExists(resolve(key));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String displayName(MultipartFile file) {
        // Tên gốc chỉ để hiển thị và đặt Content-Disposition: bỏ ký tự điều khiển (CR, LF, NUL), \ và ".
        String name = StringUtils.getFilename(file.getOriginalFilename());
        name = name == null ? "" : name.replaceAll("[\\p{Cntrl}\\\\\"]", "").strip();
        if (name.isEmpty()) {
            return DEFAULT_NAME;
        }
        return name.length() > MAX_NAME_LENGTH ? name.substring(name.length() - MAX_NAME_LENGTH) : name;
    }
}
