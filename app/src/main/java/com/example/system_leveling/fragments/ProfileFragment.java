package com.example.system_leveling.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.system_leveling.LoginActivity;
import com.example.system_leveling.R;
import com.example.system_leveling.data.PlayerStats;
import com.example.system_leveling.network.SupabaseManager;
import com.example.system_leveling.network.UserManager;
import com.google.android.material.button.MaterialButton;

public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        TextView tvName   = view.findViewById(R.id.tv_profile_name);
        TextView tvEmail  = view.findViewById(R.id.tv_profile_email);
        TextView tvRank   = view.findViewById(R.id.tv_profile_rank);
        TextView tvLevel  = view.findViewById(R.id.tv_profile_level);
        TextView tvXp     = view.findViewById(R.id.tv_profile_xp);
        MaterialButton btnLogout = view.findViewById(R.id.btn_logout);

        String email  = UserManager.getUserEmail(getContext());
        String userId = UserManager.getUserId(getContext());

        tvEmail.setText(email);
        if (email.contains("@")) tvName.setText(email.split("@")[0].toUpperCase());

        // Load stats from Supabase
        if (userId != null) {
            SupabaseManager.loadPlayerStats(userId, new SupabaseManager.SupabaseCallback<PlayerStats>() {
                @Override
                public void onSuccess(PlayerStats result) {
                    if (getActivity() != null) getActivity().runOnUiThread(() -> {
                        if (tvRank  != null) tvRank.setText("RANK " + result.getRank());
                        if (tvLevel != null) tvLevel.setText("LV." + result.getLevel());
                        if (tvXp    != null) tvXp.setText((int) result.getCurrentExp() + " XP");
                    });
                }
                @Override
                public void onError(Exception e) {}
            });
        }

        btnLogout.setOnClickListener(v -> {
            UserManager.logout(getContext());
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }
}
