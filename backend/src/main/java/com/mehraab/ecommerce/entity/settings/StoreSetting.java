package com.mehraab.ecommerce.entity.settings;

import com.mehraab.ecommerce.audit.AuditableEntity;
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
@Table(name = "store_settings")
public class StoreSetting extends AuditableEntity {

    @Column(name = "setting_key", nullable = false, unique = true, length = 100)
    private String settingKey;

    @Column(name = "setting_value", columnDefinition = "TEXT")
    private String settingValue;

    @Column(name = "value_type", nullable = false, length = 15)
    private String valueType = "STRING";

    @Column(name = "group_name", nullable = false, length = 30)
    private String groupName = "store";

    @Column(name = "is_secret", nullable = false)
    private boolean secret;
}
