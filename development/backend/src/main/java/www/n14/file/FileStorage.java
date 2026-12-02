package www.n14.file;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.function.IntPredicate;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import www.n14.config.StorageProperties;
import www.n14.exception.BusinessException;

/**
 * Lưu file tải lên trên ổ đĩa (0.8, ADR-004). Loại file nhận theo byte đầu, không tin đuôi hay Content-Type;
 * tên lưu là UUID nên tên gốc không thành đường dẫn. Loại cho phép, dung lượng và câu thông báo do UC kiểm.
 */
@Component
public class FileStorage {

    public enum FileType {
        PDF(".pdf", MediaType.APPLICATION_PDF, '%', 'P', 'D', 'F', '-'),
        PNG(".png", MediaType.IMAGE_PNG, 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A),
        JPG(".jpg", MediaType.IMAGE_JPEG, 0xFF, 0xD8, 0xFF);

        private final String extension;
        private final MediaType mediaType;
        private final byte[] signature;

        FileType(String extension, MediaType mediaType, int... signature) {
            this.extension = extension;
            this.mediaType = mediaType;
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

    public static final String NOT_FOUND = "Không tìm thấy file.";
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

    /** Lưu nội dung do hệ thống sinh (vd PDF hợp đồng); như save(MultipartFile, String): rollback thì xóa file. */
    public String save(byte[] content, FileType type, String category) {
        String key = category + "/" + UUID.randomUUID() + type.extension;
        Path target = resolve(key);
        try {
            Files.createDirectories(target.getParent());
            Files.write(target, content);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        afterCompletion(status -> status == TransactionSynchronization.STATUS_ROLLED_BACK, List.of(key));
        return key;
    }

    /**
     * Trả file đã lưu để tải về: Content-Type theo loại đã nhận diện lúc lưu (đuôi của khóa), tên gốc đặt qua
     * ContentDisposition (không ghép chuỗi vào header). File không còn trên đĩa: 404. Quyền xem do UC kiểm trước.
     */
    public ResponseEntity<Resource> download(StoredFile file) {
        return serve(file, ContentDisposition.attachment());
    }

    /** Như download nhưng để trình duyệt hiển thị tại chỗ (ảnh đại diện, ảnh thực đơn mẫu của UC-11). */
    public ResponseEntity<Resource> inline(StoredFile file) {
        return serve(file, ContentDisposition.inline());
    }

    private ResponseEntity<Resource> serve(StoredFile file, ContentDisposition.Builder disposition) {
        Path path = resolve(file.key());
        if (!Files.isRegularFile(path)) {
            throw new BusinessException(HttpStatus.NOT_FOUND, NOT_FOUND);
        }
        MediaType type = Arrays.stream(FileType.values()).filter(t -> file.key().endsWith(t.extension))
                .map(t -> t.mediaType).findFirst().orElse(MediaType.APPLICATION_OCTET_STREAM);
        var ok = ResponseEntity.ok().contentType(type);
        if (!MediaType.APPLICATION_PDF.equals(type)) {
            // Ảnh mở thẳng trên trình duyệt không chạy được script dù file giả dạng ảnh; PDF bỏ qua vì sandbox chặn trình xem PDF.
            ok.header("Content-Security-Policy", "default-src 'none'; sandbox");
        }
        return ok.header(HttpHeaders.CONTENT_DISPOSITION, disposition
                        .filename(file.originalName(), StandardCharsets.UTF_8).build().toString())
                .body(new FileSystemResource(path));
    }

    /**
     * Đọc file đã lưu cho nội bộ hệ thống (vd đính kèm email trong hàng đợi). Mọi chỗ đọc file đi qua lớp này để khi đổi
     * nơi lưu (S3, Cloudinary) chỉ cần sửa FileStorage. File không còn thì lỗi khi đọc nội dung, bên gọi xử lý như lỗi gửi.
     */
    public Resource read(String key) {
        return new FileSystemResource(resolve(key));
    }

    /** Xóa file khi giao dịch hiện tại commit, để rollback không làm mất file còn được tham chiếu. */
    public void deleteAfterCommit(List<String> keys) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            keys.forEach(this::delete);
            return;
        }
        afterCompletion(status -> status == TransactionSynchronization.STATUS_COMMITTED, keys);
    }

    private Path resolve(String key) {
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
