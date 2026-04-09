package com.example.plant_doctor.data.model;

import android.os.Parcel;
import android.os.Parcelable;

public class ScanResult implements Parcelable {

    private long id;
    private String imagePath;
    private String diseaseName;
    private float confidence;
    private long timestamp;
    private Disease disease;

    public ScanResult() {
    }

    public ScanResult(long id, String imagePath, String diseaseName, float confidence, long timestamp) {
        this.id = id;
        this.imagePath = imagePath;
        this.diseaseName = diseaseName;
        this.confidence = confidence;
        this.timestamp = timestamp;
    }

    protected ScanResult(Parcel in) {
        id = in.readLong();
        imagePath = in.readString();
        diseaseName = in.readString();
        confidence = in.readFloat();
        timestamp = in.readLong();
        disease = in.readParcelable(Disease.class.getClassLoader());
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeString(imagePath);
        dest.writeString(diseaseName);
        dest.writeFloat(confidence);
        dest.writeLong(timestamp);
        dest.writeParcelable(disease, flags);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<ScanResult> CREATOR = new Creator<ScanResult>() {
        @Override
        public ScanResult createFromParcel(Parcel in) {
            return new ScanResult(in);
        }

        @Override
        public ScanResult[] newArray(int size) {
            return new ScanResult[size];
        }
    };

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getDiseaseName() {
        return diseaseName;
    }

    public void setDiseaseName(String diseaseName) {
        this.diseaseName = diseaseName;
    }

    public float getConfidence() {
        return confidence;
    }

    public void setConfidence(float confidence) {
        this.confidence = confidence;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public Disease getDisease() {
        return disease;
    }

    public void setDisease(Disease disease) {
        this.disease = disease;
    }

    public String getFormattedConfidence() {
        return String.format("%.1f%%", confidence * 100);
    }
}
