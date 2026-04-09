package com.example.plant_doctor.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Image Validation Utility for Plant Doctor App
 * Specialized for plant disease detection image requirements
 */
public class ImageValidationUtil {
    
    private static final String TAG = "ImageValidationUtil";
    
    // Configuration constants
    private static final long MAX_FILE_SIZE_MB = 5;
    private static final long MAX_FILE_SIZE_BYTES = MAX_FILE_SIZE_MB * 1024 * 1024;
    private static final long MIN_FILE_SIZE_BYTES = 1024; // 1KB
    private static final int MIN_IMAGE_DIMENSION = 224; // Minimum for AI model
    private static final int MAX_IMAGE_DIMENSION = 4096; // Maximum for performance
    
    // Supported image formats
    private static final String[] SUPPORTED_FORMATS = {
        ".jpg", ".jpeg", ".png", ".webp", ".bmp"
    };
    
    /**
     * Validates image from URI (Gallery)
     * @param context Application context
     * @param imageUri Image URI from gallery
     * @return ValidationResult with validation status and message
     */
    public static ValidationResult validateGalleryImage(Context context, Uri imageUri) {
        // 1. Check URI is not null
        if (imageUri == null) {
            return ValidationResult.error("Vui lòng chọn ảnh");
        }
        
        try {
            // 2. Get file path and check existence
            String filePath = getFilePathFromUri(context, imageUri);
            if (filePath == null) {
                return ValidationResult.error("Không thể đọc đường dẫn ảnh");
            }
            
            File imageFile = new File(filePath);
            if (!imageFile.exists()) {
                return ValidationResult.error("File ảnh không tồn tại");
            }
            
            // 3. Validate file size
            long fileSize = imageFile.length();
            if (fileSize < MIN_FILE_SIZE_BYTES) {
                return ValidationResult.error("File ảnh quá nhỏ, vui lòng chọn ảnh khác");
            }
            
            if (fileSize > MAX_FILE_SIZE_BYTES) {
                return ValidationResult.error(
                    String.format("File ảnh quá lớn (tối đa %dMB), vui lòng chọn ảnh khác", MAX_FILE_SIZE_MB)
                );
            }
            
            // 4. Validate file format
            String fileName = imageFile.getName().toLowerCase();
            boolean isFormatSupported = false;
            for (String format : SUPPORTED_FORMATS) {
                if (fileName.endsWith(format)) {
                    isFormatSupported = true;
                    break;
                }
            }
            
            if (!isFormatSupported) {
                return ValidationResult.error(
                    "Định dạng ảnh không được hỗ trợ. Vui lòng chọn ảnh JPG, PNG, hoặc WEBP"
                );
            }
            
            // 5. Validate image dimensions
            ValidationResult dimensionResult = validateImageDimensions(context, imageUri);
            if (!dimensionResult.isValid()) {
                return dimensionResult;
            }
            
            return ValidationResult.success("Ảnh hợp lệ, sẵn sàng phân tích");
            
        } catch (Exception e) {
            Log.e(TAG, "Error validating gallery image", e);
            return ValidationResult.error("Lỗi khi xử lý ảnh: " + e.getMessage());
        }
    }
    
    /**
     * Validates image from camera (Bitmap)
     * @param bitmap Image captured from camera
     * @return ValidationResult with validation status and message
     */
    public static ValidationResult validateCameraImage(Bitmap bitmap) {
        // 1. Check bitmap is not null
        if (bitmap == null) {
            return ValidationResult.error("Không thể chụp ảnh");
        }
        
        try {
            // 2. Check image dimensions
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            
            if (width < MIN_IMAGE_DIMENSION || height < MIN_IMAGE_DIMENSION) {
                return ValidationResult.error(
                    String.format("Ảnh quá nhỏ, kích thước tối thiểu: %dx%d pixels", 
                    MIN_IMAGE_DIMENSION, MIN_IMAGE_DIMENSION)
                );
            }
            
            if (width > MAX_IMAGE_DIMENSION || height > MAX_IMAGE_DIMENSION) {
                return ValidationResult.warning(
                    String.format("Ảnh rất lớn (%dx%d), có thể mất nhiều thời gian xử lý", width, height)
                );
            }
            
            // 3. Check bitmap size (estimate)
            long bitmapSize = bitmap.getByteCount();
            if (bitmapSize > MAX_FILE_SIZE_BYTES) {
                return ValidationResult.warning(
                    String.format("Ảnh rất lớn (~%.1fMB), có thể mất nhiều thời gian xử lý", 
                    bitmapSize / (1024.0 * 1024.0))
                );
            }
            
            return ValidationResult.success("Ảnh hợp lệ");
            
        } catch (Exception e) {
            Log.e(TAG, "Error validating camera image", e);
            return ValidationResult.error("Lỗi khi xử lý ảnh: " + e.getMessage());
        }
    }
    
    /**
     * Validates image dimensions without loading full bitmap
     */
    private static ValidationResult validateImageDimensions(Context context, Uri imageUri) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true; // Only get dimensions, not pixels
            
