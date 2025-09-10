package com.example.appsuckhoe.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.appsuckhoe.R;
import com.example.appsuckhoe.model.NguoiDung;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {
    private EditText etFullName, etAge, etGender, etHeight, etWeight, etMedicalCondition, etAllergy, etLifestyle;
    private Button btnSaveProfile, btnLogout;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private FirebaseUser currentUser;
    private TextView btnClose;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        auth = FirebaseAuth.getInstance();
        currentUser = auth.getCurrentUser();
        db = FirebaseFirestore.getInstance();

        etFullName = findViewById(R.id.etFullName);
        etAge = findViewById(R.id.etAge);
        etGender = findViewById(R.id.etGender);
        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);
        etMedicalCondition = findViewById(R.id.etMedicalCondition);
        etAllergy = findViewById(R.id.etAllergy);
        etLifestyle = findViewById(R.id.etLifestyle);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> logoutUser());
        btnSaveProfile.setOnClickListener(v -> saveProfileData());
        btnClose = findViewById(R.id.btnClose);

        btnClose.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, HomeActivity.class);
            startActivity(intent);
            finish();
        });
        if (currentUser != null) {        TextView btnClose = findViewById(R.id.btnClose);

            loadProfileData();
        }
    }

    private void saveProfileData() {
        if (currentUser == null) {
            Toast.makeText(this, "Người dùng chưa đăng nhập!", Toast.LENGTH_SHORT).show();
            return;
        }

        String fullName = etFullName.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();
        String gender = etGender.getText().toString().trim();
        String heightStr = etHeight.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();
        String medicalCondition = etMedicalCondition.getText().toString().trim();
        String allergy = etAllergy.getText().toString().trim();
        String lifestyle = etLifestyle.getText().toString().trim();

        if (TextUtils.isEmpty(fullName) || TextUtils.isEmpty(ageStr) || TextUtils.isEmpty(gender) ||
                TextUtils.isEmpty(heightStr) || TextUtils.isEmpty(weightStr)) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin bắt buộc!", Toast.LENGTH_SHORT).show();
            return;
        }

        int age;
        double height, weight;
        try {
            age = Integer.parseInt(ageStr);
            height = Double.parseDouble(heightStr);
            weight = Double.parseDouble(weightStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Vui lòng nhập đúng định dạng số!", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = currentUser.getUid();
        NguoiDung nguoiDung = new NguoiDung(userId, fullName, age, gender, height, weight, medicalCondition, allergy, lifestyle);

        db.collection("TaiKhoan").document(userId).collection("NguoiDung").document("ThongTinCaNhan")
                .set(nguoiDung)
                .addOnSuccessListener(aVoid -> Toast.makeText(ProfileActivity.this, "Lưu thành công!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(ProfileActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void loadProfileData() {
        if (currentUser == null) return;

        String userId = currentUser.getUid();

        db.collection("TaiKhoan").document(userId).collection("NguoiDung").document("ThongTinCaNhan")
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        NguoiDung nguoiDung = documentSnapshot.toObject(NguoiDung.class);
                        if (nguoiDung != null) {
                            etFullName.setText(nguoiDung.getHoTen());
                            etAge.setText(String.valueOf(nguoiDung.getTuoi()));
                            etGender.setText(nguoiDung.getGioiTinh());
                            etHeight.setText(String.valueOf(nguoiDung.getChieuCao()));
                            etWeight.setText(String.valueOf(nguoiDung.getCanNang()));
                            etMedicalCondition.setText(nguoiDung.getBenhLyNen());
                            etAllergy.setText(nguoiDung.getDiUngThucPham());
                            etLifestyle.setText(nguoiDung.getLoiSong());
                        }
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(ProfileActivity.this, "Lỗi tải dữ liệu!", Toast.LENGTH_SHORT).show());
    }

    private void logoutUser() {
        auth.signOut();
        Toast.makeText(this, "Đăng xuất thành công!", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
        finish();
    }
}
