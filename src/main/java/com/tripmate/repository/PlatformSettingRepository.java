package com.tripmate.repository;

import com.tripmate.entity.PlatformSetting;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlatformSettingRepository extends JpaRepository<PlatformSetting, Long> {
    Optional<PlatformSetting> findBySettingKeyIgnoreCase(String settingKey);
}
