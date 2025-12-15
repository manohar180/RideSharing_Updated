package com.vanukuri.demo.controller;

import com.vanukuri.demo.service.AnalyticsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/rides-per-day")
    public List<Map> getRidesPerDay() {
        return analyticsService.getRidesPerDay();
    }

    @GetMapping("/driver/{driverId}/summary")
    public Map<String, Object> getDriverSummary(@PathVariable String driverId) {
        return analyticsService.getDriverSummary(driverId);
    }

    @GetMapping("/user/{userId}/spending")
    public Map<String, Object> getUserSpending(@PathVariable String userId) {
        return analyticsService.getUserSpending(userId);
    }

    @GetMapping("/status-summary")
    public List<Map> getStatusSummary() {
        return analyticsService.getStatusSummary();
    }
}