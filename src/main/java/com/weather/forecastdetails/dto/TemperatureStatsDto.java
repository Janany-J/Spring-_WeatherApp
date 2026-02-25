package com.weather.forecastdetails.dto;

public class TemperatureStatsDto {

    private double min;
    private double median;
    private double max;

    public TemperatureStatsDto() {}

	public TemperatureStatsDto(double min, double median, double max) {
		super();
		this.min = min;
		this.median = median;
		this.max = max;
	}

	public double getMin() {
		return min;
	}

	public void setMin(double min) {
		this.min = min;
	}

	public double getMedian() {
		return median;
	}

	public void setMedian(double median) {
		this.median = median;
	}

	public double getMax() {
		return max;
	}

	public void setMax(double max) {
		this.max = max;
	}
    
}