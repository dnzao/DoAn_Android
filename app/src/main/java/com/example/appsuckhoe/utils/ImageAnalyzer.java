package com.example.appsuckhoe.utils;

import android.graphics.Bitmap;
import android.util.Log;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;


import java.util.List;

public class ImageAnalyzer {

    public interface OnFoodDetectedListener {
        void onFoodDetected(String foodName, List<ImageLabel> labels);
    }

    private OnFoodDetectedListener listener;

    public ImageAnalyzer(OnFoodDetectedListener listener) {
        this.listener = listener;
    }

    public void analyzeImage(Bitmap bitmap) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);

        ImageLabeler labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS);

        // Xử lý ảnh để nhận diện món ăn
        labeler.process(image)
                .addOnSuccessListener(labels -> {
                    if (labels.isEmpty()) {
                        Log.d("ImageAnalyzer", "Không nhận diện được món ăn.");
                    } else {
                        // Trả về món ăn nhận diện được
                        String foodName = labels.get(0).getText(); // Lấy label đầu tiên
                        listener.onFoodDetected(foodName, labels);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("ImageAnalyzer", "Lỗi nhận diện ảnh.", e);
                });
    }
}
