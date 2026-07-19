package com.example.shanihostelapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvError;
    private FirebaseAuth mAuth;
    private android.content.SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        sharedPreferences = getSharedPreferences("SBH_Prefs", MODE_PRIVATE);

        // Check for existing session
        checkExistingSession();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvError = findViewById(R.id.tvError);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });
    }

    private void checkExistingSession() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            long loginTime = sharedPreferences.getLong("login_timestamp", 0);
            long currentTime = System.currentTimeMillis();
            long thirtyDaysInMillis = 30L * 24 * 60 * 60 * 1000;

            if (currentTime - loginTime > thirtyDaysInMillis) {
                // Session expired (1 month)
                mAuth.signOut();
                sharedPreferences.edit().clear().apply();
            } else {
                // Session valid, redirect
                redirectUser(currentUser.getEmail());
            }
        }
    }

    private void redirectUser(String email) {
        if ("warden@shani.com".equals(email)) {
            startActivity(new Intent(LoginActivity.this, AdminMenuActivity.class));
        } else {
            startActivity(new Intent(LoginActivity.this, StudentHomeActivity.class));
        }
        finish();
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            // Save login time for 1-month expiry logic
                            sharedPreferences.edit().putLong("login_timestamp", System.currentTimeMillis()).apply();
                            redirectUser(user.getEmail());
                        }
                    } else {
                        String errorMsg = task.getException() != null ? task.getException().getMessage() : "Unknown Error";
                        if (errorMsg.contains("network error")) {
                            tvError.setText("No Internet! Please check your connection.");
                        } else {
                            tvError.setText("Login failed: " + errorMsg);
                        }
                        tvError.setVisibility(View.VISIBLE);
                        android.util.Log.e("SBH_LOGIN", "Error: ", task.getException());
                    }
                });
    }
}