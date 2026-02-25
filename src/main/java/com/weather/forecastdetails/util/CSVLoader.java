package com.weather.forecastdetails.util;

import com.weather.forecastdetails.model.WeatherRecord;
import com.weather.forecastdetails.repository.WeatherRepository;

import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.*;

@Component
public class CSVLoader {

    private static final Logger log = LoggerFactory.getLogger(CSVLoader.class);

    private final WeatherRepository repository;

    public CSVLoader(WeatherRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void loadCsvIfEmpty() {

        long count = repository.count();

        if (count > 0) {
            log.info("Weather collection already contains {} records. Skipping CSV load.", count);
            return;
        }

        log.info("Weather collection empty. Starting CSV import...");

        InputStream is = getClass().getResourceAsStream("/weather.csv");

        if (is == null) {
            log.error("weather.csv NOT found in src/main/resources");
            return;
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {

            String headerLine = br.readLine();

            if (headerLine == null) {
                log.error("CSV file is empty.");
                return;
            }

            String[] headers = headerLine.split(",", -1);
            Map<String, Integer> columnMap = buildColumnMap(headers);

            validateRequiredColumns(columnMap);

            List<WeatherRecord> records = new ArrayList<>();

            String line;
            int lineNumber = 1;

            while ((line = br.readLine()) != null) {
                lineNumber++;

                // Safer split (keeps empty values)
                String[] data = line.split(",", -1);

                try {
                    LocalDateTime dateTime = parseDateTime(data, columnMap);
                    String condition = getValue(data, columnMap, "condition");

                    double temperature = parseDouble(data, columnMap, "temperature");
                    double humidity = parseDouble(data, columnMap, "humidity");
                    double pressure = parseDouble(data, columnMap, "pressure");

                    WeatherRecord record = new WeatherRecord(
                            dateTime,
                            condition,
                            temperature,
                            humidity,
                            pressure
                    );

                    records.add(record);

                } catch (Exception ex) {
                    log.warn("Skipping malformed row at line {} → {}", lineNumber, ex.getMessage());
                }
            }

            repository.saveAll(records);

            log.info("CSV import completed. {} records inserted into MongoDB.", records.size());

        } catch (Exception e) {
            log.error("CSV loading failed.", e);
        }
    }

    // ----------------------------------------------------
    // Helper Methods (Industry Style)
    // ----------------------------------------------------

    private Map<String, Integer> buildColumnMap(String[] headers) {

        Map<String, Integer> map = new HashMap<>();

        for (int i = 0; i < headers.length; i++) {
            map.put(headers[i].trim().toLowerCase(), i);
        }

        return map;
    }

    private void validateRequiredColumns(Map<String, Integer> columnMap) {

        List<String> requiredColumns = List.of(
                "date_time",
                "condition",
                "temperature",
                "humidity",
                "pressure"
        );

        for (String column : requiredColumns) {
            if (!columnMap.containsKey(column)) {
                throw new RuntimeException("Missing required column: " + column);
            }
        }
    }

    private LocalDateTime parseDateTime(String[] data, Map<String, Integer> columnMap) {

        String raw = getValue(data, columnMap, "date_time");

        return LocalDateTime.parse(raw);
    }

    private double parseDouble(String[] data, Map<String, Integer> columnMap, String column) {

        String raw = getValue(data, columnMap, column);

        if (raw.isBlank()) {
            return 0.0; // defensive default
        }

        return Double.parseDouble(raw);
    }

    private String getValue(String[] data, Map<String, Integer> columnMap, String column) {

        Integer index = columnMap.get(column);

        if (index == null || index >= data.length) {
            throw new RuntimeException("Column missing or invalid: " + column);
        }

        return data[index].trim();
    }
}