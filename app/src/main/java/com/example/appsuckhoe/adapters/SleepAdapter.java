package com.example.appsuckhoe.adapters;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appsuckhoe.model.GiacNgu;
import com.example.appsuckhoe.R;
import java.util.List;

public class SleepAdapter extends RecyclerView.Adapter<SleepAdapter.SleepViewHolder> {

    private List<GiacNgu> sleepList;

    public SleepAdapter(List<GiacNgu> sleepList) {
        this.sleepList = sleepList;
    }

    @NonNull
    @Override
    public SleepViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sleep, parent, false);
        return new SleepViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SleepViewHolder holder, int position) {
        if (sleepList == null || sleepList.isEmpty()) return; // Kiểm tra tránh lỗi

        GiacNgu giacNgu = sleepList.get(position);
        holder.bind(giacNgu);
    }

    @Override
    public int getItemCount() {
        return (sleepList == null) ? 0 : sleepList.size();
    }

    // Cập nhật dữ liệu khi có danh sách mới
    public void updateData(List<GiacNgu> newList) {
        this.sleepList = newList;
        notifyDataSetChanged();
    }

    static class SleepViewHolder extends RecyclerView.ViewHolder {
        TextView txtNgay, txtDiNgu, txtThucDay, txtTongThoiGian;

        public SleepViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNgay = itemView.findViewById(R.id.txtNgay);
            txtDiNgu = itemView.findViewById(R.id.txtDiNgu);
            txtThucDay = itemView.findViewById(R.id.txtThucDay);
            txtTongThoiGian = itemView.findViewById(R.id.txtTongThoiGian);
        }

        @SuppressLint("SetTextI18n")
        public void bind(GiacNgu giacNgu) {
            txtNgay.setText("Ngày: " + giacNgu.getNgayGhiNhan());
            txtDiNgu.setText("Ngủ lúc: " + giacNgu.getThoiGianDiNgu());
            txtThucDay.setText("Dậy lúc: " + giacNgu.getThoiGianThucDay());
            txtTongThoiGian.setText("Tổng: " + giacNgu.getTongThoiGianNgu());
        }
    }
}
