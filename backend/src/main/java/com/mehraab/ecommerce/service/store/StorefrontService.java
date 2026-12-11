package com.mehraab.ecommerce.service.store;

import com.mehraab.ecommerce.dto.response.common.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Pageable;

public interface StorefrontService {

    record StoreProductCardDto(Long id, String slug, String name, String categoryName,
                               BigDecimal basePrice, BigDecimal compareAtPrice, String currency,
                               boolean has3d, String primaryImageUrl, String primaryColorHex) {}

    record StoreSizeDto(Long variantSizeId, String size, String sku, BigDecimal price, int stock, boolean inStock) {}
    record StoreMediaDto(Long id, String url, String alt, boolean isPrimary) {}
    record StoreModel3dDto(Long id, String glbUrl, BigDecimal scale) {}
    record StoreVariantDto(Long id, String colorName, String hex, boolean available, BigDecimal price,
                           List<StoreMediaDto> images, StoreModel3dDto model3d, List<StoreSizeDto> sizes) {}

    record StoreProductDetailDto(Long id, String slug, String name, String description,
                                 String categoryName, String brandName, BigDecimal basePrice,
                                 BigDecimal compareAtPrice, String currency, boolean has3d,
                                 List<StoreVariantDto> variants) {}

    record CheckoutItemInput(@NotNull Long variantSizeId, @Min(1) int quantity) {}
    record CheckoutContactInput(@NotBlank @Email String email, @NotBlank String phone) {}
    record CheckoutAddressInput(@NotBlank String recipientName, @NotBlank String phone, @NotBlank String line1,
                                String line2, @NotBlank String city, @NotBlank String province, String postalCode) {}

    record CheckoutRequest(@NotEmpty @Valid List<CheckoutItemInput> items,
                           @NotNull @Valid CheckoutContactInput contact,
                           @NotNull @Valid CheckoutAddressInput shippingAddress,
                           String note) {}

    record CheckoutResponse(String orderNumber, String status, String paymentStatus,
                            BigDecimal grandTotal, String currency, String trackingToken) {}

    record CustomerOrderDto(String orderNumber, String status, String paymentStatus, String shippingStatus,
                            BigDecimal grandTotal, String currency, Instant placedAt) {}

    PageResponse<StoreProductCardDto> listPublishedProducts(String q, String categorySlug, Pageable pageable);
    StoreProductDetailDto getPublishedProduct(String slug);
    CheckoutResponse placeOrder(CheckoutRequest request, Long customerUserId, String idempotencyKey);
    List<CustomerOrderDto> listCustomerOrders(Long customerUserId);
    CustomerOrderDto trackGuestOrder(String trackingToken);
}
