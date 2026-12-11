package com.mehraab.ecommerce.entity.productvariant;

import com.mehraab.ecommerce.audit.BaseEntity;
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
@Table(name = "colors")
public class Color extends BaseEntity {

    @Column(nullable = false, length = 80)
    private String name;

    @Column(name = "hex_code", nullable = false, length = 7)
    private String hexCode;
}
