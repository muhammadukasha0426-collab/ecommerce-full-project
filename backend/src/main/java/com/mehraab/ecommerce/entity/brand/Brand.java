package com.mehraab.ecommerce.entity.brand;

import com.mehraab.ecommerce.audit.SoftDeletableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "brands")
public class Brand extends SoftDeletableEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 180)
    private String slug;

    @Column(name = "logo_key", length = 500)
    private String logoKey;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;
}
