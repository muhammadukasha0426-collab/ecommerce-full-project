package com.mehraab.ecommerce.service.storage;

import com.mehraab.ecommerce.dto.response.storage.StoredMediaResult;
import com.mehraab.ecommerce.enums.MediaAssetType;
import org.springframework.web.multipart.MultipartFile;

public interface MediaStorageService {

    StoredMediaResult store(MultipartFile file, MediaAssetType assetType, String folderPrefix);

    void delete(String storageKey);

    String publicUrl(String storageKey);
}
