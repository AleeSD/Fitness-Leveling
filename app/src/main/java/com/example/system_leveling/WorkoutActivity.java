package com.example.system_leveling;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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

public class WorkoutActivity extends AppCompatActivity {

    public static final String EXTRA_WORKOUT_NAME = "workout_name";
    public static final String EXTRA_WORKOUT_XP   = "workout_xp";
    public static final String EXTRA_EXERCISES     = "exercises";
    public static final String EXTRA_STAT_BONUS    = "stat_bonus";

    private List<String[]> exercises = new ArrayList<>(); // [name, reps/time]
    private int currentIndex = 0;
    private boolean started = false;
    private long startTimeMillis;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private LinearLayout viewNotStarted, viewActive, viewComplete;
    private TextView tvWorkoutName, tvExerciseName, tvExerciseReps, tvExerciseDesc;
    private TextView tvProgress, tvTimer, tvCompletionTime, tvXpEarned;
    private ProgressBar pbProgress;
    private Button btnAction;
    private int totalTimeRemaining = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout);

        String workoutName = getIntent().getStringExtra(EXTRA_WORKOUT_NAME);
        int xp = getIntent().getIntExtra(EXTRA_WORKOUT_XP, 100);
        ArrayList<String> rawExercises = getIntent().getStringArrayListExtra(EXTRA_EXERCISES);

        if (rawExercises != null) {
            for (String e : rawExercises) {
                String[] parts = e.split("\\|");
                exercises.add(parts);
            }
        }

        totalTimeRemaining = exercises.size() * 90; // 90 sec per exercise estimate

        viewNotStarted = findViewById(R.id.view_not_started);
        viewActive     = findViewById(R.id.view_active);
        viewComplete   = findViewById(R.id.view_complete);
        tvWorkoutName  = findViewById(R.id.tv_workout_name);
        tvExerciseName = findViewById(R.id.tv_exercise_name);
        tvExerciseReps = findViewById(R.id.tv_exercise_reps);
        tvExerciseDesc = findViewById(R.id.tv_exercise_desc);
        tvProgress     = findViewById(R.id.tv_progress_text);
        tvTimer        = findViewById(R.id.tv_timer);
        tvCompletionTime = findViewById(R.id.tv_completion_time);
        tvXpEarned     = findViewById(R.id.tv_xp_earned);
        pbProgress     = findViewById(R.id.pb_progress);
        btnAction      = findViewById(R.id.btn_action);

        if (tvWorkoutName != null && workoutName != null) tvWorkoutName.setText(workoutName);

        btnAction.setOnClickListener(v -> {
            if (!started) {
                startWorkout();
            } else if (viewComplete.getVisibility() == View.VISIBLE) {
                finish();
            } else {
                nextExercise();
            }
        });
    }

    private void startWorkout() {
        started = true;
        startTimeMillis = System.currentTimeMillis();
        viewNotStarted.setVisibility(View.GONE);
        viewActive.setVisibility(View.VISIBLE);
        btnAction.setText("COMPLETADO ✓");
        updateExerciseUI();
        startTimer();
    }

    private void updateExerciseUI() {
        if (currentIndex >= exercises.size()) { completeWorkout(); return; }
        String[] ex = exercises.get(currentIndex);
        tvExerciseName.setText(ex[0].toUpperCase());
        tvExerciseReps.setText(ex.length > 1 ? ex[1] : "");
        // Show description if available (index 2)
        if (tvExerciseDesc != null) {
            String desc = ex.length > 2 && !ex[2].isEmpty() ? ex[2] : "";
            tvExerciseDesc.setText(desc);
            tvExerciseDesc.setVisibility(desc.isEmpty() ? android.view.View.GONE : android.view.View.VISIBLE);
        }
        tvProgress.setText("Ejercicio " + (currentIndex + 1) + " / " + exercises.size());
        pbProgress.setMax(exercises.size());
        pbProgress.setProgress(currentIndex + 1);
    }

    private void nextExercise() {
        currentIndex++;
        if (currentIndex < exercises.size()) {
            updateExerciseUI();
        } else {
            completeWorkout();
        }
    }

    private void completeWorkout() {
        handler.removeCallbacksAndMessages(null);
        viewActive.setVisibility(View.GONE);
        viewComplete.setVisibility(View.VISIBLE);
        btnAction.setText("VOLVER AL SISTEMA");

        long elapsed = (System.currentTimeMillis() - startTimeMillis) / 1000;
        long mins = elapsed / 60, secs = elapsed % 60;
        if (tvCompletionTime != null) tvCompletionTime.setText(String.format("Tiempo: %02d:%02d", mins, secs));

        final int xp = getIntent().getIntExtra(EXTRA_WORKOUT_XP, 100);
        if (tvXpEarned != null) tvXpEarned.setText("+" + xp + " XP GANADOS");

        // Load current stats, add XP, save back to Supabase
        String userId = UserManager.getUserId(this);
        if (userId != null) {
            SupabaseManager.loadPlayerStats(userId, new SupabaseManager.SupabaseCallback<com.example.system_leveling.data.PlayerStats>() {
                @Override
                public void onSuccess(com.example.system_leveling.data.PlayerStats stats) {
                    int prevLevel = stats.getLevel();
                    boolean leveledUp = com.example.system_leveling.logic.LevelingEngine.addExperience(stats, xp);

                    SupabaseManager.savePlayerStats(userId, stats, new SupabaseManager.SupabaseCallback<Void>() {
                        @Override
                        public void onSuccess(Void r) {
                            runOnUiThread(() -> {
                                // Update completion screen with real data
                                if (tvXpEarned != null) {
                                    tvXpEarned.setText("+" + xp + " XP GANADOS");
                                }
                                if (tvCompletionTime != null && leveledUp) {
                                    tvCompletionTime.setText(String.format("Tiempo: %02d:%02d  •  ¡NIVEL %d!", mins, secs, stats.getLevel()));
                                }
                            });
                        }
                        @Override
                        public void onError(Exception e) {
                            android.util.Log.e("WorkoutActivity", "Error saving stats: " + e.getMessage());
                        }
                    });
                }
                @Override
                public void onError(Exception e) {
                    android.util.Log.e("WorkoutActivity", "Error loading stats: " + e.getMessage());
                }
            });
        }
    }

    private void startTimer() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (!started || totalTimeRemaining <= 0) return;
                totalTimeRemaining--;
                int m = totalTimeRemaining / 60, s = totalTimeRemaining % 60;
                if (tvTimer != null) tvTimer.setText(String.format("%02d:%02d RESTANTE", m, s));
                handler.postDelayed(this, 1000);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
