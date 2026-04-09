package com.example.plant_doctor.data.model;

import com.google.gson.annotations.SerializedName;

/**
 * Prediction Response from Backend API
 * 
 * Success Response:
 * {
 *   "disease": "Brown Spot",
 *   "confidence": 0.95
 * }
 * 
 * Error Response (Not a leaf):
 * HTTP 400 Bad Request
 * {
 *   "detail": "Ảnh không phải là lá cây. Vui lòng chụp lại ảnh rõ lá."
 * }
 */
public class PredictionResponse {
    
    @SerializedName("disease")
    private String disease;
    
    @SerializedName("confidence")
    private float confidence;
    
    @SerializedName("success")
    private Boolean success;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("detail")
    private String detail;  // For error responses
    
    @SerializedName("leaf_confidence")
    private float leafConfidence;
    
    @SerializedName("stage")
    private String stage;
    
    @SerializedName("plant")
    private String plantType;
    
    @SerializedName("disease_info")
    private DiseaseInfo diseaseInfo;
    
    // Success response constructor
    public PredictionResponse(String disease, float confidence) {
        this.disease = disease;
        this.confidence = confidence;
        this.success = true;
    }
    
    // Error response constructor
    public PredictionResponse(String message) {
        this.message = message;
        this.success = false;
    }
    
    // Default constructor for Gson
    public PredictionResponse() {}
    
    // Getters
    public String getDisease() {
        return disease;
    }
    
    public float getConfidence() {
        return confidence;
    }
    
    public Boolean getSuccess() {
        return success;
    }
    
    public String getMessage() {
        return message != null ? message : detail;  // Use detail if message is null
    }
    
    public String getDetail() {
        return detail;
    }
    
    public float getLeafConfidence() {
        return leafConfidence;
    }
    
    public String getStage() {
        return stage;
    }
    
    public String getPlantType() {
        return plantType;
    }
    
    // Setters
    public void setDisease(String disease) {
        this.disease = disease;
    }
    
    public void setConfidence(float confidence) {
        this.confidence = confidence;
    }
    
    public void setSuccess(Boolean success) {
        this.success = success;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public void setDetail(String detail) {
        this.detail = detail;
    }
    
    public void setLeafConfidence(float leafConfidence) {
        this.leafConfidence = leafConfidence;
    }
    
    public void setStage(String stage) {
        this.stage = stage;
    }
    
    public void setPlantType(String plantType) {
        this.plantType = plantType;
    }
    
    public DiseaseInfo getDiseaseInfo() {
        return diseaseInfo;
    }
    
    public void setDiseaseInfo(DiseaseInfo diseaseInfo) {
        this.diseaseInfo = diseaseInfo;
    }
    
    /**
     * Check if disease info is available from database
     * Chỉ cần có symptom hoặc solution là đủ
     */
    public boolean hasDiseaseInfo() {
        return diseaseInfo != null && 
               (diseaseInfo.getSymptom() != null || diseaseInfo.getSolution() != null);
    }
    
    /**
     * Inner class for disease info from database
     */
    public static class DiseaseInfo {
        @SerializedName("id")
        private String id;
        
        @SerializedName("name")
        private String name;
        
        @SerializedName("plant")
        private String plant;
        
        @SerializedName("code")
        private int code;
        
        @SerializedName("symptom")
        private String symptom;
        
        @SerializedName("solution")
        private String solution;
        
        @SerializedName("isHealthy")
        private boolean isHealthy;
        
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getPlant() { return plant; }
        public void setPlant(String plant) { this.plant = plant; }
        
        public int getCode() { return code; }
        public void setCode(int code) { this.code = code; }
        
        public String getSymptom() { return symptom; }
        public void setSymptom(String symptom) { this.symptom = symptom; }
        
        public String getSolution() { return solution; }
        public void setSolution(String solution) { this.solution = solution; }
        
        public boolean isHealthy() { return isHealthy; }
        public void setHealthy(boolean healthy) { isHealthy = healthy; }
    }
    
    /**
     * Check if response indicates success
     */
    public boolean isSuccess() {
        if (success != null) {
            return success;
        }
        // Fallback: success if disease is present and not empty
        return disease != null && !disease.isEmpty();
    }
    
    /**
     * Get error message from response
     */
    public String getErrorMessage() {
        if (message != null) return message;
        if (detail != null) return detail;
        return "Unknown error";
    }
    
    @Override
    public String toString() {
        return "PredictionResponse{" +
                "disease='" + disease + '\'' +
                ", confidence=" + confidence +
                ", success=" + success +
                ", message='" + message + '\'' +
                ", detail='" + detail + '\'' +
                ", leafConfidence=" + leafConfidence +
                ", stage='" + stage + '\'' +
                '}';
    }
}
