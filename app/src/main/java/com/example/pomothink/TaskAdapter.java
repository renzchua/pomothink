package com.example.pomothink;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
    private List<Task> tasks;
    private OnTaskClickListener taskClickListener;
    private OnDeleteClickListener deleteClickListener;

    // Constructor
    public TaskAdapter(List<Task> tasks, OnTaskClickListener taskClickListener, OnDeleteClickListener deleteClickListener) {
        this.tasks = tasks;
        this.taskClickListener = taskClickListener;
        this.deleteClickListener = deleteClickListener;
    }

    @Override
    public TaskViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(TaskViewHolder holder, int position) {
        Task task = tasks.get(position);
        holder.taskName.setText(task.getTaskName());

        // Handle task click to view details (if needed)
        holder.itemView.setOnClickListener(v -> taskClickListener.onTaskClick(task.getTaskId()));

        // Handle delete button click
        holder.deleteButton.setOnClickListener(v -> deleteClickListener.onDeleteClick(task.getTaskId()));
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    public void updateTasks(List<Task> tasks) {
        this.tasks = tasks;
        notifyDataSetChanged();
    }

    // ViewHolder for the task item
    public class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView taskName;
        Button deleteButton;

        public TaskViewHolder(View itemView) {
            super(itemView);
            taskName = itemView.findViewById(R.id.taskName);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }

    // Interface for task click listener
    public interface OnTaskClickListener {
        void onTaskClick(String taskId);
    }

    // Interface for delete button click listener
    public interface OnDeleteClickListener {
        void onDeleteClick(String taskId);
    }
}

