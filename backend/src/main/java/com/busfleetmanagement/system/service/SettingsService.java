package com.busfleetmanagement.system.service;

import com.busfleetmanagement.system.entity.Settings;
import com.busfleetmanagement.system.repository.SettingsRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;

@Service
public class SettingsService {
    private final SettingsRepository settingsRepository;

    public SettingsService(SettingsRepository settingsRepository) {
        this.settingsRepository = settingsRepository;
    }

    public void saveSettings(HashMap<String, String> settings) {

        settings.forEach((key, value) -> {
            Settings existingSetting = settingsRepository
                    .findById(key).orElseThrow(() -> new RuntimeException("Setting not found"));

            existingSetting.setSettingValue(value);
            settingsRepository.save(existingSetting);
        });


    }

    public HashMap<String, String> getSettings() {
        HashMap<String, String> settings = new HashMap<>();

        settingsRepository.findAll().forEach(setting ->
                settings.put(setting.getSettingKey(), setting.getSettingValue())
        );

        return settings;
    }

    public String getSetting(String key) {
        Settings setting = settingsRepository.findById(key).orElseThrow(() -> new RuntimeException("Setting not found"));
        return setting.getSettingValue();
    }

}
