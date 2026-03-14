package com.example.system_leveling;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.system_leveling.network.SupabaseManager;
import com.example.system_leveling.network.UserManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etPassword, etConfirmPassword;
    private MaterialButton btnRegister;
    private TextView tvLoginLink;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnRegister = findViewById(R.id.btn_register);
        tvLoginLink = findViewById(R.id.tv_login_link);
        
        // Let's add a progress bar to the layout programmatically or update layout
        // For now, I'll just use toast to show progress
        
        btnRegister.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String email = etEmail.getText().toString();
            String password = etPassword.getText().toString();
            String confirmPassword = etConfirmPassword.getText().toString();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
            } else if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
            } else if (password.length() < 6) {
                Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
            } else {
                registerUser(name, email, password);
            }
        });

        tvLoginLink.setOnClickListener(v -> {
            finish();
        });
    }

    private void registerUser(String name, String email, String password) {
        btnRegister.setEnabled(false);
        Toast.makeText(this, "Vinculando al Sistema...", Toast.LENGTH_SHORT).show();
        
        SupabaseManager.signup(email, password, new SupabaseManager.SupabaseCallback<String>() {
            @Override
            public void onSuccess(String userId) {
                // Save user locally first - registration is already successful
                UserManager.saveUser(RegisterActivity.this, userId, email);
                
                // Try to create profile, but don't block the flow if it fails
                SupabaseManager.createProfile(userId, email, name, new SupabaseManager.SupabaseCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        runOnUiThread(() -> {
                            Toast.makeText(RegisterActivity.this, "¡Bienvenido al Sistema, Hunter!", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(RegisterActivity.this, WelcomeActivity.class));
                            finish();
                        });
                    }

                    @Override
                    public void onError(Exception e) {
                        // Profile creation failed but auth succeeded - continue anyway
                        runOnUiThread(() -> {
                            Toast.makeText(RegisterActivity.this, "¡Bienvenido al Sistema, Hunter!", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(RegisterActivity.this, WelcomeActivity.class));
                            finish();
                        });
                    }
                });
            }

            @Override
            public void onError(Exception e) {
                runOnUiThread(() -> {
                    btnRegister.setEnabled(true);
                    Toast.makeText(RegisterActivity.this, "Error de registro: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }
}