package com.example.plant_doctor.ui.history;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.plant_doctor.R;
import com.example.plant_doctor.data.model.ScanHistory;
import com.example.plant_doctor.data.remote.PlantApiClient;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.Instant;
import java.time.ZoneId;

public class ScanHistoryAdapter extends RecyclerView.Adapter<ScanHistoryAdapter.ViewHolder> {

    private List<ScanHistory> scanHistoryList;
    private boolean selectionMode = false;
    private final Set<String> selectedIds = new HashSet<>();

    public ScanHistoryAdapter(List<ScanHistory> scanHistoryList) {
        this.scanHistoryList = scanHistoryList;
    }
    
    public void setSelectionMode(boolean enabled) {
        selectionMode = enabled;
        if (!selectionMode) {
            selectedIds.clear();
        }
        notifyDataSetChanged();
    }
    
    public boolean isSelectionMode() {
        return selectionMode;
    }
    
    public void selectAll() {
        selectedIds.clear();
        for (ScanHistory h : scanHistoryList) {
            if (h != null && h.getId() != null) {
                selectedIds.add(h.getId());
            }
        }
        notifyDataSetChanged();
    }
    
    public void clearSelection() {
        selectedIds.clear();
        notifyDataSetChanged();
    }
    
    public Set<String> getSelectedIds() {
        return new HashSet<>(selectedIds);
    }
    
    public int getSelectedCount() {
        return selectedIds.size();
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
        
        holder.tvPlantName.setText("Cây: " + toPlantNameVi(scanHistory.getPlant()));
        holder.tvResult.setText("Kết quả: " + scanHistory.getDiseaseName());
        holder.tvDateTime.setText(formatCreatedAt(scanHistory.getCreatedAt()));
        holder.tvRecommendation.setText("Gợi ý: " + (scanHistory.getSolution() != null && !scanHistory.getSolution().isEmpty() ? scanHistory.getSolution() : "Chưa có"));
        
        // Load ảnh bằng Glide
        String imageUrl = scanHistory.getImage();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            String fullUrl = imageUrl.startsWith("http") ? imageUrl : PlantApiClient.getBaseUrlWithoutApi() + imageUrl;
            Glide.with(holder.itemView.getContext())
                    .load(fullUrl)
                    .placeholder(R.drawable.ic_plant_logo)
                    .error(R.drawable.ic_plant_logo)
                    .centerCrop()
                    .into(holder.imgScan);
        } else {
            holder.imgScan.setImageResource(R.drawable.ic_plant_logo);
        }
        
        // Set color based on result
        if (scanHistory.getDiseaseName().equals("Cây khỏe mạnh") || scanHistory.getDiseaseName().toLowerCase().contains("healthy")) {
            holder.tvResult.setTextColor(holder.itemView.getContext().getResources().getColor(com.example.plant_doctor.R.color.success));
        } else {
            holder.tvResult.setTextColor(holder.itemView.getContext().getResources().getColor(com.example.plant_doctor.R.color.warning));
        }

        // Selection checkbox
        String id = scanHistory.getId();
        boolean checked = id != null && selectedIds.contains(id);
        holder.cbSelect.setVisibility(selectionMode ? View.VISIBLE : View.GONE);
        holder.cbSelect.setOnCheckedChangeListener(null);
        holder.cbSelect.setChecked(checked);
        holder.cbSelect.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (id == null) return;
            if (isChecked) selectedIds.add(id);
            else selectedIds.remove(id);
        });
        
        // Click listener: nếu đang chọn thì toggle checkbox, không thì xem chi tiết
        holder.itemView.setOnClickListener(v -> {
            if (selectionMode) {
                holder.cbSelect.performClick();
                return;
            }
            Intent intent = new Intent(holder.itemView.getContext(), ScanDetailActivity.class);
            intent.putExtra("scan_id", scanHistory.getId());
            intent.putExtra("plant", scanHistory.getPlant());
            intent.putExtra("disease_name", scanHistory.getDiseaseName());
            intent.putExtra("created_at", scanHistory.getCreatedAt());
            intent.putExtra("solution", scanHistory.getSolution());
            intent.putExtra("image", scanHistory.getImage());
            intent.putExtra("confidence", scanHistory.getConfidence());
            holder.itemView.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return scanHistoryList.size();
    }

    private String toPlantNameVi(String plant) {
        if (plant == null) return "Không xác định";
        String p = plant.trim().toLowerCase(Locale.ROOT);
        if (p.equals("rice") || p.equals("lúa") || p.equals("lua")) return "Lúa";
        if (p.equals("corn") || p.equals("ngô") || p.equals("ngo") || p.equals("bắp") || p.equals("bap")) return "Ngô";
        if (p.equals("tomato") || p.equals("cà chua") || p.equals("ca chua")) return "Cà chua";
        if (p.equals("all")) return "Tất cả";
        return plant;
    }

    private String formatCreatedAt(String createdAt) {
        if (createdAt == null || createdAt.trim().isEmpty()) return "";
        try {
            // Example: 2026-04-08T16:28:13.904860 (no timezone)
            if (!createdAt.endsWith("Z") && !createdAt.contains("+")) {
                // Treat as local time already; display trimmed seconds
                String trimmed = createdAt.replace("T", " ");
                int dot = trimmed.indexOf('.');
                if (dot > 0) trimmed = trimmed.substring(0, dot);
                if (trimmed.length() >= 19) trimmed = trimmed.substring(0, 19);
                return trimmed;
            }
            OffsetDateTime odt = OffsetDateTime.parse(createdAt);
            return odt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        } catch (Exception ignored) {
            try {
                Instant instant = Instant.parse(createdAt);
                return instant.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            } catch (Exception ignored2) {
                return createdAt;
            }
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgScan;
        CheckBox cbSelect;
        TextView tvPlantName, tvResult, tvDateTime, tvRecommendation;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgScan = itemView.findViewById(R.id.imgScan);
            cbSelect = itemView.findViewById(R.id.cbSelect);
            tvPlantName = itemView.findViewById(R.id.tvPlantName);
            tvResult = itemView.findViewById(R.id.tvResult);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvRecommendation = itemView.findViewById(R.id.tvRecommendation);
        }
    }
}
