package com.example.system_leveling;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.system_leveling.network.SupabaseManager;
import com.example.system_leveling.network.UserManager;

public class SplashScreenActivity extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private int progress = 0;
    private ProgressBar progressBar;
    private TextView tvPercent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        progressBar = findViewById(R.id.pb_splash);
        tvPercent = findViewById(R.id.tv_progress_percent);

        runProgress();
    }

    private void runProgress() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                progress += 5;
                if (progressBar != null) progressBar.setProgress(progress);
                if (tvPercent != null) tvPercent.setText(progress + "%");

                if (progress < 100) {
                    handler.postDelayed(this, 30);
                } else {
                    handler.postDelayed(() -> goToNextScreen(), 300);
                }
            }
        }, 30);
    }

    private void goToNextScreen() {
        // Restore access token from persistent storage so REST calls work after app restart
        String savedToken = UserManager.getAccessToken(this);
        if (savedToken != null) {
            SupabaseManager.accessToken = savedToken;
        }

        try {
            Intent intent;
            if (UserManager.isLoggedIn(this)) {
                if (UserManager.hasCompletedOnboarding(this)) {
                    intent = new Intent(this, MainActivity.class);
                } else {
                    intent = new Intent(this, WelcomeActivity.class);
                }
            } else if (UserManager.hasAcceptedTerms(this)) {
                intent = new Intent(this, LoginActivity.class);
            } else {
                intent = new Intent(this, TermsActivity.class);
            }
            startActivity(intent);
            finish();
        } catch (Exception e) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
