package com.example.plant_doctor.ui.settings;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.plant_doctor.R;

public class ChangePasswordActivity extends AppCompatActivity {

    EditText etOldPass, etNewPass, etConfirmPass;
    Button btnUpdate;
    ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        etOldPass = findViewById(R.id.etOldPassword);
        etNewPass = findViewById(R.id.etNewPassword);
        etConfirmPass = findViewById(R.id.etConfirmPassword);
        btnUpdate = findViewById(R.id.btnUpdatePassword);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        btnUpdate.setOnClickListener(v -> {

            String oldPass = etOldPass.getText().toString();
            String newPass = etNewPass.getText().toString();
            String confirm = etConfirmPass.getText().toString();

            if (TextUtils.isEmpty(oldPass) ||
                    TextUtils.isEmpty(newPass) ||
                    TextUtils.isEmpty(confirm)) {

                Toast.makeText(this,"Nhập đầy đủ thông tin",Toast.LENGTH_SHORT).show();
                return;
            }

            if (!newPass.equals(confirm)) {
                Toast.makeText(this,"Mật khẩu không khớp",Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this,"Đổi mật khẩu thành công",Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}