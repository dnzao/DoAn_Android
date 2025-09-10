package com.example.appsuckhoe.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appsuckhoe.Activity.challenge.ChallengeDetailActivity;
import com.example.appsuckhoe.R;
import com.example.appsuckhoe.model.Challenge;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChallengeAdapter extends RecyclerView.Adapter<ChallengeAdapter.ChallengeViewHolder> {

    private Context context;
    private List<Challenge> challengeList;
    private boolean isJoinedList;
    public ChallengeAdapter(Context context, List<Challenge> challengeList,  boolean isJoinedList) {
        this.context = context;
        this.challengeList = challengeList;
        this.isJoinedList = isJoinedList;
    }
    private String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();


    @NonNull
    @Override
    public ChallengeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_challenge, parent, false);
        return new ChallengeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChallengeViewHolder holder, int position) {
        Challenge challenge = challengeList.get(position);
        holder.tvName.setText(challenge.getName());

        // Hiển thị thời gian theo định dạng đẹp hơn (dd/MM/yyyy)
        String formattedTime = formatDate(challenge.getStartDate()) + " → " + formatDate(challenge.getEndDate());
        holder.tvTime.setText(formattedTime);

        String status = getChallengeStatus(challenge.getStartDate(), challenge.getEndDate());
        holder.tvStatus.setText(status);

        switch (status) {
            case "Đang diễn ra":
                holder.tvStatus.setTextColor(Color.parseColor("#4CAF50"));
                break;
            case "Sắp diễn ra":
                holder.tvStatus.setTextColor(Color.parseColor("#FFC107"));
                break;
            case "Đã kết thúc":
                holder.tvStatus.setTextColor(Color.parseColor("#F44336"));
                break;
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ChallengeDetailActivity.class);
            intent.putExtra("challenge", challenge);
            context.startActivity(intent);
        });

        if (isJoinedList) {
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnDelete.setOnClickListener(v -> {
                FirebaseFirestore.getInstance()
                .collection("TaiKhoan").document(userId)
                        .collection("NguoiDung").document("ThongTinCaNhan")
                        .collection("ThuThach")
                        .document(challenge.getId())
                        .delete()
                        .addOnSuccessListener(unused -> {
                            challengeList.remove(position);
                            notifyItemRemoved(position);
                        });
            });
        } else {
            holder.btnDelete.setVisibility(View.GONE);
        }
    }

    private String formatDate(String dateString) {
        try {
            SimpleDateFormat sdfInput = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat sdfOutput = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date date = sdfInput.parse(dateString);
            return sdfOutput.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
            return dateString;
        }
    }


    @Override
    public int getItemCount() {
        return challengeList.size();
    }

    public class ChallengeViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvTime, tvStatus, btnDelete;

        public ChallengeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvChallengeName);
            tvTime = itemView.findViewById(R.id.tvChallengeTime);
            tvStatus = itemView.findViewById(R.id.tvChallengeStatus);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }

    private String getChallengeStatus(String startDate, String endDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date now = new Date();
            Date start = sdf.parse(startDate);
            Date end = sdf.parse(endDate);

            if (now.before(start)) return "Sắp diễn ra";
            else if (now.after(end)) return "Đã kết thúc";
            else return "Đang diễn ra";

        } catch (ParseException e) {
            e.printStackTrace();
            return "Không xác định";
        }
    }
}

