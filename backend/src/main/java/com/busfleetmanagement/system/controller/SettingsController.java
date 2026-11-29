package com.busfleetmanagement.system.controller;

import com.busfleetmanagement.system.dto.SettingDTO;
import com.busfleetmanagement.system.entity.Settings;
import com.busfleetmanagement.system.exception.BadRequestException;
import com.busfleetmanagement.system.service.AuthService;
import com.busfleetmanagement.system.service.SettingsService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/settings")
@CrossOrigin(origins = "*")
public class SettingsController {
    private final SettingsService settingsService;
    private final AuthService authService;

    public SettingsController(SettingsService settingsService, AuthService authService) {
        this.settingsService = settingsService;
        this.authService = authService;
    }

    private SettingDTO toDTO(String key, String value) {
        SettingDTO dto = new SettingDTO();

        dto.setSettingKey(key);
        dto.setSettingValue(value);

        return dto;
    }

    @GetMapping
    public ResponseEntity<HashMap<String, String>> getSettings() {
        return ResponseEntity.ok(settingsService.getSettings());
    }

    @PutMapping
    public ResponseEntity<Void> updateSettings(
            @RequestBody HashMap<String, String> settings) {

        boolean passwordChangeRequested =
                settings.get("CURRENT_PASSWORD") != ""
                && settings.get("NEW_PASSWORD") != ""
                && settings.get("CONFIRM_PASSWORD") != ""
                && settings.get("USER_ID") != "";

        if(passwordChangeRequested) {
            if(settings.get("CONFIRM_PASSWORD").equals(settings.get("NEW_PASSWORD"))) {
                authService.changePassword(settings.get("USER_ID"), settings.get("CURRENT_PASSWORD"), settings.get("NEW_PASSWORD"));
            } else {
                throw new BadRequestException("Wrong Confirm Password");
            }
        }

        settings.remove("CURRENT_PASSWORD");
        settings.remove("NEW_PASSWORD");
        settings.remove("CONFIRM_PASSWORD");
        settings.remove("USER_ID");

        settingsService.saveSettings(settings);

        return ResponseEntity.ok().build();
    }
}
