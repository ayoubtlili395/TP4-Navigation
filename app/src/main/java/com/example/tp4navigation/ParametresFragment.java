package com.example.tp4navigation;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

public class ParametresFragment extends Fragment {

    public ParametresFragment() {
        super(R.layout.fragment_parametres);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        SwitchCompat switchNuit = view.findViewById(R.id.switchNuit);

        // État de départ : le thème actuellement affiché
        int mode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        switchNuit.setChecked(mode == Configuration.UI_MODE_NIGHT_YES);

        // Quand on touche le switch : on garde le choix et on change le thème
        switchNuit.setOnCheckedChangeListener((bouton, nuit) -> {
            requireContext().getSharedPreferences("reglages", Context.MODE_PRIVATE)
                    .edit().putBoolean("mode_nuit", nuit).apply();
            AppCompatDelegate.setDefaultNightMode(nuit
                    ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_NO);
        });
    }
}