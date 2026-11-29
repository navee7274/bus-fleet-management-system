package com.busfleetmanagement.system.entity;

import jakarta.persistence.*;

import java.sql.Timestamp;

@Entity
@Table(name = "system_settings")
@Access(AccessType.FIELD)
public class Settings {

    @Id
    @Column(name = "setting_key", nullable = false, length = 100, unique = true)
    private String settingKey;

    @Column(name = "setting_value", nullable = false)
    private String settingValue;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private Timestamp updatedAt;

    public Settings() {}


    public String getSettingKey() {
        return settingKey;
    }

    public void setSettingKey(String settingKey) {
        this.settingKey = settingKey;
    }

    public String getSettingValue() {
        return settingValue;
    }

    public void setSettingValue(String settingValue) {
        this.settingValue = settingValue;
    }
}
