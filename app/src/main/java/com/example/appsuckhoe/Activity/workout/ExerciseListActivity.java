package com.example.appsuckhoe.Activity.workout;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appsuckhoe.R;
import com.example.appsuckhoe.adapters.ExerciseAdapter;
import com.example.appsuckhoe.model.Exercise;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class ExerciseListActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private List<Exercise> exerciseList;
    private ExerciseAdapter adapter;
    private SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.exercise_list);

        String type = getIntent().getStringExtra("loaiBaiTap");

        recyclerView = findViewById(R.id.recyclerExercise);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        exerciseList = new ArrayList<>();
        adapter = new ExerciseAdapter(this, exerciseList);
        recyclerView.setAdapter(adapter);

        searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return false;
            }
        });

        TextView btnClose = findViewById(R.id.btnClose);
        btnClose.setOnClickListener(v -> {
            startActivity(new Intent(ExerciseListActivity.this, LibraryActivity.class));
            finish();
        });

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("BaiTap").whereEqualTo("loaiBaiTap", type)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    exerciseList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Exercise exercise = doc.toObject(Exercise.class);
                        exerciseList.add(exercise);
                    }
                    adapter.setData(exerciseList); // Cập nhật dữ liệu vào adapter
                });
    }
}
