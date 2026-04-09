package com.example.plant_doctor.data.model;

import com.google.gson.annotations.SerializedName;

public class WeatherResponse {

    @SerializedName("main")
    private Main main;

    @SerializedName("weather")
    private Weather[] weather;

    @SerializedName("wind")
    private Wind wind;

    @SerializedName("name")
    private String name;

    @SerializedName("dt")
    private long dt;

    public static class Main {
        @SerializedName("temp")
        private double temp;

        @SerializedName("humidity")
        private int humidity;

        @SerializedName("pressure")
        private int pressure;

        public double getTemp() { return temp; }
        public int getHumidity() { return humidity; }
        public int getPressure() { return pressure; }
        
        public void setTemp(double temp) { this.temp = temp; }
        public void setHumidity(int humidity) { this.humidity = humidity; }
        public void setPressure(int pressure) { this.pressure = pressure; }
    }

    public static class Weather {
        @SerializedName("main")
        private String main;

        @SerializedName("description")
        private String description;

        @SerializedName("icon")
        private String icon;

        public String getMain() { return main; }
        public String getDescription() { return description; }
        public String getIcon() { return icon; }
        
        public void setMain(String main) { this.main = main; }
        public void setDescription(String description) { this.description = description; }
        public void setIcon(String icon) { this.icon = icon; }
    }

    public static class Wind {
        @SerializedName("speed")
        private double speed;

        public double getSpeed() { return speed; }
        public void setSpeed(double speed) { this.speed = speed; }
    }

    public Main getMain() { return main; }
    public Weather[] getWeather() { return weather; }
    public Wind getWind() { return wind; }
    public String getName() { return name; }
    public long getDt() { return dt; }
    
    public void setMain(Main main) { this.main = main; }
    public void setWeather(Weather[] weather) { this.weather = weather; }
    public void setWind(Wind wind) { this.wind = wind; }
    public void setName(String name) { this.name = name; }
    public void setDt(long dt) { this.dt = dt; }

    public String getWeatherDescription() {
        if (weather != null && weather.length > 0) {
            return weather[0].getDescription();
        }
        return "Unknown";
    }

    public String getWeatherIcon() {
        if (weather != null && weather.length > 0) {
            return weather[0].getIcon();
        }
        return "01d";
    }

    // Vietnamese weather descriptions
    public String getWeatherDescriptionVi() {
        String desc = getWeatherDescription().toLowerCase();
        if (desc.contains("clear")) return "Trời quang";
        if (desc.contains("cloud")) return "Có mây";
        if (desc.contains("rain")) return "Mưa";
        if (desc.contains("drizzle")) return "Mưa phùn";
        if (desc.contains("thunder")) return "Dông bão";
        if (desc.contains("snow")) return "Tuyết";
        if (desc.contains("mist") || desc.contains("fog")) return "Sương mù";
        return "Có mây";
    }
}
