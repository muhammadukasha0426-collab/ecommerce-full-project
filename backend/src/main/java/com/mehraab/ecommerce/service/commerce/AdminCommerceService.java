package com.mehraab.ecommerce.service.commerce;

import com.mehraab.ecommerce.dto.request.brand.BrandRequest;
import com.mehraab.ecommerce.dto.response.brand.BrandResponse;
import com.mehraab.ecommerce.dto.response.common.PageResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Pageable;

public interface AdminCommerceService {

    // Brands
    List<BrandResponse> listBrands();
    BrandResponse createBrand(BrandRequest request);
    void deleteBrand(Long id);

    // Attributes
    record ColorDto(Long id, String name, String hexCode) {}
    record SizeDto(Long id, String code, String label, int sortOrder) {}
    List<ColorDto> listColors();
    ColorDto createColor(String name, String hexCode);
    List<SizeDto> listSizes();

    // Warehouses
    record WarehouseDto(Long id, String code, String name, String city, String province, boolean isDefault, boolean active) {}
    List<WarehouseDto> listWarehouses();
    WarehouseDto createWarehouse(String code, String name, String city, String province, Integer priority);

    // Inventory
    record InventoryDto(Long id, String warehouseCode, Long variantSizeId, String sku, String productName,
                        int quantityOnHand, int quantityReserved, int available, int lowStockThreshold) {}
    record MovementDto(Long id, Long inventoryItemId, String movementType, int quantityDelta,
                       int balanceAfter, String reason, Instant createdAt) {}
    PageResponse<InventoryDto> listInventory(Pageable pageable);
    List<InventoryDto> listLowStock();
    List<MovementDto> recentMovements();
    InventoryDto adjustStock(Long id, int delta, String reason, Long actorUserId);

    // Orders
    record OrderSummaryDto(Long id, String orderNumber, String contactEmail, String contactPhone,
                           String status, String paymentStatus, String shippingStatus,
                           BigDecimal grandTotal, String currency, Instant placedAt) {}
    record OrderItemDto(Long id, String productName, String variantColorName, String colorHex,
                        String sizeLabel, String sku, BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {}
    record OrderDetailDto(Long id, String orderNumber, String contactEmail, String contactPhone,
                          String status, String paymentStatus, String shippingStatus,
                          BigDecimal subtotal, BigDecimal discountTotal, BigDecimal shippingTotal,
                          BigDecimal grandTotal, String currency, String shippingAddressJson,
                          String customerNote, Instant placedAt, List<OrderItemDto> items) {}
    PageResponse<OrderSummaryDto> listOrders(String status, Pageable pageable);
    OrderDetailDto getOrder(Long id);
    OrderSummaryDto updateOrderStatus(Long id, String status);

    // Coupons
    record CouponDto(Long id, String code, String discountType, BigDecimal value,
                     BigDecimal minOrderTotal, Integer usageLimit, Instant endsAt, boolean active) {}
    List<CouponDto> listCoupons();
    CouponDto createCoupon(String code, String discountType, BigDecimal value, BigDecimal minOrderTotal,
                           BigDecimal maxDiscount, Integer usageLimit, Instant startsAt, Instant endsAt, Boolean active);
    void deleteCoupon(Long id);

    // Settings
    record SettingDto(String key, String value, String valueType, String groupName) {}
    List<SettingDto> getSettings(String group);
    List<SettingDto> updateSettings(String group, Map<String, String> values);

    // Analytics
    record DashboardSummaryDto(BigDecimal totalRevenue, long totalOrders, long pendingOrders,
                               long totalCustomers, long totalProducts, long lowStockCount) {}
    DashboardSummaryDto getDashboardSummary();
}
