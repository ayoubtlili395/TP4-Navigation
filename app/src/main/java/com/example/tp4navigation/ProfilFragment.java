package com.example.tp4navigation;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

public class ProfilFragment extends Fragment {

    public ProfilFragment() {
        super(R.layout.fragment_profil);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView texte = view.findViewById(R.id.textProfil);
        texte.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Bienvenue !", Toast.LENGTH_SHORT).show());
    }
}