package com.example.appsuckhoe.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.appsuckhoe.Activity.challenge.ChallengesActivity;
import com.example.appsuckhoe.Activity.nutrition.NutritionActivity;
import com.example.appsuckhoe.Activity.workout.LibraryActivity;
import com.example.appsuckhoe.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Ánh xạ BottomNavigationView
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
//        ImageView btnNotification = findViewById(R.id.btnNotification);
        ImageView btnAccount = findViewById(R.id.btnAccount);
        // Đặt chế độ hiển thị nhãn cho các item
        bottomNavigationView.setLabelVisibilityMode(NavigationBarView.LABEL_VISIBILITY_LABELED);

        // Xử lý sự kiện chuyển màn hình khi chọn mục trên menu
        bottomNavigationView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Intent intent = null;
                int id = item.getItemId();

                if (id == R.id.nav_home) {
                    return true; // Đang ở Home, không cần chuyển Activity
                } else if (id == R.id.nav_sleep) {
                    intent = new Intent(HomeActivity.this, SleepActivity.class);
                } else if (id == R.id.nav_nutrition) {
                    intent = new Intent(HomeActivity.this, NutritionActivity.class);
                } else if (id == R.id.nav_challenges) {
                    intent = new Intent(HomeActivity.this, ChallengesActivity.class);
                } else if (id == R.id.nav_library) {
                    intent = new Intent(HomeActivity.this, LibraryActivity.class);
                }

                if (intent != null) {
                    startActivity(intent);
                    finish(); // Đóng Activity hiện tại để tránh chồng Activity
                    return true;
                }
                return false;
            }
        });



        // Đặt mặc định mục Trang chủ được chọn
        bottomNavigationView.setSelectedItemId(R.id.nav_home);

        // Ánh xạ các nút Dashboard
        findViewById(R.id.btnSleep).setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, SleepActivity.class)));

        findViewById(R.id.btnNutrition).setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, NutritionActivity.class)));

        findViewById(R.id.btnHome).setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, HomeActivity.class))); // hoặc refresh lại

        findViewById(R.id.btnChallenges).setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, ChallengesActivity.class)));
//
//        findViewById(R.id.btnLibrary).setOnClickListener(v ->
//                startActivity(new Intent(HomeActivity.this, LibraryActivity.class)));

        // Xử lý khi bấm vào icon tài khoản
        btnAccount.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, ProfileActivity.class)));

         //Xử lý khi bấm vào icon thông báo
//        btnNotification.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, NotificationActivity.class)));
    }
}
