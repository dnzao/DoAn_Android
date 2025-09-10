package com.example.appsuckhoe.Activity.challenge;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appsuckhoe.R;
import com.example.appsuckhoe.adapters.ThanhTichAdapter;
import com.example.appsuckhoe.model.Challenge;
import com.example.appsuckhoe.model.ThanhTich;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ChallengeTrackingActivity extends AppCompatActivity {

    private TextView tvChallengeName, tvProgress, btnClose;
    private Button btnUpdateProgress;
    private RecyclerView rvAchievements;
    private FirebaseFirestore db;
    private String userId;
    private Challenge challenge;
    private List<ThanhTich> thanhTichList;
    private ThanhTichAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_challenge_tracking);

        tvChallengeName = findViewById(R.id.tvChallengeName);
        tvProgress = findViewById(R.id.tvProgress);
        btnUpdateProgress = findViewById(R.id.btnUpdateProgress);
        rvAchievements = findViewById(R.id.rvAchievements);
        btnClose = findViewById(R.id.btnClose);


        btnClose.setOnClickListener(v -> {

            finish();
        });
        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        challenge = (Challenge) getIntent().getSerializableExtra("challenge");

        if (challenge == null) {
            Toast.makeText(this, "Không tìm thấy thử thách!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvChallengeName.setText(challenge.getName());

        thanhTichList = new ArrayList<>();
        adapter = new ThanhTichAdapter(thanhTichList);
        rvAchievements.setLayoutManager(new LinearLayoutManager(this));
        rvAchievements.setAdapter(adapter);

        loadAchievements();

        btnUpdateProgress.setOnClickListener(v -> {
            addAchievement();
        });
    }

    private void loadAchievements() {
        db.collection("TaiKhoan")
                .document(userId)
                .collection("NguoiDung")
                .document("ThongTinCaNhan")
                .collection("ThuThach")
                .document(challenge.getId())
                .collection("ThanhTich")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    thanhTichList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        ThanhTich thanhTich = doc.toObject(ThanhTich.class);
                        thanhTichList.add(thanhTich);
                    }
                    tvProgress.setText("Tiến độ: " + thanhTichList.size() + "/10");
                    adapter.notifyDataSetChanged();

                    if (thanhTichList.size() == 10) {
                        findViewById(R.id.tvChallengeCompleted).setVisibility(View.VISIBLE);  // Hiển thị thông báo hoàn thành
                    } else {
                        findViewById(R.id.tvChallengeCompleted).setVisibility(View.GONE);  // Ẩn thông báo khi chưa hoàn thành
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải thành tích: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void addAchievement() {
        ThanhTich thanhTich = new ThanhTich(
                "TT" + System.currentTimeMillis(),
                challenge.getId(),
                new com.google.firebase.Timestamp(new java.util.Date()),
                "Đã hoàn thành một bước của thử thách!"
        );

        db.collection("TaiKhoan")
                .document(userId)
                .collection("NguoiDung")
                .document("ThongTinCaNhan")
                .collection("ThuThach")
                .document(challenge.getId())
                .collection("ThanhTich")
                .document(thanhTich.getMaThanhTich())
                .set(thanhTich)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Thành tích đã được ghi nhận!", Toast.LENGTH_SHORT).show();
                    loadAchievements();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi ghi nhận thành tích: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }


}
