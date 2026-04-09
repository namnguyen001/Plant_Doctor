package com.example.plant_doctor.data.model;

import com.google.gson.annotations.SerializedName;

public class ScanHistory {
    
    @SerializedName("_id")
    private String id;
    
    @SerializedName("userId")
    private String userId;
    
    @SerializedName("image")
    private String image;
    
    @SerializedName("plant")
    private String plant;
    
    @SerializedName("result")
    private ScanResult result;
    
    @SerializedName("symptoms")
    private String symptoms;
    
    @SerializedName("solution")
    private String solution;
    
    @SerializedName("createdAt")
    private String createdAt;

    public ScanHistory() {
    }

    // Helper method to get disease name from result
    public String getDiseaseName() {
        if (result != null && result.getDiseaseName() != null) {
            return result.getDiseaseName();
        }
        return "Không xác định";
    }
    
    // Helper method to get confidence from result
    public double getConfidence() {
        if (result != null) {
            return result.getConfidence();
        }
        return 0.0;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public String getPlant() { return plant; }
    public void setPlant(String plant) { this.plant = plant; }

    public ScanResult getResult() { return result; }
    public void setResult(ScanResult result) { this.result = result; }

    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }

    public String getSolution() { return solution; }
    public void setSolution(String solution) { this.solution = solution; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    
    // Nested class for result object from API
    public static class ScanResult {
        @SerializedName("diseaseCode")
        private int diseaseCode;
        
        @SerializedName("diseaseName")
        private String diseaseName;
        
        @SerializedName("confidence")
        private double confidence;

        public int getDiseaseCode() { return diseaseCode; }
        public void setDiseaseCode(int diseaseCode) { this.diseaseCode = diseaseCode; }

        public String getDiseaseName() { return diseaseName; }
        public void setDiseaseName(String diseaseName) { this.diseaseName = diseaseName; }

        public double getConfidence() { return confidence; }
        public void setConfidence(double confidence) { this.confidence = confidence; }
    }
}
