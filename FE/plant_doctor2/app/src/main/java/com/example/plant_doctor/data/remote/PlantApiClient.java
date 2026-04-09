package com.example.plant_doctor.data.remote;

import android.content.Context;

import com.example.plant_doctor.utils.SharedPrefManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Plant API Client - Retrofit instance for Backend Communication
 * 
 * BASE_URL configuration:
 * - Android Emulator: "http://10.0.2.2:8000/" (localhost of host machine)
 * - Real Device (same WiFi): "http://<your-computer-ip>:8000/"
 * - Production: "https://your-domain.com/"
 */
public class PlantApiClient {
    
    // Đổi IP này thành IP máy tính của bạn nếu test trên thiết bị thật
    // Nếu dùng Android Emulator: 10.0.2.2 là localhost của máy host
    private static final String BASE_URL = "http://10.0.2.2:8000/api/";
    
    // Alternative: Use your computer's IP for real device testing
    // private static final String BASE_URL = "http://192.168.1.100:8000/api/";
    
    private static Retrofit authRetrofit = null;
    private static Retrofit retrofit = null;
    private static PlantApiService apiService = null;
    
    /**
     * Get Plant API Service instance (không cần auth - cho login/register)
     */
    public static PlantApiService getApiService() {
        if (retrofit == null) {
            // Logging interceptor for debugging
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);
            
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .addInterceptor(chain -> {
                        Request request = chain.request().newBuilder()
                                .addHeader("User-Agent", "PlantDoctor-Android/1.0")
                                .build();
                        return chain.proceed(request);
                    })
                    .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .build();
            
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }
        return retrofit.create(PlantApiService.class);
    }
    
    /**
     * Get Retrofit instance with authentication interceptor
     */
    public static Retrofit getAuthClient(Context context) {
        // Logging interceptor for debugging
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        
        // Authentication interceptor - thêm token vào header
        Interceptor authInterceptor = new Interceptor() {
            @Override
            public Response intercept(Chain chain) throws IOException {
                Request original = chain.request();
                
                // Lấy token từ SharedPrefManager
                String token = SharedPrefManager.getInstance(context).getToken();
                
                Request.Builder builder = original.newBuilder()
                        .addHeader("User-Agent", "PlantDoctor-Android/1.0");
                
                // Thêm Authorization header nếu có token
                if (token != null && !token.isEmpty()) {
                    builder.addHeader("Authorization", "Bearer " + token);
                }
                
                Request request = builder.build();
                return chain.proceed(request);
            }
        };
        
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .addInterceptor(authInterceptor)
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .build();
        
        return new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build();
    }
    
    /**
     * Get Plant API Service with authentication
     * Sử dụng cho các API cần login
     */
    public static PlantApiService getAuthApiService(Context context) {
        return getAuthClient(context).create(PlantApiService.class);
    }
    
    /**
     * Reset client (useful for testing or changing base URL)
     */
    public static void resetClient() {
        retrofit = null;
        apiService = null;
    }
    
    /**
     * Get current base URL
     */
    public static String getBaseUrl() {
        return BASE_URL;
    }
    
    /**
     * Get base URL without /api/ suffix for static files (images)
     */
    public static String getBaseUrlWithoutApi() {
        String url = BASE_URL.replace("/api/", "/");
        // Tránh trường hợp ghép URL tạo ra "//uploads/..."
        if (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        return url;
    }
}
