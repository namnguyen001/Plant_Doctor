package com.example.plant_doctor.ui.history;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.plant_doctor.R;
import com.example.plant_doctor.data.remote.PlantApiClient;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Locale;

public class ScanDetailActivity extends AppCompatActivity {

    private ImageView ivScanImage;
    private TextView tvPlantName, tvResult, tvDateTime, tvRecommendation;
    private TextView tvTitle;
    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan_detail);

        initViews();
        loadScanData();
    }

    private void initViews() {
        ivScanImage = findViewById(R.id.ivScanImage);
        tvPlantName = findViewById(R.id.tvPlantName);
        tvResult = findViewById(R.id.tvResult);
        tvDateTime = findViewById(R.id.tvDateTime);
        tvRecommendation = findViewById(R.id.tvRecommendation);
        tvTitle = findViewById(R.id.tvTitle);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadScanData() {
        // Get data from intent
        String scanId = getIntent().getStringExtra("scan_id");
        String plantName = getIntent().getStringExtra("plant");
        String diseaseName = getIntent().getStringExtra("disease_name");
        String dateTime = getIntent().getStringExtra("created_at");
        String solution = getIntent().getStringExtra("solution");
        String imagePath = getIntent().getStringExtra("image");
        double confidence = getIntent().getDoubleExtra("confidence", 0.0);

        // Set data to views with null checks
        tvTitle.setText("Chi Tiết Lịch Sử Quét");
        tvPlantName.setText("Loại cây: " + toPlantNameVi(plantName));
        tvResult.setText("Kết quả: " + (diseaseName != null ? diseaseName : "Không xác định"));
        tvDateTime.setText("Thời gian: " + formatCreatedAt(dateTime));
        tvRecommendation.setText("Gợi ý xử lý: " + (solution != null && !solution.isEmpty() ? solution : "Chưa có thông tin"));

        // Set color based on result (with null check)
        String result = diseaseName != null ? diseaseName : "";
        if (result.equals("Cây khỏe mạnh") || result.toLowerCase().contains("healthy") || result.toLowerCase().contains("khỏe")) {
            tvResult.setTextColor(getResources().getColor(R.color.success));
        } else {
            tvResult.setTextColor(getResources().getColor(R.color.warning));
        }

        // Load image from URL
        loadImage(imagePath);
    }

    private String toPlantNameVi(String plant) {
        if (plant == null) return "Không xác định";
        String p = plant.trim().toLowerCase(Locale.ROOT);
        if (p.equals("rice") || p.equals("lúa") || p.equals("lua")) return "Lúa";
        if (p.equals("corn") || p.equals("ngô") || p.equals("ngo") || p.equals("bắp") || p.equals("bap")) return "Ngô";
        if (p.equals("tomato") || p.equals("cà chua") || p.equals("ca chua")) return "Cà chua";
        if (p.equals("all")) return "Tất cả";
        return plant;
    }

    private String formatCreatedAt(String createdAt) {
        if (createdAt == null || createdAt.trim().isEmpty()) return "N/A";
        try {
            if (!createdAt.endsWith("Z") && !createdAt.contains("+")) {
                String trimmed = createdAt.replace("T", " ");
                int dot = trimmed.indexOf('.');
                if (dot > 0) trimmed = trimmed.substring(0, dot);
                if (trimmed.length() >= 19) trimmed = trimmed.substring(0, 19);
                return trimmed;
            }
            OffsetDateTime odt = OffsetDateTime.parse(createdAt);
            return odt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        } catch (Exception ignored) {
            try {
                Instant instant = Instant.parse(createdAt);
                return instant.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            } catch (Exception ignored2) {
                return createdAt;
            }
        }
    }

    private void loadImage(String imagePath) {
        if (imagePath != null && !imagePath.isEmpty()) {
            // Build full URL - imagePath is like "/uploads/filename.jpg"
            String baseUrl = PlantApiClient.getBaseUrlWithoutApi();
            // Remove trailing slash from baseUrl to avoid double slash
            if (baseUrl.endsWith("/") && imagePath.startsWith("/")) {
                baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
            }
            String imageUrl = baseUrl + imagePath;
            
            Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.ic_plant_logo)
                .error(R.drawable.ic_plant_logo)
                .into(ivScanImage);
        } else {
            // No image available, show placeholder
            ivScanImage.setImageResource(R.drawable.ic_plant_logo);
        }
    }
}
