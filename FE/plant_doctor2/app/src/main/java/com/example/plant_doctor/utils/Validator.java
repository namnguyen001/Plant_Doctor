package com.example.plant_doctor.utils;

import android.net.Uri;
import android.widget.EditText;
import android.widget.ImageView;
import java.util.regex.Pattern;

/**
 * Utility class for validating user input
 * Centralized validation logic for better maintainability
 */
public class Validator {
    
    // Email validation pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+"
    );
    
    // Password validation pattern (at least 6 characters, 1 letter, 1 number)
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
        "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]{6,}$"
    );
    
    // Name validation pattern (letters, spaces, min 2 characters)
    private static final Pattern NAME_PATTERN = Pattern.compile(
        "^[a-zA-ZÀÁÂÃÈÉÊÌÍÒÓÔÕÙÚĂĐĨŨƠàáâãèéêìíòóôõùúăđĩũơƯĂẮẰẲẴẶẸẺẼỀỀỂưăắằẳẵặẹẻẽềềểỄỆỈỊỌỎỐỒỔỖỘỚỜỞỠỢỤỦỨỪễệỉịọỏốồổỗộớờởỡợụủứừỬỮỰỲỴÝỶỸửữựỳỵýỷỹ\\s]{2,}$"
    );
    
    /**
     * Validates email format
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }
    
    /**
     * Validates password strength
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            return false;
        }
        return PASSWORD_PATTERN.matcher(password.trim()).matches();
    }
    
    /**
     * Validates name format
     */
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        return NAME_PATTERN.matcher(name.trim()).matches();
    }
    
    /**
     * Validates if string is not null or empty
     */
    public static boolean isNotEmpty(String text) {
        return text != null && !text.trim().isEmpty();
    }
    
    /**
     * Validates if string length is within bounds
     */
    public static boolean isValidLength(String text, int minLength, int maxLength) {
        if (text == null) {
            return false;
        }
        int length = text.trim().length();
        return length >= minLength && length <= maxLength;
    }
    
    /**
     * Validates if passwords match
     */
    public static boolean doPasswordsMatch(String password, String confirmPassword) {
        if (password == null || confirmPassword == null) {
            return false;
        }
        return password.trim().equals(confirmPassword.trim());
    }
    
    /**
     * Validates if image URI is valid
     */
    public static boolean isValidImageUri(Uri imageUri) {
        return imageUri != null;
    }
    
    /**
     * Validates if image file is valid (basic check)
     */
    public static boolean isValidImageFile(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return false;
        }
        
        String lowerFileName = fileName.toLowerCase();
        return lowerFileName.endsWith(".jpg") ||
               lowerFileName.endsWith(".jpeg") ||
               lowerFileName.endsWith(".png") ||
               lowerFileName.endsWith(".webp") ||
               lowerFileName.endsWith(".bmp");
    }
    
    /**
     * Validates image size (in bytes)
     */
    public static boolean isValidImageSize(long fileSizeBytes, long maxSizeBytes) {
        return fileSizeBytes > 0 && fileSizeBytes <= maxSizeBytes;
    }
    
    /**
     * Sets error on EditText and returns true if valid
     */
    public static boolean validateEmail(EditText editText, String errorMessage) {
        String email = editText.getText().toString().trim();
        
        if (!isValidEmail(email)) {
            editText.setError(errorMessage);
            return false;
        }
        
        editText.setError(null);
        return true;
    }
    
    /**
     * Validates password with custom error message
     */
    public static boolean validatePassword(EditText editText, String errorMessage) {
        String password = editText.getText().toString().trim();
        
        if (!isValidPassword(password)) {
            editText.setError(errorMessage);
            return false;
        }
        
        editText.setError(null);
        return true;
    }
    
    /**
     * Validates name with custom error message
     */
    public static boolean validateName(EditText editText, String errorMessage) {
        String name = editText.getText().toString().trim();
        
        if (!isValidName(name)) {
            editText.setError(errorMessage);
            return false;
        }
        
        editText.setError(null);
        return true;
    }
    
    /**
     * Validates non-empty field with custom error message
     */
    public static boolean validateNotEmpty(EditText editText, String errorMessage) {
        String text = editText.getText().toString().trim();
        
        if (!isNotEmpty(text)) {
            editText.setError(errorMessage);
            return false;
        }
        
        editText.setError(null);
        return true;
    }
    
    /**
     * Validates field length with custom error message
     */
    public static boolean validateLength(EditText editText, int minLength, int maxLength, String errorMessage) {
        String text = editText.getText().toString().trim();
        
        if (!isValidLength(text, minLength, maxLength)) {
            editText.setError(errorMessage);
            return false;
        }
        
        editText.setError(null);
        return true;
    }
    
    /**
     * Validates password confirmation
     */
    public static boolean validatePasswordConfirmation(EditText passwordEditText, EditText confirmEditText, String errorMessage) {
        String password = passwordEditText.getText().toString().trim();
        String confirm = confirmEditText.getText().toString().trim();
        
        if (!doPasswordsMatch(password, confirm)) {
            confirmEditText.setError(errorMessage);
            return false;
        }
        
        confirmEditText.setError(null);
        return true;
    }
    
    /**
     * Validates if image has been selected
     */
    public static boolean validateImageSelected(ImageView imageView, String errorMessage) {
        if (imageView.getDrawable() == null) {
            // You can't set error on ImageView, so return false for handling
            return false;
        }
        return true;
    }
    
    /**
     * Clears error from EditText
     */
    public static void clearError(EditText editText) {
        editText.setError(null);
    }
    
    /**
     * Gets password requirements message
     */
    public static String getPasswordRequirements() {
        return "Mật khẩu phải có ít nhất 6 ký tự, bao gồm chữ và số";
    }
    
    /**
     * Gets email requirements message
     */
    public static String getEmailRequirements() {
        return "Email phải có định dạng hợp lệ (ví dụ: user@example.com)";
    }
    
    /**
     * Gets name requirements message
     */
    public static String getNameRequirements() {
        return "Tên chỉ được chứa chữ và khoảng trắng, tối thiểu 2 ký tự";
    }
}
