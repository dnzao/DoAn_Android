package com.example.appsuckhoe.Activity.workout;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appsuckhoe.R;
import com.example.appsuckhoe.adapters.FavoriteAdapter;
import com.example.appsuckhoe.model.Exercise;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import java.util.ArrayList;
import java.util.List;

public class FavoriteActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FavoriteAdapter adapter;
    private List<Exercise> exerciseList;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite);

        recyclerView = findViewById(R.id.recyclerViewFavorite);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        exerciseList = new ArrayList<>();
        adapter = new FavoriteAdapter(this, exerciseList);
        recyclerView.setAdapter(adapter);

        TextView btnClose = findViewById(R.id.btnClose);
        btnClose.setOnClickListener(v -> {
            Intent intent = new Intent(FavoriteActivity.this, LibraryActivity.class);
            startActivity(intent);
            finish();
        });

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;

        if (userId != null) {
            db.collection("TaiKhoan").document(userId)
                    .collection("NguoiDung").document("ThongTinCaNhan")
                    .collection("YeuThich")
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        exerciseList.clear();
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            Exercise exercise = doc.toObject(Exercise.class);
                            if (exercise != null) {
                                Log.d("FAV", "Bài tập: " + exercise.getTenBaiTap());
                                exerciseList.add(exercise);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Không thể tải danh sách yêu thích", Toast.LENGTH_SHORT).show();
                    });
        } else {
            Toast.makeText(this, "Vui lòng đăng nhập để xem danh sách yêu thích", Toast.LENGTH_SHORT).show();
        }
    }
}
