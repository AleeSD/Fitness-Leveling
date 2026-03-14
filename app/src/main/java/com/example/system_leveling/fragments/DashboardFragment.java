package com.example.system_leveling.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.system_leveling.R;
import com.example.system_leveling.WorkoutActivity;
import com.example.system_leveling.data.PlayerStats;
import com.example.system_leveling.logic.LevelingEngine;
import com.example.system_leveling.network.SupabaseManager;
import com.example.system_leveling.network.UserManager;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;

public class DashboardFragment extends Fragment {

    private PlayerStats player;
    private TextView tvLevel, tvRank, tvExp;
    private TextView tvStr, tvAgi, tvInt, tvSen, tvVit;
    private ProgressBar pbExp, pbStr, pbAgi, pbInt, pbSen, pbVit;
    private MaterialButton btnTrain;
    private LinearLayout layoutSystemMessages;
    private String currentUserId;
    private boolean viewCreated = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        currentUserId = UserManager.getUserId(getContext());

        tvLevel  = view.findViewById(R.id.tv_level_display);
        tvRank   = view.findViewById(R.id.tv_rank_display);
        tvExp    = view.findViewById(R.id.tv_exp_text);
        pbExp    = view.findViewById(R.id.pb_experience);
        btnTrain = view.findViewById(R.id.btn_train);
        tvStr    = view.findViewById(R.id.tv_stat_strength);
        tvVit    = view.findViewById(R.id.tv_stat_vitality);
        tvAgi    = view.findViewById(R.id.tv_stat_agility);
        tvInt    = view.findViewById(R.id.tv_stat_intelligence);
        tvSen    = view.findViewById(R.id.tv_stat_sense);
        pbStr    = view.findViewById(R.id.pb_stat_strength);
        pbVit    = view.findViewById(R.id.pb_stat_vitality);
        pbAgi    = view.findViewById(R.id.pb_stat_agility);
        pbInt    = view.findViewById(R.id.pb_stat_intelligence);
        pbSen    = view.findViewById(R.id.pb_stat_sense);
        layoutSystemMessages = view.findViewById(R.id.layout_system_messages);

        viewCreated = true;

        // Show defaults while loading
        player = new PlayerStats();
        updateUI();

