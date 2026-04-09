package com.example.plant_doctor.ui.scan;



import android.Manifest;

import android.content.Intent;

import android.content.pm.PackageManager;

import android.graphics.Bitmap;

import android.net.Uri;

import android.os.Bundle;

import android.provider.MediaStore;

import android.view.LayoutInflater;

import android.view.View;

import android.view.ViewGroup;

import android.widget.ImageButton;

import android.widget.ImageView;

import android.widget.Toast;



import androidx.activity.result.ActivityResultLauncher;

import androidx.activity.result.contract.ActivityResultContracts;

import androidx.annotation.NonNull;

import androidx.core.content.ContextCompat;

import androidx.fragment.app.Fragment;



import com.example.plant_doctor.R;

import com.example.plant_doctor.data.model.PredictionResponse;

import com.example.plant_doctor.data.remote.PlantApiClient;

import com.example.plant_doctor.data.remote.PlantApiService;

import com.example.plant_doctor.ui.result.ResultActivity;

import com.example.plant_doctor.ui.result.UnknownDiseaseActivity;

import com.example.plant_doctor.utils.ImageValidationUtil;

import com.example.plant_doctor.utils.ImageValidationUtil.ValidationResult;

import com.example.plant_doctor.utils.SharedPrefManager;

import com.google.android.material.button.MaterialButton;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;



import java.io.ByteArrayOutputStream;

import java.io.File;

import java.io.FileOutputStream;



import okhttp3.MediaType;

import okhttp3.MultipartBody;

import okhttp3.RequestBody;

import retrofit2.Call;

import retrofit2.Callback;

import retrofit2.Response;



public class ScanFragment extends Fragment {



    private static final int REQUEST_CAMERA_PERMISSION = 100;

    private ImageButton btnCapture, btnGallery;

    private MaterialButton btnPlantType;

    private ImageView imageView;

    private PlantApiService apiService;

    private Bitmap selectedBitmap;

    private Uri selectedImageUri;

    private String lastImagePath;  // Store temp file path for result activities

    // Plant type configuration
    private static final String[] PLANT_LABELS = {"Tất cả", "Lúa", "Ngô", "Cà chua"};
    private static final String[] PLANT_VALUES = {"all", "rice", "corn", "tomato"};

    private ActivityResultLauncher<Intent> cameraLauncher;

    private ActivityResultLauncher<Intent> galleryLauncher;



    @Override

    public View onCreateView(LayoutInflater inflater, ViewGroup container,

                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_scan, container, false);



        btnCapture = view.findViewById(R.id.btnCapture);

        btnGallery = view.findViewById(R.id.btnGallery);

        btnPlantType = view.findViewById(R.id.btnFlash);

        imageView = view.findViewById(R.id.imageView);



        // Khởi tạo API Service với authentication

        apiService = PlantApiClient.getAuthApiService(requireContext());



        cameraLauncher = registerForActivityResult(

                new ActivityResultContracts.StartActivityForResult(),

                result -> {

                    if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {

                        Bundle extras = result.getData().getExtras();

                        selectedBitmap = (Bitmap) extras.get("data");

                        

                        // Validate camera image using ImageValidationUtil

                        if (selectedBitmap != null) {

                            ValidationResult validationResult = ImageValidationUtil.validateCameraImage(selectedBitmap);

                            

                            if (validationResult.isValid()) {

                                imageView.setImageBitmap(selectedBitmap);

                                

                                // Show validation result

                                ImageValidationUtil.showValidationResult(getContext(), validationResult);

                                

                                // Always proceed with prediction (even with warnings)

                                predictDisease();

                            } else {

                                // Show error and clear image

                                ImageValidationUtil.showValidationResult(getContext(), validationResult);

                                clearSelectedImage();

                            }

                        } else {

                            Toast.makeText(getContext(), "Không thể chụp ảnh", Toast.LENGTH_SHORT).show();

                        }

                    }

                });



        galleryLauncher = registerForActivityResult(

                new ActivityResultContracts.StartActivityForResult(),

                result -> {

                    if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {

                        selectedImageUri = result.getData().getData();

                        

                        // Validate gallery image using ImageValidationUtil

                        if (selectedImageUri != null) {

                            ValidationResult validationResult = ImageValidationUtil.validateGalleryImage(requireContext(), selectedImageUri);

                            

                            if (validationResult.isValid()) {

                                // Safely load bitmap using ImageValidationUtil

                                selectedBitmap = ImageValidationUtil.safeLoadBitmap(requireContext(), selectedImageUri);

                                

                                if (selectedBitmap != null) {

                                    imageView.setImageBitmap(selectedBitmap);

                                    

                                    // Show validation result

                                    ImageValidationUtil.showValidationResult(getContext(), validationResult);

                                    

                                    // Always proceed with prediction (even with warnings)

                                    predictDisease();

                                } else {

                                    Toast.makeText(getContext(), "Không thể tải ảnh", Toast.LENGTH_SHORT).show();

                                    clearSelectedImage();

                                }

                            } else {

                                // Show validation error

                                ImageValidationUtil.showValidationResult(getContext(), validationResult);

                                clearSelectedImage();

                            }

                        }

                    }

                });



