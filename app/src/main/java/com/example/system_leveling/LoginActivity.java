package com.example.system_leveling;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.system_leveling.network.SupabaseManager;
import com.example.system_leveling.network.UserManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private TextView tvTerms, tvRegisterLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvTerms = findViewById(R.id.tv_terms);
        tvRegisterLink = findViewById(R.id.tv_register_link);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString();
            String password = etPassword.getText().toString();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
            } else {
                loginUser(email, password);
            }
        });

        tvRegisterLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        tvTerms.setOnClickListener(v -> {
            Toast.makeText(this, "Términos y Condiciones", Toast.LENGTH_SHORT).show();
        });
    }

    private void loginUser(String email, String password) {
        btnLogin.setEnabled(false);
        Toast.makeText(this, "Accediendo al Sistema...", Toast.LENGTH_SHORT).show();

        SupabaseManager.login(email, password, new SupabaseManager.SupabaseCallback<String>() {
            @Override
            public void onSuccess(String userId) {
                // Save user data and access token
                UserManager.saveUser(LoginActivity.this, userId, email);
                // Persist the access token so it survives app restarts
                if (SupabaseManager.accessToken != null) {
                    UserManager.saveAccessToken(LoginActivity.this, SupabaseManager.accessToken);
                }
                
                // Check onboarding status from Supabase
                SupabaseManager.checkOnboardingStatus(userId, new SupabaseManager.SupabaseCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean onboardingCompleted) {
                        runOnUiThread(() -> {
                            // Update local cache
                            UserManager.setOnboardingCompleted(LoginActivity.this, onboardingCompleted);
                            
                            Toast.makeText(LoginActivity.this, "Bienvenido, Hunter", Toast.LENGTH_SHORT).show();
                            
                            Intent intent;
                            if (onboardingCompleted) {
                                // User has completed onboarding, go to main dashboard
                                intent = new Intent(LoginActivity.this, MainActivity.class);
                            } else {
                                // New user, start onboarding flow with welcome screen
                                intent = new Intent(LoginActivity.this, WelcomeActivity.class);
                            }
                            startActivity(intent);
                            finish();
                        });
                    }

                    @Override
                    public void onError(Exception e) {
                        runOnUiThread(() -> {
                            // If check fails, assume not completed and start onboarding
                            Toast.makeText(LoginActivity.this, "Bienvenido, Hunter", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(LoginActivity.this, WelcomeActivity.class));
                            finish();
                        });
                    }
                });
            }

            @Override
            public void onError(Exception e) {
                runOnUiThread(() -> {
                    btnLogin.setEnabled(true);
                    Toast.makeText(LoginActivity.this, "Error de acceso: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }
}