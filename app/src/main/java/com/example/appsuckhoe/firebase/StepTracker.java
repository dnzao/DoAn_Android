package com.example.appsuckhoe.firebase;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.util.Log;

import com.example.appsuckhoe.model.CalorieIntake;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class StepTracker implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private Context context;
    private int stepCount = 0;
    private double userWeight = 70.0;
    private float stepLength = 0.78f; // Chiều dài bước (m)
    private static final float THRESHOLD = 1.5f;
    private static final float MET = 3.5f; // Hệ số MET cho đi bộ trung bình
    private long lastUpdate = 0;
    private double totalCalories = 0;
    private CalorieDataHelper simulator;

    public StepTracker(Context context) {
        this.context = context;
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
        simulator = new CalorieDataHelper();
    }

    // Phương thức để cập nhật cân nặng từ NutritionActivity
    public void setUserWeight(double weight) {
        this.userWeight = weight;
    }

    public void startTracking(boolean isTestMode) {
        if (isTestMode) {
            simulator.taoDuLieuCalo();
        } else {
            if (sensorManager != null) {
                sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
            }
        }
    }

    public void stopTracking() {
        sensorManager.unregisterListener(this);
        if (stepCount > 0) {
            saveCalorieData(); // chỉ lưu khi có bước
        } else {
            Log.d("StepTracker", "Không có bước nào để lưu.");
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastUpdate < 200) return; // Tránh đếm trùng

        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        double magnitude = Math.sqrt(x * x + y * y + z * z);
        double normalizedMagnitude = magnitude - SensorManager.GRAVITY_EARTH;
        Log.d("StepTracker", "Magnitude: " + normalizedMagnitude);
        if (normalizedMagnitude > THRESHOLD) {
            stepCount++;
            lastUpdate = currentTime;
            updateCalories();
            Log.d("StepTracker", "Step count: " + stepCount);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Không cần xử lý trong trường hợp này
    }

    private void updateCalories() {
        double distance = stepCount * stepLength; // Đoạn đường đã đi (m)
        totalCalories = (distance / 1000) * userWeight * MET;
        Log.d("StepTracker", "Steps: " + stepCount + ", Calories: " + totalCalories);    }


    public interface CalorieUpdateListener {
        void onCalorieUpdated();
    }

    private CalorieUpdateListener calorieUpdateListener;

    public void setCalorieUpdateListener(CalorieUpdateListener listener) {
        this.calorieUpdateListener = listener;
    }
    private void saveCalorieData() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            System.out.println("Người dùng chưa đăng nhập!");
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String ngayGhiNhan = dateFormat.format(calendar.getTime());

        SimpleDateFormat timestampFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String thoiGianCapNhat = timestampFormat.format(calendar.getTime());

        // Tạo đối tượng CalorieIntake
        CalorieIntake intake = new CalorieIntake((int) totalCalories, thoiGianCapNhat, stepCount);

        // Ghi dữ liệu vào Firestore
        firestore.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("CaloTieuThu").document(ngayGhiNhan)
                .set(intake, SetOptions.merge() )
                .addOnSuccessListener(aVoid -> {Log.d("StepTracker", "Lưu dữ liệu bước và calo thành công!");
                    if (calorieUpdateListener != null) {
                        calorieUpdateListener.onCalorieUpdated();
                    }
                })
                .addOnFailureListener(e -> Log.e("StepTracker", "Lỗi khi lưu dữ liệu bước và calo: " + e.getMessage()));
    }
}
