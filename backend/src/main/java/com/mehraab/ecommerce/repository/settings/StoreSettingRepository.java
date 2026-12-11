package com.mehraab.ecommerce.repository.settings;

import com.mehraab.ecommerce.entity.settings.StoreSetting;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoreSettingRepository extends JpaRepository<StoreSetting, Long> {
    List<StoreSetting> findAllByGroupNameOrderBySettingKeyAsc(String groupName);
    Optional<StoreSetting> findBySettingKey(String settingKey);
}
