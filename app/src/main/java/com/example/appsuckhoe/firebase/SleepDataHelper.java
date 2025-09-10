package com.example.appsuckhoe.firebase;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.SystemClock;
import android.util.Log;

import com.example.appsuckhoe.model.GiacNgu;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class SleepDataHelper implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private Sensor proximitySensor;
    private Context context;
    private static final long TEST_SLEEP_THRESHOLD = 3 * 1000; // 3 giây cho test, đổi thành 3 giờ khi thực tế
    private static final float MOVEMENT_DELTA_THRESHOLD = 1.0f;
    private float lastAcceleration = SensorManager.GRAVITY_EARTH;
    private long lastMovementTime = 0;
    private long sleepStartTime = 0;
    private boolean isSleeping = false;
    private SleepDataSimulator simulator;

    public SleepDataHelper(Context context) {
        this.context = context;
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        simulator = new SleepDataSimulator();
// Cảm biến khoảng cách
    }

    public void startTracking(boolean isTestMode) {
        if (isTestMode) {
            simulator.taoGiacNguHomNay();
        } else {
            if (sensorManager != null) {
                sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
                sensorManager.registerListener(this, proximitySensor, SensorManager.SENSOR_DELAY_UI);
            }
        }
    }

    public void stopTracking() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        long currentTime = System.currentTimeMillis();  // Thời gian hệ thống hiện tại (tính từ khi khởi động)
        Log.d("SLEEP_DEBUG", "Current Time: " + currentTime);
        // Xử lý cảm biến gia tốc (Accelerometer)
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            // Tính gia tốc tổng hợp
            float acceleration = (float) Math.sqrt(x * x + y * y + z * z);
            float delta = Math.abs(acceleration - lastAcceleration);  // Tính sự thay đổi gia tốc
            lastAcceleration = acceleration;

            long timeSinceLastMove = currentTime - lastMovementTime;

            if (Math.abs(z - SensorManager.GRAVITY_EARTH) < MOVEMENT_DELTA_THRESHOLD) {
                if (timeSinceLastMove > TEST_SLEEP_THRESHOLD && !isSleeping) {
                    isSleeping = true;
                    sleepStartTime = currentTime;
                    Log.d("SLEEP_DEBUG", "SLEEP started at: " + sleepStartTime);
                }
            } else {
                if (isSleeping) {
                    isSleeping = false;
                    long wakeTime = currentTime;
                    int sleepMinutes = (int) ((wakeTime - sleepStartTime) / 1000 / 60);  // Tính thời gian ngủ trong phút
                    Log.d("SLEEP_DEBUG", "AWAKE at: " + wakeTime + ", duration: " + sleepMinutes + " minutes");

                    // Lưu dữ liệu giấc ngủ
                    saveSleepData(sleepStartTime, wakeTime, sleepMinutes);

                    // Cập nhật tổng thời gian ngủ
                    updateTotalSleepTime(sleepMinutes);
                }

                // Chỉ cập nhật lastMovementTime khi không ngủ
                if (!isSleeping) {
                    lastMovementTime = currentTime;  // Cập nhật lại thời gian chuyển động khi thức dậy
                }
            }

        }

        // Xử lý cảm biến khoảng cách (Proximity)
        if (event.sensor.getType() == Sensor.TYPE_PROXIMITY) {
            float distance = event.values[0];  // Lấy giá trị khoảng cách từ cảm biến Proximity

            Log.d("PROXIMITY_SENSOR", "Proximity distance: " + distance);

            // Nếu khoảng cách < 10 cm, có thể giả định người dùng đang ngủ
            if (distance < 10.0f) {
                if (!isSleeping) {
                    isSleeping = true;
                    sleepStartTime = currentTime;  // Lấy thời gian hiện tại làm thời gian bắt đầu giấc ngủ
                    Log.d("SLEEP_DEBUG", "Proximity triggered: SLEEP started at: " + sleepStartTime);
                }
            } else {
                if (isSleeping) {
                    isSleeping = false;
                    long wakeTime = currentTime;
                    int sleepMinutes = (int) ((wakeTime - sleepStartTime) / 1000 / 60);  // Tính thời gian ngủ trong phút
                    Log.d("SLEEP_DEBUG", "Proximity triggered: AWAKE at: " + wakeTime + ", duration: " + sleepMinutes + " minutes");

                    // Lưu dữ liệu giấc ngủ
                    saveSleepData(sleepStartTime, wakeTime, sleepMinutes);

                    // Cập nhật tổng thời gian ngủ
                    updateTotalSleepTime(sleepMinutes);
                }
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    private void saveSleepData(long startMillis, long endMillis, int sleepMinutes) {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            Log.d("SLEEP_DATA", "Người dùng chưa đăng nhập!");
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String ngayGhiNhan = dateFormat.format(calendar.getTime());

        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        String thoiGianDiNgu = timeFormat.format(startMillis);
        String thoiGianThucDay = timeFormat.format(endMillis);

        GiacNgu giacNgu = new GiacNgu(ngayGhiNhan, thoiGianDiNgu, thoiGianThucDay, sleepMinutes);

        firestore.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("GiacNgu")
                .add(giacNgu)
                .addOnSuccessListener(documentReference ->
                        Log.d("SLEEP_DATA", "Lưu dữ liệu thành công! ID: " + documentReference.getId()))
                .addOnFailureListener(e ->
                        Log.d("SLEEP_DATA", "Lỗi khi lưu dữ liệu: " + e.getMessage()));
    }

    private void updateTotalSleepTime(int sleepMinutes) {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            Log.d("SLEEP_DATA", "Người dùng chưa đăng nhập!");
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        DocumentReference userRef = firestore.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan");

        userRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                long totalSleepTime = documentSnapshot.getLong("tongThoiGianNgu") != null ? documentSnapshot.getLong("tongThoiGianNgu") : 0;
                totalSleepTime += sleepMinutes;
                Map<String, Object> updates = new HashMap<>();
                updates.put("tongThoiGianNgu", totalSleepTime);
                userRef.update(updates).addOnSuccessListener(aVoid ->
                                Log.d("SLEEP_DATA", "Cập nhật tổng thời gian ngủ thành công!"))
                        .addOnFailureListener(e ->
                                Log.d("SLEEP_DATA", "Lỗi khi cập nhật tổng thời gian ngủ: " + e.getMessage()));
            }
        }).addOnFailureListener(e ->
                Log.d("SLEEP_DATA", "Lỗi khi lấy thông tin người dùng: " + e.getMessage()));
    }
}
