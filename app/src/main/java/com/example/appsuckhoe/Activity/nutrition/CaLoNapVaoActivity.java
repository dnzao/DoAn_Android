package com.example.appsuckhoe.Activity.nutrition;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appsuckhoe.R;
import com.example.appsuckhoe.adapters.FoodAdapter;
import com.example.appsuckhoe.model.FoodItem;
import com.example.appsuckhoe.utils.ImageAnalyzer;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CaLoNapVaoActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;

    private ImageView ivFoodImage;
    private Button btnChooseImage, btnSave;
    private TextView tvResult, btnClose;
    private RecyclerView rvFoodList;

    private Bitmap selectedBitmap;
    private String lastDetectedFood;
    private int lastDetectedCalo;

    private FirebaseFirestore db;
    private FirebaseUser user;
    private String userId;

    private List<FoodItem> foodList = new ArrayList<>();
    private FoodAdapter foodAdapter;

    private ImageAnalyzer imageAnalyzer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calonapvao);

        ivFoodImage = findViewById(R.id.ivFoodImage);
        btnChooseImage = findViewById(R.id.btnChooseImage);
        btnSave = findViewById(R.id.btnSave);
        tvResult = findViewById(R.id.tvResult);
        rvFoodList = findViewById(R.id.recyclerView);
        btnClose = findViewById(R.id.btnClose);
        btnClose.setOnClickListener(v -> {
            Intent intent = new Intent(CaLoNapVaoActivity.this, NutritionActivity.class);
            startActivity(intent);
            finish();
        });
        db = FirebaseFirestore.getInstance();
        user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) userId = user.getUid();

        // Khởi tạo adapter và gắn vào RecyclerView
        foodAdapter = new FoodAdapter(foodList, userId);
        rvFoodList.setLayoutManager(new LinearLayoutManager(this));
        rvFoodList.setAdapter(foodAdapter);

        // Khởi tạo ImageAnalyzer
        imageAnalyzer = new ImageAnalyzer((foodName, labels) -> {
            runOnUiThread(() -> {
                if (foodName == null) {
                    tvResult.setText("Không nhận diện được món ăn.");
                } else {
                    tvResult.setText("Món: " + foodName);
                    checkFoodInFirestore(foodName);
                }
            });
        });

        btnChooseImage.setOnClickListener(v -> chooseImage());

        btnSave.setOnClickListener(v -> {
            if (lastDetectedFood != null) {
                saveFoodToFirestore(lastDetectedFood, lastDetectedCalo);
            } else {
                Toast.makeText(this, "Chưa có món nào để lưu!", Toast.LENGTH_SHORT).show();
            }
        });

        loadFoodList();
    }

    private void chooseImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                selectedBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                ivFoodImage.setImageBitmap(selectedBitmap);
                imageAnalyzer.analyzeImage(selectedBitmap); // Gọi xử lý ảnh
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void checkFoodInFirestore(String foodName) {
        db.collection("MonAn")
                .whereGreaterThanOrEqualTo("tenMon", foodName)
                .whereLessThanOrEqualTo("tenMon", foodName + "\uf8ff")
                .get()
                .addOnSuccessListener(query -> {
                    boolean found = false;
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        String tenMon = doc.getString("tenMon");
                        if (tenMon != null && tenMon.toLowerCase().contains(foodName.toLowerCase())) {
                            lastDetectedFood = tenMon;
                            lastDetectedCalo = doc.getLong("calo").intValue();
                            tvResult.setText("Món: " + tenMon + "\nCalo: " + lastDetectedCalo);
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        lastDetectedFood = foodName;
                        lastDetectedCalo = 300;
                        tvResult.setText("Món: " + foodName + "\n(Calo mặc định: 300)");
                    }
                });
    }

    private void saveFoodToFirestore(String foodName, int calo) {
        FoodItem item = new FoodItem(foodName, calo);

        db.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("CaloNapVao")
                .add(item)
                .addOnSuccessListener(docRef -> {
                    foodList.add(item);
                    foodAdapter.notifyItemInserted(foodList.size() - 1);
                    Toast.makeText(this, "Đã lưu món ăn!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi khi lưu món ăn.", Toast.LENGTH_SHORT).show();
                });
    }

    private void loadFoodList() {
        db.collection("TaiKhoan").document(userId)
                .collection("NguoiDung").document("ThongTinCaNhan")
                .collection("CaloNapVao")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    foodList.clear();
                    for (DocumentSnapshot doc : querySnapshot) {
                        FoodItem item = doc.toObject(FoodItem.class);
                        foodList.add(item);
                    }
                    foodAdapter.notifyDataSetChanged();
                });
    }
}