        btnTrain.setOnClickListener(v -> launchDailyWorkout());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Reload stats every time the fragment becomes visible (e.g. returning from WorkoutActivity)
        if (viewCreated && currentUserId != null) {
            loadPlayerData();
        }
    }

    private void launchDailyWorkout() {
        ArrayList<String> dailyExercises = new ArrayList<>();
        dailyExercises.add("Flexiones|3 series × 20 reps|Posición de plancha alta. Baja el pecho al suelo manteniendo el cuerpo recto. Empuja hacia arriba de forma controlada.");
        dailyExercises.add("Sentadillas|3 series × 25 reps|Pies al ancho de hombros. Baja como si fueras a sentarte, rodillas alineadas con los pies. Espalda recta y pecho arriba.");
        dailyExercises.add("Plancha|3 series × 45 seg|Apoya los antebrazos y las puntas de los pies. Mantén el cuerpo recto como una tabla. No dejes caer las caderas. Respira constantemente.");
        dailyExercises.add("Burpees|3 series × 10 reps|Baja las manos al suelo, salta los pies atrás a plancha, haz una flexión, salta los pies hacia las manos y salta hacia arriba.");
        dailyExercises.add("Mountain Climbers|3 series × 20 reps|En plancha alta, lleva las rodillas al pecho de forma alternada y rápida. Mantén las caderas bajas y el core apretado.");
        dailyExercises.add("Zancadas|3 series × 12 reps c/pierna|Da un paso largo hacia adelante y baja la rodilla trasera casi hasta el suelo. La rodilla delantera no debe sobrepasar la punta del pie.");
        dailyExercises.add("Fondos en Silla|3 series × 15 reps|Apoya las manos en el borde de una silla con los pies al frente. Baja el cuerpo doblando los codos a 90°. Trabaja principalmente el tríceps.");
        dailyExercises.add("Elevación de Piernas|3 series × 15 reps|Tumbado boca arriba con las manos bajo los glúteos. Eleva las piernas juntas hasta 90° y bájalas lentamente sin tocar el suelo.");
        dailyExercises.add("High Knees|3 series × 30 seg|Corre en el sitio levantando las rodillas hasta la altura de la cadera. Mantén los brazos en movimiento como al correr.");
        dailyExercises.add("Crunches|3 series × 20 reps|Tumbado boca arriba, rodillas dobladas. Eleva los hombros del suelo contrayendo el abdomen. No jales del cuello.");

        Intent intent = new Intent(getActivity(), WorkoutActivity.class);
        intent.putExtra(WorkoutActivity.EXTRA_WORKOUT_NAME, "ENTRENAMIENTO DIARIO");
        intent.putExtra(WorkoutActivity.EXTRA_WORKOUT_XP, 200);
        intent.putStringArrayListExtra(WorkoutActivity.EXTRA_EXERCISES, dailyExercises);
        startActivity(intent);
    }

    private void loadPlayerData() {
        SupabaseManager.loadPlayerStats(currentUserId, new SupabaseManager.SupabaseCallback<PlayerStats>() {
            @Override
            public void onSuccess(PlayerStats result) {
                if (getActivity() == null || !viewCreated) return;
                int prevLevel = player != null ? player.getLevel() : 1;
                player = result;
                getActivity().runOnUiThread(() -> {
                    updateUI();
                    // Show level up message if level increased
                    if (player.getLevel() > prevLevel) {
                        showLevelUpAnimation();
                        addSystemMessage("⬆️ ¡SUBISTE AL NIVEL " + player.getLevel() + "!", "¡LEVEL UP!");
                    }
                });
            }
            @Override
            public void onError(Exception e) {
                // Keep showing whatever we have
            }
        });
    }

    private void showLevelUpAnimation() {
        if (tvLevel == null || getContext() == null) return;
        Animation glow = AnimationUtils.loadAnimation(getContext(), R.anim.level_up_glow);
        tvLevel.startAnimation(glow);
    }

    private void addSystemMessage(String title, String badge) {
        if (layoutSystemMessages == null || getContext() == null) return;
        View msgView = LayoutInflater.from(getContext()).inflate(R.layout.item_system_message, layoutSystemMessages, false);
        TextView tvTitle = msgView.findViewById(R.id.tv_msg_title);
        TextView tvXp    = msgView.findViewById(R.id.tv_msg_xp);
        tvTitle.setText(title);
        tvXp.setText(badge);
        layoutSystemMessages.addView(msgView, 0);
        if (layoutSystemMessages.getChildCount() > 5) {
            layoutSystemMessages.removeViewAt(layoutSystemMessages.getChildCount() - 1);
        }
    }

    private void updateUI() {
        if (player == null || tvLevel == null) return;

        // Level & Rank
        tvLevel.setText("LEVEL " + player.getLevel());
        tvRank.setText(player.getRank().toUpperCase());

        // EXP bar
        int maxExp = Math.max(1, (int) player.getRequiredExp());
        pbExp.setMax(maxExp);
        pbExp.setProgress((int) player.getCurrentExp());
        tvExp.setText((int) player.getCurrentExp() + " / " + (int) player.getRequiredExp() + " XP");

        // Stat values
        tvStr.setText(String.valueOf(player.getStrength()));
        tvVit.setText(String.valueOf(player.getVitality()));
        tvAgi.setText(String.valueOf(player.getAgility()));
        tvInt.setText(String.valueOf(player.getIntelligence()));
        tvSen.setText(String.valueOf(player.getSense()));

        // Stat bars (max 200)
        int maxStat = 200;
        if (pbStr != null) { pbStr.setMax(maxStat); pbStr.setProgress(player.getStrength()); }
        if (pbVit != null) { pbVit.setMax(maxStat); pbVit.setProgress(player.getVitality()); }
        if (pbAgi != null) { pbAgi.setMax(maxStat); pbAgi.setProgress(player.getAgility()); }
        if (pbInt != null) { pbInt.setMax(maxStat); pbInt.setProgress(player.getIntelligence()); }
        if (pbSen != null) { pbSen.setMax(maxStat); pbSen.setProgress(player.getSense()); }
    }
}
