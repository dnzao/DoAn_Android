package com.example.appsuckhoe.Activity;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.appsuckhoe.R;

public class Test extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private Sensor proximitySensor;
    private TextView textView, statusText;

    private long lastMovementTime = 0;
    private static final long INACTIVITY_THRESHOLD = 30000; // 30s không chuyển động
    private static final float MOVEMENT_DELTA_THRESHOLD = 1.0f; // Ngưỡng phát hiện chuyển động, tăng lên

    private boolean isSleeping = false;
    private float lastAcceleration = SensorManager.GRAVITY_EARTH;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.test);
        textView = findViewById(R.id.sensorDataText);
        statusText = findViewById(R.id.statusText);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
        if (proximitySensor != null) {
            sensorManager.registerListener(this, proximitySensor, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        long currentTime = SystemClock.elapsedRealtime();

        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            float acceleration = (float) Math.sqrt(x * x + y * y + z * z);
            float delta = Math.abs(acceleration - lastAcceleration);
            lastAcceleration = acceleration;

            long timeSinceLastMove = currentTime - lastMovementTime;

            textView.setText("Accelerometer (X, Y, Z): " + x + ", " + y + ", " + z +
                    "\nAcceleration: " + acceleration +
                    "\nΔ Acceleration: " + delta +
                    "\nTime since last move: " + timeSinceLastMove + "ms");

            // Kiểm tra xem giá trị z có gần bằng GRAVITY_EARTH không
            if (Math.abs(z - SensorManager.GRAVITY_EARTH) < MOVEMENT_DELTA_THRESHOLD) {
                // Nếu z gần GRAVITY_EARTH và không có chuyển động trong 30s, chuyển sang trạng thái ngủ
                if (timeSinceLastMove > INACTIVITY_THRESHOLD) {
                    if (!isSleeping) {
                        isSleeping = true;
                        statusText.setText("Status: Sleeping");
                        Log.d("SLEEP_DEBUG", "SLEEP triggered - z=" + z + ", time=" + timeSinceLastMove);
                    } else {
                        statusText.setText("Status: Still Sleeping...");
                    }
                }
            } else {
                // Nếu có chuyển động và hiện tại đang ở trạng thái ngủ, chuyển sang trạng thái thức dậy
                if (isSleeping) {
                    isSleeping = false;
                    statusText.setText("Status: Awake");
                    Log.d("SLEEP_DEBUG", "AWAKE triggered - delta=" + delta + ", time=" + timeSinceLastMove);
                    lastMovementTime = currentTime;  // Cập nhật lại thời gian chuyển động khi thức dậy
                } else {
                    statusText.setText("Movement detected");
                }
            }
        }

        if (event.sensor.getType() == Sensor.TYPE_PROXIMITY) {
            float distance = event.values[0];
            textView.append("\nProximity distance: " + distance);
        }
    }





    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Không sử dụng
    }
}
