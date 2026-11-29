package com.busfleetmanagement.system.controller;

import com.busfleetmanagement.system.service.BusService;
import com.busfleetmanagement.system.service.SettingsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/estimates")
@CrossOrigin(origins = "*")
public class EstimateController {
    private final BusService busService;
    private final SettingsService settingsService;

    public EstimateController(BusService busService, SettingsService settingsService) {
        this.busService = busService;
        this.settingsService = settingsService;
    }

    @GetMapping("/cost/distance/unit")
    public ResponseEntity<Map<String, String>> costPerKilometerBus() {
        String plainCost = settingsService.getSetting("COST_PER_KM_PLAIN");
        String hillCost = settingsService.getSetting("COST_PER_KM_HILL");

        return ResponseEntity.ok(
                Map.of(
                        "COST_PER_KM_PLAIN", plainCost,
                        "COST_PER_KM_HILL", hillCost
                )
        );
    }


}
