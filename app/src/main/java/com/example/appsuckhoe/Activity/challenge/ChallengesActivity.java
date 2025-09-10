package com.example.appsuckhoe.Activity.challenge;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appsuckhoe.Activity.HomeActivity;
import com.example.appsuckhoe.Activity.nutrition.NutritionActivity;
import com.example.appsuckhoe.Activity.SleepActivity;
import com.example.appsuckhoe.Activity.workout.LibraryActivity;
import com.example.appsuckhoe.R;
import com.example.appsuckhoe.adapters.ChallengeAdapter;
import com.example.appsuckhoe.model.Challenge;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ChallengesActivity extends AppCompatActivity {

    private RecyclerView rvAllChallenges,rvJoinedChallenges ;
    private ChallengeAdapter adapter, joinedAdapter;
    private List<Challenge> challengeList, joinedChallenges;

    private FirebaseFirestore db;
    private String userId;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_challenges);

        rvAllChallenges = findViewById(R.id.rvAllChallenges);
        rvJoinedChallenges = findViewById(R.id.rvJoinedChallenges);
        rvAllChallenges.setLayoutManager(new LinearLayoutManager(this));
        rvJoinedChallenges.setLayoutManager(new LinearLayoutManager(this));

        challengeList = new ArrayList<>();
        joinedChallenges = new ArrayList<>();

        adapter = new ChallengeAdapter(this, challengeList, false);
        joinedAdapter = new ChallengeAdapter(this, joinedChallenges, true);

        rvAllChallenges.setAdapter(adapter);
        rvJoinedChallenges.setAdapter(joinedAdapter);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_challenges);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Intent intent = null;
            if (id == R.id.nav_home)
                intent = new Intent(ChallengesActivity.this, HomeActivity.class);
            else if (id == R.id.nav_sleep)
                intent = new Intent(ChallengesActivity.this, SleepActivity.class);
            else if (id == R.id.nav_nutrition)
                intent = new Intent(ChallengesActivity.this, NutritionActivity.class);
            else if (id == R.id.nav_library)
                intent = new Intent(ChallengesActivity.this, LibraryActivity.class);

            if (intent != null) {
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });


        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        loadAllChallenges();
        loadJoinedChallenges();
    }

    private void loadAllChallenges() {
        db.collection("Challenges")
                .get()
                .addOnSuccessListener(snapshot -> {
                    challengeList.clear();
                    for (DocumentSnapshot doc : snapshot) {
                        Challenge c = doc.toObject(Challenge.class);
                        if (c != null) {
                            c.setId(doc.getId());
                            challengeList.add(c);
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    private void loadJoinedChallenges() {
        db.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("ThuThach")
                .get()
                .addOnSuccessListener(snapshot -> {
                    joinedChallenges.clear();
                    for (DocumentSnapshot doc : snapshot) {
                        Challenge c = doc.toObject(Challenge.class);
                        if (c != null) {
                            c.setId(doc.getId());
                            joinedChallenges.add(c);
                        }
                    }
                    joinedAdapter.notifyDataSetChanged();
                });
    }
}
