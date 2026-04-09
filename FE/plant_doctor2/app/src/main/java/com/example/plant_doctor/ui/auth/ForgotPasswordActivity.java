package com.example.plant_doctor.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.plant_doctor.R;
import com.example.plant_doctor.utils.Validator;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;
    private MaterialButton btnSendReset;
    private ProgressBar progressBar;
    private TextView tvBackToLogin, tvBackToLoginBottom;
    private LinearLayout llSuccessMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        initViews();
        setupListeners();
        setupTextWatchers();
    }

    private void initViews() {
        tilEmail = findViewById(R.id.tilEmail);
        etEmail = findViewById(R.id.etEmail);
        btnSendReset = findViewById(R.id.btnSendReset);
        progressBar = findViewById(R.id.progressBar);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);
        
        // Initialize success message container if exists in layout
        llSuccessMessage = findViewById(R.id.llSuccessMessage);
    }

    private void setupListeners() {
        // Send reset link button
        btnSendReset.setOnClickListener(v -> {
            if (validateEmailInput()) {
                sendPasswordResetLink();
            }
        });

        // Back to login (top button)
        tvBackToLogin.setOnClickListener(v -> {
            navigateToLogin();
        });

        // Back to login (bottom text)
        if (tvBackToLoginBottom != null) {
            tvBackToLoginBottom.setOnClickListener(v -> {
                navigateToLogin();
            });
        }
    }

    private void setupTextWatchers() {
        // Email text watcher for real-time validation
        etEmail.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(android.text.Editable s) {
                if (s.length() > 0 && !Validator.isValidEmail(s.toString())) {
                    tilEmail.setError("Email không hợp lệ");
                } else {
                    tilEmail.setError(null);
                }
            }
        });
    }

    /**
     * Validates email input
     */
    private boolean validateEmailInput() {
        boolean isEmailValid = Validator.validateEmail(etEmail, "Vui lòng nhập email hợp lệ");
        
        if (isEmailValid) {
            // Additional validation for specific email domains if needed
            String email = etEmail.getText().toString().trim();
            if (isDisposableEmail(email)) {
                tilEmail.setError("Vui lòng sử dụng email cá nhân, không dùng email tạm thời");
                return false;
            }
        }
        
        return isEmailValid;
    }

    /**
     * Checks if email is from disposable email service
     */
    private boolean isDisposableEmail(String email) {
        String[] disposableDomains = {
            "10minutemail.com", "tempmail.org", "guerrillamail.com",
            "mailinator.com", "yopmail.com", "tempmail.org"
        };
        
        String domain = email.substring(email.indexOf("@") + 1).toLowerCase();
        for (String disposable : disposableDomains) {
            if (domain.contains(disposable)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Sends password reset link
     */
    private void sendPasswordResetLink() {
        String email = etEmail.getText().toString().trim();
        
        // Show loading state
        showLoading(true);
        
        // Disable button to prevent multiple clicks
        btnSendReset.setEnabled(false);
        btnSendReset.setText("Đang gửi...");
        
        // Simulate API call with delay
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            try {
                // Simulate API response
                boolean isEmailSent = simulatePasswordResetAPI(email);
                
                if (isEmailSent) {
                    showSuccessMessage();
                } else {
                    showError("Email không tồn tại trong hệ thống");
                }
                
            } catch (Exception e) {
                showError("Lỗi khi gửi email: " + e.getMessage());
            } finally {
                showLoading(false);
                btnSendReset.setEnabled(true);
                btnSendReset.setText("Gửi Liên Kết Đặt Lại");
            }
        }, 2000); // 2 second delay to simulate network call
    }

    /**
     * Simulates password reset API call
     */
    private boolean simulatePasswordResetAPI(String email) {
        // In real app, this would be an actual API call
        // For demo, we'll simulate different responses based on email
        
        // Simulate API failure for certain emails
        if (email.contains("error") || email.contains("test")) {
            return false; // Email not found
        }
        
        // Simulate API success for other emails
        return true;
    }

    /**
     * Shows loading state
     */
    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        
        // Disable/enable input fields during loading
        etEmail.setEnabled(!show);
        btnSendReset.setEnabled(!show);
    }

    /**
     * Shows success message
     */
    private void showSuccessMessage() {
        // Hide form elements
        tilEmail.setVisibility(View.GONE);
        btnSendReset.setVisibility(View.GONE);
        
        // Show success message
        if (llSuccessMessage != null) {
            llSuccessMessage.setVisibility(View.VISIBLE);
        } else {
            // Fallback if success container not in layout
            Toast.makeText(this, "Liên kết đặt lại mật khẩu đã được gửi!", Toast.LENGTH_LONG).show();
            
            // Auto-navigate to login after 3 seconds
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                navigateToLogin();
            }, 3000);
        }
        
        // Show success toast
        Toast.makeText(this, "Vui lòng kiểm tra email của bạn", Toast.LENGTH_SHORT).show();
    }

    /**
     * Shows error message
     */
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        
        // Shake animation for error feedback
        if (tilEmail != null) {
            tilEmail.startAnimation(android.view.animation.AnimationUtils.loadAnimation(
                this, R.anim.shake));
        }
    }

    /**
     * Navigates back to login screen
     */
    private void navigateToLogin() {
        Intent intent = new Intent(ForgotPasswordActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Handles back press
     */
    @Override
    public void onBackPressed() {
        navigateToLogin();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up any resources
        if (progressBar != null) {
            progressBar.clearAnimation();
        }
    }
}
