package com.example.appsuckhoe.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appsuckhoe.R;
import com.example.appsuckhoe.model.FoodItem;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.FoodViewHolder> {

    private List<FoodItem> foodList;
    private String userId;

    public FoodAdapter(List<FoodItem> foodList, String userId) {
        this.foodList = foodList;
        this.userId = userId;
    }

    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food, parent, false);
        return new FoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {
        FoodItem item = foodList.get(position);
        holder.tvTenMon.setText(item.getTenMon());
        holder.tvCalo.setText(item.getCalo() + " calo");

        // Hiển thị ngày
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        String formattedDate = sdf.format(item.getDate());
        holder.tvDate.setText("Ngày: " + formattedDate);

        // Xử lý sự kiện xóa món ăn
        holder.btnDelete.setOnClickListener(v -> {
            // Xóa món ăn khỏi Firestore
            FirebaseFirestore.getInstance()
                    .collection("TaiKhoan").document(userId)
                    .collection("NguoiDung").document("ThongTinCaNhan")
                    .collection("CaloNapVao")
                    .whereEqualTo("tenMon", item.getTenMon())
                    .whereEqualTo("calo", item.getCalo())
                    .get()
                    .addOnSuccessListener(query -> {
                        if (!query.isEmpty()) {
                            query.getDocuments().get(0).getReference().delete();
                            foodList.remove(position);
                            notifyItemRemoved(position);
                            Toast.makeText(holder.itemView.getContext(), "Đã xóa", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(holder.itemView.getContext(), "Lỗi khi xóa món ăn", Toast.LENGTH_SHORT).show();
                    });
        });
    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    public static class FoodViewHolder extends RecyclerView.ViewHolder {
        TextView tvTenMon, tvCalo, tvDate;
        ImageButton btnDelete;

        public FoodViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTenMon = itemView.findViewById(R.id.tvTenMon);
            tvCalo = itemView.findViewById(R.id.tvCalo);
            tvDate = itemView.findViewById(R.id.tvDate);  // Thêm TextView cho ngày
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
