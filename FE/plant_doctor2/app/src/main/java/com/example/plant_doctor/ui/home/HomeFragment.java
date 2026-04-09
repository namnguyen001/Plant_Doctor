package com.example.plant_doctor.ui.home;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.plant_doctor.R;
import com.example.plant_doctor.MainActivity;
import com.example.plant_doctor.data.model.TomorrowResponse;
import com.example.plant_doctor.data.remote.WeatherApiService;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private LinearLayout btnCamera;
    private TextView tvLocation, tvTemperature, tvWeatherDescription, tvDateTime;
    private TextView tvHumidity, tvWindSpeed;
    private ImageView ivWeatherIcon;
    private ImageButton btnRefreshWeather;
    private ProgressBar progressBar;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        initViews(view);
        setupListeners();
        loadWeatherData();

        return view;
    }

    private void initViews(View view) {
        btnCamera = view.findViewById(R.id.btnCamera);
        tvLocation = view.findViewById(R.id.tvLocation);
        tvTemperature = view.findViewById(R.id.tvTemperature);
        tvWeatherDescription = view.findViewById(R.id.tvWeatherDescription);
        tvDateTime = view.findViewById(R.id.tvDateTime);
        tvHumidity = view.findViewById(R.id.tvHumidity);
        tvWindSpeed = view.findViewById(R.id.tvWindSpeed);
        ivWeatherIcon = view.findViewById(R.id.ivWeatherIcon);
        btnRefreshWeather = view.findViewById(R.id.btnRefreshWeather);
        progressBar = view.findViewById(R.id.progressBar);
    }

    private void setupListeners() {
        btnCamera.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToScan();
            }
        });

        btnRefreshWeather.setOnClickListener(v -> loadWeatherData());
    }

    private void loadWeatherData() {
        showLoading(true);

        // Try Tomorrow.io API first (primary)
        WeatherApiService.getInstance().getDefaultTomorrowWeatherForecast().enqueue(new Callback<TomorrowResponse>() {
            @Override
            public void onResponse(Call<TomorrowResponse> call, Response<TomorrowResponse> response) {
                Log.d("WeatherApi", "Response Code: " + response.code());

                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    updateWeatherUIWithToday(response.body());
                } else {
                    // Fallback to mock data
                    TomorrowResponse mockData = WeatherApiService.getInstance().getMockTomorrowData();
                    updateWeatherUIWithToday(mockData);
                    Toast.makeText(getContext(), "Sử dụng dữ liệu thởi tiết mẫu", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TomorrowResponse> call, Throwable t) {
                showLoading(false);
                // Fallback to mock data
                TomorrowResponse mockData = WeatherApiService.getInstance().getMockTomorrowData();
                updateWeatherUIWithToday(mockData);
                Toast.makeText(getContext(), "Lỗi kết nối, sử dụng dữ liệu mẫu", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateWeatherUIWithToday(TomorrowResponse weather) {
        // Update location
        if (weather.getLocation() != null) {
            tvLocation.setText(String.format(Locale.getDefault(), "Hà Nội (%.4f°, %.4f°)",
                weather.getLocation().getLatitude(), weather.getLocation().getLongitude()));
        }
        
        // Update current weather from first hour
        if (weather.getTimelines() != null && weather.getTimelines().getHourly() != null && weather.getTimelines().getHourly().length > 0) {
            TomorrowResponse.HourlyData currentHour = weather.getTimelines().getHourly()[0];
            if (currentHour.getValues() != null) {
                TomorrowResponse.Values values = currentHour.getValues();
                tvTemperature.setText(String.format(Locale.getDefault(), "%.0f°", values.getTemperature()));
                tvHumidity.setText(values.getHumidity() + "%");
                tvWindSpeed.setText(String.format(Locale.getDefault(), "%.1f km/h", values.getWindSpeed()));
                
                // Generate weather description
                String weatherDesc = generateWeatherDescription(values.getTemperature(), values.getHumidity());
                tvWeatherDescription.setText(weatherDesc);
                
                // Update weather icon
                updateWeatherIcon(values);
            }
        }
        
        // Update date time
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd/MM/yyyy", Locale.forLanguageTag("vi-VN"));
        tvDateTime.setText(sdf.format(new Date()));
    }
    
    private String generateWeatherDescription(double temp, int humidity) {
        if (temp > 30) {
            return "Nóng";
        } else if (temp > 25) {
            return "Ấm áp";
        } else if (temp > 20) {
            return "Mát mẻ";
        } else if (temp > 15) {
            return "Lạnh";
        } else {
            return "Rất lạnh";
        }
    }
    
    private void updateWeatherIcon(TomorrowResponse.Values values) {
        int iconRes;
        double temp = values.getTemperature();
        int weatherCode = values.getWeatherCode();
        
        if (weatherCode >= 1000 && weatherCode < 2000) {
            iconRes = temp > 25 ? android.R.drawable.ic_menu_more : android.R.drawable.ic_menu_compass;
        } else if (weatherCode >= 2000 && weatherCode < 3000) {
            iconRes = android.R.drawable.ic_menu_gallery;
        } else if (weatherCode >= 3000 && weatherCode < 4000) {
            iconRes = android.R.drawable.ic_menu_save;
        } else {
            iconRes = temp > 25 ? android.R.drawable.ic_menu_more : android.R.drawable.ic_menu_compass;
        }
        
        ivWeatherIcon.setImageResource(iconRes);
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }
}