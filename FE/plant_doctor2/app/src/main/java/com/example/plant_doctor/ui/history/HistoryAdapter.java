package com.example.plant_doctor.ui.history;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.plant_doctor.R;
import com.example.plant_doctor.data.model.ScanHistory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private List<ScanHistory> scanHistoryList;
    private OnItemClickListener listener;
    
    // Map English plant names to Vietnamese
    private static final Map<String, String> PLANT_NAME_MAP = new HashMap<>();
    static {
        PLANT_NAME_MAP.put("rice", "Lúa");
        PLANT_NAME_MAP.put("corn", "Ngô");
        PLANT_NAME_MAP.put("tomato", "Cà chua");
    }

    public interface OnItemClickListener {
        void onItemClick(ScanHistory scanHistory);
    }

    public HistoryAdapter(List<ScanHistory> scanHistoryList, OnItemClickListener listener) {
        this.scanHistoryList = scanHistoryList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_scan_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ScanHistory scanHistory = scanHistoryList.get(position);
        
        // Translate plant name to Vietnamese
        String plantName = scanHistory.getPlant();
        String plantNameVi = PLANT_NAME_MAP.getOrDefault(plantName != null ? plantName.toLowerCase() : "", plantName);
        holder.tvPlantName.setText("Cây: " + plantNameVi);
        
        holder.tvResult.setText("Kết quả: " + scanHistory.getDiseaseName());
        holder.tvDateTime.setText(scanHistory.getCreatedAt());
        holder.tvRecommendation.setText("Gợi ý: " + scanHistory.getSolution());
        
        // Set color based on result - check for healthy indicators including accented Vietnamese
        String diseaseName = scanHistory.getDiseaseName().toLowerCase();
        if (diseaseName.equals("cây khỏe mạnh") || 
            diseaseName.contains("healthy") ||
            diseaseName.contains("khỏe") ||  // With Vietnamese accent
            diseaseName.contains("khoe")) {  // Without accent (fallback)
            holder.tvResult.setTextColor(holder.itemView.getContext().getResources().getColor(com.example.plant_doctor.R.color.success));
        } else {
            holder.tvResult.setTextColor(holder.itemView.getContext().getResources().getColor(com.example.plant_doctor.R.color.warning));
        }
        
        // Set click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(scanHistory);
            }
        });
    }

    @Override
    public int getItemCount() {
        return scanHistoryList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPlantName, tvResult, tvDateTime, tvRecommendation;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPlantName = itemView.findViewById(R.id.tvPlantName);
            tvResult = itemView.findViewById(R.id.tvResult);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvRecommendation = itemView.findViewById(R.id.tvRecommendation);
        }
    }
}
