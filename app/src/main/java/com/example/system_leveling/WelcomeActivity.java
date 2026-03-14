package com.example.system_leveling;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        MaterialButton btnContinue = findViewById(R.id.btn_continue);
        btnContinue.setOnClickListener(v -> {
            startActivity(new Intent(WelcomeActivity.this, LevelSelectionActivity.class));
            finish();
        });
    }
}
