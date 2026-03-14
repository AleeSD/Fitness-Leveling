package com.example.system_leveling;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;

public class WorkoutPreviewActivity extends AppCompatActivity {

    public static final String EXTRA_NAME        = "preview_name";
    public static final String EXTRA_DESC        = "preview_desc";
    public static final String EXTRA_DURATION    = "preview_duration";
    public static final String EXTRA_XP          = "preview_xp";
    public static final String EXTRA_STATS       = "preview_stats";
    public static final String EXTRA_EXERCISES   = "preview_exercises";
    public static final String EXTRA_TOTAL_EX    = "preview_total_ex";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout_preview);

        String name      = getIntent().getStringExtra(EXTRA_NAME);
        String desc      = getIntent().getStringExtra(EXTRA_DESC);
        String duration  = getIntent().getStringExtra(EXTRA_DURATION);
        int xp           = getIntent().getIntExtra(EXTRA_XP, 0);
        String stats     = getIntent().getStringExtra(EXTRA_STATS);
        int totalEx      = getIntent().getIntExtra(EXTRA_TOTAL_EX, 0);
        ArrayList<String> exercises = getIntent().getStringArrayListExtra(EXTRA_EXERCISES);

        ((TextView) findViewById(R.id.tv_preview_name)).setText(name);
        ((TextView) findViewById(R.id.tv_preview_desc)).setText(desc);
        ((TextView) findViewById(R.id.tv_preview_duration)).setText("⏱  " + duration);
        ((TextView) findViewById(R.id.tv_preview_exercises)).setText("🏋️  " + totalEx + " ejercicios");
        ((TextView) findViewById(R.id.tv_preview_xp)).setText("⭐  +" + xp + " XP al completar");
        ((TextView) findViewById(R.id.tv_preview_stats)).setText("📈  " + stats);

        MaterialButton btnStart  = findViewById(R.id.btn_preview_start);
        MaterialButton btnCancel = findViewById(R.id.btn_preview_cancel);

        btnStart.setOnClickListener(v -> {
            Intent intent = new Intent(this, WorkoutActivity.class);
            intent.putExtra(WorkoutActivity.EXTRA_WORKOUT_NAME, name);
            intent.putExtra(WorkoutActivity.EXTRA_WORKOUT_XP, xp);
            intent.putStringArrayListExtra(WorkoutActivity.EXTRA_EXERCISES, exercises);
            startActivity(intent);
            finish();
        });

        btnCancel.setOnClickListener(v -> finish());
    }
}
