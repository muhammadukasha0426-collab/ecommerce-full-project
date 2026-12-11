package com.mehraab.ecommerce.service.storage;

import com.mehraab.ecommerce.config.StorageProperties;
import com.mehraab.ecommerce.dto.response.storage.StoredMediaResult;
import com.mehraab.ecommerce.enums.ErrorCode;
import com.mehraab.ecommerce.enums.MediaAssetType;
import com.mehraab.ecommerce.exception.InvalidUploadException;
import com.mehraab.ecommerce.service.impl.storage.LocalStorageProvider;
import com.mehraab.ecommerce.service.impl.storage.MediaStorageServiceImpl;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MediaStorageServiceTest {

    @TempDir
    Path tempDir;

    private MediaStorageServiceImpl createService(long maxImageBytes) {
        StorageProperties props = new StorageProperties(
                "local", tempDir.toString(), "/media", maxImageBytes, 52_428_800L, 15_728_640L, 4_194_304L);
        return new MediaStorageServiceImpl(new LocalStorageProvider(props), props);
    }

    @Test
    void storesValidPngAndBuildsPublicUrl() {
        MediaStorageServiceImpl service = createService(8_388_608L);
        byte[] png = new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
        MockMultipartFile file = new MockMultipartFile("file", "dress.png", "image/png", png);

        StoredMediaResult result = service.store(file, MediaAssetType.IMAGE, "products/1");

        assertThat(result.storageProvider()).isEqualTo("LOCAL");
        assertThat(result.storageKey()).startsWith("products/1/").endsWith(".png");
        assertThat(result.publicUrl()).isEqualTo("/media/" + result.storageKey());
        assertThat(result.mimeType()).isEqualTo("image/png");
    }

    @Test
    void rejectsSpoofedImageExtension() {
        MediaStorageServiceImpl service = createService(8_388_608L);
        MockMultipartFile file = new MockMultipartFile("file", "evil.png", "image/png", "not-an-image".getBytes());

        assertThatThrownBy(() -> service.store(file, MediaAssetType.IMAGE, "products/1"))
                .isInstanceOf(InvalidUploadException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    void rejectsOversizedFile() {
        MediaStorageServiceImpl service = createService(4L);
        byte[] png = new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
        MockMultipartFile file = new MockMultipartFile("file", "big.png", "image/png", png);

        assertThatThrownBy(() -> service.store(file, MediaAssetType.IMAGE, "products/1"))
                .isInstanceOf(InvalidUploadException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.PAYLOAD_TOO_LARGE);
    }
}
