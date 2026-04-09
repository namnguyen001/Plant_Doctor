package com.example.plant_doctor.data.model;

import com.google.gson.annotations.SerializedName;

/**
 * Weather response model for Tomorrow.io API
 * https://api.tomorrow.io/v4/weather/forecast
 */
public class TomorrowResponse {
    
    @SerializedName("location")
    private Location location;
    
    @SerializedName("timelines")
    private Timelines timelines;
    
    // Getters and Setters
    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }
    
    public Timelines getTimelines() { return timelines; }
    public void setTimelines(Timelines timelines) { this.timelines = timelines; }
    
    /**
     * Location information
     */
    public static class Location {
        @SerializedName("lat")
        private double latitude;
        
        @SerializedName("lon")
        private double longitude;
        
        // Getters and Setters
        public double getLatitude() { return latitude; }
        public void setLatitude(double latitude) { this.latitude = latitude; }
        
        public double getLongitude() { return longitude; }
        public void setLongitude(double longitude) { this.longitude = longitude; }
    }
    
    /**
     * Timelines containing hourly data
     */
    public static class Timelines {
        @SerializedName("hourly")
        private HourlyData[] hourly;
        
        // Getters and Setters
        public HourlyData[] getHourly() { return hourly; }
        public void setHourly(HourlyData[] hourly) { this.hourly = hourly; }
    }
    
    /**
     * Hourly weather data
     */
    public static class HourlyData {
        @SerializedName("time")
        private String time;
        
        @SerializedName("values")
        private Values values;
        
        // Getters and Setters
        public String getTime() { return time; }
        public void setTime(String time) { this.time = time; }
        
        public Values getValues() { return values; }
        public void setValues(Values values) { this.values = values; }
    }
    
    /**
     * Weather values for each hour
     */
    public static class Values {
        @SerializedName("temperature")
        private double temperature;
        
        @SerializedName("temperatureApparent")
        private double temperatureApparent;
        
        @SerializedName("humidity")
        private int humidity;
        
        @SerializedName("windSpeed")
        private double windSpeed;
        
        @SerializedName("windGust")
        private double windGust;
        
        @SerializedName("windDirection")
        private int windDirection;
        
        @SerializedName("pressureSeaLevel")
        private double pressureSeaLevel;
        
        @SerializedName("pressureSurfaceLevel")
        private double pressureSurfaceLevel;
        
        @SerializedName("precipitationProbability")
        private int precipitationProbability;
        
        @SerializedName("rainAccumulation")
        private double rainAccumulation;
        
        @SerializedName("rainIntensity")
        private double rainIntensity;
        
        @SerializedName("snowAccumulation")
        private double snowAccumulation;
        
        @SerializedName("snowIntensity")
        private double snowIntensity;
        
        @SerializedName("uvIndex")
        private int uvIndex;
        
        @SerializedName("weatherCode")
        private int weatherCode;
        
        @SerializedName("cloudBase")
        private double cloudBase;
        
        @SerializedName("cloudCeiling")
        private Double cloudCeiling;
        
        @SerializedName("dewPoint")
        private double dewPoint;
        
        @SerializedName("evapotranspiration")
        private double evapotranspiration;
        
        @SerializedName("uvHealthConcern")
        private int uvHealthConcern;
        
        @SerializedName("freezingRainIntensity")
        private double freezingRainIntensity;
        
        @SerializedName("iceAccumulation")
        private double iceAccumulation;
        
        @SerializedName("sleetAccumulation")
        private double sleetAccumulation;
        
        @SerializedName("sleetIntensity")
        private double sleetIntensity;
        
        @SerializedName("snowDepth")
        private Double snowDepth;
        
        @SerializedName("iceAccumulationLwe")
        private double iceAccumulationLwe;
        
        @SerializedName("sleetAccumulationLwe")
        private double sleetAccumulationLwe;
        
        @SerializedName("snowAccumulationLwe")
        private double snowAccumulationLwe;
        
        // Getters and Setters
        public double getTemperature() { return temperature; }
        public void setTemperature(double temperature) { this.temperature = temperature; }
        
        public double getTemperatureApparent() { return temperatureApparent; }
        public void setTemperatureApparent(double temperatureApparent) { this.temperatureApparent = temperatureApparent; }
        
        public int getHumidity() { return humidity; }
        public void setHumidity(int humidity) { this.humidity = humidity; }
        
        public double getWindSpeed() { return windSpeed; }
        public void setWindSpeed(double windSpeed) { this.windSpeed = windSpeed; }
        
        public double getWindGust() { return windGust; }
        public void setWindGust(double windGust) { this.windGust = windGust; }
        
        public int getWindDirection() { return windDirection; }
        public void setWindDirection(int windDirection) { this.windDirection = windDirection; }
        
        public double getPressureSeaLevel() { return pressureSeaLevel; }
        public void setPressureSeaLevel(double pressureSeaLevel) { this.pressureSeaLevel = pressureSeaLevel; }
        
        public double getPressureSurfaceLevel() { return pressureSurfaceLevel; }
        public void setPressureSurfaceLevel(double pressureSurfaceLevel) { this.pressureSurfaceLevel = pressureSurfaceLevel; }
        
        public int getPrecipitationProbability() { return precipitationProbability; }
        public void setPrecipitationProbability(int precipitationProbability) { this.precipitationProbability = precipitationProbability; }
        
        public double getRainAccumulation() { return rainAccumulation; }
        public void setRainAccumulation(double rainAccumulation) { this.rainAccumulation = rainAccumulation; }
        
        public double getRainIntensity() { return rainIntensity; }
        public void setRainIntensity(double rainIntensity) { this.rainIntensity = rainIntensity; }
        
        public double getSnowAccumulation() { return snowAccumulation; }
        public void setSnowAccumulation(double snowAccumulation) { this.snowAccumulation = snowAccumulation; }
        
        public double getSnowIntensity() { return snowIntensity; }
        public void setSnowIntensity(double snowIntensity) { this.snowIntensity = snowIntensity; }
        
        public int getUvIndex() { return uvIndex; }
        public void setUvIndex(int uvIndex) { this.uvIndex = uvIndex; }
        
        public int getWeatherCode() { return weatherCode; }
        public void setWeatherCode(int weatherCode) { this.weatherCode = weatherCode; }
        
        public double getCloudBase() { return cloudBase; }
        public void setCloudBase(double cloudBase) { this.cloudBase = cloudBase; }
        
        public Double getCloudCeiling() { return cloudCeiling; }
        public void setCloudCeiling(Double cloudCeiling) { this.cloudCeiling = cloudCeiling; }
        
        public double getDewPoint() { return dewPoint; }
        public void setDewPoint(double dewPoint) { this.dewPoint = dewPoint; }
        
        public double getEvapotranspiration() { return evapotranspiration; }
        public void setEvapotranspiration(double evapotranspiration) { this.evapotranspiration = evapotranspiration; }
        
        public int getUvHealthConcern() { return uvHealthConcern; }
        public void setUvHealthConcern(int uvHealthConcern) { this.uvHealthConcern = uvHealthConcern; }
        
        public double getFreezingRainIntensity() { return freezingRainIntensity; }
        public void setFreezingRainIntensity(double freezingRainIntensity) { this.freezingRainIntensity = freezingRainIntensity; }
        
        public double getIceAccumulation() { return iceAccumulation; }
        public void setIceAccumulation(double iceAccumulation) { this.iceAccumulation = iceAccumulation; }
        
        public double getSleetAccumulation() { return sleetAccumulation; }
        public void setSleetAccumulation(double sleetAccumulation) { this.sleetAccumulation = sleetAccumulation; }
        
        public double getSleetIntensity() { return sleetIntensity; }
        public void setSleetIntensity(double sleetIntensity) { this.sleetIntensity = sleetIntensity; }
        
        public Double getSnowDepth() { return snowDepth; }
        public void setSnowDepth(Double snowDepth) { this.snowDepth = snowDepth; }
        
        public double getIceAccumulationLwe() { return iceAccumulationLwe; }
        public void setIceAccumulationLwe(double iceAccumulationLwe) { this.iceAccumulationLwe = iceAccumulationLwe; }
        
        public double getSleetAccumulationLwe() { return sleetAccumulationLwe; }
        public void setSleetAccumulationLwe(double sleetAccumulationLwe) { this.sleetAccumulationLwe = sleetAccumulationLwe; }
        
        public double getSnowAccumulationLwe() { return snowAccumulationLwe; }
        public void setSnowAccumulationLwe(double snowAccumulationLwe) { this.snowAccumulationLwe = snowAccumulationLwe; }
    }
}
