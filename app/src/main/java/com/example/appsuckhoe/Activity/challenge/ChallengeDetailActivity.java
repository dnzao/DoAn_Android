package com.example.appsuckhoe.Activity.challenge;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.appsuckhoe.Activity.workout.FavoriteActivity;
import com.example.appsuckhoe.Activity.workout.LibraryActivity;
import com.example.appsuckhoe.R;
import com.example.appsuckhoe.model.Challenge;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ChallengeDetailActivity extends AppCompatActivity {

    private TextView tvName, tvStartDate, tvEndDate, tvGroup, tvDescription, btnClose;
    private Button btnJoinChallenge, btnCancelJoin, btnTrackChallenge;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_challenge_detail);

        tvName = findViewById(R.id.tvChallengeName);
        tvStartDate = findViewById(R.id.tvStartDate);
        tvEndDate = findViewById(R.id.tvEndDate);
        tvDescription = findViewById(R.id.tvDescription);
        btnJoinChallenge = findViewById(R.id.btnJoinChallenge);
        btnCancelJoin = findViewById(R.id.btnCancelJoin);
        btnTrackChallenge = findViewById(R.id.btnTrackChallenge);
        tvGroup = findViewById(R.id.tvGroup);
        btnClose = findViewById(R.id.btnClose);

        btnClose.setOnClickListener(v -> {
            Intent intent = new Intent(ChallengeDetailActivity.this, ChallengesActivity.class);
            startActivity(intent);
            finish();
        });




        btnTrackChallenge.setVisibility(View.INVISIBLE);

        Challenge challenge = (Challenge) getIntent().getSerializableExtra("challenge");
        if (challenge != null) {
            tvName.setText(challenge.getName());
            tvStartDate.setText("Ngày bắt đầu: " + challenge.getStartDate());
            tvEndDate.setText("Ngày kết thúc: " + challenge.getEndDate());
            tvDescription.setText(challenge.getDescription());
            tvGroup.setText("Người tạo: " + challenge.getCreatedBy());

            if (isChallengeExpired(challenge.getEndDate())) {
                btnJoinChallenge.setEnabled(false);
                btnCancelJoin.setEnabled(false);
                btnTrackChallenge.setEnabled(false);

//                // Optional: chuyển màu nút xám để rõ hơn
                btnJoinChallenge.setAlpha(0.5f);
//                btnCancelJoin.setAlpha(0.5f);
//                btnTrackChallenge.setAlpha(0.5f);
            }
        }
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        db = FirebaseFirestore.getInstance();

        // Kiểm tra người dùng đã tham gia thử thách chưa
        db.collection("TaiKhoan")
                .document(userId)
                .collection("NguoiDung")
                .document("ThongTinCaNhan")
                .collection("ThuThach")
                .document(challenge.getId()) // Sử dụng challenge.getId() để lấy document đúng
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Đã tham gia
                        btnJoinChallenge.setVisibility(View.INVISIBLE);
                        btnCancelJoin.setVisibility(View.VISIBLE);
                        btnTrackChallenge.setVisibility(View.VISIBLE);
                    } else {
                        // Chưa tham gia
                        btnJoinChallenge.setVisibility(View.VISIBLE);
                        btnCancelJoin.setVisibility(View.INVISIBLE);
                        btnTrackChallenge.setVisibility(View.GONE);
                    }
                });

        // Kiểm tra tiến độ của thử thách
        db.collection("TaiKhoan")
                .document(userId)
                .collection("NguoiDung")
                .document("ThongTinCaNhan")
                .collection("ThuThach")
                .document(challenge.getId())
                .collection("ThanhTich")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot.size() == 10) {
                        TextView tvChallengeCompleted = findViewById(R.id.tvChallengeCompleted);
                        tvChallengeCompleted.setVisibility(View.VISIBLE);
                    }
                });

        // Nút tham gia thử thách
        btnJoinChallenge.setOnClickListener(v -> {
            db.collection("TaiKhoan")
                    .document(userId)
                    .collection("NguoiDung")
                    .document("ThongTinCaNhan")
                    .collection("ThuThach")
                    .document(challenge.getId()) // Lưu thử thách vào Firestore
                    .set(challenge)
                    .addOnSuccessListener(aVoid -> {
                        setResult(RESULT_OK);
                        btnJoinChallenge.setVisibility(View.INVISIBLE);
                        btnCancelJoin.setVisibility(View.VISIBLE);
                        btnTrackChallenge.setVisibility(View.VISIBLE);

                    });
        });

        // Nút hủy tham gia thử thách
        btnCancelJoin.setOnClickListener(v -> {
            FirebaseFirestore.getInstance()
                    .collection("TaiKhoan")
                    .document(FirebaseAuth.getInstance().getCurrentUser().getUid())
                    .collection("NguoiDung")
                    .document("ThongTinCaNhan")
                    .collection("ThuThach")
                    .document(challenge.getId()) // Xóa thử thách khỏi Firestore
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        setResult(RESULT_OK);
                        btnJoinChallenge.setVisibility(View.VISIBLE);
                        btnCancelJoin.setVisibility(View.INVISIBLE);
                        btnTrackChallenge.setVisibility(View.INVISIBLE);
                    });
        });

        // Sự kiện nhấn nút theo dõi thử thách
        btnTrackChallenge.setOnClickListener(v -> {
            Intent intent = new Intent(ChallengeDetailActivity.this, ChallengeTrackingActivity.class);
            intent.putExtra("challenge", challenge);  // Truyền đối tượng challenge
            startActivity(intent);
        });

        // Hiển thị thông tin thử thách
        if (challenge != null) {
            tvName.setText(challenge.getName());
            tvStartDate.setText("Ngày bắt đầu: " + challenge.getStartDate());
            tvEndDate.setText("Ngày kết thúc: " + challenge.getEndDate());
            tvDescription.setText(challenge.getDescription());
            tvGroup.setText("Người tạo: " + challenge.getCreatedBy());
        }
    }

    // Kiểm tra thử thách đang diễn ra hay không
    private boolean isChallengeExpired(String endDate) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date currentDate = new Date();
            Date end = sdf.parse(endDate);
            return currentDate.after(end); // Nếu hôm nay sau ngày kết thúc → đã hết hạn
        } catch (ParseException e) {
            e.printStackTrace();
            return false;
        }
    }

}
