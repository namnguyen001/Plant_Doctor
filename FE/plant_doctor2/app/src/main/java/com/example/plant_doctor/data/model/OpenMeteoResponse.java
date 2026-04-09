package com.example.plant_doctor.data.model;

import com.google.gson.annotations.SerializedName;

/**
 * Weather response model for Open-Meteo API
 * https://api.open-meteo.com/v1/forecast
 */
public class OpenMeteoResponse {
    
    @SerializedName("latitude")
    private double latitude;
    
    @SerializedName("longitude")
    private double longitude;
    
    @SerializedName("timezone")
    private String timezone;
    
    @SerializedName("current")
    private CurrentWeather current;
    
    @SerializedName("hourly")
    private HourlyData hourly;
    
    @SerializedName("daily")
    private DailyData daily;
    
    // Getters and Setters
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    
    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }
    
    public CurrentWeather getCurrent() { return current; }
    public void setCurrent(CurrentWeather current) { this.current = current; }
    
    public HourlyData getHourly() { return hourly; }
    public void setHourly(HourlyData hourly) { this.hourly = hourly; }
    
    public DailyData getDaily() { return daily; }
    public void setDaily(DailyData daily) { this.daily = daily; }
    
    /**
     * Current weather data
     */
    public static class CurrentWeather {
        @SerializedName("temperature_2m")
        private double temperature;
        
        @SerializedName("relative_humidity_2m")
        private int humidity;
        
        @SerializedName("wind_speed_10m")
        private double windSpeed;
        
        @SerializedName("time")
        private long time;
        
        // Getters and Setters
        public double getTemperature() { return temperature; }
        public void setTemperature(double temperature) { this.temperature = temperature; }
        
        public int getHumidity() { return humidity; }
        public void setHumidity(int humidity) { this.humidity = humidity; }
        
        public double getWindSpeed() { return windSpeed; }
        public void setWindSpeed(double windSpeed) { this.windSpeed = windSpeed; }
        
        public long getTime() { return time; }
        public void setTime(long time) { this.time = time; }
    }
    
    /**
     * Hourly weather data
     */
    public static class HourlyData {
        @SerializedName("time")
        private long[] time;
        
        @SerializedName("temperature_2m")
        private double[] temperature;
        
        @SerializedName("relative_humidity_2m")
        private int[] humidity;
        
        @SerializedName("precipitation")
        private double[] precipitation;
        
        @SerializedName("wind_speed_10m")
        private double[] windSpeed;
        
        // Getters and Setters
        public long[] getTime() { return time; }
        public void setTime(long[] time) { this.time = time; }
        
        public double[] getTemperature() { return temperature; }
        public void setTemperature(double[] temperature) { this.temperature = temperature; }
        
        public int[] getHumidity() { return humidity; }
        public void setHumidity(int[] humidity) { this.humidity = humidity; }
        
        public double[] getPrecipitation() { return precipitation; }
        public void setPrecipitation(double[] precipitation) { this.precipitation = precipitation; }
        
        public double[] getWindSpeed() { return windSpeed; }
        public void setWindSpeed(double[] windSpeed) { this.windSpeed = windSpeed; }
    }
    
    /**
     * Daily weather data
     */
    public static class DailyData {
        @SerializedName("time")
        private long[] time;
        
        @SerializedName("temperature_2m_max")
        private double[] maxTemperature;
        
        @SerializedName("temperature_2m_min")
        private double[] minTemperature;
        
        @SerializedName("precipitation_sum")
        private double[] precipitationSum;
        
        // Getters and Setters
        public long[] getTime() { return time; }
        public void setTime(long[] time) { this.time = time; }
        
        public double[] getMaxTemperature() { return maxTemperature; }
        public void setMaxTemperature(double[] maxTemperature) { this.maxTemperature = maxTemperature; }
        
        public double[] getMinTemperature() { return minTemperature; }
        public void setMinTemperature(double[] minTemperature) { this.minTemperature = minTemperature; }
        
        public double[] getPrecipitationSum() { return precipitationSum; }
        public void setPrecipitationSum(double[] precipitationSum) { this.precipitationSum = precipitationSum; }
    }
}
