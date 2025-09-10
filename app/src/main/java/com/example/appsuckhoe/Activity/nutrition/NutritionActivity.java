package com.example.appsuckhoe.Activity.nutrition;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appsuckhoe.Activity.HomeActivity;
import com.example.appsuckhoe.Activity.LoginActivity;
import com.example.appsuckhoe.Activity.SleepActivity;
import com.example.appsuckhoe.Activity.challenge.ChallengesActivity;
import com.example.appsuckhoe.Activity.workout.LibraryActivity;
import com.example.appsuckhoe.R;
import com.example.appsuckhoe.adapters.ExerciseAdapter;
import com.example.appsuckhoe.adapters.FoodAdapter;
import com.example.appsuckhoe.adapters.SuggestedFoodAdapter;
import com.example.appsuckhoe.firebase.CalorieDataHelper;
import com.example.appsuckhoe.firebase.FirebaseHelper;
import com.example.appsuckhoe.firebase.StepTracker;
import com.example.appsuckhoe.model.CalorieIntake;
import com.example.appsuckhoe.model.Exercise;
import com.example.appsuckhoe.model.FoodItem;
import com.example.appsuckhoe.model.Muctieu;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import android.content.SharedPreferences;


public class NutritionActivity extends AppCompatActivity implements StepTracker.CalorieUpdateListener {

    private TextView tvTotalCalories, tvCaloNapVao, tvCaloTieuThu, tvTotalCalories2;
    private Button btnViewDetails, btnSave, btnViewDetailsNapVao, btnDeXuatBaiTap, btnDeXuatMonAn;
    private String userId;
    private FirebaseHelper firebaseHelper;
    private TextView tvCanNangBanDau;
    private EditText etCanNangMongMuon;
    private double canNangBanDau = 0;
    private EditText etThoiHan;
    private TextView tvThoiHan;
    private TextView tvCaloNapVaoMoiNgay, tvCaloTieuThuMoiNgay;
    private RecyclerView recyclerViewMonAn, recyclerViewBaiTap;
    private StepTracker stepTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nutrition);

        // Kiểm tra đăng nhập
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            startActivity(new Intent(NutritionActivity.this, LoginActivity.class));
            finish();
            return;
        }
        userId = user.getUid();

        // Ánh xạ UI
        tvTotalCalories = findViewById(R.id.tvTotalCalories);
        tvTotalCalories2 = findViewById(R.id.tvTotalCalories2);
        btnViewDetails = findViewById(R.id.btnViewDetails);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        tvCanNangBanDau = findViewById(R.id.tvCanangBD);
        etCanNangMongMuon = findViewById(R.id.edCanNangMongMuon);
        btnSave = findViewById(R.id.btnSave);
        tvCaloNapVao = findViewById(R.id.tvCaloMucTieuNap);
        tvCaloTieuThu = findViewById(R.id.tvCaloMucTieu);
        etThoiHan = findViewById(R.id.etThoiHan);
        tvThoiHan = findViewById(R.id.tvTh);
        tvCaloNapVaoMoiNgay = findViewById(R.id.tvCaloNapVaoMoiNgay);
        tvCaloTieuThuMoiNgay = findViewById(R.id.tvCaloTieuThuMoiNgay);
        btnViewDetailsNapVao = findViewById(R.id.btnViewDetails2);
        firebaseHelper = new FirebaseHelper();
        btnDeXuatBaiTap = findViewById(R.id.btnDeXuatBaiTap);
        btnDeXuatMonAn = findViewById(R.id.btnDeXuatMonAn);
        recyclerViewBaiTap = findViewById(R.id.recyclerViewBaiTap);
        recyclerViewBaiTap.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewMonAn = findViewById(R.id.recyclerViewMonAn);
        recyclerViewMonAn.setLayoutManager(new LinearLayoutManager(this));


//        stepTracker = new StepTracker(this);
//        stepTracker.setCalorieUpdateListener(this);
        // Cân nặng ban đầu
        getInitialWeight();
        loadTargetWeight();
