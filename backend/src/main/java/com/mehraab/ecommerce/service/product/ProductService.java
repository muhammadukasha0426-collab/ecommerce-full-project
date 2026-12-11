package com.mehraab.ecommerce.service.product;

import com.mehraab.ecommerce.dto.request.product.ProductRequest;
import com.mehraab.ecommerce.dto.request.productvariant.ProductVariantRequest;
import com.mehraab.ecommerce.dto.response.common.PageResponse;
import com.mehraab.ecommerce.dto.response.product.ProductResponse;
import com.mehraab.ecommerce.enums.MediaAssetType;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface ProductService {
    PageResponse<ProductResponse> list(String q, String status, Long categoryId, Pageable pageable);
    ProductResponse get(Long id);
    ProductResponse create(ProductRequest request);
    ProductResponse update(Long id, ProductRequest request);
    void delete(Long id);
    ProductResponse addVariant(Long productId, ProductVariantRequest request);
    ProductResponse.MediaDto uploadMedia(Long productId, Long variantId, MediaAssetType type, MultipartFile file, boolean primary);
    void deleteMedia(Long mediaId);
    Model3dSummary uploadModel3d(Long variantId, MultipartFile file);
    List<Model3dSummary> listModels3d();

    record Model3dSummary(Long id, Long productId, Long variantId, String glbKey, String url, Long sizeBytes, String status, boolean active) {}
}
