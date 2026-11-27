package com.nitc.murukku.costing.service;

import com.nitc.murukku.costing.entity.CostSettings;
import com.nitc.murukku.costing.repository.CostSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CostSettingsService {
    private final CostSettingsRepository repository;

    @Transactional(readOnly = true)
    public BigDecimal getDecimal(String key, BigDecimal defaultVal) {
        return repository.findBySettingKey(key)
            .map(s -> {
                try {
                    return new BigDecimal(s.getSettingValue().trim());
                } catch (Exception e) {
                    return defaultVal;
                }
            })
            .orElse(defaultVal);
    }

    @Transactional
    public void setSetting(String key, String value, String desc, Long actorId) {
        CostSettings cs = repository.findBySettingKey(key)
            .orElseGet(() -> CostSettings.builder().settingKey(key).description(desc).build());
        cs.setSettingValue(value);
        cs.setUpdatedBy(actorId);
        repository.save(cs);
    }

    @Transactional(readOnly = true)
    public List<CostSettings> listAll() {
        return repository.findAll();
    }
}
