package com.mehraab.ecommerce.service.impl.storage;

import com.mehraab.ecommerce.config.StorageProperties;
import com.mehraab.ecommerce.enums.ErrorCode;
import com.mehraab.ecommerce.exception.ApiException;
import com.mehraab.ecommerce.service.storage.StorageProvider;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "local", matchIfMissing = true)
public class LocalStorageProvider implements StorageProvider {

    private final Path root;
    private final String publicBaseUrl;

    public LocalStorageProvider(StorageProperties properties) {
        this.root = Path.of(properties.localRoot()).toAbsolutePath().normalize();
        String base = properties.publicBaseUrl();
        this.publicBaseUrl = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
    }

    @Override
    public String providerCode() {
        return "LOCAL";
    }

    @Override
    public void put(String key, InputStream content, long sizeBytes, String contentType) {
        Path target = resolveSafe(key);
        try {
            Files.createDirectories(target.getParent());
            Files.copy(content, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ApiException(ErrorCode.INTERNAL_ERROR, "Failed to store media file", e);
        }
    }

    @Override
    public void delete(String key) {
        Path target = resolveSafe(key);
        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            throw new ApiException(ErrorCode.INTERNAL_ERROR, "Failed to delete media file", e);
        }
    }

    @Override
    public boolean exists(String key) {
        return Files.exists(resolveSafe(key));
    }

    @Override
    public String publicUrl(String key) {
        String normalized = key.startsWith("/") ? key.substring(1) : key;
        return publicBaseUrl + "/" + normalized;
    }

    private Path resolveSafe(String key) {
        if (key == null || key.isBlank() || key.contains("..")) {
            throw new ApiException(ErrorCode.BAD_REQUEST, "Invalid storage key");
        }
        Path resolved = root.resolve(key).normalize();
        if (!resolved.startsWith(root)) {
            throw new ApiException(ErrorCode.BAD_REQUEST, "Invalid storage key");
        }
        return resolved;
    }
}
