package com.example.plant_doctor.data.remote;

import com.example.plant_doctor.data.model.Disease;
import com.example.plant_doctor.data.model.Pest;
import com.example.plant_doctor.data.model.ScanHistory;
import com.example.plant_doctor.data.model.PredictionResponse;
import com.example.plant_doctor.data.model.Token;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface PlantApiService {

    // ========== AUTH ==========
    
    @FormUrlEncoded
    @POST("auth/login")
    Call<Token> login(
            @Field("username") String email,
            @Field("password") String password
    );

    @FormUrlEncoded
    @POST("auth/register")
    Call<Token> register(
            @Field("name") String name,
            @Field("email") String email,
            @Field("password") String password
    );

    @GET("auth/profile")
    Call<Token.User> getProfile();

    // ========== DISEASES ==========

    @GET("diseases")
    Call<List<Disease>> getDiseases(
            @Query("plant") String plant,
            @Query("search") String search
    );

    @GET("predict/diseases/{disease_name}")
    Call<Disease> getDiseaseByName(@Path("disease_name") String diseaseName);

    // ========== PESTS ==========

    @GET("pests")
    Call<List<Pest>> getPests(@Query("search") String search);

    // ========== SCAN HISTORY ==========

    @GET("history")
    Call<List<ScanHistory>> getScanHistory();

    @DELETE("history/{historyId}")
    Call<Void> deleteHistory(@Path("historyId") String historyId);

    @DELETE("history")
    Call<Void> clearHistory();

    // ========== PREDICTION ==========

    @Multipart
    @POST("predict")
    Call<PredictionResponse> predictDisease(
            @Part MultipartBody.Part image,
            @Part("plant_name") RequestBody plantName,
            @Part("plant_type") RequestBody plantType,
            @Part("user_id") RequestBody userId
    );
}
