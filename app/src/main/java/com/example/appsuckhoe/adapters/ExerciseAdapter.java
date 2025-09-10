package com.example.appsuckhoe.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appsuckhoe.Activity.workout.VideoActivity;
import com.example.appsuckhoe.R;
import com.example.appsuckhoe.model.Exercise;

import java.util.ArrayList;
import java.util.List;

public class ExerciseAdapter extends RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder> {
    private Context context;
    private List<Exercise> exerciseList;
    private List<Exercise> exerciseListFull;

    public ExerciseAdapter(Context context, List<Exercise> exerciseList) {
        this.context = context;
        this.exerciseList = new ArrayList<>(exerciseList);
        this.exerciseListFull = new ArrayList<>(exerciseList);
    }

    public void setData(List<Exercise> newData) {
        exerciseList.clear();
        exerciseList.addAll(newData);

        exerciseListFull.clear();
        exerciseListFull.addAll(newData);

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExerciseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_exercise, parent, false);
        return new ExerciseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExerciseViewHolder holder, int position) {
        Exercise exercise = exerciseList.get(position);
        holder.textView.setText(exercise.getTenBaiTap());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, VideoActivity.class);
            intent.putExtra("videoUrl", exercise.getVideoUrl());
            intent.putExtra("tenBaiTap", exercise.getTenBaiTap());
            intent.putExtra("caloTieuThu", exercise.getCaloTieuThu());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return exerciseList.size();
    }

    public void filter(String text) {
        exerciseList.clear();
        if (text.isEmpty()) {
            exerciseList.addAll(exerciseListFull);
        } else {
            String lowerText = text.toLowerCase();
            for (Exercise ex : exerciseListFull) {
                if (ex.getTenBaiTap().toLowerCase().contains(lowerText)) {
                    exerciseList.add(ex);
                }
            }
        }
        notifyDataSetChanged();
    }

    public static class ExerciseViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        public ExerciseViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.exercise_name);
        }
    }
}
