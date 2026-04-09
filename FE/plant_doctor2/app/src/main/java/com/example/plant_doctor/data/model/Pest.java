package com.example.plant_doctor.data.model;

import com.google.gson.annotations.SerializedName;

public class Pest {
    
    @SerializedName("_id")
    private String id;
    
    @SerializedName("code")
    private int code;
    
    @SerializedName("name")
    private String name;
    
    @SerializedName("solution")
    private String solution;

    public Pest() {
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSolution() { return solution; }
    public void setSolution(String solution) { this.solution = solution; }
}
