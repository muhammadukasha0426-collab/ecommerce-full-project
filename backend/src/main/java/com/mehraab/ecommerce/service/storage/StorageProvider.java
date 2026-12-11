package com.mehraab.ecommerce.service.storage;

import java.io.InputStream;

/** Provider-independent object storage port (LOCAL in dev, S3/R2 in production). */
public interface StorageProvider {

    String providerCode();

    void put(String key, InputStream content, long sizeBytes, String contentType);

    void delete(String key);

    boolean exists(String key);

    String publicUrl(String key);
}
