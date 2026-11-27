package com.nitc.murukku.costing.repository;

import com.nitc.murukku.costing.entity.CostSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CostSettingsRepository extends JpaRepository<CostSettings, Long> {
    Optional<CostSettings> findBySettingKey(String settingKey);
}
