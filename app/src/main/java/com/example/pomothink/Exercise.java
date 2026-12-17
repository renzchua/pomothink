package com.example.pomothink;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class Exercise extends Fragment {
    FirebaseAuth mAuth;
    ImageView Settings;
    TextView NOU;


    ArrayList<ExerciseModel> exerciseModels = new ArrayList<>();
    int[] ExerciseGif = {R.drawable.jumpingjacks, R.drawable.burpees, R.drawable.pushups, R.drawable.armcircles, R.drawable.plank, R.drawable.situp, R.drawable.squat, R.drawable.lunges, R.drawable.marchinplace, R.drawable.highknees};

    public Exercise() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_exercise, container, false);
        mAuth = FirebaseAuth.getInstance();
        RecyclerView recyclerView = view.findViewById(R.id.erv);
        NOU = view.findViewById(R.id.nameofuser);
        Settings = view.findViewById(R.id.settingsID2);

        Settings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getActivity(), settings.class);
                startActivity(intent);
            }
        });

        setUpExerciseModel();

        ervAdapter adapter = new ervAdapter(getContext(), exerciseModels); // Fix the context
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext())); // Fix the context

        if (mAuth.getCurrentUser() != null) {
            String userId = mAuth.getCurrentUser().getUid();
            FirebaseFirestore db = FirebaseFirestore.getInstance();

            // Correct reference to "users" collection
            DocumentReference docRef = db.collection("users").document(userId);
            docRef.get().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {
                        String username = document.getString("username");
                        String email = document.getString("email");

                        NOU.setText("Hi " + username);
                    } else {
                        Toast.makeText(getActivity(), "User data not found!", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getActivity(), "Firestore Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Intent intent = new Intent(getActivity(), Login.class);
            startActivity(intent);
            getActivity().finish();
        }
        return view;
    }

    private void setUpExerciseModel() {
        String[] exerciseNames = getResources().getStringArray(R.array.Exercise);
        String[] exerciseReps = getResources().getStringArray(R.array.Reps);
        String[] exerciseTitle = getResources().getStringArray(R.array.Title);

        for (int i = 0; i < exerciseNames.length; i++) {
            exerciseModels.add(new ExerciseModel(exerciseNames[i], exerciseReps[i], exerciseTitle[i], ExerciseGif[i]));
        }
    }
}
