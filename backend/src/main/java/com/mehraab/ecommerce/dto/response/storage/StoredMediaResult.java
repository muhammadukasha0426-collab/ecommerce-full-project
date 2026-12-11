package com.mehraab.ecommerce.dto.response.storage;

import com.mehraab.ecommerce.enums.MediaAssetType;

public record StoredMediaResult(
        String storageProvider,
        String storageKey,
        String publicUrl,
        String mimeType,
        long sizeBytes,
        MediaAssetType assetType) {
}
