package com.weather.forecastdetails.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.weather.forecastdetails.model.WeatherRecord;

@Repository
public interface WeatherRepository extends MongoRepository<WeatherRecord, String> {

    List<WeatherRecord> findByDateTimeBetween(LocalDateTime start,LocalDateTime end,Sort sort);
}