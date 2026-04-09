package com.example.plant_doctor.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.plant_doctor.R;
import com.example.plant_doctor.data.model.Token;
import com.example.plant_doctor.data.model.ScanHistory;
import com.example.plant_doctor.data.remote.PlantApiClient;
import com.example.plant_doctor.data.remote.PlantApiService;
import com.example.plant_doctor.ui.auth.LoginActivity;
import com.example.plant_doctor.utils.SharedPrefManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private ImageView ivAvatar;
    private TextView tvName, tvEmail, tvScanCount;
    private Button btnSettings, btnLogout;
    private PlantApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Enable back button in action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.profile_title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        apiService = PlantApiClient.getAuthApiService(this);
        initViews();
        loadUserData();
        loadScanCount();
        setupListeners();
    }

    private void initViews() {
        ivAvatar = findViewById(R.id.ivAvatar);
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvScanCount = findViewById(R.id.tvScanCount);
        btnSettings = findViewById(R.id.btnSettings);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void loadUserData() {
        // Gọi API để lấy thông tin user mới nhất
        Call<Token.User> call = apiService.getProfile();
        call.enqueue(new Callback<Token.User>() {
            @Override
            public void onResponse(Call<Token.User> call, Response<Token.User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Token.User user = response.body();
                    tvName.setText(user.getName() != null ? user.getName() : "Người dùng");
                    tvEmail.setText(user.getEmail() != null ? user.getEmail() : "email@example.com");
                    
                    // Lưu vào SharedPreferences để dùng sau
                    SharedPrefManager.getInstance(ProfileActivity.this).saveUser(user, 
                        SharedPrefManager.getInstance(ProfileActivity.this).getToken());
                } else {
                    // Fallback: lấy từ SharedPreferences nếu API lỗi
                    loadFromSharedPref();
                }
            }

            @Override
            public void onFailure(Call<Token.User> call, Throwable t) {
                loadFromSharedPref();
            }
        });
        
        // Set default avatar
        ivAvatar.setImageResource(android.R.drawable.ic_menu_myplaces);
    }
    
    private void loadFromSharedPref() {
        SharedPrefManager pref = SharedPrefManager.getInstance(this);
        String name = pref.getName();
        String email = pref.getEmail();
        tvName.setText(name != null ? name : "Người dùng");
        tvEmail.setText(email != null ? email : "email@example.com");
    }
    
    private void loadScanCount() {
        Call<List<ScanHistory>> call = apiService.getScanHistory();
        call.enqueue(new Callback<List<ScanHistory>>() {
            @Override
            public void onResponse(Call<List<ScanHistory>> call, Response<List<ScanHistory>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    int count = response.body().size();
                    tvScanCount.setText(getString(R.string.scan_count_format, count));
                } else {
                    tvScanCount.setText(getString(R.string.scan_count_format, 0));
                }
            }

            @Override
            public void onFailure(Call<List<ScanHistory>> call, Throwable t) {
                tvScanCount.setText(getString(R.string.scan_count_format, 0));
            }
        });
    }

    private void setupListeners() {
        btnSettings.setOnClickListener(v -> {
            Toast.makeText(this, "Cài đặt - Coming soon", Toast.LENGTH_SHORT).show();
        });

        btnLogout.setOnClickListener(v -> {
            SharedPrefManager.getInstance(this).clear();
            Toast.makeText(this, "Đã đăng xuất", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