        btnCapture.setOnClickListener(v -> {

            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);

            } else {

                openCamera();

            }

        });



        btnGallery.setOnClickListener(v -> openGallery());



        // Cho phép đổi loại cây bất cứ lúc nào (không bị khóa theo lần chọn trước)

        if (btnPlantType != null) {

            btnPlantType.setOnClickListener(v -> showPlantTypePicker(false));

        }



        return view;

    }



    private void openCamera() {

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        cameraLauncher.launch(intent);

    }



    private void openGallery() {

        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);

        galleryLauncher.launch(intent);

    }



    @Override

    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CAMERA_PERMISSION) {

            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                openCamera();

            } else {

                Toast.makeText(getContext(), "Camera permission denied", Toast.LENGTH_SHORT).show();

            }

        }

    }

    

    /**

     * Validates camera-captured image

     */

    private ValidationResult validateCameraImage(Bitmap bitmap) {

        if (bitmap == null) {

            return ValidationResult.error("Không thể chụp ảnh");

        }

        

        // Check image dimensions

        int width = bitmap.getWidth();

        int height = bitmap.getHeight();

        

        if (width < 224 || height < 224) {

            return ValidationResult.error("Ảnh quá nhỏ, vui lòng chụp ảnh rõ ràng hơn");

        }

        

        // Check if image is too large (camera images are usually smaller)

        if (width > 4096 || height > 4096) {

            return ValidationResult.warning("Ảnh rất lớn, có thể mất thời gian xử lý");

        }

        

        // Basic plant content check

        return validatePlantContent(bitmap);

    }

    

    /**

     * Basic plant content validation for camera images

     */

    private ValidationResult validatePlantContent(Bitmap bitmap) {

        try {

            // Sample pixels for green color detection

            int sampleSize = 1000; // Check 1000 random pixels

            int greenPixels = 0;

            int totalChecked = 0;

            

            int width = bitmap.getWidth();

            int height = bitmap.getHeight();

            

            for (int i = 0; i < sampleSize && totalChecked < width * height; i++) {

                int x = (int) (Math.random() * width);

                int y = (int) (Math.random() * height);

                

                int pixel = bitmap.getPixel(x, y);

                int red = (pixel >> 16) & 0xFF;

                int green = (pixel >> 8) & 0xFF;

                int blue = pixel & 0xFF;

                

                // Check for greenish color

                if (green > red * 1.1 && green > blue * 1.1) {

                    greenPixels++;

                }

                totalChecked++;

            }

            

            float greenRatio = (float) greenPixels / totalChecked;

            

            if (greenRatio < 0.05) {

                return ValidationResult.warning("Ảnh có thể không chứa lá cây. Vui lòng chụp ảnh rõ ràng hơn về lá cây.");

            }

            

            return ValidationResult.success("Ảnh hợp lệ");

            

        } catch (Exception e) {

            return ValidationResult.warning("Không thể phân tích nội dung ảnh, nhưng vẫn có thể tiếp tục");

        }

    }

    

    /**

     * Clears selected image

     */

    private void clearSelectedImage() {

        selectedBitmap = null;

        selectedImageUri = null;

        ImageValidationUtil.clearImage(imageView);

    }



    /**

     * Hiển thị dialog chọn loại cây

     * @param runPredictAfter Nếu true, sẽ chạy predict sau khi chọn

     */

    private void showPlantTypePicker(boolean runPredictAfter) {

        String current = SharedPrefManager.getInstance(getContext()).getPlantType();

        

        int defaultIndex = 0;

        if ("rice".equals(current)) defaultIndex = 1;

        else if ("corn".equals(current)) defaultIndex = 2;

        else if ("tomato".equals(current)) defaultIndex = 3;



        final int[] selectedIndex = new int[]{defaultIndex};

        new MaterialAlertDialogBuilder(requireContext())

                .setTitle("Chọn loại cây")

                .setSingleChoiceItems(PLANT_LABELS, defaultIndex, (dialog, which) -> selectedIndex[0] = which)

                .setPositiveButton("Chọn", (dialog, which) -> {

                    String selected = PLANT_VALUES[selectedIndex[0]];

                    SharedPrefManager.getInstance(getContext()).setPlantType(selected);

                    if (runPredictAfter) {

                        performPrediction();

                    } else {

                        Toast.makeText(getContext(), "Đã chọn: " + PLANT_LABELS[selectedIndex[0]], Toast.LENGTH_SHORT).show();

                    }

                })

                .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss())

                .show();

    }

    

    /**

     * Gửi ảnh lên Backend API để chẩn đoán

     */

    private void predictDisease() {

        if (!ImageValidationUtil.hasImage(imageView)) {

            Toast.makeText(getContext(), "Vui lòng chọn ảnh trước khi phân tích", Toast.LENGTH_SHORT).show();

            return;

        }

        

        if (selectedBitmap == null) {

            Toast.makeText(getContext(), "Lỗi: không có ảnh để phân tích", Toast.LENGTH_SHORT).show();

            return;

        }

        

        // Check if plant type already selected

        String currentPlantType = SharedPrefManager.getInstance(getContext()).getPlantType();

        if (currentPlantType != null && !currentPlantType.isEmpty()) {

            // Plant type already selected, run prediction directly

            performPrediction();

        } else {

            // Show plant type picker first

            showPlantTypePicker(true);

        }

    }

    

    /**

     * Thực hiện gọi API dự đoán sau khi đã chọn loại cây

     */

    private void performPrediction() {

        String plantType = SharedPrefManager.getInstance(getContext()).getPlantType();

        String userId = SharedPrefManager.getInstance(getContext()).getUserId();

        

        if (plantType == null || plantType.isEmpty()) {

            Toast.makeText(getContext(), "Vui lòng chọn loại cây trước", Toast.LENGTH_SHORT).show();

            return;

        }

        

        Toast.makeText(getContext(), "Đang phân tích...", Toast.LENGTH_SHORT).show();

        

        try {

            // Convert bitmap to file

            File imageFile = bitmapToFile(selectedBitmap);

            

            // Create multipart request

            RequestBody requestFile = RequestBody.create(MediaType.parse("image/jpeg"), imageFile);

            MultipartBody.Part body = MultipartBody.Part.createFormData("image", imageFile.getName(), requestFile);

            

            RequestBody plantNameBody = RequestBody.create(MediaType.parse("text/plain"), plantType);

            RequestBody plantTypeBody = RequestBody.create(MediaType.parse("text/plain"), plantType);

            RequestBody userIdBody = RequestBody.create(MediaType.parse("text/plain"), userId != null ? userId : "");

            

            // Call API

            apiService.predictDisease(body, plantNameBody, plantTypeBody, userIdBody).enqueue(new Callback<PredictionResponse>() {

                @Override

                public void onResponse(Call<PredictionResponse> call, Response<PredictionResponse> response) {

                    if (response.isSuccessful() && response.body() != null) {

                        PredictionResponse result = response.body();

                        

                        if (result.isSuccess()) {

                            // Show result

                            Intent intent = new Intent(getContext(), ResultActivity.class);

                            intent.putExtra("disease", result.getDisease());

                            intent.putExtra("confidence", result.getConfidence());

                            intent.putExtra("plant", plantType);

                            intent.putExtra("image_path", imageFile.getAbsolutePath());

                            

                            // Pass disease info from API response

                            PredictionResponse.DiseaseInfo diseaseInfo = result.getDiseaseInfo();

                            if (diseaseInfo != null) {

                                intent.putExtra("has_disease_info", true);

                                intent.putExtra("symptom", diseaseInfo.getSymptom());

                                intent.putExtra("solution", diseaseInfo.getSolution());

                                intent.putExtra("is_healthy", diseaseInfo.isHealthy());

                            } else {

                                intent.putExtra("has_disease_info", false);

                            }

                            

                            startActivity(intent);

                        } else {

                            // Unknown disease or error

                            Intent intent = new Intent(getContext(), UnknownDiseaseActivity.class);

                            intent.putExtra("message", result.getErrorMessage());

                            intent.putExtra("image_path", imageFile.getAbsolutePath());

                            startActivity(intent);

                        }

                    } else {

                        Toast.makeText(getContext(), "Lỗi: " + response.message(), Toast.LENGTH_LONG).show();

                    }

                }

                

                @Override

                public void onFailure(Call<PredictionResponse> call, Throwable t) {

                    Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_LONG).show();

                }

            });

            

        } catch (Exception e) {

            Toast.makeText(getContext(), "Lỗi xử lý ảnh: " + e.getMessage(), Toast.LENGTH_LONG).show();

        }

    }

    

    /**

     * Chuyển Bitmap thành File để upload

     */

    private File bitmapToFile(Bitmap bitmap) throws Exception {

        File filesDir = requireContext().getFilesDir();

        File imageFile = new File(filesDir, "temp_image_" + System.currentTimeMillis() + ".jpg");

        

        ByteArrayOutputStream bos = new ByteArrayOutputStream();

        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, bos);

        byte[] bitmapData = bos.toByteArray();

        

        FileOutputStream fos = new FileOutputStream(imageFile);

        fos.write(bitmapData);

        fos.flush();

        fos.close();

        

        return imageFile;

    }

    

    /**

     * Kiểm tra xem cây có bị bệnh hay không

     * Trả về true nếu cây khỏe mạnh hoặc không xác định được bệnh

     */

    private boolean isHealthyOrUnknown(String disease) {

        if (disease == null || disease.isEmpty()) {

            return true;

        }

        String lowerDisease = disease.toLowerCase();

        return lowerDisease.contains("khỏe") || 

               lowerDisease.contains("healthy") ||

               lowerDisease.contains("không") ||

               lowerDisease.contains("unknown");

    }

}