//        stepTracker.startTracking(true);
        // Lưu mục tiêu khi nhấn nút lưu
        btnSave.setOnClickListener(v -> {
            String canNangMongMuonStr = etCanNangMongMuon.getText().toString().trim();
            String thoiHanStr = etThoiHan.getText().toString().trim();

            if (canNangMongMuonStr.isEmpty() || thoiHanStr.isEmpty()) {
                Toast.makeText(NutritionActivity.this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double canNangMongMuon = Double.parseDouble(canNangMongMuonStr);
                int thoiHan = Integer.parseInt(thoiHanStr);

                if (canNangMongMuon <= 0 || thoiHan <= 0) {
                    Toast.makeText(NutritionActivity.this, "Cân nặng và thời hạn phải lớn hơn 0!", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Lấy cân nặng hiện tại trước khi lưu mục tiêu
                firebaseHelper.getCanNang(userId, weight -> {
                    canNangBanDau = weight;
                    saveTargetWeight(canNangMongMuon, thoiHan);

                    loadTargetWeight();
                });

            } catch (NumberFormatException e) {
                Toast.makeText(NutritionActivity.this, "Vui lòng nhập số hợp lệ!", Toast.LENGTH_SHORT).show();
            }
        });

        // Calo tiêu thụ
        CalorieDataHelper.taoDuLieuCalo();
        loadTotalCalories();
        loadTotalCalories2();


        // Sự kiện xem chi tiết
        btnViewDetails.setOnClickListener(v -> showCalorieDetailsDialog());
        btnViewDetailsNapVao.setOnClickListener(v -> {
            Intent intent = new Intent(NutritionActivity.this, CaLoNapVaoActivity.class);
            startActivity(intent);
        });

        // Xử lý sự kiện khi nhấn nút Đề xuất bài tập
        btnDeXuatBaiTap.setOnClickListener(v -> {
            // Lấy giá trị calo tiêu thụ mỗi ngày từ SharedPreferences
            SharedPreferences sharedPreferences = getSharedPreferences("MucTieuPrefs", MODE_PRIVATE);
            float caloTieuThuPerDay = sharedPreferences.getFloat("caloTieuThuPerDay", 0);

            // Truy vấn Firestore để lấy danh sách bài tập
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("BaiTap")
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        List<Exercise> exerciseList = new ArrayList<>();
                        long totalCalo = 0;

                        // Duyệt qua từng bài tập và tính tổng calo
                        for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                            long caloTieuThu = document.getLong("caloTieuThu");
                            String tenBaiTap = document.getString("tenBaiTap");
                            String loaiBaiTap = document.getString("loaiBaiTap");
                            String videoUrl = document.getString("videoUrl");

                            // Tạo đối tượng Exercise
                            Exercise exercise = new Exercise(tenBaiTap, loaiBaiTap, videoUrl, caloTieuThu);
                            exerciseList.add(exercise);
                            totalCalo += caloTieuThu;

                            // Kiểm tra nếu tổng calo gần bằng caloTieuThuPerDay
                            if (Math.abs(totalCalo - caloTieuThuPerDay) < 100) {  // Cho phép sai số nhỏ
                                break;
                            }
                        }

                        // Cập nhật RecyclerView với danh sách bài tập tìm được
                        ExerciseAdapter exerciseAdapter = new ExerciseAdapter(NutritionActivity.this, exerciseList);
                        recyclerViewBaiTap.setAdapter(exerciseAdapter);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(NutritionActivity.this, "Lỗi khi lấy bài tập từ Firestore", Toast.LENGTH_SHORT).show();
                    });
        });


        // Xử lý sự kiện khi nhấn nút Đề xuất món ăn
        Set<String> monAnDaDeXuat = new HashSet<>();

        btnDeXuatMonAn.setOnClickListener(v -> {
            SharedPreferences sharedPreferences = getSharedPreferences("MucTieuPrefs", MODE_PRIVATE);
            float caloTieuNapVaoDay = sharedPreferences.getFloat("caloNapVaoPerDay", 0);

            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("MonAn")
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        List<FoodItem> danhSachDeXuat = new ArrayList<>();
                        long tongCalo = 0;

                        for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                            String tenMon = document.getString("tenMon");
                            if (monAnDaDeXuat.contains(tenMon)) continue;

                            Object caloObj = document.get("calo");
                            int calo = 0;
                            if (caloObj instanceof Long) {
                                calo = ((Long) caloObj).intValue();
                            } else if (caloObj instanceof Integer) {
                                calo = (Integer) caloObj;
                            } else {

                                Log.e("Firestore", "Trường 'calo' không phải kiểu số hợp lệ");
                            }

                            FoodItem foodItem = new FoodItem(tenMon, calo);
                            danhSachDeXuat.add(foodItem);
                            tongCalo += calo;
                            monAnDaDeXuat.add(tenMon);

                            if (Math.abs(tongCalo - caloTieuNapVaoDay) < 100) {
                                break;
                            }
                        }

                        if (danhSachDeXuat.isEmpty()) {
                            Toast.makeText(this, "Đã hết món để đề xuất!", Toast.LENGTH_SHORT).show();
                        }

                        // Tạo SuggestedFoodAdapter với danh sách món ăn và listener
                        SuggestedFoodAdapter adapter = new SuggestedFoodAdapter(danhSachDeXuat, new SuggestedFoodAdapter.OnFoodClickListener() {
                            @Override
                            public void onFoodClick(FoodItem item) {
                                // Thêm món ăn vào Firestore
                                themMonAnVaoFirestore(item);
                            }
                        });
                        recyclerViewMonAn.setAdapter(adapter);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Lỗi khi lấy món ăn từ Firestore", Toast.LENGTH_SHORT).show();
                    });
        });

        // Xử lý điều hướng
        bottomNavigationView.setSelectedItemId(R.id.nav_nutrition);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Intent intent = null;
            if (id == R.id.nav_home)
                intent = new Intent(NutritionActivity.this, HomeActivity.class);
            else if (id == R.id.nav_sleep)
                intent = new Intent(NutritionActivity.this, SleepActivity.class);
            else if (id == R.id.nav_challenges)
                intent = new Intent(NutritionActivity.this, ChallengesActivity.class);
            else if (id == R.id.nav_library)
                intent = new Intent(NutritionActivity.this, LibraryActivity.class);

            if (intent != null) {
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
    }

    @Override
    public void onCalorieUpdated() {
        // Gọi phương thức hiển thị chi tiết calo khi dữ liệu được cập nhật
        showCalorieDetailsDialog();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTotalCalories2();
//        stepTracker.startTracking(true); // Tiếp tục theo dõi bước
    }

