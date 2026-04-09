package com.example.plant_doctor.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.plant_doctor.data.model.Token;

/**
 * SharedPrefManager - Quản lý lưu trữ local (token, user info)
 */
public class SharedPrefManager {
    
    private static final String SHARED_PREF_NAME = "plant_doctor_pref";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_NAME = "name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_PLANT_TYPE = "plant_type";
    
    private static SharedPrefManager instance;
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    
    private SharedPrefManager(Context context) {
        sharedPreferences = context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }
    
    public static synchronized SharedPrefManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPrefManager(context);
        }
        return instance;
    }
    
    /**
     * Lưu thông tin user và token sau khi đăng nhập
     */
    public void saveUser(Token.User user, String token) {
        editor.putString(KEY_TOKEN, token);
        editor.putString(KEY_USER_ID, user.getId());
        editor.putString(KEY_NAME, user.getName());
        editor.putString(KEY_EMAIL, user.getEmail());
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }
    
    /**
     * Kiểm tra đã đăng nhập chưa
     */
    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }
    
    /**
     * Lấy token
     */
    public String getToken() {
        return sharedPreferences.getString(KEY_TOKEN, null);
    }
    
    /**
     * Lấy user ID
     */
    public String getUserId() {
        return sharedPreferences.getString(KEY_USER_ID, null);
    }
    
    /**
     * Lấy name
     */
    public String getName() {
        return sharedPreferences.getString(KEY_NAME, null);
    }
    
    /**
     * Lấy email
     */
    public String getEmail() {
        return sharedPreferences.getString(KEY_EMAIL, null);
    }

    /**
     * Lưu loại cây được chọn gần nhất để dùng khi quét (corn/rice/tomato)
     */
    public void setPlantType(String plantType) {
        editor.putString(KEY_PLANT_TYPE, plantType);
        editor.apply();
    }

    /**
     * Lấy loại cây được chọn gần nhất (corn/rice/tomato)
     */
    public String getPlantType() {
        return sharedPreferences.getString(KEY_PLANT_TYPE, null);
    }
    
    /**
     * Xóa thông tin đăng nhập (logout)
     */
    public void clear() {
        editor.clear();
        editor.apply();
    }
}
