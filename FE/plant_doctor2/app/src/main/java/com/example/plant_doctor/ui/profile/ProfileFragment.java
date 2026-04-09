package com.example.plant_doctor.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.plant_doctor.R;
import com.example.plant_doctor.ui.settings.SettingsActivity;
import com.example.plant_doctor.ui.settings.ChangePasswordActivity;
import com.example.plant_doctor.ui.settings.AboutActivity;
import com.example.plant_doctor.ui.help.HelpActivity;
import com.example.plant_doctor.data.model.ScanHistory;
import com.example.plant_doctor.data.remote.PlantApiClient;
import com.example.plant_doctor.data.remote.PlantApiService;
import com.example.plant_doctor.utils.SharedPrefManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private ImageView ivAvatar;
    private TextView tvName, tvEmail, tvScanCount, tvDiseaseCount, tvHealthyCount;
    private com.google.android.material.button.MaterialButton btnLogout;
    private LinearLayout btnEditProfile, btnHelp, btnAbout;
    private PlantApiService apiService;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        ivAvatar = view.findViewById(R.id.ivAvatar);
        tvName = view.findViewById(R.id.tvName);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvScanCount = view.findViewById(R.id.tvScanCount);
        tvDiseaseCount = view.findViewById(R.id.tvDiseaseCount);
        tvHealthyCount = view.findViewById(R.id.tvHealthyCount);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnEditProfile = view.findViewById(R.id.btnEditProfile);
        btnHelp = view.findViewById(R.id.btnHelp);
        btnAbout = view.findViewById(R.id.btnAbout);

        apiService = PlantApiClient.getAuthApiService(requireContext());

        // Load real user data
        loadUserData();
        // loadStats() - temporarily disabled to hide scan history section
        loadStats();

        // Click listeners
        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ChangePasswordActivity.class);
            startActivity(intent);
        });

        btnHelp.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), HelpActivity.class);
            startActivity(intent);
        });

        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AboutActivity.class);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            performLogout();
        });

        return view;
    }

    private void performLogout() {
        // Show confirmation dialog
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc chắn muốn đăng xuất?")
                .setPositiveButton("Đăng xuất", (dialog, which) -> {
                    // Clear any saved user data (if using SharedPreferences)
                    clearUserData();
                    
                    // Navigate to LoginActivity
                    Intent intent = new Intent(getActivity(), com.example.plant_doctor.ui.auth.LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    requireActivity().finish();
                    
                    Toast.makeText(getContext(), "Đăng xuất thành công", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void clearUserData() {
        // Clear SharedPreferences using SharedPrefManager
        SharedPrefManager.getInstance(requireContext()).clear();
        
        // If using Google Sign-In, also sign out from Google
        try {
            com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(requireActivity(), 
                new com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(
                    com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN).build())
                .signOut();
        } catch (Exception e) {
            // Ignore if Google Sign-In is not configured
        }
    }

    private void loadUserData() {
        // Lấy thông tin user từ SharedPreferences
        SharedPrefManager pref = SharedPrefManager.getInstance(requireContext());
        String name = pref.getName();
        String email = pref.getEmail();
        
        tvName.setText(name != null ? name : "Người dùng");
        tvEmail.setText(email != null ? email : "email@example.com");
        
        // Gọi API để lấy thông tin user mới nhất
        Call<com.example.plant_doctor.data.model.Token.User> call = apiService.getProfile();
        call.enqueue(new Callback<com.example.plant_doctor.data.model.Token.User>() {
            @Override
            public void onResponse(Call<com.example.plant_doctor.data.model.Token.User> call, 
                                   Response<com.example.plant_doctor.data.model.Token.User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.example.plant_doctor.data.model.Token.User user = response.body();
                    tvName.setText(user.getName() != null ? user.getName() : "Người dùng");
                    tvEmail.setText(user.getEmail() != null ? user.getEmail() : "email@example.com");
                    
                    // Lưu vào SharedPreferences
                    pref.saveUser(user, pref.getToken());
                }
            }

            @Override
            public void onFailure(Call<com.example.plant_doctor.data.model.Token.User> call, Throwable t) {
                // Giữ dữ liệu từ SharedPreferences nếu API lỗi
            }
        });
    }

    private void loadStats() {
        Call<List<ScanHistory>> call = apiService.getScanHistory();
        call.enqueue(new Callback<List<ScanHistory>>() {
            @Override
            public void onResponse(Call<List<ScanHistory>> call, Response<List<ScanHistory>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ScanHistory> history = response.body();
                    int totalScans = history.size();
                    
                    // Đếm số bệnh phát hiện (có disease_name khác "Không phát hiện bệnh" hoặc "Healthy")
                    int diseaseCount = 0;
                    int healthyCount = 0;
                    
                    for (ScanHistory scan : history) {
                        String diseaseName = scan.getDiseaseName();
                        String diseaseNameLower = diseaseName != null ? diseaseName.toLowerCase() : "";
                        // Check for disease indicators (not healthy)
                        if (!diseaseNameLower.contains("không") && 
                            !diseaseNameLower.contains("healthy") &&
                            !diseaseNameLower.contains("khỏe") &&  // With Vietnamese accent
                            !diseaseNameLower.contains("khoe") &&  // Without accent (fallback)
                            !diseaseNameLower.contains("mạnh")) {  // "Khỏe mạnh"
                            diseaseCount++;
                        } else {
                            healthyCount++;
                        }
                    }
                    
                    tvScanCount.setText(String.valueOf(totalScans));
                    tvDiseaseCount.setText(String.valueOf(diseaseCount));
                    tvHealthyCount.setText(String.valueOf(healthyCount));
                } else {
                    tvScanCount.setText("0");
                    tvDiseaseCount.setText("0");
                    tvHealthyCount.setText("0");
                }
            }

            @Override
            public void onFailure(Call<List<ScanHistory>> call, Throwable t) {
                tvScanCount.setText("0");
                tvDiseaseCount.setText("0");
                tvHealthyCount.setText("0");
            }
        });
    }
}