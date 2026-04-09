package com.example.plant_doctor.ui.history;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.plant_doctor.R;
import com.example.plant_doctor.data.model.ScanHistory;
import com.example.plant_doctor.data.remote.PlantApiClient;
import com.example.plant_doctor.data.remote.PlantApiService;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScanHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerViewHistory;
    private LinearLayout layoutEmptyState;
    private TextView tvTotalScans, tvDiseasesFound, tvHealthyPlants;
    private MaterialButton btnClearHistory;
    private ImageButton btnBack;
    private ScanHistoryAdapter adapter;
    private List<ScanHistory> scanHistoryList;
    private PlantApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan_history);

        initViews();
        setupRecyclerView();
        loadHistoryFromAPI();
    }

    private void initViews() {
        recyclerViewHistory = findViewById(R.id.recyclerViewHistory);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        tvTotalScans = findViewById(R.id.tvTotalScans);
        tvDiseasesFound = findViewById(R.id.tvDiseasesFound);
        tvHealthyPlants = findViewById(R.id.tvHealthyPlants);
        btnClearHistory = findViewById(R.id.btnClearHistory);
        btnBack = findViewById(R.id.btnBack);
        apiService = PlantApiClient.getAuthApiService(this);

        btnBack.setOnClickListener(v -> finish());
        btnClearHistory.setOnClickListener(v -> clearHistory());
    }

    private void setupRecyclerView() {
        scanHistoryList = new ArrayList<>();
        adapter = new ScanHistoryAdapter(scanHistoryList);
        recyclerViewHistory.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewHistory.setAdapter(adapter);
    }

    private void loadHistoryFromAPI() {
        Call<List<ScanHistory>> call = apiService.getScanHistory();
        call.enqueue(new Callback<List<ScanHistory>>() {
            @Override
            public void onResponse(Call<List<ScanHistory>> call, Response<List<ScanHistory>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    scanHistoryList.clear();
                    scanHistoryList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    updateStats();
                    updateEmptyState();
                } else {
                    Toast.makeText(ScanHistoryActivity.this, "Không thể tải lịch sử", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ScanHistory>> call, Throwable t) {
                Toast.makeText(ScanHistoryActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateStats() {
        int totalScans = scanHistoryList.size();
        int diseasesFound = 0;
        int healthyPlants = 0;

        for (ScanHistory scan : scanHistoryList) {
            if (scan.getResult() != null && scan.getResult().getDiseaseName() != null) {
                if (scan.getResult().getDiseaseName().toLowerCase().contains("khỏe mạnh") || 
                    scan.getResult().getDiseaseName().toLowerCase().contains("healthy")) {
                    healthyPlants++;
                } else {
                    diseasesFound++;
                }
            }
        }

        tvTotalScans.setText(String.valueOf(totalScans));
        tvDiseasesFound.setText(String.valueOf(diseasesFound));
        tvHealthyPlants.setText(String.valueOf(healthyPlants));
    }

    private void updateEmptyState() {
        if (scanHistoryList.isEmpty()) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            recyclerViewHistory.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            recyclerViewHistory.setVisibility(View.VISIBLE);
        }
    }

    private void clearHistory() {
        Call<Void> call = apiService.clearHistory();
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    scanHistoryList.clear();
                    adapter.notifyDataSetChanged();
                    updateEmptyState();
                    updateStats();
                    Toast.makeText(ScanHistoryActivity.this, "Đã xóa lịch sử quét", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ScanHistoryActivity.this, "Không thể xóa lịch sử", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(ScanHistoryActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
