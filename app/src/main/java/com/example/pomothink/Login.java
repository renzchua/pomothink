package com.example.pomothink;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;


public class Login extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // If the user is already logged in, navigate directly to the home page
            Intent intent = new Intent(Login.this, HomePage.class);
            startActivity(intent);
            finish();
        }

        TextView NoAccount = findViewById(R.id.NoAccount);
        TextView ForgotPassButt = findViewById(R.id.ForgotPassButton);
        EditText LoginEmail = findViewById(R.id.LoginEmail);
        EditText LoginPassword = findViewById(R.id.LoginPassword);
        Button LoginButtonS = findViewById(R.id.LoginButtonS);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        NoAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Login.this, SignUp.class);
                startActivity(intent);
            }
        });

        ForgotPassButt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Login.this, ForgotPassword.class);
                startActivity(intent);
            }
        });

        LoginButtonS.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = LoginEmail.getText().toString().trim();
                String password = LoginPassword.getText().toString().trim();

                if(!email.isEmpty() && !password.isEmpty()){
                    mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
                       if (task.isSuccessful()){
                           Toast.makeText(Login.this, "Logged in successfully", Toast.LENGTH_SHORT).show();
                           Intent intent = new Intent(Login.this, HomePage.class);
                           startActivity(intent);
                           finish();
                       }
                       else{
                           Toast.makeText(Login.this, "Login failed: wrong email or password" , Toast.LENGTH_SHORT).show();
                       }
                    });
                }
                else {
                    Toast.makeText(Login.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();

                }
            }
        });


    }
}