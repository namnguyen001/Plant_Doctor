package com.example.plant_doctor.data.remote;

import android.util.Log;
import com.example.plant_doctor.data.model.OpenMeteoResponse;
import com.example.plant_doctor.data.model.TomorrowResponse;
import com.example.plant_doctor.data.model.WeatherResponse;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Query;

public class WeatherApiService {

    private static final String TOMORROW_BASE_URL = "https://api.tomorrow.io/v4/";
    private static final String TOMORROW_API_KEY = "sckJcFNIWParWSVAMlYVgHHLByhkUtLQ";

    private static WeatherApiService instance;
    private TomorrowApi tomorrowApi;

    // Open-Meteo API Interface
    public interface OpenMeteoApi {
        @GET("forecast")
        Call<OpenMeteoResponse> getWeatherForecast(
                @Query("latitude") double latitude,
                @Query("longitude") double longitude,
                @Query("current") String currentParams,
                @Query("hourly") String hourlyParams,
                @Query("daily") String dailyParams,
                @Query("timezone") String timezone
        );
    }

    // Tomorrow.io API Interface
    public interface TomorrowApi {
        @GET("weather/forecast")
        Call<TomorrowResponse> getWeatherForecast(
                @Query("location") String location,
                @Query("timesteps") String timesteps,
                @Query("units") String units,
                @Query("apikey") String apiKey
        );
    }

    // OpenWeatherMap API Interface (fallback)
    public interface OpenWeatherApi {
        @GET("weather")
        Call<WeatherResponse> getCurrentWeather(
                @Query("lat") double lat,
                @Query("lon") double lon,
                @Query("appid") String apiKey,
                @Query("units") String units,
                @Query("lang") String lang
        );

        @GET("weather")
        Call<WeatherResponse> getCurrentWeatherByCity(
                @Query("q") String cityName,
                @Query("appid") String apiKey,
                @Query("units") String units,
                @Query("lang") String lang
        );
    }

    private WeatherApiService() {
        // Create OkHttpClient with User-Agent header for APIs
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    Request originalRequest = chain.request();
                    Request requestWithUserAgent = originalRequest.newBuilder()
                            .header("User-Agent", "PlantDoctor/1.0 (Android)")
                            .build();
                    return chain.proceed(requestWithUserAgent);
                })
                .build();

        // Initialize Open-Meteo API

        // Initialize Tomorrow.io API
        Retrofit tomorrowRetrofit = new Retrofit.Builder()
                .baseUrl(TOMORROW_BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        tomorrowApi = tomorrowRetrofit.create(TomorrowApi.class);

    }

    public static synchronized WeatherApiService getInstance() {
        if (instance == null) {
            instance = new WeatherApiService();
        }
        return instance;
    }

    /**
     * Get weather forecast using Tomorrow.io API (Primary)
     */
    public Call<TomorrowResponse> getTomorrowWeatherForecast(double lat, double lon) {
        String location = lat + "," + lon;
        String url = TOMORROW_BASE_URL + "weather/forecast?location=" + location + "&timesteps=1h&units=metric&apikey=" + TOMORROW_API_KEY;
        
        Log.d("WeatherApiService", "🔗 API Request URL: " + url);
        Log.d("WeatherApiService", "📍 Location: " + location);
        Log.d("WeatherApiService", "🌡️ Timesteps: 1h");
        Log.d("WeatherApiService", "📏 Units: metric");
        
        Call<TomorrowResponse> call = tomorrowApi.getWeatherForecast(location, "1h", "metric", TOMORROW_API_KEY);
        
        Log.d("WeatherApiService", "📡 API Call created: " + call.request().url().toString());
        
        return call;
    }

    /**
     * Get weather forecast for specific location using Tomorrow.io (Hanoi default)
     */
    public Call<TomorrowResponse> getDefaultTomorrowWeatherForecast() {
        // Hanoi coordinates
        return getTomorrowWeatherForecast(21.0285, 105.8542);
    }

    /**
     * Get weather forecast using Open-Meteo API (Secondary)
     */


    /**
     * Get weather forecast for specific location (Hanoi default)
     */

    /**
     * Create mock Tomorrow.io response
     */
    public TomorrowResponse getMockTomorrowData() {
        TomorrowResponse mockResponse = new TomorrowResponse();

        // Set location
        TomorrowResponse.Location location = new TomorrowResponse.Location();
        location.setLatitude(21.0285);
        location.setLongitude(105.8542);
        mockResponse.setLocation(location);

        // Create mock hourly data (24 hours)
        TomorrowResponse.Timelines timelines = new TomorrowResponse.Timelines();
        timelines.setHourly(new TomorrowResponse.HourlyData[24]);

        long currentTime = System.currentTimeMillis();

        for (int i = 0; i < 24; i++) {
            TomorrowResponse.HourlyData hourlyData = new TomorrowResponse.HourlyData();

            // Set time (ISO format)
            long hourTime = currentTime + (i * 3600000);
            hourlyData.setTime(new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US).format(new java.util.Date(hourTime)));

            // Create mock values
            TomorrowResponse.Values values = new TomorrowResponse.Values();
            values.setTemperature(28.5 + Math.random() * 4 - 2); // 26.5-30.5°C
            values.setTemperatureApparent(values.getTemperature() + Math.random() * 2 - 1);
            values.setHumidity(70 + (int)(Math.random() * 20)); // 70-90%
            values.setWindSpeed(2 + Math.random() * 4); // 2-6 m/s
            values.setWindGust(values.getWindSpeed() + Math.random() * 2);
            values.setWindDirection((int)(Math.random() * 360)); // 0-359°
            values.setPressureSeaLevel(1010 + Math.random() * 10); // 1010-1020 hPa
            values.setPressureSurfaceLevel(values.getPressureSeaLevel() - 2);
            values.setPrecipitationProbability(Math.random() > 0.7 ? (int)(Math.random() * 30) : 0); // 30% chance
            values.setRainAccumulation(Math.random() > 0.8 ? Math.random() * 5 : 0); // 20% chance
            values.setRainIntensity(Math.random() > 0.9 ? Math.random() * 2 : 0); // 10% chance
            values.setSnowAccumulation(0); // No snow in Vietnam
            values.setSnowIntensity(0);
            values.setUvIndex((int)(Math.random() * 11)); // 0-10 UV index
            values.setWeatherCode(1000 + (int)(Math.random() * 3000)); // Random weather code
            values.setCloudBase(Math.random() * 3); // 0-3 km
            values.setCloudCeiling(Math.random() > 0.5 ? Math.random() * 5 : null); // 50% chance
            values.setDewPoint(values.getTemperature() - 5 + Math.random() * 3);
            values.setEvapotranspiration(0.05 + Math.random() * 0.1);
            values.setUvHealthConcern(values.getUvIndex() > 7 ? 1 : 0);
            values.setFreezingRainIntensity(0);
            values.setIceAccumulation(0);
            values.setSleetAccumulation(0);
            values.setSleetIntensity(0);
            values.setSnowDepth(null);
            values.setIceAccumulationLwe(0);
            values.setSleetAccumulationLwe(0);
            values.setSnowAccumulationLwe(0);

            hourlyData.setValues(values);
            timelines.getHourly()[i] = hourlyData;
        }

        mockResponse.setTimelines(timelines);

        return mockResponse;
    }

    /**
     * Fallback method for mock data (OpenWeatherMap)
     */

}
