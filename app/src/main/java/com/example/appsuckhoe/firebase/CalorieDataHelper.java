package com.example.appsuckhoe.firebase;

import com.example.appsuckhoe.model.CalorieIntake;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Random;

public class CalorieDataHelper {

    public static void taoDuLieuCalo() {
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

        // Kiểm tra xem đã có dữ liệu hôm nay chưa
        firestore.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("CaloTieuThu").document(ngayGhiNhan)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (!documentSnapshot.exists()) { // Nếu chưa có thì tạo mới
                        Random random = new Random();
                        int luongCalo = random.nextInt(1301) + 1200; // 1200 - 2500 kcal
                        SimpleDateFormat timeFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
                        String thoiGian = timeFormat.format(calendar.getTime());

                        // Tạo đối tượng CalorieIntake với ngày ghi nhận
                        CalorieIntake calorieIntake = new CalorieIntake(luongCalo, thoiGian);

                        // Lưu dữ liệu vào Firestore
                        firestore.collection("TaiKhoan").document(userId)
                                .collection("NguoiDung").document("ThongTinCaNhan")
                                .collection("CaloTieuThu")
                                .document(ngayGhiNhan)
                                .set(calorieIntake)
                                .addOnSuccessListener(aVoid ->
                                        System.out.println("Lưu dữ liệu calo thành công!"))
                                .addOnFailureListener(e ->
                                        System.out.println("Lỗi khi lưu dữ liệu calo: " + e.getMessage()));
                    } else {
                        System.out.println("Dữ liệu calo hôm nay đã tồn tại, không tạo mới.");
                    }
                })
                .addOnFailureListener(e ->
                        System.out.println("Lỗi khi kiểm tra dữ liệu calo: " + e.getMessage()));
    }
}
