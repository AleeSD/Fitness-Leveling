package com.example.system_leveling;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

public class LevelSelectionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level_selection);

        MaterialCardView cardBeginner = findViewById(R.id.card_beginner);
        MaterialCardView cardIntermediate = findViewById(R.id.card_intermediate);
        MaterialCardView cardAdvanced = findViewById(R.id.card_advanced);

        cardBeginner.setOnClickListener(v -> selectLevel("beginner"));
        cardIntermediate.setOnClickListener(v -> selectLevel("intermediate"));
        cardAdvanced.setOnClickListener(v -> selectLevel("advanced"));
    }

    private void selectLevel(String level) {
        // In the flow, after level selection comes initial test
        Intent intent = new Intent(LevelSelectionActivity.this, InitialTestActivity.class);
        intent.putExtra("selected_level", level);
        startActivity(intent);
        finish();
    }
}
