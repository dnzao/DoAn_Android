package com.example.appsuckhoe.adapters;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appsuckhoe.R;
import com.example.appsuckhoe.model.FoodItem;

import java.util.List;

public class SuggestedFoodAdapter extends RecyclerView.Adapter<SuggestedFoodAdapter.ViewHolder> {

    // Interface để xử lý sự kiện khi người dùng nhấn vào món ăn
    public interface OnFoodClickListener {
        void onFoodClick(FoodItem item);
    }

    private List<FoodItem> foodList; // Danh sách các món ăn
    private OnFoodClickListener listener; // Listener để xử lý khi người dùng nhấn vào món ăn

    // Constructor của adapter, nhận vào danh sách món ăn và listener
    public SuggestedFoodAdapter(List<FoodItem> foodList, OnFoodClickListener listener) {
        this.foodList = foodList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SuggestedFoodAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflater layout item_suggested_food và trả về ViewHolder
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_suggested_food, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SuggestedFoodAdapter.ViewHolder holder, int position) {
        // Lấy món ăn từ danh sách và gán dữ liệu vào view
        FoodItem item = foodList.get(position);
        holder.tvTenMon.setText(item.getTenMon());
        holder.tvCalo.setText(item.getCalo() + " calo");

        // Lắng nghe sự kiện khi người dùng nhấn vào nút thêm món
        holder.btnAdd.setOnClickListener(v -> {
            // Hiển thị hộp thoại xác nhận khi người dùng nhấn nút "Thêm"
            new AlertDialog.Builder(holder.itemView.getContext())
                    .setTitle("Xác nhận")
                    .setMessage("Bạn có chắc chắn muốn thêm món " + item.getTenMon() + " vào danh sách không?")
                    .setPositiveButton("Có", (dialog, which) -> {
                        // Thực hiện thêm món ăn nếu người dùng xác nhận
                        if (listener != null) {
                            listener.onFoodClick(item); // Gọi listener để thực hiện thêm món ăn vào danh sách
                        }
                    })
                    .setNegativeButton("Không", (dialog, which) -> {
                        // Không làm gì nếu người dùng chọn "Không"
                    })
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        // Trả về số lượng món ăn trong danh sách
        return foodList != null ? foodList.size() : 0;
    }

    // ViewHolder để ánh xạ các view trong mỗi item
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTenMon, tvCalo; // TextView hiển thị tên món ăn và lượng calo
        ImageButton btnAdd;  // Nút thêm món ăn

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Liên kết các view trong item_suggested_food.xml với các biến trong ViewHolder
            tvTenMon = itemView.findViewById(R.id.tvTenMon);
            tvCalo = itemView.findViewById(R.id.tvCalo);
            btnAdd = itemView.findViewById(R.id.btnAdd);  // Nút thêm món ăn
        }
    }
}
