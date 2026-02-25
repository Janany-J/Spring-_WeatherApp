package com.weather.forecastdetails.dto;

import java.time.LocalDateTime;

public class WeatherResponseDto {

    private LocalDateTime dateTime;
    private String condition;
    private double temperature;
    private double humidity;
    private double pressure;

    public WeatherResponseDto() {}
    
	public WeatherResponseDto(LocalDateTime dateTime, String condition, double temperature, double humidity,
			double pressure) {
		super();
		this.dateTime = dateTime;
		this.condition = condition;
		this.temperature = temperature;
		this.humidity = humidity;
		this.pressure = pressure;
	}

	public LocalDateTime getDateTime() {
		return dateTime;
	}

	public void setDateTime(LocalDateTime dateTime) {
		this.dateTime = dateTime;
	}

	public String getCondition() {
		return condition;
	}

	public void setCondition(String condition) {
		this.condition = condition;
	}

	public double getTemperature() {
		return temperature;
	}

	public void setTemperature(double temperature) {
		this.temperature = temperature;
	}

	public double getHumidity() {
		return humidity;
	}

	public void setHumidity(double humidity) {
		this.humidity = humidity;
	}

	public double getPressure() {
		return pressure;
	}

	public void setPressure(double pressure) {
		this.pressure = pressure;
	}
}