package com.example.appsuckhoe.Activity;

import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.example.appsuckhoe.Activity.challenge.ChallengesActivity;
import com.example.appsuckhoe.Activity.nutrition.NutritionActivity;
import com.example.appsuckhoe.Activity.workout.LibraryActivity;
import com.example.appsuckhoe.R;
import com.example.appsuckhoe.firebase.FirebaseHelper;
import com.example.appsuckhoe.firebase.SleepDataHelper;
import com.example.appsuckhoe.firebase.SleepHelper;
import com.example.appsuckhoe.receiver.SleepReminderReceiver;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appsuckhoe.adapters.SleepTimeAdapter;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.listener.OnChartValueSelectedListener;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;
import android.app.TimePickerDialog;
import android.widget.EditText;
import java.util.Calendar;
import java.util.Map;

public class SleepActivity extends AppCompatActivity {

    private FirebaseHelper firebaseHelper;
    private SleepDataHelper sleepDataHelper;
    private TextView tvSleepDataForSelectedDate;
    private EditText etSuggestWakeUpTime;
    private ListView lvSuggestedSleepTimes;
    private String userId;
    private RecyclerView rvSleepTimes;
    private BarChart barChartSleep;
    private SleepTimeAdapter adapter;
    private List<String> suggestedTimes;
    private FirebaseFirestore db;

    private TextView txtSuggestSleepTime;
    private Button btnSuggestSleepTime;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sleep);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            startActivity(new Intent(SleepActivity.this, LoginActivity.class));
            finish();
            return;
        }
        userId = user.getUid();

        sleepDataHelper = new SleepDataHelper(this);
//        sleepDataHelper.checkSleepStatus(this);

        loadUserSleepData();

        btnSuggestSleepTime = findViewById(R.id.btnSuggestSleepTime);
        txtSuggestSleepTime = findViewById(R.id.txtSuggestSleepTime);
        etSuggestWakeUpTime = findViewById(R.id.etSuggestWakeUpTime);
        tvSleepDataForSelectedDate = findViewById(R.id.tvSleepDataForSelectedDate);
//        calendarView = findViewById(R.id.calendarView);
        rvSleepTimes = findViewById(R.id.rvSuggestedSleepTimes);
        rvSleepTimes.setLayoutManager(new LinearLayoutManager(this));
