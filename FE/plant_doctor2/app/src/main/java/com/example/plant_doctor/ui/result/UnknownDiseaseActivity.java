package com.example.plant_doctor.ui.result;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.plant_doctor.MainActivity;
import com.example.plant_doctor.R;
import com.google.android.material.button.MaterialButton;

public class UnknownDiseaseActivity extends AppCompatActivity {

    private TextView tvHealthyConfidence, tvTitle, tvMessage;
    private MaterialButton btnBackToScan;
    private ImageView ivScannedImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_unknown_disease);

        // Enable back button in action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.result_title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        displayResult();
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tvTitle);
        tvHealthyConfidence = findViewById(R.id.tvHealthyConfidence);
        tvMessage = findViewById(R.id.tvMessage);
        btnBackToScan = findViewById(R.id.btnBackToScan);
        ivScannedImage = findViewById(R.id.ivScannedImage);
    }

    private void displayResult() {
        float confidence = getIntent().getFloatExtra("confidence", 0.0f);
        String disease = getIntent().getStringExtra("disease");
        String plant = getIntent().getStringExtra("plant");
        boolean hasDiseaseInfo = getIntent().getBooleanExtra("has_disease_info", false);
        String symptom = getIntent().getStringExtra("symptom");
        String solution = getIntent().getStringExtra("solution");
        String imagePath = getIntent().getStringExtra("image_path");
        Uri imageUri = getIntent().getParcelableExtra("image_uri");

        loadScannedImage(imagePath, imageUri);

        // Hiển thị confidence
        if (tvHealthyConfidence != null) {
            tvHealthyConfidence.setText("Độ tin cậy: " + String.format("%.1f", confidence * 100) + "%");
        }

        // Phân loại thông báo dựa trên kết quả
        if (disease != null) {
            String lowerDisease = disease.toLowerCase();
            
            if (lowerDisease.contains("khỏe") || lowerDisease.contains("healthy")) {
                // Trường hợp cây khỏe mạnh
                if (tvTitle != null) {
                    tvTitle.setText("Cây khỏe mạnh!");
                }
                if (tvMessage != null) {
                    // Nếu có thông tin từ DB, hiển thị
                    if (hasDiseaseInfo && (symptom != null || solution != null)) {
                        StringBuilder msg = new StringBuilder();
                        msg.append("Chúc mừng! Cây của bạn đang trong tình trạng tốt.\n\n");
                        if (symptom != null && !symptom.isEmpty()) {
                            msg.append("Tình trạng: ").append(symptom).append("\n\n");
                        }
                        if (solution != null && !solution.isEmpty()) {
                            msg.append("Khuyến nghị: ").append(solution);
                        }
                        tvMessage.setText(msg.toString());
                    } else {
                        tvMessage.setText("Chúc mừng! Cây của bạn đang trong tình trạng tốt. " +
                                "Không phát hiện dấu hiệu bệnh hại trên lá cây.");
                    }
                }
                Toast.makeText(this, "Cây khỏe mạnh - Không phát hiện bệnh", Toast.LENGTH_LONG).show();
                
            } else if (lowerDisease.contains("không") || lowerDisease.contains("unknown") || 
                       lowerDisease.contains("không xác định")) {
                // Trường hợp không xác định được
                if (tvTitle != null) {
                    tvTitle.setText("Không xác định được bệnh");
                }
                if (tvMessage != null) {
                    tvMessage.setText("Xin lỗi, hệ thống không thể nhận diện bệnh từ ảnh này. " +
                            "Vui lòng thử lại với:\n\n" +
                            "• Ảnh rõ nét hơn\n" +
                            "• Lá cây ở trung tâm ảnh\n" +
                            "• Đủ ánh sáng, không bị che khuất\n" +
                            "• Gần hơn để thấy rõ chi tiết bệnh");
                }
                Toast.makeText(this, "Không thể nhận diện - Vui lòng thử lại", Toast.LENGTH_LONG).show();
                
            } else {
                // Các trường hợp khác - hiển thị tên bệnh
                if (tvTitle != null) {
                    tvTitle.setText("Kết quả: " + disease);
                }
                if (tvMessage != null) {
                    StringBuilder msg = new StringBuilder();
                    msg.append("Chẩn đoán hoàn tất. Loại cây: ").append(plant != null ? plant : "Không xác định");
                    
                    if (hasDiseaseInfo) {
                        if (symptom != null && !symptom.isEmpty()) {
                            msg.append("\n\nTriệu chứng: ").append(symptom);
                        }
                        if (solution != null && !solution.isEmpty()) {
                            msg.append("\n\nGiải pháp: ").append(solution);
                        }
                    }
                    tvMessage.setText(msg.toString());
                }
            }
        } else {
            // Không có thông tin bệnh
            if (tvTitle != null) {
                tvTitle.setText("Không có kết quả");
            }
            if (tvMessage != null) {
                tvMessage.setText("Không thể nhận diện bệnh từ ảnh này. Vui lòng thử lại.");
            }
        }

        // Setup button listener
        btnBackToScan.setOnClickListener(v -> {
            Intent intent = new Intent(UnknownDiseaseActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.putExtra("navigate_to", "scan");
            startActivity(intent);
            finish();
        });
    }

    private void loadScannedImage(String imagePath, Uri imageUri) {
        if (ivScannedImage == null) return;
        if (imageUri != null) {
            Glide.with(this)
                    .load(imageUri)
                    .placeholder(R.drawable.ic_plant_logo)
                    .error(R.drawable.ic_plant_logo)
                    .centerCrop()
                    .into(ivScannedImage);
            return;
        }
        if (imagePath != null && !imagePath.isEmpty()) {
            Glide.with(this)
                    .load(imagePath)
                    .placeholder(R.drawable.ic_plant_logo)
                    .error(R.drawable.ic_plant_logo)
                    .centerCrop()
                    .into(ivScannedImage);
            return;
        }
        ivScannedImage.setImageResource(R.drawable.ic_plant_logo);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
