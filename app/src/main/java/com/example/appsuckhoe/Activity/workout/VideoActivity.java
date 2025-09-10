package com.example.appsuckhoe.Activity.workout;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.appsuckhoe.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import java.util.HashMap;
import java.util.Map;

public class VideoActivity extends AppCompatActivity {

    private TextView tvTitle, tvCalories;
    private PlayerView playerView;
    private ProgressBar progressBar;
    private ImageView btnFavorite;

    private boolean isFavorite = false;
    private String userId;
    private String tenBaiTap,  videoUrl;
    private long caloTieuThu;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private ExoPlayer player;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video);

        // Ánh xạ view
        tvTitle = findViewById(R.id.tvTitle);
        tvCalories = findViewById(R.id.tvCalories);
        playerView = findViewById(R.id.playerView); // Đổi từ videoView sang playerView
        progressBar = findViewById(R.id.progressBar);
        btnFavorite = findViewById(R.id.btnFavorite);

        TextView btnClose = findViewById(R.id.btnClose);
        btnClose.setOnClickListener(v -> {

            finish();
        });
        // Firebase
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;

        // Lấy dữ liệu
        tenBaiTap = getIntent().getStringExtra("tenBaiTap");
        caloTieuThu = getIntent().getLongExtra("caloTieuThu", 0);
        videoUrl = getIntent().getStringExtra("videoUrl");

        tvTitle.setText(tenBaiTap);
        tvCalories.setText("Calo tiêu thụ: " + caloTieuThu + " kcal");


        if (userId != null) {
            checkIfFavorite();
        }

        btnFavorite.setOnClickListener(v -> {
            if (userId != null) {
                if (!isFavorite) {
                    addToFavorites();
                } else {
                    removeFromFavorites();
                }
            } else {
                Toast.makeText(this, "Vui lòng đăng nhập để sử dụng chức năng này", Toast.LENGTH_SHORT).show();
            }
        });

        playVideoFromFirebase(videoUrl);
    }

    private void playVideoFromFirebase(String videoPath) {
        progressBar.setVisibility(View.VISIBLE);
        StorageReference videoRef = FirebaseStorage.getInstance().getReferenceFromUrl(videoPath);

        videoRef.getDownloadUrl().addOnSuccessListener(uri -> {
            progressBar.setVisibility(View.GONE);

            Log.d("FirebaseVideo", "Video URL: " + uri.toString());

            playVideoWithExoPlayer(uri.toString());

        }).addOnFailureListener(e -> {
            progressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Không thể tải video", Toast.LENGTH_SHORT).show();
        });
    }

    private void playVideoWithExoPlayer(String videoUrl) {
        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);

        MediaItem mediaItem = MediaItem.fromUri(videoUrl);
        player.setMediaItem(mediaItem);
        player.prepare();
        player.play();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (player != null) {
            player.release();
            player = null;
        }
    }

    private void checkIfFavorite() {
        DocumentReference docRef = db.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("YeuThich")
                .document(tenBaiTap);

        docRef.get().addOnSuccessListener(documentSnapshot -> {
            isFavorite = documentSnapshot.exists();
            updateFavoriteIcon();
        });
    }

    private void addToFavorites() {
        Map<String, Object> data = new HashMap<>();
        data.put("tenBaiTap", tenBaiTap);
        data.put("caloTieuThu", caloTieuThu);
        data.put("videoUrl", videoUrl);

        db.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("YeuThich")
                .document(tenBaiTap)
                .set(data)
                .addOnSuccessListener(unused -> {
                    isFavorite = true;
                    updateFavoriteIcon();
                    Toast.makeText(this, "Đã thêm vào yêu thích", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi khi thêm yêu thích", Toast.LENGTH_SHORT).show();
                });
    }

    private void removeFromFavorites() {
        db.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("YeuThich")
                .document(tenBaiTap)
                .delete()
                .addOnSuccessListener(unused -> {
                    isFavorite = false;
                    updateFavoriteIcon();
                    Toast.makeText(this, "Đã xoá khỏi yêu thích", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi khi xoá yêu thích", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateFavoriteIcon() {
        btnFavorite.setImageResource(isFavorite ? R.drawable.heart_filled : R.drawable.heart);
    }
}
