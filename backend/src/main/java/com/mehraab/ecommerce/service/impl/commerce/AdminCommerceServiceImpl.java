package com.mehraab.ecommerce.service.impl.commerce;

import com.mehraab.ecommerce.dto.request.brand.BrandRequest;
import com.mehraab.ecommerce.dto.response.brand.BrandResponse;
import com.mehraab.ecommerce.dto.response.common.PageResponse;
import com.mehraab.ecommerce.entity.brand.Brand;
import com.mehraab.ecommerce.entity.coupon.Coupon;
import com.mehraab.ecommerce.entity.inventory.InventoryItem;
import com.mehraab.ecommerce.entity.inventory.StockMovement;
import com.mehraab.ecommerce.entity.order.Order;
import com.mehraab.ecommerce.entity.productvariant.Color;
import com.mehraab.ecommerce.entity.settings.StoreSetting;
import com.mehraab.ecommerce.entity.warehouse.Warehouse;
import com.mehraab.ecommerce.exception.BusinessRuleException;
import com.mehraab.ecommerce.exception.ConflictException;
import com.mehraab.ecommerce.exception.ResourceNotFoundException;
import com.mehraab.ecommerce.repository.brand.BrandRepository;
import com.mehraab.ecommerce.repository.coupon.CouponRepository;
import com.mehraab.ecommerce.repository.customer.CustomerRepository;
import com.mehraab.ecommerce.repository.inventory.InventoryItemRepository;
import com.mehraab.ecommerce.repository.inventory.StockMovementRepository;
import com.mehraab.ecommerce.repository.order.OrderRepository;
import com.mehraab.ecommerce.repository.orderitem.OrderItemRepository;
import com.mehraab.ecommerce.repository.product.ProductRepository;
import com.mehraab.ecommerce.repository.productvariant.ColorRepository;
import com.mehraab.ecommerce.repository.productvariant.SizeRepository;
import com.mehraab.ecommerce.repository.settings.StoreSettingRepository;
import com.mehraab.ecommerce.repository.warehouse.WarehouseRepository;
import com.mehraab.ecommerce.service.commerce.AdminCommerceService;
import com.mehraab.ecommerce.util.MoneyUtil;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminCommerceServiceImpl implements AdminCommerceService {

    private static final Set<String> VALID_ORDER_STATUSES = Set.of(
            "PENDING", "CONFIRMED", "PROCESSING", "SHIPPED", "DELIVERED",
            "COMPLETED", "CANCELLED", "RETURN_REQUESTED", "RETURNED", "REFUNDED");

    private final BrandRepository brandRepository;
    private final ColorRepository colorRepository;
    private final SizeRepository sizeRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryItemRepository inventoryRepository;
    private final StockMovementRepository movementRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CouponRepository couponRepository;
    private final StoreSettingRepository settingRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public List<BrandResponse> listBrands() {
        return brandRepository.findAllByDeletedAtIsNullOrderByNameAsc().stream()
                .map(b -> new BrandResponse(b.getId(), b.getName(), b.getSlug(), b.isActive())).toList();
    }

    @Override
    @Transactional
    public BrandResponse createBrand(BrandRequest request) {
        String slug = toSlug(request.slug() != null && !request.slug().isBlank() ? request.slug() : request.name());
        if (brandRepository.existsBySlugIgnoreCaseAndDeletedAtIsNull(slug)) {
            throw new ConflictException("Brand slug already exists: " + slug);
        }
        Brand b = new Brand();
        b.setName(request.name().trim());
        b.setSlug(slug);
        b.setActive(request.active() == null || request.active());
        b = brandRepository.save(b);
        return new BrandResponse(b.getId(), b.getName(), b.getSlug(), b.isActive());
    }

    @Override
    @Transactional
    public void deleteBrand(Long id) {
        Brand b = brandRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand", id));
        b.markDeleted(clock.instant());
        brandRepository.save(b);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ColorDto> listColors() {
        return colorRepository.findAllByOrderByNameAsc().stream()
                .map(c -> new ColorDto(c.getId(), c.getName(), c.getHexCode())).toList();
    }

    @Override
    @Transactional
    public ColorDto createColor(String name, String hexCode) {
        if (colorRepository.findByNameIgnoreCaseAndHexCodeIgnoreCase(name.trim(), hexCode).isPresent()) {
            throw new ConflictException("Color already exists");
        }
        Color c = new Color();
        c.setName(name.trim());
        c.setHexCode(hexCode.toUpperCase(Locale.ROOT));
        c = colorRepository.save(c);
        return new ColorDto(c.getId(), c.getName(), c.getHexCode());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SizeDto> listSizes() {
        return sizeRepository.findAllByOrderBySortOrderAsc().stream()
                .map(s -> new SizeDto(s.getId(), s.getCode(), s.getLabel(), s.getSortOrder())).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<WarehouseDto> listWarehouses() {
        return warehouseRepository.findAllByDeletedAtIsNullOrderByPriorityAscNameAsc().stream()
                .map(w -> new WarehouseDto(w.getId(), w.getCode(), w.getName(), w.getCity(), w.getProvince(), w.isDefault(), w.isActive()))
                .toList();
    }

    @Override
    @Transactional
    public WarehouseDto createWarehouse(String code, String name, String city, String province, Integer priority) {
        String normalized = code.trim().toUpperCase(Locale.ROOT);
        if (warehouseRepository.existsByCodeIgnoreCase(normalized)) {
            throw new ConflictException("Warehouse code already exists: " + normalized);
        }
        Warehouse w = new Warehouse();
        w.setCode(normalized);
        w.setName(name.trim());
        w.setCity(city);
        w.setProvince(province);
        w.setPriority(priority == null ? 0 : priority);
        w = warehouseRepository.save(w);
        return new WarehouseDto(w.getId(), w.getCode(), w.getName(), w.getCity(), w.getProvince(), w.isDefault(), w.isActive());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<InventoryDto> listInventory(Pageable pageable) {
        return PageResponse.from(inventoryRepository.findAll(pageable), this::toInventoryDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryDto> listLowStock() {
        return inventoryRepository.findLowStockItems().stream().map(this::toInventoryDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovementDto> recentMovements() {
        return movementRepository.findTop50ByOrderByCreatedAtDesc().stream()
                .map(m -> new MovementDto(m.getId(), m.getInventoryItem().getId(), m.getMovementType(),
                        m.getQuantityDelta(), m.getBalanceAfter(), m.getReason(), m.getCreatedAt()))
                .toList();
    }

    @Override
    @Transactional
    public InventoryDto adjustStock(Long id, int delta, String reason, Long actorUserId) {
        InventoryItem item = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("InventoryItem", id));
        int nextOnHand = item.getQuantityOnHand() + delta;
        if (nextOnHand < item.getQuantityReserved()) {
            throw new BusinessRuleException("Stock on hand cannot drop below reserved quantity (" + item.getQuantityReserved() + ")");
        }
        if (nextOnHand < 0) {
            throw new BusinessRuleException("Stock on hand cannot be negative");
        }
        item.setQuantityOnHand(nextOnHand);
        item = inventoryRepository.save(item);

        StockMovement movement = new StockMovement();
        movement.setInventoryItem(item);
        movement.setMovementType("ADJUSTMENT");
        movement.setQuantityDelta(delta);
        movement.setBalanceAfter(nextOnHand);
        movement.setReason(reason);
        movement.setCreatedBy(actorUserId);
        movementRepository.save(movement);
        return toInventoryDto(item);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderSummaryDto> listOrders(String status, Pageable pageable) {
        Page<Order> page = (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status))
                ? orderRepository.findAllByStatusOrderByPlacedAtDesc(status.toUpperCase(Locale.ROOT), pageable)
                : orderRepository.findAllByOrderByPlacedAtDesc(pageable);
        return PageResponse.from(page, this::toOrderSummary);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDetailDto getOrder(Long id) {
        Order o = orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order", id));
        List<OrderItemDto> items = orderItemRepository.findAllByOrderId(id).stream()
                .map(i -> new OrderItemDto(i.getId(), i.getProductName(), i.getVariantColorName(), i.getColorHex(),
                        i.getSizeLabel(), i.getSku(), i.getUnitPrice(), i.getQuantity(), i.getLineTotal()))
                .toList();
        return new OrderDetailDto(
                o.getId(), o.getOrderNumber(), o.getContactEmail(), o.getContactPhone(),
                o.getStatus(), o.getPaymentStatus(), o.getShippingStatus(),
                o.getSubtotal(), o.getDiscountTotal(), o.getShippingTotal(), o.getGrandTotal(),
                o.getCurrency(), o.getShippingAddressJson(), o.getCustomerNote(), o.getPlacedAt(), items);
    }

    @Override
    @Transactional
    public OrderSummaryDto updateOrderStatus(Long id, String status) {
        Order o = orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order", id));
        String next = status.trim().toUpperCase(Locale.ROOT);
        if (!VALID_ORDER_STATUSES.contains(next)) {
            throw new BusinessRuleException("Invalid order status: " + next);
        }
        o.setStatus(next);
        if ("DELIVERED".equals(next)) {
            o.setDeliveredAt(clock.instant());
        } else if ("CANCELLED".equals(next)) {
            o.setCancelledAt(clock.instant());
        }
        return toOrderSummary(orderRepository.save(o));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CouponDto> listCoupons() {
        return couponRepository.findAllByDeletedAtIsNullOrderByCreatedAtDesc().stream()
                .map(c -> new CouponDto(c.getId(), c.getCode(), c.getDiscountType(), c.getValue(),
                        c.getMinOrderTotal(), c.getUsageLimit(), c.getEndsAt(), c.isActive()))
                .toList();
    }

    @Override
    @Transactional
    public CouponDto createCoupon(String code, String discountType, BigDecimal value, BigDecimal minOrderTotal,
                                  BigDecimal maxDiscount, Integer usageLimit, Instant startsAt, Instant endsAt, Boolean active) {
        String normalized = code.trim().toUpperCase(Locale.ROOT);
        if (couponRepository.existsByCodeIgnoreCaseAndDeletedAtIsNull(normalized)) {
            throw new ConflictException("Coupon code already exists: " + normalized);
        }
        Coupon c = new Coupon();
        c.setCode(normalized);
        c.setDiscountType(discountType.trim().toUpperCase(Locale.ROOT));
        c.setValue(MoneyUtil.scale(value));
        c.setMinOrderTotal(minOrderTotal == null ? null : MoneyUtil.scale(minOrderTotal));
        c.setMaxDiscount(maxDiscount == null ? null : MoneyUtil.scale(maxDiscount));
        c.setUsageLimit(usageLimit);
        c.setStartsAt(startsAt);
        c.setEndsAt(endsAt);
        c.setActive(active == null || active);
        c = couponRepository.save(c);
        return new CouponDto(c.getId(), c.getCode(), c.getDiscountType(), c.getValue(),
                c.getMinOrderTotal(), c.getUsageLimit(), c.getEndsAt(), c.isActive());
    }

    @Override
    @Transactional
    public void deleteCoupon(Long id) {
        Coupon c = couponRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon", id));
        c.markDeleted(clock.instant());
        couponRepository.save(c);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SettingDto> getSettings(String group) {
        return settingRepository.findAllByGroupNameOrderBySettingKeyAsc(group).stream()
                .map(s -> new SettingDto(s.getSettingKey(), s.isSecret() ? "******" : s.getSettingValue(),
                        s.getValueType(), s.getGroupName()))
                .toList();
    }

    @Override
    @Transactional
    public List<SettingDto> updateSettings(String group, Map<String, String> values) {
        values.forEach((key, val) -> {
            StoreSetting setting = settingRepository.findBySettingKey(key).orElseGet(() -> {
                StoreSetting s = new StoreSetting();
                s.setSettingKey(key);
                s.setGroupName(group);
                return s;
            });
            setting.setSettingValue(val);
            settingRepository.save(setting);
        });
        return getSettings(group);
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryDto getDashboardSummary() {
        return new DashboardSummaryDto(
                orderRepository.sumTotalRevenue(),
                orderRepository.count(),
                orderRepository.countByStatus("PENDING"),
                customerRepository.count(),
                productRepository.count(),
                inventoryRepository.findLowStockItems().size());
    }

    private InventoryDto toInventoryDto(InventoryItem i) {
        return new InventoryDto(
                i.getId(), i.getWarehouse().getCode(), i.getVariantSize().getId(),
                i.getVariantSize().getSku(), i.getVariantSize().getVariant().getProduct().getName(),
                i.getQuantityOnHand(), i.getQuantityReserved(), i.available(), i.getLowStockThreshold());
    }

    private OrderSummaryDto toOrderSummary(Order o) {
        return new OrderSummaryDto(o.getId(), o.getOrderNumber(), o.getContactEmail(), o.getContactPhone(),
                o.getStatus(), o.getPaymentStatus(), o.getShippingStatus(), o.getGrandTotal(), o.getCurrency(), o.getPlacedAt());
    }

    private static String toSlug(String input) {
        return input.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }
}
