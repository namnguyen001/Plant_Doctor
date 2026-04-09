package com.example.plant_doctor.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.plant_doctor.MainActivity;
import com.example.plant_doctor.R;
import com.example.plant_doctor.utils.Validator;
import com.example.plant_doctor.data.model.Token;
import com.example.plant_doctor.data.remote.PlantApiClient;
import com.example.plant_doctor.data.remote.PlantApiService;
import com.example.plant_doctor.utils.SharedPrefManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.io.IOException;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private MaterialButton btnLogin, btnGoogleLogin;
    private TextView tvGoToRegister, tvTabRegister, tvForgotPassword;
    private TextInputEditText etEmail, etPassword;
    private GoogleSignInClient googleSignInClient;
    private static final int RC_SIGN_IN = 9001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initViews();
        
        // Check if coming from registration - pre-fill email
        String registeredEmail = getIntent().getStringExtra("registered_email");
        if (registeredEmail != null && !registeredEmail.isEmpty()) {
            etEmail.setText(registeredEmail);
            Toast.makeText(this, "Đăng ký thành công! Vui lòng đăng nhập.", Toast.LENGTH_SHORT).show();
        }
        
        setupGoogleSignIn();
        setupListeners();
    }

    private void setupGoogleSignIn() {
        // Configure Google Sign In
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestProfile()
                .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);
    }

    private void initViews() {
        btnLogin = findViewById(R.id.btnLogin);
        btnGoogleLogin = findViewById(R.id.btnGoogleLogin);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);
        tvTabRegister = findViewById(R.id.tvTabRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
    }

    private void setupListeners() {
        // Add text watchers for real-time validation
        setupTextWatchers();
        
        // Login button - open MainActivity
        btnLogin.setOnClickListener(v -> {
            if (validateLoginForm()) {
                performLogin();
            }
        });

        // Google login
        btnGoogleLogin.setOnClickListener(v -> {
            signInWithGoogle();
        });

        // Navigate to Register via bottom text
        tvGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        // Navigate to Register via tab
        tvTabRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        // Forgot password
        tvForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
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
                if (s.length() > 0 && s.length() < 6) {
                    etPassword.setError("Mật khẩu phải có ít nhất 6 ký tự");
                } else {
                    Validator.clearError(etPassword);
                }
            }
        });
    }
    
    private boolean validateLoginForm() {
        boolean isEmailValid = Validator.validateEmail(etEmail, "Email không hợp lệ");
        boolean isPasswordValid = Validator.validateNotEmpty(etPassword, "Vui lòng nhập mật khẩu");
        
        // Additional password validation
        String password = etPassword.getText().toString().trim();
        if (isPasswordValid && password.length() < 6) {
            etPassword.setError("Mật khẩu phải có ít nhất 6 ký tự");
            isPasswordValid = false;
        }
        
        return isEmailValid && isPasswordValid;
    }
    
    private void performLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        
        Toast.makeText(this, "Đang đăng nhập...", Toast.LENGTH_SHORT).show();
        btnLogin.setEnabled(false);
        btnLogin.setText("Đang đăng nhập...");
        
        // Gọi API đăng nhập
        PlantApiService apiService = PlantApiClient.getApiService();
        Call<Token> call = apiService.login(email, password);
        
        call.enqueue(new Callback<Token>() {
            @Override
            public void onResponse(Call<Token> call, Response<Token> response) {
                btnLogin.setEnabled(true);
                btnLogin.setText("Đăng nhập");
                
                if (response.isSuccessful() && response.body() != null) {
                    Token token = response.body();
                    
                    // Lưu token và thông tin user
                    SharedPrefManager.getInstance(LoginActivity.this)
                        .saveUser(token.getUser(), token.getAccessToken());
                    
                    Toast.makeText(LoginActivity.this, 
                        "Chào mừng " + token.getUser().getName() + "!", 
                        Toast.LENGTH_SHORT).show();
                    
                    // Chuyển sang MainActivity
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    intent.putExtra("user_email", token.getUser().getEmail());
                    intent.putExtra("login_method", "email");
                    startActivity(intent);
                    finish();
                } else {
                    String serverDetail = "";
                    try {
                        if (response.errorBody() != null) {
                            serverDetail = response.errorBody().string();
                        }
                    } catch (IOException ignored) {}

                    if (response.code() == 401) {
                        Toast.makeText(LoginActivity.this,
                                "Đăng nhập thất bại: Email hoặc mật khẩu không đúng",
                                Toast.LENGTH_LONG).show();
                    } else {
                        String base = PlantApiClient.getBaseUrl();
                        Toast.makeText(LoginActivity.this,
                                "Không đăng nhập được (HTTP " + response.code() + ")\n" +
                                        "Base URL: " + base + "\n" +
                                        (serverDetail != null && !serverDetail.isEmpty() ? serverDetail : ""),
                                Toast.LENGTH_LONG).show();
                    }
                }
            }
            
            @Override
            public void onFailure(Call<Token> call, Throwable t) {
                btnLogin.setEnabled(true);
                btnLogin.setText("Đăng nhập");
                Toast.makeText(LoginActivity.this, 
                    "Lỗi kết nối: " + t.getMessage(), 
                    Toast.LENGTH_LONG).show();
            }
        });
    }

    private void signInWithGoogle() {
        Intent signInIntent = googleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Result returned from launching the Intent from GoogleSignInClient.getSignInIntent(...);
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                // Google Sign In was successful, authenticate with Firebase
                GoogleSignInAccount account = task.getResult(ApiException.class);
                handleGoogleSignInSuccess(account);
            } catch (ApiException e) {
                // Google Sign In failed, update UI appropriately
                Toast.makeText(this, "Đăng nhập Google thất bại: " + e.getStatusCode(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void handleGoogleSignInSuccess(GoogleSignInAccount account) {
        // Get user information
        String displayName = account.getDisplayName();
        String email = account.getEmail();
        String id = account.getId();

        // Show success message
        Toast.makeText(this, "Chào mừng " + displayName + "!", Toast.LENGTH_SHORT).show();

        // Navigate to MainActivity
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.putExtra("user_name", displayName);
        intent.putExtra("user_email", email);
        intent.putExtra("login_method", "google");
        startActivity(intent);
        finish();
    }
}