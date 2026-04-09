package com.example.plant_doctor.ui.help;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.plant_doctor.R;
import com.example.plant_doctor.ui.feedback.FeedbackActivity;
import com.google.android.material.button.MaterialButton;

public class HelpActivity extends AppCompatActivity {

    private MaterialButton btnFeedback;
    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);

        btnFeedback = findViewById(R.id.btnFeedback);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        btnFeedback.setOnClickListener(v -> {
            Intent intent = new Intent(HelpActivity.this, FeedbackActivity.class);
            startActivity(intent);
        });
    }
}
