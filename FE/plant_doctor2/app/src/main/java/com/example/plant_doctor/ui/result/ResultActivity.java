package com.example.plant_doctor.ui.result;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.example.plant_doctor.R;
import com.example.plant_doctor.data.model.PredictionResponse;
import com.example.plant_doctor.MainActivity;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class ResultActivity extends AppCompatActivity {

    private TextView tvDiseaseName, tvSymptoms, tvSolution, tvConfidence, tvPlantType;
    private Button btnNewScan;
    private ImageView ivScannedImage;
    
    // Map English plant names to Vietnamese
    private static final Map<String, String> PLANT_NAME_MAP = new HashMap<>();
    static {
        PLANT_NAME_MAP.put("rice", "Lúa");
        PLANT_NAME_MAP.put("corn", "Ngô");
        PLANT_NAME_MAP.put("tomato", "Cà chua");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // Enable back button in action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.result_title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        displayResult();
    }

    private void initViews() {
        tvDiseaseName = findViewById(R.id.tvDiseaseName);
        tvSymptoms = findViewById(R.id.tvSymptoms);
        tvSolution = findViewById(R.id.tvSolution);
        tvConfidence = findViewById(R.id.tvConfidence);
        tvPlantType = findViewById(R.id.tvPlantType);
        btnNewScan = findViewById(R.id.btnNewScan);
        ivScannedImage = findViewById(R.id.ivScannedImage);
    }

    private void displayResult() {
        String diseaseName = getIntent().getStringExtra("disease");
        float confidence = getIntent().getFloatExtra("confidence", 0.0f);
        String plantType = getIntent().getStringExtra("plant");
        boolean hasDiseaseInfo = getIntent().getBooleanExtra("has_disease_info", false);
        String symptom = getIntent().getStringExtra("symptom");
        String solution = getIntent().getStringExtra("solution");
        boolean isHealthy = getIntent().getBooleanExtra("is_healthy", false);
        String imagePath = getIntent().getStringExtra("image_path");
        Uri imageUri = getIntent().getParcelableExtra("image_uri");

        Log.d("ResultActivity", "Received disease: " + diseaseName + ", confidence: " + confidence + 
              ", plant: " + plantType + ", hasDiseaseInfo: " + hasDiseaseInfo);

        // Hiển thị plant type ngay lập tức (translated to Vietnamese)
        if (plantType != null && !plantType.isEmpty()) {
            String plantNameVi = PLANT_NAME_MAP.getOrDefault(plantType.toLowerCase(), plantType);
            tvPlantType.setText("Loại cây: " + plantNameVi);
        } else {
            tvPlantType.setText("Loại cây: Không xác định");
        }
        
        // Hiển thị ảnh đã quét
        loadScannedImage(imagePath, imageUri);

        if (diseaseName == null || diseaseName.isEmpty()) {
            Log.w("ResultActivity", "Disease name is null or empty");
            showUnknownDisease(confidence);
            return;
        }

        // Hiển thị tên bệnh ngay lập tức
        tvDiseaseName.setText(diseaseName);
        tvConfidence.setText("Độ tin cậy: " + String.format("%.1f", confidence * 100) + "%");

        // Kiểm tra nếu có thông tin bệnh từ database
        if (hasDiseaseInfo && symptom != null && solution != null) {
            // Hiển thị thông tin đầy đủ từ CSDL
            updateDiseaseDetails(symptom, solution, plantType, isHealthy);
        } else {
            // Không có thông tin trong CSDL - hiển thị thông báo
            showNoDiseaseInfoInDatabase();
        }

        // Setup button listeners
        btnNewScan.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.putExtra("navigate_to", "scan");
            startActivity(intent);
            finish();
        });
    }

    private void updateDiseaseDetails(String symptom, String solution, String plantType, boolean isHealthy) {
        // Cập nhật chi tiết từ database
        if (symptom != null && !symptom.isEmpty()) {
            tvSymptoms.setText(symptom);
        } else {
            tvSymptoms.setText("Chưa có thông tin chi tiết về triệu chứng.");
        }
        
        if (solution != null && !solution.isEmpty()) {
            tvSolution.setText(solution);
        } else {
            tvSolution.setText("Chưa có thông tin chi tiết về cách điều trị.");
        }
        
        if (plantType != null && !plantType.isEmpty()) {
            String plantNameVi = PLANT_NAME_MAP.getOrDefault(plantType.toLowerCase(), plantType);
            tvPlantType.setText("Loại cây: " + plantNameVi);
        }
        
        // Set color based on healthy status
        if (isHealthy) {
            tvDiseaseName.setTextColor(ContextCompat.getColor(this, R.color.success));
        } else {
            tvDiseaseName.setTextColor(ContextCompat.getColor(this, R.color.warning));
        }
    }

    private void showNoDiseaseInfoInDatabase() {
        // Hiển thị thông báo khi không có thông tin trong CSDL
        tvSymptoms.setText("Xin lỗi, hiện chưa có thông tin chi tiết về bệnh này trong cơ sở dữ liệu.");
        tvSolution.setText("Vui lòng tham khảo ý kiến chuyên gia nông nghiệp để được tư vấn cụ thể.");
        
        // Set warning color
        tvDiseaseName.setTextColor(ContextCompat.getColor(this, R.color.warning));
        
        Toast.makeText(this, "Chưa có thông tin về bệnh này trong hệ thống", Toast.LENGTH_LONG).show();
    }

    private void showUnknownDisease(float confidence) {
        tvDiseaseName.setText(R.string.unknown_disease);
        tvSymptoms.setText("Không thể nhận diện bệnh từ ảnh này.");
        tvSolution.setText("Vui lòng thử lại với ảnh rõ nét hơn về lá cây.");
        tvPlantType.setText("");
        tvConfidence.setText("Độ tin cậy: " + String.format("%.1f", confidence * 100) + "%");
        tvDiseaseName.setTextColor(ContextCompat.getColor(this, R.color.warning));
    }
    
    private void loadScannedImage(String imagePath, Uri imageUri) {
        if (imageUri != null) {
            // Load from URI (gallery image)
            Glide.with(this)
                    .load(imageUri)
                    .placeholder(R.drawable.ic_plant_logo)
                    .error(R.drawable.ic_plant_logo)
                    .centerCrop()
                    .into(ivScannedImage);
        } else if (imagePath != null && !imagePath.isEmpty()) {
            // Load from file path
            File imgFile = new File(imagePath);
            if (imgFile.exists()) {
                Glide.with(this)
                        .load(imgFile)
                        .placeholder(R.drawable.ic_plant_logo)
                        .error(R.drawable.ic_plant_logo)
                        .centerCrop()
                        .into(ivScannedImage);
            } else {
                ivScannedImage.setImageResource(R.drawable.ic_plant_logo);
            }
        } else {
            ivScannedImage.setImageResource(R.drawable.ic_plant_logo);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}