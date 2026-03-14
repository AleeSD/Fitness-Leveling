package com.example.system_leveling;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.system_leveling.network.UserManager;
import com.google.android.material.button.MaterialButton;

public class PostTestQuestionnaireActivity extends AppCompatActivity {

    private TextView tvCompletionTime, tvExercisesCompleted;
    private RadioGroup rgDifficulty, rgFatigue, rgTechnique;
    private MaterialButton btnSubmit;
    
    private String selectedLevel;
    private long completionTimeSeconds;
    private int exercisesCompleted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_test_questionnaire);

        // Get data from intent
        selectedLevel = getIntent().getStringExtra("selected_level");
        completionTimeSeconds = getIntent().getLongExtra("completion_time", 0);
        exercisesCompleted = getIntent().getIntExtra("exercises_completed", 0);

        initViews();
        displayTestResults();
    }

    private void initViews() {
        tvCompletionTime = findViewById(R.id.tv_completion_time);
        tvExercisesCompleted = findViewById(R.id.tv_exercises_completed);
        rgDifficulty = findViewById(R.id.rg_difficulty);
        rgFatigue = findViewById(R.id.rg_fatigue);
        rgTechnique = findViewById(R.id.rg_technique);
        btnSubmit = findViewById(R.id.btn_submit_questionnaire);

        btnSubmit.setOnClickListener(v -> submitQuestionnaire());
    }

    private void displayTestResults() {
        // Format completion time
        long minutes = completionTimeSeconds / 60;
        long seconds = completionTimeSeconds % 60;
        tvCompletionTime.setText(String.format("%02d:%02d", minutes, seconds));
        
        tvExercisesCompleted.setText(String.valueOf(exercisesCompleted));
    }

    private void submitQuestionnaire() {
        // Validate all questions are answered
        if (rgDifficulty.getCheckedRadioButtonId() == -1 ||
            rgFatigue.getCheckedRadioButtonId() == -1 ||
            rgTechnique.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Por favor responde todas las preguntas", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get selected answers
        int difficultyScore = getScoreFromRadioGroup(rgDifficulty);
        int fatigueScore = getScoreFromRadioGroup(rgFatigue);
        int techniqueScore = getScoreFromRadioGroup(rgTechnique);

        // Calculate average score (1-5 scale)
        float averageScore = (difficultyScore + fatigueScore + techniqueScore) / 3.0f;

        // Determine final rank (default E, but can adjust based on performance)
        String finalRank = calculateRank(averageScore, completionTimeSeconds, selectedLevel);

        // Save user data
        UserManager.setOnboardingCompleted(this, true);
        
        // Go to rank reveal screen
        Intent intent = new Intent(this, RankRevealActivity.class);
        intent.putExtra("final_rank", finalRank);
        intent.putExtra("completion_time", completionTimeSeconds);
        intent.putExtra("average_score", averageScore);
        startActivity(intent);
        finish();
    }

    private int getScoreFromRadioGroup(RadioGroup radioGroup) {
        int selectedId = radioGroup.getCheckedRadioButtonId();
        if (selectedId == -1) return 3; // default middle value
        
        // Get score based on position in the group (1-5)
        for (int i = 0; i < radioGroup.getChildCount(); i++) {
            if (radioGroup.getChildAt(i).getId() == selectedId) {
                return i + 1; // 1-indexed score
            }
        }
        return 3; // default
    }

    private String calculateRank(float averageScore, long timeSeconds, String level) {
        // Default rank is E
        String rank = "E";
        
        // Time thresholds based on level
        long timeThreshold;
        if ("beginner".equals(level)) {
            timeThreshold = 20 * 60; // 20 minutes
        } else if ("intermediate".equals(level)) {
            timeThreshold = 25 * 60; // 25 minutes
        } else {
            timeThreshold = 30 * 60; // 30 minutes
        }

        // If completed in good time and reported low difficulty
        if (timeSeconds < timeThreshold && averageScore <= 2.5f) {
            rank = "D"; // Slightly better than default
        }
        
        // Most users start at E rank regardless
        return "E";
    }
}
