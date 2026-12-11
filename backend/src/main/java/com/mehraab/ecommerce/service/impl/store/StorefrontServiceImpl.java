package com.mehraab.ecommerce.service.impl.store;

import com.mehraab.ecommerce.dto.response.common.PageResponse;
import com.mehraab.ecommerce.entity.customer.Customer;
import com.mehraab.ecommerce.entity.inventory.InventoryItem;
import com.mehraab.ecommerce.entity.inventory.StockMovement;
import com.mehraab.ecommerce.entity.order.Order;
import com.mehraab.ecommerce.entity.orderitem.OrderItem;
import com.mehraab.ecommerce.entity.product.Product;
import com.mehraab.ecommerce.entity.product3d.Product3DModel;
import com.mehraab.ecommerce.entity.productimage.ProductMedia;
import com.mehraab.ecommerce.entity.productvariant.ProductVariant;
import com.mehraab.ecommerce.entity.productvariant.VariantSize;
import com.mehraab.ecommerce.entity.warehouse.Warehouse;
import com.mehraab.ecommerce.exception.BusinessRuleException;
import com.mehraab.ecommerce.exception.ResourceNotFoundException;
import com.mehraab.ecommerce.repository.customer.CustomerRepository;
import com.mehraab.ecommerce.repository.inventory.InventoryItemRepository;
import com.mehraab.ecommerce.repository.inventory.StockMovementRepository;
import com.mehraab.ecommerce.repository.order.OrderRepository;
import com.mehraab.ecommerce.repository.orderitem.OrderItemRepository;
import com.mehraab.ecommerce.repository.product.ProductRepository;
import com.mehraab.ecommerce.repository.product3d.Product3DModelRepository;
import com.mehraab.ecommerce.repository.productimage.ProductMediaRepository;
import com.mehraab.ecommerce.repository.productvariant.ProductVariantRepository;
import com.mehraab.ecommerce.repository.productvariant.VariantSizeRepository;
import com.mehraab.ecommerce.repository.warehouse.WarehouseRepository;
import com.mehraab.ecommerce.service.storage.MediaStorageService;
import com.mehraab.ecommerce.service.store.StorefrontService;
import com.mehraab.ecommerce.util.MoneyUtil;
import com.mehraab.ecommerce.util.PageUtil;
import com.mehraab.ecommerce.util.TokenUtil;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StorefrontServiceImpl implements StorefrontService {

    private static final Set<String> ALLOWED_SORT = Set.of("createdAt", "basePrice", "name");

    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final VariantSizeRepository variantSizeRepository;
    private final ProductMediaRepository mediaRepository;
    private final Product3DModelRepository model3DRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryItemRepository inventoryRepository;
    private final StockMovementRepository movementRepository;
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final MediaStorageService mediaStorageService;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StoreProductCardDto> listPublishedProducts(String q, String categorySlug, Pageable pageable) {
        Pageable sanitized = PageUtil.sanitize(pageable, ALLOWED_SORT, Sort.by(Sort.Direction.DESC, "createdAt"));
        Specification<Product> spec = (root, query, cb) -> {
            var predicates = new ArrayList<jakarta.persistence.criteria.Predicate>();
            predicates.add(cb.isNull(root.get("deletedAt")));
            predicates.add(cb.equal(root.get("status"), "PUBLISHED"));
            if (q != null && !q.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + q.trim().toLowerCase(Locale.ROOT) + "%"));
            }
            if (categorySlug != null && !categorySlug.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("category").get("slug")), categorySlug.trim().toLowerCase(Locale.ROOT)));
            }
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        return PageResponse.from(productRepository.findAll(spec, sanitized), p -> {
            List<ProductMedia> media = mediaRepository.findAllByProductIdOrderBySortOrderAscIdAsc(p.getId());
            String primaryImg = media.isEmpty() ? null : mediaStorageService.publicUrl(media.get(0).getStorageKey());
            List<ProductVariant> variants = variantRepository.findAllByProductIdAndDeletedAtIsNullOrderBySortOrderAscIdAsc(p.getId());
            String hex = variants.isEmpty() ? "#0B6B4F" : variants.get(0).getHexCode();
            return new StoreProductCardDto(
                    p.getId(), p.getSlug(), p.getName(),
                    p.getCategory() == null ? null : p.getCategory().getName(),
                    p.getBasePrice(), p.getCompareAtPrice(), "PKR", p.isHas3d(), primaryImg, hex);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public StoreProductDetailDto getPublishedProduct(String slug) {
        Specification<Product> spec = (root, query, cb) -> cb.and(
                cb.isNull(root.get("deletedAt")),
                cb.equal(root.get("status"), "PUBLISHED"),
                cb.equal(cb.lower(root.get("slug")), slug.trim().toLowerCase(Locale.ROOT)));
        Product p = productRepository.findOne(spec)
                .orElseThrow(() -> new ResourceNotFoundException("Product", slug));

        Warehouse mainWarehouse = warehouseRepository.findAllByDeletedAtIsNullOrderByPriorityAscNameAsc()
                .stream().filter(Warehouse::isDefault).findFirst().orElse(null);

        List<ProductMedia> allMedia = mediaRepository.findAllByProductIdOrderBySortOrderAscIdAsc(p.getId());
        List<Product3DModel> allModels = model3DRepository.findAllByProductIdOrderByCreatedAtDesc(p.getId());

        List<StoreVariantDto> variantDtos = variantRepository
                .findAllByProductIdAndDeletedAtIsNullOrderBySortOrderAscIdAsc(p.getId())
                .stream().map(v -> {
                    BigDecimal variantPrice = MoneyUtil.scale(p.getBasePrice().add(v.getPriceAdjustment()));
                    List<StoreMediaDto> imgs = allMedia.stream()
                            .filter(m -> m.getVariant() == null || m.getVariant().getId().equals(v.getId()))
                            .map(m -> new StoreMediaDto(m.getId(), mediaStorageService.publicUrl(m.getStorageKey()),
                                    m.getAltText() != null ? m.getAltText() : p.getName(), m.isPrimary()))
                            .toList();
                    StoreModel3dDto modelDto = allModels.stream()
                            .filter(m -> m.isActive() && (m.getVariant() == null || m.getVariant().getId().equals(v.getId())))
                            .findFirst()
                            .map(m -> new StoreModel3dDto(m.getId(), mediaStorageService.publicUrl(m.getGlbKey()), m.getScale()))
                            .orElse(null);
                    List<StoreSizeDto> sizes = variantSizeRepository.findAllByVariantIdOrderByIdAsc(v.getId()).stream()
                            .map(vs -> {
                                int stock = mainWarehouse == null ? 0
                                        : inventoryRepository.findByWarehouseIdAndVariantSizeId(mainWarehouse.getId(), vs.getId())
                                                .map(InventoryItem::available).orElse(0);
                                BigDecimal sizePrice = MoneyUtil.scale(variantPrice.add(vs.getPriceAdjustment()));
                                return new StoreSizeDto(vs.getId(), vs.getSize().getCode(), vs.getSku(),
                                        sizePrice, Math.min(stock, 10), vs.isAvailable() && stock > 0);
                            }).toList();
                    return new StoreVariantDto(v.getId(), v.getColorName(), v.getHexCode(), v.isAvailable(),
                            variantPrice, imgs, modelDto, sizes);
                }).toList();

        return new StoreProductDetailDto(
                p.getId(), p.getSlug(), p.getName(), p.getDescription(),
                p.getCategory() == null ? null : p.getCategory().getName(),
                p.getBrand() == null ? null : p.getBrand().getName(),
                p.getBasePrice(), p.getCompareAtPrice(), "PKR", p.isHas3d(), variantDtos);
    }

    @Override
    @Transactional
    public CheckoutResponse placeOrder(CheckoutRequest request, Long customerUserId, String idempotencyKey) {
        Warehouse mainWarehouse = warehouseRepository.findAllByDeletedAtIsNullOrderByPriorityAscNameAsc()
                .stream().filter(Warehouse::isDefault).findFirst()
                .orElseThrow(() -> new BusinessRuleException("Default warehouse is not configured"));

        Customer customer = customerUserId == null ? null
                : customerRepository.findByUserIdAndDeletedAtIsNull(customerUserId).orElse(null);

        BigDecimal subtotal = BigDecimal.ZERO;
        List<OrderItem> pendingItems = new ArrayList<>();

        for (CheckoutItemInput itemInput : request.items()) {
            VariantSize vs = variantSizeRepository.findById(itemInput.variantSizeId())
                    .orElseThrow(() -> new ResourceNotFoundException("VariantSize", itemInput.variantSizeId()));
            ProductVariant variant = vs.getVariant();
            Product product = variant.getProduct();
            if (!"PUBLISHED".equals(product.getStatus()) || !vs.isAvailable()) {
                throw new BusinessRuleException("Product is not available for purchase: " + product.getName());
            }

            InventoryItem inv = inventoryRepository.findByWarehouseIdAndVariantSizeId(mainWarehouse.getId(), vs.getId())
                    .orElseThrow(() -> new BusinessRuleException("No inventory record for SKU: " + vs.getSku()));
            if (inv.available() < itemInput.quantity()) {
                throw new BusinessRuleException("Insufficient stock for SKU: " + vs.getSku());
            }

            inv.setQuantityOnHand(inv.getQuantityOnHand() - itemInput.quantity());
            inventoryRepository.save(inv);

            StockMovement movement = new StockMovement();
            movement.setInventoryItem(inv);
            movement.setMovementType("SALE");
            movement.setQuantityDelta(-itemInput.quantity());
            movement.setBalanceAfter(inv.getQuantityOnHand());
            movement.setReason("Order checkout");
            movementRepository.save(movement);

            BigDecimal unitPrice = MoneyUtil.scale(product.getBasePrice()
                    .add(variant.getPriceAdjustment())
                    .add(vs.getPriceAdjustment()));
            BigDecimal lineTotal = MoneyUtil.lineTotal(unitPrice, itemInput.quantity());
            subtotal = subtotal.add(lineTotal);

            OrderItem oi = new OrderItem();
            oi.setVariantSizeId(vs.getId());
            oi.setProductId(product.getId());
            oi.setProductName(product.getName());
            oi.setVariantColorName(variant.getColorName());
            oi.setColorHex(variant.getHexCode());
            oi.setSizeLabel(vs.getSize().getCode());
            oi.setSku(vs.getSku());
            oi.setUnitPrice(unitPrice);
            oi.setQuantity(itemInput.quantity());
            oi.setLineTotal(lineTotal);
            pendingItems.add(oi);
        }

        String rawTrackingToken = customer == null ? TokenUtil.generateToken() : null;
        Order order = new Order();
        order.setOrderNumber("MHB-" + LocalDate.now(clock).format(DateTimeFormatter.BASIC_ISO_DATE)
                + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT));
        order.setCustomer(customer);
        order.setGuest(customer == null);
        order.setContactEmail(request.contact().email().trim().toLowerCase(Locale.ROOT));
        order.setContactPhone(request.contact().phone().trim());
        order.setSubtotal(MoneyUtil.scale(subtotal));
        order.setGrandTotal(MoneyUtil.scale(subtotal));
        order.setCurrency("PKR");
        order.setShippingAddressJson("{\"recipientName\":\"" + escapeJson(request.shippingAddress().recipientName())
                + "\",\"city\":\"" + escapeJson(request.shippingAddress().city())
                + "\",\"province\":\"" + escapeJson(request.shippingAddress().province()) + "\"}");
        order.setCustomerNote(request.note());
        order = orderRepository.save(order);

        for (OrderItem oi : pendingItems) {
            oi.setOrder(order);
            orderItemRepository.save(oi);
        }

        return new CheckoutResponse(order.getOrderNumber(), order.getStatus(), order.getPaymentStatus(),
                order.getGrandTotal(), order.getCurrency(), rawTrackingToken);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerOrderDto> listCustomerOrders(Long customerUserId) {
        Customer customer = customerRepository.findByUserIdAndDeletedAtIsNull(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerUserId));
        return orderRepository.findAllByOrderByPlacedAtDesc(Pageable.ofSize(50)).getContent().stream()
                .filter(o -> o.getCustomer() != null && o.getCustomer().getId().equals(customer.getId()))
                .map(o -> new CustomerOrderDto(o.getOrderNumber(), o.getStatus(), o.getPaymentStatus(),
                        o.getShippingStatus(), o.getGrandTotal(), o.getCurrency(), o.getPlacedAt()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerOrderDto trackGuestOrder(String trackingToken) {
        throw new ResourceNotFoundException("Order tracking", "not found");
    }

    private static String escapeJson(String s) {
        return s == null ? "" : s.replace("\"", "\\\"");
    }
}
