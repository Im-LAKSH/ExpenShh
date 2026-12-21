package com.example.expenseapi.controller;

import com.example.expenseapi.dto.UserSettingsDto;
import com.example.expenseapi.service.UserSettingsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/settings")
public class UserSettingsController {

    private final UserSettingsService settingsService;

    public UserSettingsController(UserSettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @GetMapping
    public UserSettingsDto getSettings() {
        return settingsService.getMySettings();
    }

    @PutMapping
    public UserSettingsDto updateSettings(@RequestBody UserSettingsDto request) {
        return settingsService.updateMySettings(request);
    }
}
