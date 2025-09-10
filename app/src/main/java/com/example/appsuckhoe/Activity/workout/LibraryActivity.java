package com.example.appsuckhoe.Activity.workout;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.appsuckhoe.Activity.challenge.ChallengesActivity;
import com.example.appsuckhoe.Activity.HomeActivity;
import com.example.appsuckhoe.Activity.nutrition.NutritionActivity;
import com.example.appsuckhoe.Activity.SleepActivity;
import com.example.appsuckhoe.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class LibraryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_library);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Intent intent = null;
            if (id == R.id.nav_home)
                intent = new Intent(LibraryActivity.this, HomeActivity.class);
            else if (id == R.id.nav_sleep)
                intent = new Intent(LibraryActivity.this, SleepActivity.class);
            else if (id == R.id.nav_nutrition)
                intent = new Intent(LibraryActivity.this, NutritionActivity.class);
            else if (id == R.id.nav_challenges)
                intent = new Intent(LibraryActivity.this, ChallengesActivity.class);

            if (intent != null) {
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });

        ImageView icYoga = findViewById(R.id.ic_yoga);
        icYoga.setOnClickListener(v -> {
            Intent intent = new Intent(LibraryActivity.this, ExerciseListActivity.class);
            intent.putExtra("loaiBaiTap", "yoga");
            startActivity(intent);
        });

        ImageView icCardio = findViewById(R.id.ic_cardio);
        icCardio.setOnClickListener(v -> {
            Intent intent = new Intent(LibraryActivity.this, ExerciseListActivity.class);
            intent.putExtra("loaiBaiTap", "cardio");
            startActivity(intent);
        });

        ImageView icBoxing = findViewById(R.id.ic_boxing);
        icBoxing.setOnClickListener(v -> {
            Intent intent = new Intent(LibraryActivity.this, ExerciseListActivity.class);
            intent.putExtra("loaiBaiTap", "boxing");
            startActivity(intent);
        });


        ImageView btnYeuThich = findViewById(R.id.btnYeuthich);
        btnYeuThich.setOnClickListener(v -> {
            Log.d("BTN_YEU_THICH", "Đã click nút yêu thích");
            Intent intent = new Intent(LibraryActivity.this, FavoriteActivity.class);
            startActivity(intent);
        });



    }
}
