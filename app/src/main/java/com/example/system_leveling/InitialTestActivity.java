package com.example.system_leveling;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.system_leveling.network.SupabaseManager;
import com.example.system_leveling.network.UserManager;
import java.util.ArrayList;
import java.util.List;

public class InitialTestActivity extends AppCompatActivity {

    private String selectedLevel;
    private List<Exercise> exercises = new ArrayList<>();
    private int currentExerciseIndex = 0;
    private int totalTimeRemaining; // in seconds
    private int initialTime; // Store initial time for calculation
    private long startTimeMillis; // Actual start time
    private Handler handler = new Handler();
    private boolean testStarted = false;

    private LinearLayout viewNotStarted, viewTestActive, viewTestComplete;
    private TextView tvExerciseName, tvExerciseReps, tvProgressText, tvTestTimer;
    private ProgressBar pbTestProgress;
    private Button btnAction;

    private static class Exercise {
        String name;
        int reps;
        int rest;

        Exercise(String name, int reps, int rest) {
            this.name = name;
            this.reps = reps;
            this.rest = rest;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_initial_test);

        selectedLevel = getIntent().getStringExtra("selected_level");
        if (selectedLevel == null) selectedLevel = "beginner";

        setupExercises();
        initViews();
    }

    private void setupExercises() {
        if ("beginner".equals(selectedLevel)) {
            exercises.add(new Exercise("Push-ups", 10, 30));
            exercises.add(new Exercise("Squats", 15, 30));
            exercises.add(new Exercise("Plank Hold", 30, 30));
            exercises.add(new Exercise("Jumping Jacks", 20, 30));
            exercises.add(new Exercise("Lunges", 10, 30));
            exercises.add(new Exercise("Mountain Climbers", 15, 30));
            exercises.add(new Exercise("Wall Sit", 30, 30));
            exercises.add(new Exercise("High Knees", 20, 30));
            totalTimeRemaining = 20 * 60;
            initialTime = 20 * 60;
        } else if ("intermediate".equals(selectedLevel)) {
            exercises.add(new Exercise("Diamond Push-ups", 12, 30));
            exercises.add(new Exercise("Jump Squats", 15, 30));
            exercises.add(new Exercise("Plank to Push-up", 10, 30));
            exercises.add(new Exercise("Burpees", 10, 40));
            exercises.add(new Exercise("Bulgarian Split Squats", 12, 30));
            exercises.add(new Exercise("Spider Planks", 15, 30));
            exercises.add(new Exercise("Pike Push-ups", 10, 30));
            exercises.add(new Exercise("Tuck Jumps", 12, 40));
            totalTimeRemaining = 25 * 60;
            initialTime = 25 * 60;
        } else {
            exercises.add(new Exercise("One-Arm Push-ups (Assisted)", 8, 40));
            exercises.add(new Exercise("Pistol Squats", 10, 40));
            exercises.add(new Exercise("Handstand Push-ups (Wall)", 8, 45));
            exercises.add(new Exercise("Burpee Box Jumps", 12, 45));
            exercises.add(new Exercise("L-Sit to Tuck", 10, 40));
            exercises.add(new Exercise("Dragon Flags", 8, 45));
            totalTimeRemaining = 30 * 60;
            initialTime = 30 * 60;
        }
    }

    private void initViews() {
        viewNotStarted = findViewById(R.id.view_not_started);
        viewTestActive = findViewById(R.id.view_test_active);
        viewTestComplete = findViewById(R.id.view_test_complete);

        tvExerciseName = findViewById(R.id.tv_exercise_name);
        tvExerciseReps = findViewById(R.id.tv_exercise_reps);
        tvProgressText = findViewById(R.id.tv_progress_text);
        tvTestTimer = findViewById(R.id.tv_test_timer);
        pbTestProgress = findViewById(R.id.pb_test_progress);
        btnAction = findViewById(R.id.btn_test_action);

        btnAction.setOnClickListener(v -> {
            if (!testStarted) {
                startTest();
            } else {
                nextExercise();
            }
        });
    }

    private void startTest() {
        testStarted = true;
        startTimeMillis = System.currentTimeMillis();
        viewNotStarted.setVisibility(View.GONE);
        viewTestActive.setVisibility(View.VISIBLE);
        btnAction.setText(getString(R.string.complete_exercise_button));
        updateExerciseUI();
        startTimer();
    }

    private void updateExerciseUI() {
        Exercise ex = exercises.get(currentExerciseIndex);
        tvExerciseName.setText(ex.name.toUpperCase());
        tvExerciseReps.setText(ex.reps + " REPETICIONES");
        tvProgressText.setText("Ejercicio " + (currentExerciseIndex + 1) + " / " + exercises.size());
        pbTestProgress.setMax(exercises.size());
        pbTestProgress.setProgress(currentExerciseIndex + 1);
    }

    private void nextExercise() {
        currentExerciseIndex++;
        if (currentExerciseIndex < exercises.size()) {
            updateExerciseUI();
        } else {
            completeTest();
        }
    }

    private void completeTest() {
        // Mark onboarding as completed locally
        com.example.system_leveling.network.UserManager.setOnboardingCompleted(this, true);

        // Update Supabase
        String userId = com.example.system_leveling.network.UserManager.getUserId(this);
        if (userId != null) {
            com.example.system_leveling.network.SupabaseManager.updateOnboardingStatus(
                userId, true,
                new com.example.system_leveling.network.SupabaseManager.SupabaseCallback<Void>() {
                    @Override public void onSuccess(Void result) {}
                    @Override public void onError(Exception e) {}
                }
            );
        }

        // Go directly to dashboard
        startActivity(new Intent(InitialTestActivity.this, MainActivity.class));
        finish();
    }

    private void startTimer() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (testStarted && totalTimeRemaining > 0) {
                    totalTimeRemaining--;
                    int mins = totalTimeRemaining / 60;
                    int secs = totalTimeRemaining % 60;
                    tvTestTimer.setText(String.format("%02d:%02d RESTANTE", mins, secs));
                    handler.postDelayed(this, 1000);
                }
            }
        });
    }
}