//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//        if (stepTracker != null) {
//            stepTracker.stopTracking();  // Dừng theo dõi và lưu dữ liệu
//        }
//    }
    private void loadTotalCalories() {
        if (userId == null) return;
        firebaseHelper.getAllCaloData(userId, this::updateTotalCaloriesUI);
    }

    private void updateTotalCaloriesUI(List<CalorieIntake> calorieList) {
        int totalCalories = 0;
        if (calorieList == null || calorieList.isEmpty()) {
            tvTotalCalories.setText("Chưa có dữ liệu calo.");
            return;
        }
        for (CalorieIntake calorieIntake : calorieList) {
            totalCalories += calorieIntake.getTongCaloTieuHao();
        }
        tvTotalCalories.setText(String.format("%d kcal", totalCalories));
    }

    private void loadTotalCalories2() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        String userId = user.getUid();

        db.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("CaloNapVao")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    int totalCalories = 0;
                    for (DocumentSnapshot doc : querySnapshot) {
                        Long calo = doc.getLong("calo");
                        if (calo != null) {
                            totalCalories += calo;
                        }
                    }
                    tvTotalCalories2.setText(String.valueOf(totalCalories) + " kcal");
                })
                .addOnFailureListener(e -> {
                    tvTotalCalories2.setText("Lỗi tải dữ liệu");
                    Log.e("NutritionActivity", "Lỗi khi tải CaloNapVao: ", e);
                });
    }

    private void getInitialWeight() {
        if (userId == null) return;
        firebaseHelper.getCanNang(userId, canNang -> {
            if (canNang != null) {
                canNangBanDau = canNang;
                tvCanNangBanDau.setText(canNang + " kg");

                // Cập nhật cân nặng vào StepTracker sau khi lấy được từ Firebase
//                if (stepTracker != null) {
//                    stepTracker.setUserWeight(canNang);
//                }
            } else {
                tvCanNangBanDau.setText("Không có dữ liệu");
            }
        });
    }


    private void saveTargetWeight(double canNangMongMuon, int thoiHan) {
        if (canNangMongMuon <= 0 || thoiHan <= 0) {
            Toast.makeText(this, "Cân nặng và thời hạn phải hợp lệ!", Toast.LENGTH_SHORT).show();
            return;
        }

        firebaseHelper.getCanNang(userId, weight -> {
            canNangBanDau = weight;
            Muctieu muctieu = new Muctieu(canNangMongMuon, 0, 0, thoiHan);
            calculateCalo(canNangMongMuon, canNangBanDau, muctieu);
        });
    }

    private void calculateCalo(double canNangMongMuon, double canNangBanDau, Muctieu muctieu) {
        double caloTrong1Kg = 7700;
        double caloTieuThu;
        double caloNapVao;
        int thoiHan = muctieu.getThoiHan();

        if (canNangMongMuon < canNangBanDau) {
            caloTieuThu = (canNangBanDau - canNangMongMuon) * caloTrong1Kg;
            caloNapVao = 2000 * thoiHan;
        } else if (canNangMongMuon > canNangBanDau) {
            caloTieuThu = 2500 * thoiHan;
            caloNapVao = (canNangMongMuon - canNangBanDau) * caloTrong1Kg;
        } else {
            caloTieuThu = 2000 * thoiHan;
            caloNapVao = 2000 * thoiHan;
        }

        double caloNapVaoPerDay = caloNapVao / thoiHan;
        double caloTieuThuPerDay = caloTieuThu / thoiHan;

        runOnUiThread(() -> {
            tvCaloTieuThuMoiNgay.setText("Calo tiêu thụ mỗi ngày: " + caloTieuThuPerDay + " calo");
            tvCaloNapVaoMoiNgay.setText("Calo nạp vào mỗi ngày: " + caloNapVaoPerDay + " calo");
        });

        muctieu.setCaloNapVao(caloNapVao);
        muctieu.setCaloTieuThu(caloTieuThu);

        // Lưu vào SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("MucTieuPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putFloat("caloNapVaoPerDay", (float) caloNapVaoPerDay);
        editor.putFloat("caloTieuThuPerDay", (float) caloTieuThuPerDay);
        editor.apply();

        //Lưu vào firebase
        firebaseHelper.saveMucTieuData(userId, canNangMongMuon, caloNapVao, caloTieuThu, thoiHan);
        Log.d("DEBUG", "Đã lưu: caloNapVao=" + caloNapVao + ", caloTieuThu=" + caloTieuThu);
    }

    private void loadTargetWeight() {
        if (userId == null) return;
        firebaseHelper.getMucTieuData(userId, muctieu -> {
            if (muctieu != null) {
                Log.d("DEBUG", "Dữ liệu lấy về: " + muctieu.getCaloTieuThu() + " - " + muctieu.getCaloNapVao());
                etCanNangMongMuon.setText(muctieu.getCanNangMongMuon() + "");
                tvCaloTieuThu.setText(muctieu.getCaloTieuThu() + " calo");
                tvCaloNapVao.setText(muctieu.getCaloNapVao() + " calo");
                etThoiHan.setText(String.valueOf(muctieu.getThoiHan()));
                calculateCalo(muctieu.getCanNangMongMuon(), canNangBanDau, muctieu);

            } else {
                Log.d("DEBUG", "Không có dữ liệu từ Firebase!");
                tvCaloTieuThu.setText("Chưa có mục tiêu");
                tvCaloNapVao.setText("Chưa có mục tiêu");
            }
        });
    }


    private void showCalorieDetailsDialog() {
        if (userId == null) return;
        firebaseHelper.getAllCaloData(userId, calorieList -> {
            StringBuilder details = new StringBuilder();
            if (calorieList == null || calorieList.isEmpty()) {
                details.append("Chưa có dữ liệu calo.");
            } else {
                for (CalorieIntake calorieIntake : calorieList) {
                    String thoiGian = calorieIntake.getGioCapNhat() != null ? calorieIntake.getGioCapNhat() : "Chưa có giờ cập nhật";
                    details.append("Ngày: ").append(thoiGian)
                            .append("\nCalo tiêu thụ: ").append(calorieIntake.getTongCaloTieuHao())
                            .append(" kcal\n--------------------------------------------------\n");
                }
            }

            // Hiển thị dialog
            new AlertDialog.Builder(this)
                    .setTitle("Chi tiết lượng calo tiêu thụ")
                    .setMessage(details.toString())
                    .setPositiveButton("Đóng", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }
    private void themMonAnVaoFirestore(FoodItem foodItem) {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        Map<String, Object> data = new HashMap<>();
        data.put("tenMon", foodItem.getTenMon());
        data.put("calo", foodItem.getCalo());
        com.google.firebase.Timestamp timestamp = new com.google.firebase.Timestamp(foodItem.getDate());
        data.put("date", timestamp);

        FirebaseFirestore.getInstance()
                .collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("CaloNapVao")
                .add(data)
                .addOnSuccessListener(docRef -> {
                    Toast.makeText(this, "Đã thêm món ăn vào danh sách", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi khi thêm món ăn", Toast.LENGTH_SHORT).show();
                });
    }


}
