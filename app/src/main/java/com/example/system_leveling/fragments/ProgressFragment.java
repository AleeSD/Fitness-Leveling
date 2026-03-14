package com.example.system_leveling.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.system_leveling.R;
import com.example.system_leveling.data.PlayerStats;
import com.example.system_leveling.network.SupabaseManager;
import com.example.system_leveling.network.UserManager;

public class ProgressFragment extends Fragment {

    private TextView tvLevelStat, tvRankStat, tvTotalXp, tvStreak;
    private ProgressBar pbStr, pbAgi, pbVit, pbInt, pbSen;
    private TextView tvStrVal, tvAgiVal, tvVitVal, tvIntVal, tvSenVal;
    private boolean viewCreated = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_progress, container, false);

        tvLevelStat = view.findViewById(R.id.tv_progress_level);
        tvRankStat  = view.findViewById(R.id.tv_progress_rank);
        tvTotalXp   = view.findViewById(R.id.tv_progress_xp);
        tvStreak    = view.findViewById(R.id.tv_progress_streak);
        pbStr  = view.findViewById(R.id.pb_progress_str);
        pbAgi  = view.findViewById(R.id.pb_progress_agi);
        pbVit  = view.findViewById(R.id.pb_progress_vit);
        pbInt  = view.findViewById(R.id.pb_progress_int);
        pbSen  = view.findViewById(R.id.pb_progress_sen);
        tvStrVal = view.findViewById(R.id.tv_progress_str_val);
        tvAgiVal = view.findViewById(R.id.tv_progress_agi_val);
        tvVitVal = view.findViewById(R.id.tv_progress_vit_val);
        tvIntVal = view.findViewById(R.id.tv_progress_int_val);
        tvSenVal = view.findViewById(R.id.tv_progress_sen_val);

        viewCreated = true;
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!viewCreated) return;
        String userId = UserManager.getUserId(getContext());
        if (userId != null) {
            SupabaseManager.loadPlayerStats(userId, new SupabaseManager.SupabaseCallback<PlayerStats>() {
                @Override
                public void onSuccess(PlayerStats result) {
                    if (getActivity() != null) getActivity().runOnUiThread(() -> updateUI(result));
                }
                @Override
                public void onError(Exception e) {
                    if (getActivity() != null) getActivity().runOnUiThread(() -> updateUI(new PlayerStats()));
                }
            });
        } else {
            updateUI(new PlayerStats());
        }
    }

    private void updateUI(PlayerStats p) {
        if (tvLevelStat == null) return;
        tvLevelStat.setText(String.valueOf(p.getLevel()));
        tvRankStat.setText(p.getRank());
        tvTotalXp.setText((int) p.getCurrentExp() + " XP");
        tvStreak.setText("7 días");
        setBar(pbStr, tvStrVal, p.getStrength(), 200);
        setBar(pbAgi, tvAgiVal, p.getAgility(), 200);
        setBar(pbVit, tvVitVal, p.getVitality(), 200);
        setBar(pbInt, tvIntVal, p.getIntelligence(), 200);
        setBar(pbSen, tvSenVal, p.getSense(), 200);
    }

    private void setBar(ProgressBar pb, TextView tv, int val, int max) {
        if (pb != null) { pb.setMax(max); pb.setProgress(val); }
        if (tv != null) tv.setText(String.valueOf(val));
    }
}
