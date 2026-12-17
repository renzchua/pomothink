package com.example.pomothink;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

public class ervAdapter extends RecyclerView.Adapter<ervAdapter.MyViewHolder> {
    Context context;
    ArrayList<ExerciseModel> ExerciseModels;

    public ervAdapter(Context context, ArrayList<ExerciseModel> ExerciseModels) {
        this.context = context;
        this.ExerciseModels = ExerciseModels;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.recyclerow, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        holder.ename.setText(ExerciseModels.get(position).getName());
        holder.reps.setText(ExerciseModels.get(position).getReps());
        holder.title.setText(ExerciseModels.get(position).getTitle());

        // Use Glide to load the GIF into the ImageView
        Glide.with(context)
                .load(ExerciseModels.get(position).getGif())
                .override(100, 100)  // Resize the GIF to 100x100 (you can adjust)
                .centerCrop()         // Optional: Crops the GIF to fit the ImageView size
                .into(holder.imageView);  // Sets the image to the ImageView
    }

    @Override
    public int getItemCount() {
        return ExerciseModels.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView ename, reps, title;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageExercise);
            ename = itemView.findViewById(R.id.ExerciseTextView);
            reps = itemView.findViewById(R.id.RepsTextView);
            title = itemView.findViewById(R.id.TitleTextView);
        }
    }
}

