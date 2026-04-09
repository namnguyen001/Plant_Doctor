package com.example.plant_doctor.ui.history;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.plant_doctor.R;
import com.example.plant_doctor.data.model.ScanHistory;
import com.example.plant_doctor.data.remote.PlantApiClient;
import com.example.plant_doctor.data.remote.PlantApiService;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistoryFragment extends Fragment {

    private RecyclerView recyclerView;
    private ScanHistoryAdapter adapter;
    private List<ScanHistory> historyList;
    private PlantApiService apiService;
    private MaterialButton btnSelectMode;
    private MaterialButton btnDeleteSelected;
    private CheckBox cbSelectAll;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewHistory);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        btnSelectMode = view.findViewById(R.id.btnSelectMode);
        btnDeleteSelected = view.findViewById(R.id.btnDeleteSelected);
        cbSelectAll = view.findViewById(R.id.cbSelectAll);

        // Initialize empty list and API service (with auth)
        historyList = new ArrayList<>();
        apiService = PlantApiClient.getAuthApiService(requireContext());
        
        // Dùng adapter có load thumbnail + truyền đủ extras (bao gồm image) sang màn chi tiết
        adapter = new ScanHistoryAdapter(historyList);
        
        recyclerView.setAdapter(adapter);

        btnSelectMode.setOnClickListener(v -> toggleSelectionMode());
        cbSelectAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!adapter.isSelectionMode()) return;
            if (isChecked) adapter.selectAll();
            else adapter.clearSelection();
            updateDeleteButtonText();
        });
        btnDeleteSelected.setOnClickListener(v -> deleteSelected());

        // Load data from API
        loadHistoryFromAPI();

        return view;
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // Reload history when returning to this fragment
        loadHistoryFromAPI();
    }
    
    private void loadHistoryFromAPI() {
        Call<List<ScanHistory>> call = apiService.getScanHistory();
        call.enqueue(new Callback<List<ScanHistory>>() {
            @Override
            public void onResponse(Call<List<ScanHistory>> call, Response<List<ScanHistory>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    historyList.clear();
                    historyList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    // Nếu đang ở selection mode thì giữ UI nhất quán
                    if (adapter.isSelectionMode()) {
                        cbSelectAll.setChecked(false);
                        adapter.clearSelection();
                        updateDeleteButtonText();
                    }
                } else {
                    Toast.makeText(getContext(), "Không thể tải lịch sử", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ScanHistory>> call, Throwable t) {
                Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void toggleSelectionMode() {
        boolean enable = !adapter.isSelectionMode();
        adapter.setSelectionMode(enable);
        cbSelectAll.setVisibility(enable ? View.VISIBLE : View.GONE);
        btnDeleteSelected.setVisibility(enable ? View.VISIBLE : View.GONE);
        btnSelectMode.setText(enable ? "Hủy" : "Xóa");
        cbSelectAll.setChecked(false);
        updateDeleteButtonText();
    }

    private void updateDeleteButtonText() {
        if (btnDeleteSelected == null) return;
        int count = adapter.getSelectedCount();
        btnDeleteSelected.setText(count > 0 ? ("Xóa đã chọn (" + count + ")") : "Xóa đã chọn");
        if (historyList == null || historyList.isEmpty()) {
            btnDeleteSelected.setEnabled(false);
        } else {
            btnDeleteSelected.setEnabled(count > 0);
        }
    }

    private void deleteSelected() {
        if (!adapter.isSelectionMode()) return;

        // Check if history is empty
        if (historyList == null || historyList.isEmpty()) {
            Toast.makeText(getContext(), "Lịch sử trống, không có gì để xóa", Toast.LENGTH_SHORT).show();
            return;
        }

        // Nếu chọn tất cả -> dùng endpoint clearHistory
        if (cbSelectAll.isChecked()) {
            apiService.clearHistory().enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(getContext(), "Đã xóa toàn bộ lịch sử", Toast.LENGTH_SHORT).show();
                        toggleSelectionMode();
                        loadHistoryFromAPI();
                    } else {
                        Toast.makeText(getContext(), "Không thể xóa lịch sử", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
            return;
        }

        Set<String> selected = adapter.getSelectedIds();
        if (selected.isEmpty()) {
            Toast.makeText(getContext(), "Chưa chọn mục nào", Toast.LENGTH_SHORT).show();
            return;
        }

        final int total = selected.size();
        final int[] done = {0};
        final int[] ok = {0};

        for (String id : selected) {
            apiService.deleteHistory(id).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    done[0]++;
                    if (response.isSuccessful()) ok[0]++;
                    if (done[0] == total) {
                        Toast.makeText(getContext(), "Đã xóa " + ok[0] + "/" + total, Toast.LENGTH_SHORT).show();
                        toggleSelectionMode();
                        loadHistoryFromAPI();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    done[0]++;
                    if (done[0] == total) {
                        Toast.makeText(getContext(), "Đã xóa " + ok[0] + "/" + total, Toast.LENGTH_SHORT).show();
                        toggleSelectionMode();
                        loadHistoryFromAPI();
                    }
                }
            });
        }
    }
}