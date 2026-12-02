package www.n14.file;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import www.n14.config.StorageProperties;

/** FileStorage.read: chỗ đọc file nội bộ duy nhất (đính kèm email), vẫn chặn khóa ra ngoài thư mục gốc. */
class FileStorageReadTests {

    @TempDir
    Path root;

    @Test
    void readsSavedContentByKey() throws Exception {
        FileStorage storage = new FileStorage(new StorageProperties(root));
        String key = storage.save("%PDF-1.7".getBytes(StandardCharsets.US_ASCII), FileStorage.FileType.PDF, "contract-pdf");

        Resource file = storage.read(key);

        assertThat(file.exists()).isTrue();
        try (var in = file.getInputStream()) {
            assertThat(new String(in.readAllBytes(), StandardCharsets.US_ASCII)).isEqualTo("%PDF-1.7");
        }
    }

    @Test
    void missingFileIsReportedWhenRead() {
        Resource file = new FileStorage(new StorageProperties(root)).read("contract-pdf/khong-con.pdf");

        assertThat(file.exists()).isFalse();
        assertThatThrownBy(file::getInputStream).isInstanceOf(java.io.IOException.class);
    }

    @Test
    void keyOutsideRootIsRejected() {
        FileStorage storage = new FileStorage(new StorageProperties(root));

        assertThatThrownBy(() -> storage.read("../bi-mat.txt")).isInstanceOf(IllegalArgumentException.class);
    }
}
