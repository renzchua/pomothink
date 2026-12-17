package com.example.pomothink;

import androidx.lifecycle.ViewModelProvider;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class Timer extends Fragment {
    TextView timerTextView, setIndicatorTextView, activityIndicatorTextView;
    Button startStopButton, addTaskButton;
    TimerViewModel timerViewModel;
    ProgressBar progressBar;
    ImageView Settings;
    RecyclerView recyclerView;
    EditText taskInput;
    FirebaseAuth mAuth = FirebaseAuth.getInstance();

    public Timer() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_timer, container, false);

        // Initialize Views
        Settings = view.findViewById(R.id.SettingsID);
        timerTextView = view.findViewById(R.id.timerTextView);
        setIndicatorTextView = view.findViewById(R.id.setIndicatorTextView);
        activityIndicatorTextView = view.findViewById(R.id.activityIndicatorTextView);
        startStopButton = view.findViewById(R.id.startStopButton);
        progressBar = view.findViewById(R.id.progressBar);
        recyclerView = view.findViewById(R.id.recyclerView);
        addTaskButton = view.findViewById(R.id.addTaskButton);
        taskInput = view.findViewById(R.id.taskInput);

        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));

        // Check if user is authenticated
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            // User is not authenticated, redirect to login screen
            Intent intent = new Intent(getActivity(), Login.class);
            startActivity(intent);
            getActivity().finish();  // Prevent going back to the current fragment
            return view;  // Exit early if not authenticated
        }

        // Task Add Button Logic
        addTaskButton.setOnClickListener(v -> {
            String taskName = taskInput.getText().toString().trim();
            if (!taskName.isEmpty()) {
                addTask(taskName);
                taskInput.setText("");  // Clear the input field after adding the task
            }
        });

        fetchTasks();  // Fetch tasks after authentication

        // Settings Button Logic
        Settings.setOnClickListener(view1 -> {
            Intent intent = new Intent(getActivity(), settings.class);
            startActivity(intent);
        });

        // Initialize ViewModel
        timerViewModel = new ViewModelProvider(requireActivity()).get(TimerViewModel.class);

        // Observe LiveData from ViewModel to update the UI
        timerViewModel.getTimerText().observe(getViewLifecycleOwner(), timerTextView::setText);
        timerViewModel.getSetIndicatorText().observe(getViewLifecycleOwner(), setIndicatorTextView::setText);
        timerViewModel.getActivityIndicatorText().observe(getViewLifecycleOwner(), activityIndicatorTextView::setText);
        timerViewModel.getProgress().observe(getViewLifecycleOwner(), progressBar::setProgress);

        // Update button text based on timer state
        timerViewModel.getIsRunning().observe(getViewLifecycleOwner(), isRunning -> {
            startStopButton.setText(isRunning ? "Stop" : "Start");
            progressBar.setVisibility(isRunning ? View.VISIBLE : View.GONE);
        });

        // Start/Stop button functionality
        startStopButton.setOnClickListener(v -> {
            Boolean isRunning = timerViewModel.getIsRunning().getValue();
            if (isRunning != null && !isRunning) {
                timerViewModel.startTimer();
            } else {
                timerViewModel.stopAndResetTimer();
            }
        });

        return view;
    }

    private void addTask(String taskName) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            CollectionReference tasksRef = db.collection("users").document(userId).collection("tasks");

            Task task = new Task(taskName);

            tasksRef.add(task).addOnSuccessListener(documentReference -> {
                // Set the taskId after the task is successfully added to Firestore
                task.setTaskId(documentReference.getId());  // Set the taskId
                Log.d("Timer", "Task added with ID: " + documentReference.getId());
                fetchTasks();  // Refresh the task list after adding
            }).addOnFailureListener(e -> {
                Log.w("Timer", "Error adding task", e);
                Toast.makeText(getActivity(), "Failed to add task", Toast.LENGTH_SHORT).show();
            });
        }
    }


    private void fetchTasks() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            CollectionReference tasksRef = db.collection("users").document(userId).collection("tasks");

            tasksRef.get().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    List<Task> tasks = new ArrayList<>();
                    for (DocumentSnapshot document : task.getResult()) {
                        Task taskItem = document.toObject(Task.class);
                        taskItem.setTaskId(document.getId());
                        tasks.add(taskItem);
                    }

                    // Create a new TaskAdapter with delete click listener
                    TaskAdapter taskAdapter = new TaskAdapter(tasks, taskId -> deleteTask(taskId), taskId -> deleteTask(taskId));
                    recyclerView.setAdapter(taskAdapter);
                } else {
                    Log.w("Timer", "Error fetching tasks", task.getException());
                    Toast.makeText(getActivity(), "Failed to fetch tasks", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }


    private void deleteTask(String taskId) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            DocumentReference taskRef = db.collection("users").document(userId).collection("tasks").document(taskId);

            taskRef.delete().addOnSuccessListener(aVoid -> {
                Log.d("Timer", "Task successfully deleted!");
                fetchTasks();  // Refresh the task list after deletion
            }).addOnFailureListener(e -> {
                Log.w("Timer", "Error deleting task", e);
                Toast.makeText(getActivity(), "Failed to delete task", Toast.LENGTH_SHORT).show();
            });
        }
    }
}
