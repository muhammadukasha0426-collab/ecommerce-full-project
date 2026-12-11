package com.mehraab.ecommerce.entity.product3d;

import com.mehraab.ecommerce.audit.AuditableEntity;
import com.mehraab.ecommerce.entity.product.Product;
import com.mehraab.ecommerce.entity.productvariant.ProductVariant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "product_3d_models")
public class Product3DModel extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id")
    private ProductVariant variant;

    @Column(name = "storage_provider", nullable = false, length = 10)
    private String storageProvider = "LOCAL";

    @Column(name = "glb_key", nullable = false, length = 500)
    private String glbKey;

    @Column(name = "glb_size_bytes")
    private Long glbSizeBytes;

    @Column(name = "draco_compressed", nullable = false)
    private boolean dracoCompressed;

    @Column(nullable = false, precision = 10, scale = 4)
    private BigDecimal scale = BigDecimal.ONE;

    @Column(nullable = false, length = 15)
    private String status = "READY";

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "version_no", nullable = false)
    private int versionNo = 1;
}
