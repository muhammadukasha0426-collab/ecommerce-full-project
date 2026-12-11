package com.mehraab.ecommerce.service.impl.storage;

import com.mehraab.ecommerce.config.StorageProperties;
import com.mehraab.ecommerce.dto.response.storage.StoredMediaResult;
import com.mehraab.ecommerce.enums.MediaAssetType;
import com.mehraab.ecommerce.exception.InvalidUploadException;
import com.mehraab.ecommerce.service.storage.MediaStorageService;
import com.mehraab.ecommerce.service.storage.StorageProvider;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class MediaStorageServiceImpl implements MediaStorageService {

    private final StorageProvider storageProvider;
    private final StorageProperties properties;

    @Override
    public StoredMediaResult store(MultipartFile file, MediaAssetType assetType, String folderPrefix) {
        if (file == null || file.isEmpty()) {
            throw InvalidUploadException.invalid("Uploaded file is empty");
        }
        long maxBytes = maxBytesFor(assetType);
        if (file.getSize() > maxBytes) {
            throw InvalidUploadException.tooLarge("File exceeds maximum allowed size of " + maxBytes + " bytes");
        }

        byte[] header = readHeader(file);
        DetectedType detected = detectAndValidate(assetType, header, file.getOriginalFilename());
        String cleanPrefix = sanitizePrefix(folderPrefix);
        String key = (cleanPrefix.isEmpty() ? "" : cleanPrefix + "/")
                + UUID.randomUUID().toString().replace("-", "") + "." + detected.extension();

        try (InputStream in = file.getInputStream()) {
            storageProvider.put(key, in, file.getSize(), detected.mimeType());
        } catch (IOException e) {
            throw InvalidUploadException.invalid("Could not read uploaded file");
        }

        return new StoredMediaResult(
                storageProvider.providerCode(),
                key,
                storageProvider.publicUrl(key),
                detected.mimeType(),
                file.getSize(),
                assetType);
    }

    @Override
    public void delete(String storageKey) {
        storageProvider.delete(storageKey);
    }

    @Override
    public String publicUrl(String storageKey) {
        return storageProvider.publicUrl(storageKey);
    }

    private long maxBytesFor(MediaAssetType type) {
        return switch (type) {
            case IMAGE -> properties.maxImageBytes();
            case VIDEO -> properties.maxVideoBytes();
            case MODEL_3D -> properties.maxModelBytes();
            case TEXTURE -> properties.maxTextureBytes();
        };
    }

    private byte[] readHeader(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            return in.readNBytes(16);
        } catch (IOException e) {
            throw InvalidUploadException.invalid("Could not inspect uploaded file");
        }
    }

    private DetectedType detectAndValidate(MediaAssetType assetType, byte[] h, String originalFilename) {
        return switch (assetType) {
            case IMAGE, TEXTURE -> detectImage(h);
            case VIDEO -> detectVideo(h);
            case MODEL_3D -> detectModel3d(h, originalFilename);
        };
    }

    private DetectedType detectImage(byte[] h) {
        if (h.length >= 3 && (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF) {
            return new DetectedType("image/jpeg", "jpg");
        }
        if (h.length >= 8 && (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G') {
            return new DetectedType("image/png", "png");
        }
        if (h.length >= 12 && h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F'
                && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P') {
            return new DetectedType("image/webp", "webp");
        }
        throw InvalidUploadException.unsupportedType("Only JPEG, PNG and WebP images are supported");
    }

    private DetectedType detectVideo(byte[] h) {
        if (h.length >= 8 && h[4] == 'f' && h[5] == 't' && h[6] == 'y' && h[7] == 'p') {
            return new DetectedType("video/mp4", "mp4");
        }
        throw InvalidUploadException.unsupportedType("Only MP4 videos are supported");
    }

    private DetectedType detectModel3d(byte[] h, String originalFilename) {
        if (h.length >= 4 && h[0] == 'g' && h[1] == 'l' && h[2] == 'T' && h[3] == 'F') {
            return new DetectedType("model/gltf-binary", "glb");
        }
        String name = originalFilename == null ? "" : originalFilename.toLowerCase(Locale.ROOT);
        if (name.endsWith(".gltf") && new String(h, StandardCharsets.UTF_8).trim().startsWith("{")) {
            return new DetectedType("model/gltf+json", "gltf");
        }
        throw InvalidUploadException.unsupportedType("Only GLB or GLTF 3D models are supported");
    }

    private static String sanitizePrefix(String prefix) {
        if (prefix == null || prefix.isBlank()) {
            return "";
        }
        String cleaned = prefix.replaceAll("[^A-Za-z0-9/_-]", "").replaceAll("^/+|/+$", "");
        if (cleaned.contains("..")) {
            throw InvalidUploadException.invalid("Invalid folder prefix");
        }
        return cleaned;
    }

    private record DetectedType(String mimeType, String extension) {
    }
}
