package com.example.appsuckhoe.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.*;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appsuckhoe.Activity.workout.VideoActivity;
import com.example.appsuckhoe.R;
import com.example.appsuckhoe.model.Exercise;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteAdapter.ViewHolder> {

    private Context context;
    private List<Exercise> exercises;

    public FavoriteAdapter(Context context, List<Exercise> exercises) {
        this.context = context;
        this.exercises = exercises;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_favorite, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Exercise exercise = exercises.get(position);
        holder.txtTenBaiTap.setText(exercise.getTenBaiTap());
        // Mở VideoActivity khi bấm vào item
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, VideoActivity.class);
            intent.putExtra("tenBaiTap", exercise.getTenBaiTap());
            intent.putExtra("videoUrl", exercise.getVideoUrl());
            intent.putExtra("caloTieuThu", exercise.getCaloTieuThu());
            context.startActivity(intent);
        });

        // Xử lý nút Xóa
        holder.btnXoa.setOnClickListener(v -> {
            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            FirebaseFirestore.getInstance()
                    .collection("TaiKhoan").document(userId)
                    .collection("NguoiDung").document("ThongTinCaNhan")
                    .collection("YeuThich")
                    .document(exercise.getTenBaiTap())
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        exercises.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, exercises.size());
                        Toast.makeText(context, "Đã xóa khỏi yêu thích", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(context, "Lỗi khi xóa: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });

    }

    @Override
    public int getItemCount() {
        return exercises.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTenBaiTap, btnXoa;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTenBaiTap = itemView.findViewById(R.id.txtTenBaiTap);
            btnXoa = itemView.findViewById(R.id.btnXoa);
        }
    }
}
