package com.example.plant_doctor.ui.feedback;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.plant_doctor.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class FeedbackActivity extends AppCompatActivity {

    private RadioGroup rgFeedbackType;
    private TextInputEditText etTitle, etMessage, etEmail;
    private MaterialButton btnSend, btnCancel;
    private ImageButton btnBack;
    private ImageView ivStar1, ivStar2, ivStar3, ivStar4, ivStar5;
    private TextView tvRatingText;
    private int currentRating = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        rgFeedbackType = findViewById(R.id.rgFeedbackType);
        etTitle = findViewById(R.id.etTitle);
        etMessage = findViewById(R.id.etMessage);
        etEmail = findViewById(R.id.etEmail);
        btnSend = findViewById(R.id.btnSend);
        btnCancel = findViewById(R.id.btnCancel);
        btnBack = findViewById(R.id.btnBack);
        tvRatingText = findViewById(R.id.tvRatingText);

        // Initialize star rating
        ivStar1 = findViewById(R.id.ivStar1);
        ivStar2 = findViewById(R.id.ivStar2);
        ivStar3 = findViewById(R.id.ivStar3);
        ivStar4 = findViewById(R.id.ivStar4);
        ivStar5 = findViewById(R.id.ivStar5);

        setupStarRating();

        btnBack.setOnClickListener(v -> finish());

        btnSend.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String message = etMessage.getText().toString().trim();
            String email = etEmail.getText().toString().trim();

            if (currentRating == 0) {
                Toast.makeText(this, "Vui lòng chọn đánh giá sao", Toast.LENGTH_SHORT).show();
                return;
            }

            if (message.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập nội dung phản hồi", Toast.LENGTH_SHORT).show();
                return;
            }

            // TODO: Implement actual feedback sending logic
            String feedbackInfo = "Đánh giá: " + currentRating + " sao\n" +
                                "Tiêu đề: " + title + "\n" +
                                "Email: " + email + "\n" +
                                "Nội dung: " + message;
            
            Toast.makeText(this, "Phản hồi đã được gửi thành công!", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnCancel.setOnClickListener(v -> finish());
    }

    private void setupStarRating() {
        ImageView[] stars = {ivStar1, ivStar2, ivStar3, ivStar4, ivStar5};

        for (int i = 0; i < stars.length; i++) {
            final int starPosition = i + 1;
            stars[i].setOnClickListener(v -> {
                currentRating = starPosition;
                updateStarDisplay();
                updateRatingText();
            });
        }
    }

    private void updateStarDisplay() {
        ImageView[] stars = {ivStar1, ivStar2, ivStar3, ivStar4, ivStar5};

        for (int i = 0; i < stars.length; i++) {
            if (i < currentRating) {
                stars[i].setImageResource(android.R.drawable.btn_star_big_on);
            } else {
                stars[i].setImageResource(android.R.drawable.btn_star_big_off);
            }
        }
    }

    private void updateRatingText() {
        String ratingText;
        switch (currentRating) {
            case 1:
                ratingText = "Rất không hài lòng";
                break;
            case 2:
                ratingText = "Không hài lòng";
                break;
            case 3:
                ratingText = "Bình thường";
                break;
            case 4:
                ratingText = "Hài lòng";
                break;
            case 5:
                ratingText = "Rất hài lòng";
                break;
            default:
                ratingText = "Vui lòng chọn đánh giá";
                break;
        }
        tvRatingText.setText(ratingText);
    }
}
