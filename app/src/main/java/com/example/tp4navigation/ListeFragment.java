package com.example.tp4navigation;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ListeFragment extends Fragment {

    private EditText etRecherche;
    private TextView textCompte;
    private ArrayAdapter<String> adapter;
    private final List<String> lignes = new ArrayList<>();

    private Query requeteCourante;
    private boolean inverser = false;   // vrai pour le Top 3 (du meilleur au moins bon)

    // Écouteur temps réel : la liste se met à jour toute seule
    private final ValueEventListener ecouteur = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot snapshot) {
            lignes.clear();
            for (DataSnapshot enfant : snapshot.getChildren()) {
                Etudiant e = enfant.getValue(Etudiant.class);
                lignes.add(enfant.getKey() + " : " + e);
            }
            if (inverser) Collections.reverse(lignes);
            if (adapter != null) adapter.notifyDataSetChanged();
            if (textCompte != null) textCompte.setText(lignes.size() + " résultat(s)");
        }

        @Override
        public void onCancelled(@NonNull DatabaseError error) {
            if (textCompte != null) textCompte.setText("Lecture refusée : " + error.getMessage());
        }
    };

    public ListeFragment() {
        super(R.layout.fragment_liste);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        etRecherche = view.findViewById(R.id.etRecherche);
        textCompte = view.findViewById(R.id.textCompte);

        ListView listView = view.findViewById(R.id.listView);
        adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, lignes);
        listView.setAdapter(adapter);

        view.findViewById(R.id.btnTout).setOnClickListener(v ->
                ecouter(BaseDeDonnees.etudiants(), false));

        view.findViewById(R.id.btnTop3).setOnClickListener(v ->
                ecouter(BaseDeDonnees.etudiants().orderByChild("moyenne").limitToLast(3), true));

        view.findViewById(R.id.btnChercher).setOnClickListener(v -> {
            String nom = etRecherche.getText().toString().trim();
            if (nom.isEmpty()) {
                ecouter(BaseDeDonnees.etudiants(), false);
            } else {
                ecouter(BaseDeDonnees.etudiants().orderByChild("nom").equalTo(nom), false);
            }
        });

        // Au départ : tous les étudiants
        ecouter(BaseDeDonnees.etudiants(), false);
    }

    // Change la requête écoutée : on retire l'ancien écouteur, puis on branche le nouveau
    private void ecouter(Query requete, boolean inv) {
        if (requeteCourante != null) requeteCourante.removeEventListener(ecouteur);
        inverser = inv;
        requeteCourante = requete;
        requete.addValueEventListener(ecouteur);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (requeteCourante != null) requeteCourante.removeEventListener(ecouteur);
        requeteCourante = null;
        adapter = null;
        textCompte = null;
        etRecherche = null;
    }
}