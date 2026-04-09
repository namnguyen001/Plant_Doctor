package com.example.plant_doctor.data.model;

import android.os.Parcel;
import android.os.Parcelable;
import com.google.gson.annotations.SerializedName;

public class Disease implements Parcelable {

    @SerializedName("_id")
    private String id;
    
    @SerializedName("plant")
    private String plant;
    
    @SerializedName("code")
    private int code;
    
    @SerializedName("name")
    private String name;
    
    @SerializedName("symptom")
    private String symptom;
    
    @SerializedName("solution")
    private String solution;
    
    @SerializedName("isHealthy")
    private boolean isHealthy;

    public Disease() {
    }

    protected Disease(Parcel in) {
        id = in.readString();
        plant = in.readString();
        code = in.readInt();
        name = in.readString();
        symptom = in.readString();
        solution = in.readString();
        isHealthy = in.readByte() != 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(plant);
        dest.writeInt(code);
        dest.writeString(name);
        dest.writeString(symptom);
        dest.writeString(solution);
        dest.writeByte((byte) (isHealthy ? 1 : 0));
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Disease> CREATOR = new Creator<Disease>() {
        @Override
        public Disease createFromParcel(Parcel in) {
            return new Disease(in);
        }

        @Override
        public Disease[] newArray(int size) {
            return new Disease[size];
        }
    };

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPlant() { return plant; }
    public void setPlant(String plant) { this.plant = plant; }

    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSymptom() { return symptom; }
    public void setSymptom(String symptom) { this.symptom = symptom; }

    public String getSolution() { return solution; }
    public void setSolution(String solution) { this.solution = solution; }

    public boolean isHealthy() { return isHealthy; }
    public void setHealthy(boolean healthy) { isHealthy = healthy; }
}