            InputStream inputStream = context.getContentResolver().openInputStream(imageUri);
            BitmapFactory.decodeStream(inputStream, null, options);
            inputStream.close();
            
            int width = options.outWidth;
            int height = options.outHeight;
            
            if (width <= 0 || height <= 0) {
                return ValidationResult.error("Không thể đọc kích thước ảnh");
            }
            
            if (width < MIN_IMAGE_DIMENSION || height < MIN_IMAGE_DIMENSION) {
                return ValidationResult.error(
                    String.format("Ảnh quá nhỏ, kích thước tối thiểu: %dx%d pixels", 
                    MIN_IMAGE_DIMENSION, MIN_IMAGE_DIMENSION)
                );
            }
            
            if (width > MAX_IMAGE_DIMENSION || height > MAX_IMAGE_DIMENSION) {
                return ValidationResult.warning(
                    String.format("Ảnh rất lớn (%dx%d), có thể mất nhiều thời gian xử lý", width, height)
                );
            }
            
            return ValidationResult.success("Kích thước ảnh phù hợp");
            
        } catch (Exception e) {
            Log.e(TAG, "Error validating image dimensions", e);
            return ValidationResult.error("Không thể kiểm tra kích thước ảnh");
        }
    }
    
    /**
     * Safely loads bitmap from URI with error handling
     * @param context Application context
     * @param imageUri Image URI
     * @return Bitmap or null if failed
     */
    public static Bitmap safeLoadBitmap(Context context, Uri imageUri) {
        if (imageUri == null) {
            Log.e(TAG, "Image URI is null");
            return null;
        }
        
        try {
            // First validate the image
            ValidationResult validation = validateGalleryImage(context, imageUri);
            if (!validation.isValid()) {
                Log.e(TAG, "Image validation failed: " + validation.getMessage());
                return null;
            }
            
            // Load bitmap with sampling if needed
            BitmapFactory.Options options = new BitmapFactory.Options();
            
            // Check if we need to sample down the image
            InputStream inputStream = context.getContentResolver().openInputStream(imageUri);
            BitmapFactory.decodeStream(inputStream, null, options);
            inputStream.close();
            
            // Calculate sample size if image is too large
            options.inSampleSize = calculateInSampleSize(options, 1024, 1024);
            options.inJustDecodeBounds = false;
            
            // Load the bitmap
            inputStream = context.getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream, null, options);
            inputStream.close();
            
            if (bitmap == null) {
                Log.e(TAG, "Failed to decode bitmap");
                return null;
            }
            
            return bitmap;
            
        } catch (OutOfMemoryError e) {
            Log.e(TAG, "OutOfMemoryError when loading bitmap", e);
            return null;
        } catch (Exception e) {
            Log.e(TAG, "Error loading bitmap", e);
            return null;
        }
    }
    
    /**
     * Calculates sample size for efficient bitmap loading
     */
    private static int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;
        
        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;
            
            while ((halfHeight / inSampleSize) >= reqHeight
                    && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        
        return inSampleSize;
    }
    
    /**
     * Gets file path from URI
     */
    private static String getFilePathFromUri(Context context, Uri uri) {
        try {
            String[] projection = {android.provider.MediaStore.Images.Media.DATA};
            android.database.Cursor cursor = context.getContentResolver().query(uri, projection, null, null, null);
            
            if (cursor != null) {
                try {
                    int columnIndex = cursor.getColumnIndexOrThrow(android.provider.MediaStore.Images.Media.DATA);
                    if (cursor.moveToFirst()) {
                        return cursor.getString(columnIndex);
                    }
                } finally {
                    cursor.close();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting file path from URI", e);
        }
        
        return null;
    }
    
    /**
     * Checks if ImageView has an image
     */
    public static boolean hasImage(ImageView imageView) {
        return imageView != null && imageView.getDrawable() != null;
    }
    
    /**
     * Clears image from ImageView and recycles bitmap
     */
    public static void clearImage(ImageView imageView) {
        if (imageView != null) {
            imageView.setImageDrawable(null);
        }
    }
    
    /**
     * Shows validation result as toast message
     */
    public static void showValidationResult(Context context, ValidationResult result) {
        if (context == null || result == null) return;
        
        if (result.isValid()) {
            if (result.isWarning()) {
                Toast.makeText(context, result.getMessage(), Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(context, result.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(context, result.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    /**
     * Comprehensive image validation result class
     */
    public static class ValidationResult {
        private final boolean valid;
        private final boolean warning;
        private final String message;
        
        private ValidationResult(boolean valid, boolean warning, String message) {
            this.valid = valid;
            this.warning = warning;
            this.message = message;
        }
        
        public static ValidationResult success(String message) {
            return new ValidationResult(true, false, message);
        }
        
        public static ValidationResult error(String message) {
            return new ValidationResult(false, false, message);
        }
        
        public static ValidationResult warning(String message) {
            return new ValidationResult(true, true, message);
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public boolean isWarning() {
            return warning;
        }
        
        public String getMessage() {
            return message;
        }
        
        @Override
        public String toString() {
            return String.format("ValidationResult{valid=%s, warning=%s, message='%s'}", 
                valid, warning, message);
        }
    }
}
