package com.example.converterplatform.temperature.controller;

import com.example.converterplatform.temperature.dto.TemperatureRequest;
import com.example.converterplatform.temperature.model.TemperatureLog;
import com.example.converterplatform.temperature.service.TemperatureService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/temperatures")
public class TemperatureController {

    private final TemperatureService temperatureService;

    public TemperatureController(TemperatureService temperatureService) {
        this.temperatureService = temperatureService;
    }

    @PostMapping("/convert")
    public TemperatureLog convert(@RequestParam double value,
                                  @RequestParam String unit) {
        TemperatureRequest request = new TemperatureRequest(value, unit);
        return temperatureService.convertAndSave(request.getValue(), request.getUnit());
    }

    @GetMapping("/history")
    public List<TemperatureLog> history() {
        return temperatureService.getAllLogs();
    }

    @GetMapping("/history/filter")
    public List<TemperatureLog> historyByUnit(@RequestParam String unit) {
        return temperatureService.getLogsByUnit(unit);
    }

    @GetMapping(value = "/safety-check", produces = MediaType.TEXT_PLAIN_VALUE)
    public String safetyCheck(@RequestParam double value,
                              @RequestParam String unit) {
        return temperatureService.getSafetyWarning(value, unit);
    }
}
