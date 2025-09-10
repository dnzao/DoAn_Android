package com.example.appsuckhoe.firebase;

import com.example.appsuckhoe.model.GiacNgu;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Random;

public class SleepDataSimulator {

    public static void taoGiacNguHomNay() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            System.out.println("Người dùng chưa đăng nhập!");
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        // Định dạng ngày và giờ
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

        String ngayGhiNhan = dateFormat.format(calendar.getTime());

        // Kiểm tra xem đã có dữ liệu cho hôm nay chưa
        firestore.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("GiacNgu")
                .whereEqualTo("ngayGhiNhan", ngayGhiNhan)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot snapshot = task.getResult();
                        if (snapshot != null && snapshot.isEmpty()) {
                            // Chưa có dữ liệu -> tạo mới
                            taoGiacNguMoi(firestore, userId, ngayGhiNhan, calendar, timeFormat);
                        } else {
                            System.out.println("Đã có dữ liệu giấc ngủ cho hôm nay!");
                        }
                    } else {
                        System.out.println("Lỗi khi truy vấn dữ liệu: " + task.getException());
                    }
                });
    }

    private static void taoGiacNguMoi(FirebaseFirestore firestore, String userId, String ngayGhiNhan, Calendar calendar, SimpleDateFormat timeFormat) {
        Random random = new Random();

        // Tạo giờ đi ngủ ngẫu nhiên từ 21h đến 1h sáng
        int gioDiNgu = random.nextInt(4) + 21; // 21, 22, 23, 24
        int phutDiNgu = random.nextInt(60);
        calendar.set(Calendar.HOUR_OF_DAY, gioDiNgu % 24);
        calendar.set(Calendar.MINUTE, phutDiNgu);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        String thoiGianDiNgu = timeFormat.format(calendar.getTime());

        // Ngủ từ 4–10 tiếng
        int thoiGianNguPhut = (random.nextInt(7) + 4) * 60;
        calendar.add(Calendar.MINUTE, thoiGianNguPhut);
        String thoiGianThucDay = timeFormat.format(calendar.getTime());

        GiacNgu giacNgu = new GiacNgu(ngayGhiNhan, thoiGianDiNgu, thoiGianThucDay, thoiGianNguPhut);

        firestore.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("GiacNgu")
                .add(giacNgu)
                .addOnSuccessListener(docRef -> System.out.println("Tạo giấc ngủ thành công! ID: " + docRef.getId()))
                .addOnFailureListener(e -> System.out.println("Lỗi khi lưu giấc ngủ: " + e.getMessage()));
    }
}
