package com.example.system_leveling;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class RankRevealActivity extends AppCompatActivity {

    private TextView tvRankLetter, tvRankTitle, tvRankDescription, tvCompletionTime;
    private MaterialButton btnContinue;
    private View viewGlow;
    
    private String finalRank;
    private long completionTime;
    private float averageScore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rank_reveal);

        // Get data from intent
        finalRank = getIntent().getStringExtra("final_rank");
        completionTime = getIntent().getLongExtra("completion_time", 0);
        averageScore = getIntent().getFloatExtra("average_score", 0);

        initViews();
        animateRankReveal();
    }

    private void initViews() {
        tvRankLetter = findViewById(R.id.tv_rank_letter);
        tvRankTitle = findViewById(R.id.tv_rank_title);
        tvRankDescription = findViewById(R.id.tv_rank_description);
        tvCompletionTime = findViewById(R.id.tv_completion_time_result);
        btnContinue = findViewById(R.id.btn_continue_to_dashboard);
        viewGlow = findViewById(R.id.view_rank_glow);

        // Initially hide elements
        tvRankLetter.setVisibility(View.INVISIBLE);
        tvRankTitle.setVisibility(View.INVISIBLE);
        tvRankDescription.setVisibility(View.INVISIBLE);
        btnContinue.setVisibility(View.INVISIBLE);

        btnContinue.setOnClickListener(v -> {
            // Mark onboarding as completed in Supabase
            String userId = com.example.system_leveling.network.UserManager.getUserId(this);
            com.example.system_leveling.network.SupabaseManager.updateOnboardingStatus(
                userId, 
                true, 
                new com.example.system_leveling.network.SupabaseManager.SupabaseCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        runOnUiThread(() -> {
                            // Also update local cache
                            com.example.system_leveling.network.UserManager.setOnboardingCompleted(RankRevealActivity.this, true);
                            startActivity(new Intent(RankRevealActivity.this, MainActivity.class));
                            finish();
                        });
                    }

                    @Override
                    public void onError(Exception e) {
                        runOnUiThread(() -> {
                            // Even if update fails, continue to dashboard
                            com.example.system_leveling.network.UserManager.setOnboardingCompleted(RankRevealActivity.this, true);
                            startActivity(new Intent(RankRevealActivity.this, MainActivity.class));
                            finish();
                        });
                    }
                }
            );
        });
    }

    private void animateRankReveal() {
        Handler handler = new Handler();
        
        // Show rank letter with animation after 1 second
        handler.postDelayed(() -> {
            tvRankLetter.setText(finalRank);
            tvRankLetter.setVisibility(View.VISIBLE);
            Animation scaleUp = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
            tvRankLetter.startAnimation(scaleUp);
        }, 1000);

        // Show rank title after 2 seconds
        handler.postDelayed(() -> {
            tvRankTitle.setText(getRankTitle(finalRank));
            tvRankTitle.setVisibility(View.VISIBLE);
            Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
            tvRankTitle.startAnimation(fadeIn);
        }, 2000);

        // Show description after 3 seconds
        handler.postDelayed(() -> {
            tvRankDescription.setText(getRankDescription(finalRank));
            tvRankDescription.setVisibility(View.VISIBLE);
            
            long minutes = completionTime / 60;
            long seconds = completionTime % 60;
            tvCompletionTime.setText(String.format("Tiempo de completación: %02d:%02d", minutes, seconds));
            tvCompletionTime.setVisibility(View.VISIBLE);
            
            Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
            tvRankDescription.startAnimation(fadeIn);
        }, 3000);

        // Show continue button after 4 seconds
        handler.postDelayed(() -> {
            btnContinue.setVisibility(View.VISIBLE);
            Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
            btnContinue.startAnimation(fadeIn);
        }, 4000);
    }

    private String getRankTitle(String rank) {
        switch (rank) {
            case "E":
                return "HUNTER NOVATO";
            case "D":
                return "HUNTER EN ENTRENAMIENTO";
            case "C":
                return "HUNTER COMPETENTE";
            case "B":
                return "HUNTER EXPERIMENTADO";
            case "A":
                return "HUNTER ÉLITE";
            case "S":
                return "HUNTER LEGENDARIO";
            default:
                return "HUNTER";
        }
    }

    private String getRankDescription(String rank) {
        switch (rank) {
            case "E":
                return "Has dado el primer paso en tu viaje. El Sistema reconoce tu potencial. " +
                       "Cada entrenamiento te acercará más a tu verdadero poder.";
            case "D":
                return "Muestras determinación. El Sistema ha detectado tu progreso inicial. " +
                       "Continúa entrenando para desbloquear tu verdadero potencial.";
            case "C":
                return "Tu dedicación es notable. Has demostrado competencia en los fundamentos. " +
                       "El camino hacia la grandeza está abierto.";
            case "B":
                return "Eres un Hunter experimentado. Tu fuerza y técnica son admirables. " +
                       "Solo los más dedicados alcanzan este nivel.";
            case "A":
                return "Has alcanzado la élite. Tu poder es extraordinario. " +
                       "Pocos Hunters logran este nivel de maestría.";
            case "S":
                return "Eres una leyenda viviente. Tu poder trasciende los límites humanos. " +
                       "El Sistema te reconoce como uno de los más grandes.";
            default:
                return "El Sistema te ha evaluado.";
        }
    }
}
