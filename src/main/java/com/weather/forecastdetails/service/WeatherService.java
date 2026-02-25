package com.weather.forecastdetails.service;

import com.weather.forecastdetails.dto.*;
import com.weather.forecastdetails.model.WeatherRecord;
import com.weather.forecastdetails.repository.WeatherRepository;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class WeatherService {

    private final WeatherRepository repository;

    public WeatherService(WeatherRepository repository) {
        this.repository = repository;
    }

    public List<WeatherResponseDto> getByDate(LocalDate date,String sortField,String sortDir) {

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59);

        Sort sort = buildSort(sortField, sortDir);

        return repository.findByDateTimeBetween(start, end, sort)
                         .stream()
                         .map(this::mapToDto)
                         .toList();
    }

    public List<WeatherResponseDto> getByMonth(
            int year,
            int month,
            String sortField,
            String sortDir) {
    	LocalDate firstDay = LocalDate.of(year, month, 1);
    	LocalDateTime start = firstDay.atStartOfDay();
    	LocalDateTime end = firstDay.with(TemporalAdjusters.lastDayOfMonth())
    	                            .atTime(23, 59, 59); 
        Sort sort = buildSort(sortField, sortDir);

        return repository.findByDateTimeBetween(start, end, sort)
                         .stream()
                         .map(this::mapToDto)
                         .toList();
    }

    public Map<String, TemperatureStatsDto> getYearStats(int year) {

        LocalDateTime start = LocalDate.of(year, 1, 1).atStartOfDay();
        LocalDateTime end = LocalDate.of(year, 12, 31).atTime(23, 59, 59);

        List<WeatherRecord> records =
                repository.findByDateTimeBetween(start, end, Sort.unsorted());

        Map<String, List<Double>> grouped =
                records.stream().collect(Collectors.groupingBy(
                        r -> r.getDateTime().getMonth().toString(),
                        Collectors.mapping(WeatherRecord::getTemperature,
                                          Collectors.toList())
                ));

        Map<String, TemperatureStatsDto> result = new TreeMap<>();

        grouped.forEach((month, temps) -> {

            temps.sort(Double::compareTo);

            double min = temps.get(0);
            double max = temps.get(temps.size() - 1);
            double median = calculateMedian(temps);

            result.put(month,
                    new TemperatureStatsDto(min, median, max));
        });

        return result;
    }

    private Sort buildSort(String field, String dir) {

        if (field == null || field.isBlank())
            return Sort.unsorted();

        return "desc".equalsIgnoreCase(dir)
                ? Sort.by(Sort.Direction.DESC, field)
                : Sort.by(Sort.Direction.ASC, field);
    }

    private double calculateMedian(List<Double> values) {

        int size = values.size();

        return (size % 2 == 0)
                ? (values.get(size / 2 - 1) + values.get(size / 2)) / 2
                : values.get(size / 2);
    }

    private WeatherResponseDto mapToDto(WeatherRecord record) {

        return new WeatherResponseDto(
                record.getDateTime(),
                record.getCondition(),
                record.getTemperature(),
                record.getHumidity(),
                record.getPressure()
        );
    }
}