package com.example.appsuckhoe.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appsuckhoe.R;
import com.example.appsuckhoe.model.ThanhTich;
import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ThanhTichAdapter extends RecyclerView.Adapter<ThanhTichAdapter.ThanhTichViewHolder> {

    private List<ThanhTich> thanhTichList;

    public ThanhTichAdapter(List<ThanhTich> thanhTichList) {
        this.thanhTichList = thanhTichList;
    }

    @NonNull
    @Override
    public ThanhTichViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_thanh_tich, parent, false);
        return new ThanhTichViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ThanhTichViewHolder holder, int position) {
        ThanhTich thanhTich = thanhTichList.get(position);
        holder.tvMoTaThanhTich.setText(thanhTich.getMoTaThanhTich());

        // Format ngày đạt được
        Timestamp ngayDatDuoc = thanhTich.getNgayDatDuoc();
        if (ngayDatDuoc != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            String formattedDate = sdf.format(ngayDatDuoc.toDate());
            holder.tvNgayDatDuoc.setText("Ngày đạt được: " + formattedDate);
        }
    }

    @Override
    public int getItemCount() {
        return thanhTichList.size();
    }

    public static class ThanhTichViewHolder extends RecyclerView.ViewHolder {
        TextView tvMoTaThanhTich, tvNgayDatDuoc;

        public ThanhTichViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMoTaThanhTich = itemView.findViewById(R.id.tvMoTaThanhTich);
            tvNgayDatDuoc = itemView.findViewById(R.id.tvNgayDatDuoc);
        }
    }
}
