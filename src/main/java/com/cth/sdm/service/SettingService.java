package com.cth.sdm.service;

import com.cth.sdm.model.SystemSetting;
import com.cth.sdm.repository.SystemSettingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SettingService {

    private final SystemSettingRepository repository;

    public String getSetting(String key, String defaultValue) {
        return repository.findByConfigKey(key)
                .map(SystemSetting::getConfigValue)
                .orElse(defaultValue);
    }

    public void saveSetting(String key, String value) {
        SystemSetting setting = repository.findByConfigKey(key)
                .orElse(SystemSetting.builder().configKey(key).build());
        setting.setConfigValue(value);
        repository.save(setting);
    }

    public String getApplicationName() {
        return getSetting("app_name", "Software Development Document Environment");
    }

    public boolean isLdapEnabled() {
        return Boolean.parseBoolean(getSetting("ldap_enabled", "false"));
    }

    public boolean isMfaEnabled() {
        return Boolean.parseBoolean(getSetting("mfa_enabled", "false"));
    }

    public boolean isNotificationsEnabled() {
        return Boolean.parseBoolean(getSetting("notifications_enabled", "false"));
    }

    public String getPollingFolderPath() {
        return getSetting("polling_folder_path", "./polls");
    }

    public int getMaxFailedAttempts() {
        return Integer.parseInt(getSetting("max_failed_attempts", "3"));
    }

    public int getPasswordExpirationDays() {
        return Integer.parseInt(getSetting("password_expiration_days", "90"));
    }
}
