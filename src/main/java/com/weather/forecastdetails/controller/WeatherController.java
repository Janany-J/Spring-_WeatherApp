package com.weather.forecastdetails.controller;
import com.weather.forecastdetails.dto.*;
import com.weather.forecastdetails.service.WeatherService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/weather")
@CrossOrigin
public class WeatherController {

    private final WeatherService service;

    public WeatherController(WeatherService service) {
        this.service = service;
    }

    @GetMapping("/date/{date}")
    public List<WeatherResponseDto> getByDate(
            @PathVariable
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,

            @RequestParam(required = false, defaultValue = "")
            String sortField,

            @RequestParam(required = false, defaultValue = "asc")
            String sortDir) {

        return service.getByDate(date, sortField, sortDir);
    }

    @GetMapping("/month/{year}/{month}")
    public List<WeatherResponseDto> getByMonth(
            @PathVariable int year,
            @PathVariable int month,

            @RequestParam(required = false, defaultValue = "")
            String sortField,

            @RequestParam(required = false, defaultValue = "asc")
            String sortDir) {

        return service.getByMonth(year, month, sortField, sortDir);
    }
    @GetMapping("/stats/{year}")
    public Map<String, TemperatureStatsDto> getYearStats(
            @PathVariable int year) {

        return service.getYearStats(year);
    }
}