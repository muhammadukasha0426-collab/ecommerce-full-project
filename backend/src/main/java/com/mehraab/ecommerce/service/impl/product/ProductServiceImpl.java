package com.mehraab.ecommerce.service.impl.product;

import com.mehraab.ecommerce.dto.request.product.ProductRequest;
import com.mehraab.ecommerce.dto.request.productvariant.ProductVariantRequest;
import com.mehraab.ecommerce.dto.response.common.PageResponse;
import com.mehraab.ecommerce.dto.response.product.ProductResponse;
import com.mehraab.ecommerce.dto.response.storage.StoredMediaResult;
import com.mehraab.ecommerce.entity.brand.Brand;
import com.mehraab.ecommerce.entity.category.Category;
import com.mehraab.ecommerce.entity.product.Product;
import com.mehraab.ecommerce.entity.product3d.Product3DModel;
import com.mehraab.ecommerce.entity.productimage.ProductMedia;
import com.mehraab.ecommerce.entity.productvariant.Color;
import com.mehraab.ecommerce.entity.productvariant.ProductVariant;
import com.mehraab.ecommerce.entity.productvariant.Size;
import com.mehraab.ecommerce.entity.productvariant.VariantSize;
import com.mehraab.ecommerce.enums.MediaAssetType;
import com.mehraab.ecommerce.exception.ConflictException;
import com.mehraab.ecommerce.exception.ResourceNotFoundException;
import com.mehraab.ecommerce.repository.brand.BrandRepository;
import com.mehraab.ecommerce.repository.category.CategoryRepository;
import com.mehraab.ecommerce.repository.product.ProductRepository;
import com.mehraab.ecommerce.repository.product3d.Product3DModelRepository;
import com.mehraab.ecommerce.repository.productimage.ProductMediaRepository;
import com.mehraab.ecommerce.repository.productvariant.ColorRepository;
import com.mehraab.ecommerce.repository.productvariant.ProductVariantRepository;
import com.mehraab.ecommerce.repository.productvariant.SizeRepository;
import com.mehraab.ecommerce.repository.productvariant.VariantSizeRepository;
import com.mehraab.ecommerce.service.product.ProductService;
import com.mehraab.ecommerce.service.storage.MediaStorageService;
import com.mehraab.ecommerce.util.MoneyUtil;
import com.mehraab.ecommerce.util.PageUtil;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private static final Set<String> ALLOWED_SORT = Set.of("createdAt", "name", "basePrice", "status");

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ColorRepository colorRepository;
    private final SizeRepository sizeRepository;
    private final ProductVariantRepository variantRepository;
    private final VariantSizeRepository variantSizeRepository;
    private final ProductMediaRepository mediaRepository;
    private final Product3DModelRepository model3DRepository;
    private final MediaStorageService mediaStorageService;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> list(String q, String status, Long categoryId, Pageable pageable) {
        Pageable sanitized = PageUtil.sanitize(pageable, ALLOWED_SORT, Sort.by(Sort.Direction.DESC, "createdAt"));
        Specification<Product> spec = (root, query, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
            predicates.add(cb.isNull(root.get("deletedAt")));
            if (q != null && !q.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + q.trim().toLowerCase(Locale.ROOT) + "%"));
            }
            if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) {
                predicates.add(cb.equal(root.get("status"), status.toUpperCase(Locale.ROOT)));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        return PageResponse.from(productRepository.findAll(spec, sanitized), p -> toResponse(p, false));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        Product p = productRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        return toResponse(p, true);
    }

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request) {
        String slug = toSlug(request.slug() != null && !request.slug().isBlank() ? request.slug() : request.name());
        if (productRepository.existsBySlugIgnoreCaseAndDeletedAtIsNull(slug)) {
            throw new ConflictException("Product slug already exists: " + slug);
        }
        Product product = new Product();
        apply(product, request, slug);
        return toResponse(productRepository.save(product), true);
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = productRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        String slug = toSlug(request.slug() != null && !request.slug().isBlank() ? request.slug() : request.name());
        if (!product.getSlug().equalsIgnoreCase(slug) && productRepository.existsBySlugIgnoreCaseAndDeletedAtIsNull(slug)) {
            throw new ConflictException("Product slug already exists: " + slug);
        }
        apply(product, request, slug);
        return toResponse(productRepository.save(product), true);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Product product = productRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        product.markDeleted(clock.instant());
        productRepository.save(product);
    }

    @Override
    @Transactional
    public ProductResponse addVariant(Long productId, ProductVariantRequest request) {
        Product product = productRepository.findByIdAndDeletedAtIsNull(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", productId));
        Color color = colorRepository.findById(request.colorId())
                .orElseThrow(() -> new ResourceNotFoundException("Color", request.colorId()));
        if (variantRepository.existsByProductIdAndColorIdAndDeletedAtIsNull(productId, color.getId())) {
            throw new ConflictException("Variant for this color already exists on the product");
        }

        ProductVariant variant = new ProductVariant();
        variant.setProduct(product);
        variant.setColor(color);
        variant.setColorName(request.colorName().trim());
        variant.setHexCode(request.hexCode().toUpperCase(Locale.ROOT));
        variant.setPriceAdjustment(request.priceAdjustment() == null ? BigDecimal.ZERO : MoneyUtil.scale(request.priceAdjustment()));
        variant.setDefault(Boolean.TRUE.equals(request.isDefault()));
        variant = variantRepository.save(variant);

        for (ProductVariantRequest.VariantSizeInput s : request.sizes()) {
            String sku = s.sku().trim().toUpperCase(Locale.ROOT);
            if (variantSizeRepository.existsBySkuIgnoreCase(sku)) {
                throw new ConflictException("SKU already exists: " + sku);
            }
            Size size = sizeRepository.findById(s.sizeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Size", s.sizeId()));
            VariantSize vs = new VariantSize();
            vs.setVariant(variant);
            vs.setSize(size);
            vs.setSku(sku);
            vs.setPriceAdjustment(s.priceAdjustment() == null ? BigDecimal.ZERO : MoneyUtil.scale(s.priceAdjustment()));
            variantSizeRepository.save(vs);
        }
        return toResponse(product, true);
    }

    @Override
    @Transactional
    public ProductResponse.MediaDto uploadMedia(Long productId, Long variantId, MediaAssetType type,
                                                MultipartFile file, boolean primary) {
        Product product = productRepository.findByIdAndDeletedAtIsNull(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", productId));
        ProductVariant variant = variantId == null ? null : variantRepository.findByIdAndDeletedAtIsNull(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Variant", variantId));

        StoredMediaResult stored = mediaStorageService.store(file, type, "products/" + productId);
        ProductMedia media = new ProductMedia();
        media.setProduct(product);
        media.setVariant(variant);
        media.setMediaType(type == MediaAssetType.VIDEO ? "VIDEO" : "IMAGE");
        media.setStorageProvider(stored.storageProvider());
        media.setStorageKey(stored.storageKey());
        media.setSizeBytes(stored.sizeBytes());
        media.setMimeType(stored.mimeType());
        media.setPrimary(primary);
        media = mediaRepository.save(media);

        return new ProductResponse.MediaDto(media.getId(), variantId, media.getMediaType(),
                media.getStorageKey(), stored.publicUrl(), media.isPrimary(), media.getSortOrder());
    }

    @Override
    @Transactional
    public void deleteMedia(Long mediaId) {
        ProductMedia media = mediaRepository.findById(mediaId)
                .orElseThrow(() -> new ResourceNotFoundException("Media", mediaId));
        mediaStorageService.delete(media.getStorageKey());
        mediaRepository.delete(media);
    }

    @Override
    @Transactional
    public Model3dSummary uploadModel3d(Long variantId, MultipartFile file) {
        ProductVariant variant = variantRepository.findByIdAndDeletedAtIsNull(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Variant", variantId));
        Product product = variant.getProduct();

        StoredMediaResult stored = mediaStorageService.store(file, MediaAssetType.MODEL_3D,
                "products/" + product.getId() + "/3d");
        Product3DModel model = new Product3DModel();
        model.setProduct(product);
        model.setVariant(variant);
        model.setStorageProvider(stored.storageProvider());
        model.setGlbKey(stored.storageKey());
        model.setGlbSizeBytes(stored.sizeBytes());
        model.setStatus("READY");
        model.setActive(true);
        model = model3DRepository.save(model);

        product.setHas3d(true);
        productRepository.save(product);

        return new Model3dSummary(model.getId(), product.getId(), variantId, model.getGlbKey(),
                stored.publicUrl(), model.getGlbSizeBytes(), model.getStatus(), model.isActive());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Model3dSummary> listModels3d() {
        return model3DRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(m -> new Model3dSummary(m.getId(), m.getProduct().getId(),
                        m.getVariant() == null ? null : m.getVariant().getId(),
                        m.getGlbKey(), mediaStorageService.publicUrl(m.getGlbKey()),
                        m.getGlbSizeBytes(), m.getStatus(), m.isActive()))
                .toList();
    }

    private void apply(Product p, ProductRequest r, String slug) {
        p.setName(r.name().trim());
        p.setSlug(slug);
        p.setShortDescription(r.shortDescription());
        p.setDescription(r.description());
        Category cat = r.categoryId() == null ? null : categoryRepository.findByIdAndDeletedAtIsNull(r.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", r.categoryId()));
        Brand brand = r.brandId() == null ? null : brandRepository.findByIdAndDeletedAtIsNull(r.brandId())
                .orElseThrow(() -> new ResourceNotFoundException("Brand", r.brandId()));
        p.setCategory(cat);
        p.setBrand(brand);
        p.setFabric(r.fabric());
        p.setCareInstructions(r.careInstructions());
        p.setBasePrice(MoneyUtil.scale(r.basePrice()));
        p.setCompareAtPrice(r.compareAtPrice() == null ? null : MoneyUtil.scale(r.compareAtPrice()));
        String nextStatus = r.status() == null ? "DRAFT" : r.status().toUpperCase(Locale.ROOT);
        if ("PUBLISHED".equals(nextStatus) && p.getPublishedAt() == null) {
            p.setPublishedAt(clock.instant());
        }
        p.setStatus(nextStatus);
        p.setFeatured(Boolean.TRUE.equals(r.featured()));
        p.setSeoTitle(r.seoTitle());
        p.setSeoDescription(r.seoDescription());
    }

    private ProductResponse toResponse(Product p, boolean includeDetails) {
        List<ProductResponse.VariantDto> variants = !includeDetails ? List.of()
                : variantRepository.findAllByProductIdAndDeletedAtIsNullOrderBySortOrderAscIdAsc(p.getId())
                        .stream().map(v -> new ProductResponse.VariantDto(
                                v.getId(), v.getColor().getId(), v.getColorName(), v.getHexCode(),
                                v.getPriceAdjustment(), v.isDefault(), v.isAvailable(),
                                variantSizeRepository.findAllByVariantIdOrderByIdAsc(v.getId()).stream()
                                        .map(vs -> new ProductResponse.SizeSkuDto(
                                                vs.getId(), vs.getSize().getId(), vs.getSize().getCode(),
                                                vs.getSku(), vs.getPriceAdjustment(), vs.isAvailable()))
                                        .toList()))
                        .toList();

        List<ProductResponse.MediaDto> media = !includeDetails ? List.of()
                : mediaRepository.findAllByProductIdOrderBySortOrderAscIdAsc(p.getId()).stream()
                        .map(m -> new ProductResponse.MediaDto(
                                m.getId(), m.getVariant() == null ? null : m.getVariant().getId(),
                                m.getMediaType(), m.getStorageKey(), mediaStorageService.publicUrl(m.getStorageKey()),
                                m.isPrimary(), m.getSortOrder()))
                        .toList();

        return new ProductResponse(
                p.getId(), p.getName(), p.getSlug(), p.getShortDescription(), p.getDescription(),
                p.getCategory() == null ? null : p.getCategory().getId(),
                p.getCategory() == null ? null : p.getCategory().getName(),
                p.getBrand() == null ? null : p.getBrand().getId(),
                p.getBrand() == null ? null : p.getBrand().getName(),
                p.getFabric(), p.getBasePrice(), p.getCompareAtPrice(), p.getStatus(),
                p.isFeatured(), p.isHas3d(), p.getSeoTitle(), p.getSeoDescription(), p.getCreatedAt(),
                variants, media);
    }

    private static String toSlug(String input) {
        return input.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }
}
