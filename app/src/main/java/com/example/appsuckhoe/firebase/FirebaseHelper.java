package com.example.appsuckhoe.firebase;

import android.util.Log;

import androidx.annotation.NonNull;
import com.example.appsuckhoe.model.*;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.ArrayList;
import java.util.List;
import com.google.firebase.firestore.*;
public class FirebaseHelper {
    private final FirebaseFirestore db;

    public FirebaseHelper() {
        db = FirebaseFirestore.getInstance();
    }

    // Lưu dữ liệu giấc ngủ vào Firestore
    public void saveSleepData(String userId, GiacNgu sleepData, Consumer<Boolean> callback) {
        Map<String, Object> data = new HashMap<>();
        data.put("ngayGhiNhan", sleepData.getNgayGhiNhan());
        data.put("thoiGianDiNgu", sleepData.getThoiGianDiNgu());
        data.put("thoiGianThucDay", sleepData.getThoiGianThucDay());
        data.put("tongThoiGianNgu", sleepData.getTongThoiGianNgu());

        db.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("GiacNgu")
                .add(data)
                .addOnSuccessListener(documentReference -> {
                    Log.d("FirebaseHelper", "Dữ liệu giấc ngủ đã được lưu!");
                    callback.accept(true);
                })
                .addOnFailureListener(e -> {
                    Log.e("FirebaseHelper", "Lỗi khi lưu dữ liệu giấc ngủ: " + e.getMessage());
                    callback.accept(false);
                });
    }

    // Lấy dữ liệu giấc ngủ theo ngày
    public void getSleepDataByDate(String userId, String date, Consumer<GiacNgu> callback) {
        db.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("GiacNgu")
                .whereEqualTo("ngayGhiNhan", date)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        QuerySnapshot result = task.getResult();
                        for (QueryDocumentSnapshot document : result) {
                            GiacNgu sleepData = document.toObject(GiacNgu.class);
                            callback.accept(sleepData);
                            return;
                        }
                    }
                    callback.accept(null);
                })
                .addOnFailureListener(e -> {
                    Log.e("FirebaseHelper", "Lỗi khi lấy dữ liệu giấc ngủ: " + e.getMessage());
                    callback.accept(null);
                });
    }

    //Lấy dữ liệu calo theo ngày
    public void getCaloDataByDate(String userId, String date, Consumer<List<CalorieIntake>> callback) {
        db.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("CaloTieuThu")
                .whereEqualTo("ngayGhiNhan", date)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        QuerySnapshot result = task.getResult();
                        List<CalorieIntake> caloList = new ArrayList<>();
                        for (QueryDocumentSnapshot document : result) {
                            CalorieIntake caloData = document.toObject(CalorieIntake.class);
                            caloList.add(caloData);
                        }
                        callback.accept(caloList);  // Gửi tất cả dữ liệu
                    } else {
                        callback.accept(Collections.emptyList());
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("FirebaseHelper", "Lỗi khi lấy dữ liệu calo: " + e.getMessage());
                    callback.accept(Collections.emptyList());
                });
    }

    public void getAllCaloData(String userId, Consumer<List<CalorieIntake>> callback) {
        db.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("CaloTieuThu")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        List<CalorieIntake> caloList = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            CalorieIntake caloData = document.toObject(CalorieIntake.class);
                            caloList.add(caloData);
                        }
                        callback.accept(caloList);
                    } else {
                        callback.accept(Collections.emptyList());
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("FirebaseHelper", "Lỗi khi lấy dữ liệu calo: " + e.getMessage());
                    callback.accept(Collections.emptyList());
                });
    }

    public void getCanNang(String userId, Consumer<Double> callback) {
        db.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Double canNang = documentSnapshot.getDouble("canNang");
                        callback.accept(canNang);
                    } else {
                        callback.accept(null);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("FirebaseHelper", "Lỗi khi lấy cân nặng: " + e.getMessage());
                    callback.accept(null);
                });
    }

    // Lưu mục tiêu vào Firestore
    public void saveMucTieuData(String userId, double canNangMongMuon, double caloNapVao, double caloTieuThu, int thoiHan) {
        if (userId == null || userId.isEmpty()) {
            Log.e("FirebaseHelper", "Lỗi: userId không hợp lệ!");
            return;
        }
        if (canNangMongMuon <= 0 || thoiHan <= 0) {
            Log.e("FirebaseHelper", "Lỗi: Cân nặng và thời hạn phải hợp lệ!");
            return;
        }

        Map<String, Object> mucTieuData = new HashMap<>();
        mucTieuData.put("canNangMongMuon", canNangMongMuon);
        mucTieuData.put("CaloNapVao", caloNapVao);
        mucTieuData.put("CaloTieuThu", caloTieuThu);
        mucTieuData.put("thoiHan", thoiHan);

        db.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("MucTieu").document("mucTieuData")
                .set(mucTieuData, SetOptions.merge())  // Không ghi đè mà chỉ cập nhật trường thay đổi
                .addOnSuccessListener(aVoid -> Log.d("FirebaseHelper", "Cập nhật dữ liệu mục tiêu thành công."))
                .addOnFailureListener(e -> Log.e("FirebaseHelper", "Lỗi khi cập nhật dữ liệu mục tiêu: " + e.getMessage()));
    }

    // Lấy dữ liệu mục tiêu từ Firestore
    public void getMucTieuData(String userId, Consumer<Muctieu> callback) {
        if (userId == null || userId.isEmpty()) {
            Log.e("FirebaseHelper", "Lỗi: userId không hợp lệ!");
            callback.accept(null);
            return;
        }

        db.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("MucTieu").document("mucTieuData")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            double canNangMongMuon = document.getDouble("canNangMongMuon") != null ? document.getDouble("canNangMongMuon") : 0;
                            double caloNapVao = document.getDouble("CaloNapVao") != null ? document.getDouble("CaloNapVao") : 0;
                            double caloTieuThu = document.getDouble("CaloTieuThu") != null ? document.getDouble("CaloTieuThu") : 0;
                            int thoiHan = document.getLong("thoiHan") != null ? document.getLong("thoiHan").intValue() : 0;

                            Muctieu muctieu = new Muctieu(canNangMongMuon, caloNapVao, caloTieuThu, thoiHan);
                            callback.accept(muctieu);
                        } else {
                            Log.w("FirebaseHelper", "Không tìm thấy dữ liệu mục tiêu.");
                            callback.accept(null);
                        }
                    } else {
                        Log.e("FirebaseHelper", "Lỗi khi lấy dữ liệu mục tiêu: " + (task.getException() != null ? task.getException().getMessage() : "Lỗi không xác định"));
                        callback.accept(null);
                    }
                });
    }

        public void getExerciseList (Callback < List < Exercise >> callback) {
            db.collection("Exercises")
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        List<Exercise> exercises = querySnapshot.toObjects(Exercise.class);
                        callback.onCallback(exercises);
                    })
                    .addOnFailureListener(e -> {
                        callback.onCallback(null);
                        Log.e("FirebaseHelper", "Error getting exercises", e);
                    });
        }

        // Định nghĩa interface Callback
        public interface Callback<T> {
            void onCallback(T result);
        }

}

