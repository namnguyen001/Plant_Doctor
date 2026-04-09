package com.example.plant_doctor.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.plant_doctor.MainActivity;
import com.example.plant_doctor.R;
import com.example.plant_doctor.data.model.Token;
import com.example.plant_doctor.data.remote.PlantApiClient;
import com.example.plant_doctor.data.remote.PlantApiService;
import com.example.plant_doctor.utils.Validator;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.io.IOException;

public class RegisterActivity extends AppCompatActivity {

    private MaterialButton btnRegister, btnGoogleRegister;
    private TextView tvGoToLogin, tvTabLogin;
    private TextInputEditText etName, etEmail, etPassword, etConfirmPassword;
    private PlantApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize API service
        apiService = PlantApiClient.getApiService();

        initViews();
        setupListeners();
    }

    private void initViews() {
        btnRegister = findViewById(R.id.btnRegister);
        btnGoogleRegister = findViewById(R.id.btnGoogleRegister);
        tvGoToLogin = findViewById(R.id.tvGoToLogin);
        tvTabLogin = findViewById(R.id.tvTabLogin);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
    }

    private void setupListeners() {
        // Add text watchers for real-time validation
        setupTextWatchers();
        
        // Register button
        btnRegister.setOnClickListener(v -> {
            if (validateRegistrationForm()) {
                performRegistration();
            }
        });

        // Google register (placeholder)
        btnGoogleRegister.setOnClickListener(v -> {
            Toast.makeText(this, "Đăng ký Google sắp ra mắt", Toast.LENGTH_SHORT).show();
        });

        // Navigate to Login via bottom text
        tvGoToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });

        // Navigate to Login via tab
        tvTabLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }
    
    private void setupTextWatchers() {
        // Name text watcher for real-time validation
        etName.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            
            @Override
            public void afterTextChanged(android.text.Editable s) {
                if (s.length() > 0 && !Validator.isValidName(s.toString())) {
                    etName.setError("Tên không hợp lệ");
                } else {
                    Validator.clearError(etName);
                }
            }
        });
        
        // Email text watcher for real-time validation
        etEmail.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            
            @Override
            public void afterTextChanged(android.text.Editable s) {
                if (s.length() > 0 && !Validator.isValidEmail(s.toString())) {
                    etEmail.setError("Email không hợp lệ");
                } else {
                    Validator.clearError(etEmail);
                }
            }
        });
        
        // Password text watcher for real-time validation
        etPassword.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            
            @Override
            public void afterTextChanged(android.text.Editable s) {
                if (s.length() > 0 && !Validator.isValidPassword(s.toString())) {
                    etPassword.setError(Validator.getPasswordRequirements());
                } else {
                    Validator.clearError(etPassword);
                }
            }
        });
        
        // Confirm password text watcher for real-time validation
        etConfirmPassword.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            
            @Override
            public void afterTextChanged(android.text.Editable s) {
                String password = etPassword.getText().toString().trim();
                if (s.length() > 0 && !Validator.doPasswordsMatch(password, s.toString())) {
                    etConfirmPassword.setError("Mật khẩu không khớp");
                } else {
                    Validator.clearError(etConfirmPassword);
                }
            }
        });
    }
    
    private boolean validateRegistrationForm() {
        boolean isNameValid = Validator.validateName(etName, "Tên không hợp lệ");
        boolean isEmailValid = Validator.validateEmail(etEmail, "Email không hợp lệ");
        boolean isPasswordValid = Validator.validatePassword(etPassword, Validator.getPasswordRequirements());
        boolean isConfirmValid = Validator.validatePasswordConfirmation(
            etPassword, etConfirmPassword, "Mật khẩu không khớp"
        );
        
        return isNameValid && isEmailValid && isPasswordValid && isConfirmValid;
    }
    
    private void performRegistration() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        
        // Show loading state
        btnRegister.setEnabled(false);
        btnRegister.setText("Đang đăng ký...");
        Toast.makeText(this, "Đang xử lý đăng ký...", Toast.LENGTH_SHORT).show();
        
        // Call API to register
        Call<Token> call = apiService.register(name, email, password);
        call.enqueue(new Callback<Token>() {
            @Override
            public void onResponse(Call<Token> call, Response<Token> response) {
                btnRegister.setEnabled(true);
                btnRegister.setText("Đăng ký");
                
                if (response.isSuccessful() && response.body() != null) {
                    Token token = response.body();
                    Toast.makeText(RegisterActivity.this, 
                        "Đăng ký thành công! Vui lòng đăng nhập.", Toast.LENGTH_SHORT).show();
                    
                    // Navigate to LoginActivity after successful registration
                    Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                    intent.putExtra("registered_email", email);
                    startActivity(intent);
                    finish();
                } else {
                    // Handle error
                    String serverDetail = "";
                    try {
                        if (response.errorBody() != null) {
                            serverDetail = response.errorBody().string();
                        }
                    } catch (IOException ignored) {}

                    String errorMsg = "Đăng ký thất bại (HTTP " + response.code() + ")";
                    if (response.code() == 400) errorMsg = "Email đã được sử dụng";
                    Toast.makeText(RegisterActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                    if (serverDetail != null && !serverDetail.isEmpty()) {
                        Toast.makeText(RegisterActivity.this, serverDetail, Toast.LENGTH_LONG).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<Token> call, Throwable t) {
                btnRegister.setEnabled(true);
                btnRegister.setText("Đăng ký");
                Toast.makeText(RegisterActivity.this, 
                    "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}