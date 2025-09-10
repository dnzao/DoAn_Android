package com.example.appsuckhoe.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appsuckhoe.R;

import java.util.List;

public class SleepTimeAdapter extends RecyclerView.Adapter<SleepTimeAdapter.SleepTimeViewHolder> {

    private List<String> sleepTimes;
    private OnSleepTimeClickListener listener;

    // Tạo interface để lắng nghe sự kiện click vào item
    public interface OnSleepTimeClickListener {
        void onSleepTimeClick(String sleepTime);
    }

    public SleepTimeAdapter(List<String> sleepTimes, OnSleepTimeClickListener listener) {
        this.sleepTimes = sleepTimes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SleepTimeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sleep_time, parent, false);
        return new SleepTimeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SleepTimeViewHolder holder, int position) {
        holder.tvSleepTime.setText(sleepTimes.get(position));
        holder.itemView.setOnClickListener(v -> listener.onSleepTimeClick(sleepTimes.get(position)));  // Xử lý sự kiện click
    }

    @Override
    public int getItemCount() {
        return sleepTimes.size();
    }

    public static class SleepTimeViewHolder extends RecyclerView.ViewHolder {
        TextView tvSleepTime;

        public SleepTimeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSleepTime = itemView.findViewById(R.id.tvSleepTime);
        }
    }

    // Cập nhật lại dữ liệu và notify adapter
    public void updateData(List<String> newSleepTimes) {
        if (sleepTimes != null) {
            sleepTimes.clear();  // Xóa dữ liệu cũ
            if (newSleepTimes != null) {
                sleepTimes.addAll(newSleepTimes);  // Thêm dữ liệu mới
            }
            notifyDataSetChanged();
        }
    }


}