//        sleepTimeAdapter = new SleepTimeAdapter(new ArrayList<>());

        suggestedTimes = new ArrayList<>();
        adapter = new SleepTimeAdapter(suggestedTimes, new SleepTimeAdapter.OnSleepTimeClickListener() {
            @Override
            public void onSleepTimeClick(String sleepTime) {
                onSleepTimeSelected(sleepTime);
            }
        });

        rvSleepTimes.setLayoutManager(new LinearLayoutManager(this));
        rvSleepTimes.setAdapter(adapter);

        firebaseHelper = new FirebaseHelper();
        barChartSleep = findViewById(R.id.barChartSleep);

        loadSleepDataForLast7Days();

        etSuggestWakeUpTime.setOnClickListener(v -> openTimePicker());

        btnSuggestSleepTime.setOnClickListener(v -> saveSleepAndWakeUpTime());




        // Xử lý điều hướng
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_sleep) return true;

            Intent intent = null;
            if (id == R.id.nav_home) intent = new Intent(SleepActivity.this, HomeActivity.class);
            else if (id == R.id.nav_nutrition) intent = new Intent(SleepActivity.this, NutritionActivity.class);
            else if (id == R.id.nav_challenges) intent = new Intent(SleepActivity.this, ChallengesActivity.class);
            else if (id == R.id.nav_library) intent = new Intent(SleepActivity.this, LibraryActivity.class);

            if (intent != null) {
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Bắt đầu theo dõi dữ liệu giấc ngủ (false = cảm biến thực, true = mô phỏng)
        sleepDataHelper.startTracking(true);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Dừng theo dõi khi tạm dừng activity
        sleepDataHelper.stopTracking();
    }

    private void openTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int currentHour = calendar.get(Calendar.HOUR_OF_DAY);
        int currentMinute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this, (view, hourOfDay, minute) -> {
            etSuggestWakeUpTime.setText(String.format("%02d:%02d", hourOfDay, minute));
            showSuggestions(hourOfDay, minute);
        },
                currentHour, currentMinute, true
        );
        timePickerDialog.show();
    }

    private void showSuggestions(int wakeHour, int wakeMinute) {
        List<String> suggested = SleepHelper.suggestSleepTimes(wakeHour, wakeMinute);

        if (suggested == null || suggested.isEmpty()) {
            Toast.makeText(SleepActivity.this, "Không có giờ ngủ gợi ý", Toast.LENGTH_SHORT).show();
            return;
        }

        suggestedTimes.clear();  // Làm sạch danh sách cũ
        suggestedTimes.addAll(suggested);  // Thêm các giờ mới vào danh sách

        adapter.notifyDataSetChanged();  // Thông báo cho adapter biết danh sách đã thay đổi
    }

    private void onSleepTimeSelected(String sleepTime) {
        String wakeTime = etSuggestWakeUpTime.getText().toString().trim();
        if (!wakeTime.isEmpty() && !sleepTime.isEmpty()) {
            // Hiển thị giờ ngủ vào TextView
            txtSuggestSleepTime.setText(sleepTime);
        }
    }

    private void saveSleepAndWakeUpTime() {
        // Lấy giờ ngủ và giờ thức dậy từ EditText và TextView
        String wakeUpTime = etSuggestWakeUpTime.getText().toString().trim();
        String sleepTime = txtSuggestSleepTime.getText().toString().trim();

        if (wakeUpTime.isEmpty() || sleepTime.isEmpty()) {
            Toast.makeText(SleepActivity.this, "Vui lòng chọn cả giờ ngủ và giờ thức dậy", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Xử lý và lấy chỉ giờ và phút từ sleepTime, loại bỏ phần mô tả
            String[] sleepTimeParts = sleepTime.split(" ");
            String[] timeParts = sleepTimeParts[0].split(":"); // Chia theo dấu ":"

            int sleepHour = Integer.parseInt(timeParts[0]); // Lấy giờ
            int sleepMinute = Integer.parseInt(timeParts[1]); // Lấy phút

            // Lưu dữ liệu vào Firestore
            Map<String, Object> sleepData = new HashMap<>();
            sleepData.put("wakeUpTime", wakeUpTime);
            sleepData.put("sleepTime", sleepTime);

            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("TaiKhoan").document(userId)
                    .collection("NguoiDung").document("ThongTinCaNhan")
                    .collection("GiacNguDeXuat")
                    .document("GioDeXuat")
                    .set(sleepData)
                    .addOnSuccessListener(aVoid -> {
                        // Thông báo lưu thành công
                        Toast.makeText(SleepActivity.this, "Lưu giờ ngủ và giờ thức dậy thành công", Toast.LENGTH_SHORT).show();

                        // Lên lịch nhắc nhở giờ đi ngủ
                        scheduleSleepReminder(sleepHour, sleepMinute);
                    })
                    .addOnFailureListener(e -> {
                        // Thông báo lỗi
                        Toast.makeText(SleepActivity.this, "Lỗi khi lưu dữ liệu", Toast.LENGTH_SHORT).show();
                    });
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(SleepActivity.this, "Có lỗi xảy ra khi lưu dữ liệu", Toast.LENGTH_SHORT).show();
        }
    }


    private void loadUserSleepData() {
        if (userId == null) {
            Toast.makeText(SleepActivity.this, "User ID không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("GiacNguDeXuat")
                .document("GioDeXuat")
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Lấy giá trị từ document nếu tồn tại
                        String wakeUpTime = documentSnapshot.getString("wakeUpTime");
                        String sleepTime = documentSnapshot.getString("sleepTime");

                        // Cập nhật vào các view tương ứng nếu có giá trị
                        if (wakeUpTime != null) {
                            etSuggestWakeUpTime.setText(wakeUpTime);
                        }
                        if (sleepTime != null) {
                            txtSuggestSleepTime.setText(sleepTime);
                        }
                    } else {
//                        Toast.makeText(SleepActivity.this, "Không tìm thấy dữ liệu giấc ngủ", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(SleepActivity.this, "Lỗi khi tải dữ liệu", Toast.LENGTH_SHORT).show();
                });
    }

    private void scheduleSleepReminder(int hour, int minute) {
        // Kiểm tra quyền SCHEDULE_EXACT_ALARM
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !getSystemService(AlarmManager.class).canScheduleExactAlarms()) {
            Toast.makeText(this, "Thiết bị chưa cho phép đặt báo thức chính xác, hãy cấp quyền trong Cài đặt.", Toast.LENGTH_LONG).show();
            return;
        }

        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        Intent intent = new Intent(this, SleepReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        // Nếu thời gian nhắc nhở đã qua, đặt lại cho ngày hôm sau
        if (calendar.before(Calendar.getInstance())) {
            calendar.add(Calendar.DATE, 1);
        }

        // Sử dụng setExactAndAllowWhileIdle để đảm bảo báo thức vẫn chạy khi ở chế độ tiết kiệm năng lượng
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
    }


    private void loadSleepDataForLast7Days() {
        List<SleepEntry> sleepEntries = new ArrayList<>();
        int[] count = {0};

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        for (int i = 0; i < 7; i++) {
            Calendar day = (Calendar) calendar.clone();
            day.add(Calendar.DAY_OF_YEAR, -i);
            String dateString = dateFormat.format(day.getTime());
            int finalI = i;
            firebaseHelper.getSleepDataByDate(userId, dateString, sleepData -> {
                float totalHours = 0;
                if (sleepData != null) {
                    totalHours = sleepData.getTongThoiGianNgu() / 60f;
                }

                sleepEntries.add(new SleepEntry(dateString, totalHours));
                count[0]++;

                if (count[0] == 7) {
                    // Sắp xếp lại sleepEntries theo ngày (muốn mới nhất bên phải thì sort tăng dần)
                    sleepEntries.sort((e1, e2) -> e1.date.compareTo(e2.date));

                    List<BarEntry> entries = new ArrayList<>();
                    List<String> labels = new ArrayList<>();
                    for (int j = 0; j < sleepEntries.size(); j++) {
                        entries.add(new BarEntry(j, sleepEntries.get(j).totalHours));
                        labels.add(formatDateForLabel(sleepEntries.get(j).date));
                    }
                    setupBarChart(entries, labels);
                }
            });
        }
    }

    // Class SleepEntry tạm để gom date với hours
    private static class SleepEntry {
        String date;
        float totalHours;

        SleepEntry(String date, float totalHours) {
            this.date = date;
            this.totalHours = totalHours;
        }
    }

    // Hàm format lại thành "dd/MM" cho trục X
    private String formatDateForLabel(String dateStr) {
        try {
            SimpleDateFormat sdfInput = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat sdfOutput = new SimpleDateFormat("dd/MM", Locale.getDefault());
            Date date = sdfInput.parse(dateStr);
            return sdfOutput.format(date);
        } catch (Exception e) {
            return "";
        }
    }

    private void setupBarChart(List<BarEntry> entries, List<String> labels) {
        BarDataSet dataSet = new BarDataSet(entries, "Giờ ngủ");
        dataSet.setColor(ContextCompat.getColor(this, R.color.teal_700));

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.9f);

        barChartSleep.setData(barData);
        barChartSleep.setFitBars(true);
        barChartSleep.getDescription().setEnabled(false);

        barChartSleep.setScaleEnabled(false);
        barChartSleep.setPinchZoom(false);
        barChartSleep.setTouchEnabled(true);

        // Custom trục X
        XAxis xAxis = barChartSleep.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);

        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;
                if (index >= 0 && index < labels.size()) {
                    return labels.get(index);
                } else {
                    return "";
                }
            }
        });

        // Custom trục Y
        YAxis leftAxis = barChartSleep.getAxisLeft();
        leftAxis.setGranularity(1f);
        barChartSleep.getAxisRight().setEnabled(false);

        barChartSleep.setOnChartValueSelectedListener(new OnChartValueSelectedListener() {
            @Override
            public void onValueSelected(Entry e, Highlight h) {
                Log.d("ChartClick", "Entry X: " + e.getX());
                int index = Math.round(e.getX());

                if (index >= 0 && index < labels.size()) {
                    String dayMonth = labels.get(index); // ví dụ "27/04"
                    Log.d("ChartClick", "Selected day/month: " + dayMonth);

                    // Convert day/month sang yyyy-MM-dd
                    String fullDate = "2025-" + dayMonth.substring(3, 5) + "-" + dayMonth.substring(0, 2);
                    // Ví dụ: "2025-04-27"
                    Log.d("ChartClick", "Selected full date: " + fullDate);

                    fetchSleepDataForDate(fullDate);
                } else {
                    Log.d("ChartClick", "Index out of bounds: " + index);
                }
            }



            @Override
            public void onNothingSelected() {
                // Không làm gì khi không chọn cột
            }
        });

        barChartSleep.invalidate();
    }

    private void fetchSleepDataForDate(String date) {
        Log.d("FirebaseFetch", "Fetching data for date: " + date + " and userId: " + userId);

        firebaseHelper.getSleepDataByDate(userId, date, sleepData -> {
            if (sleepData != null) {
                Log.d("FirebaseFetch", "Data found: " + sleepData.toString());

                float totalHours = sleepData.getTongThoiGianNgu() / 60f;
                String sleepQuality;

                if (totalHours >= 7.5) {
                    sleepQuality = "Giấc ngủ sâu và đủ giấc 💤";
                } else if (totalHours >= 6.0) {
                    sleepQuality = "Giấc ngủ bình thường 🙂";
                } else {
                    sleepQuality = "Giấc ngủ nông hoặc thiếu ngủ 😴";
                }

                String sleepDetails = String.format("Ngày: %s\nGiờ đi ngủ: %s\nGiờ dậy: %s\nTổng số giờ ngủ: %.2f giờ\nChất lượng giấc ngủ: %s",
                        date, sleepData.getThoiGianDiNgu(), sleepData.getThoiGianThucDay(), totalHours, sleepQuality);

                showSleepDetailDialog(sleepDetails);
            } else {
                Log.d("FirebaseFetch", "No data found for date: " + date);
                Toast.makeText(SleepActivity.this, "Không có dữ liệu giấc ngủ cho ngày: " + date, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showSleepDetailDialog(String sleepDetails) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Chi tiết giấc ngủ");
        builder.setMessage(sleepDetails);
        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }




}