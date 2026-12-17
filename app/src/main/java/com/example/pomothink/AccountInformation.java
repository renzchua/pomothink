package com.example.pomothink;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AccountInformation extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private EditText editUsernameEditText;
    private Button updateUsernameButton;
    private ImageView backtosettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_information);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        backtosettings = findViewById(R.id.backtohome2);
        editUsernameEditText = findViewById(R.id.editUsernameEditText);
        updateUsernameButton = findViewById(R.id.updateUsernameButton);


        backtosettings.setOnClickListener(view -> {
            finish();
        });

        // Set up button click listener for updating username
        updateUsernameButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateUsername();
            }
        });

        // Existing delete account button logic
        Button deleteAccountButton = findViewById(R.id.deleteAccountButton);
        deleteAccountButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteAccount();
            }
        });
    }

    private void updateUsername() {
        String newUsername = editUsernameEditText.getText().toString().trim();

        if (newUsername.isEmpty()) {
            Toast.makeText(this, "Please enter a new username", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String userId = user.getUid();

            // Update username in Firestore
            Map<String, Object> updates = new HashMap<>();
            updates.put("username", newUsername);

            db.collection("users").document(userId)
                    .update(updates)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(AccountInformation.this, "Username updated successfully", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(AccountInformation.this, "Failed to update username: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        }
    }

    private void deleteAccount() {
        FirebaseUser user = mAuth.getCurrentUser();
        EditText passwordEditText = findViewById(R.id.passwordEditText); // Ensure you add this to your layout

        if (user != null) {
            String password = passwordEditText.getText().toString().trim();

            if (password.isEmpty()) {
                Toast.makeText(this, "Please enter your password", Toast.LENGTH_SHORT).show();
                return;
            }

            // Create credential using user's email and provided password
            AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), password);

            // Re-authenticate the user
            user.reauthenticate(credential)
                    .addOnCompleteListener(reauthTask -> {
                        if (reauthTask.isSuccessful()) {
                            String userId = user.getUid();

                            // Delete user data from Firestore first
                            db.collection("users").document(userId)
                                    .delete()
                                    .addOnSuccessListener(aVoid -> {
                                        // Delete the user account from FirebaseAuth
                                        user.delete()
                                                .addOnCompleteListener(authTask -> {
                                                    if (authTask.isSuccessful()) {
                                                        mAuth.signOut();
                                                        Toast.makeText(AccountInformation.this, "Account deleted successfully", Toast.LENGTH_SHORT).show();
                                                        Intent intent = new Intent(AccountInformation.this, Login.class);
                                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                                        startActivity(intent);
                                                    } else {
                                                        Toast.makeText(AccountInformation.this, "Failed to delete account: " + authTask.getException().getMessage(), Toast.LENGTH_LONG).show();
                                                    }
                                                });
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(AccountInformation.this, "Failed to delete user data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                    });
                        } else {
                            Toast.makeText(AccountInformation.this, "Re-authentication failed: " + reauthTask.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        }
    }
}
