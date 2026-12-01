package com.example.tp4navigation;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import java.util.HashMap;
import java.util.Map;

public class GestionFragment extends Fragment {

    private EditText etMatricule, etAnnee, etMoyenne;
    private TextView textInfo;

    private String matriculeCharge = null;

    public GestionFragment() {
        super(R.layout.fragment_gestion);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialisation des composants
        etMatricule = view.findViewById(R.id.etMatricule);
        etAnnee = view.findViewById(R.id.etAnnee);
        etMoyenne = view.findViewById(R.id.etMoyenne);
        textInfo = view.findViewById(R.id.textInfo);

        // Bouton Charger
        view.findViewById(R.id.btnCharger)
                .setOnClickListener(v -> charger());

        // Bouton Modifier
        view.findViewById(R.id.btnModifier)
                .setOnClickListener(v -> modifier());

        // Bouton Supprimer
        view.findViewById(R.id.btnSupprimer)
                .setOnClickListener(v -> demanderConfirmation());
    }

    // 1. Charger un étudiant
    private void charger() {

        String matricule = etMatricule.getText().toString().trim();

        if (matricule.isEmpty()) {
            textInfo.setText("Saisissez un matricule.");
            return;
        }

        matriculeCharge = null;

        BaseDeDonnees.etudiants()
                .child(matricule)
                .get()

                .addOnSuccessListener(snapshot -> {

                    if (getView() == null) return;

                    if (snapshot.exists()) {

                        Etudiant e = snapshot.getValue(Etudiant.class);

                        if (e == null) {
                            textInfo.setText("Erreur de lecture des données.");
                            return;
                        }

                        matriculeCharge = matricule;

                        textInfo.setText(e.prenom + " " + e.nom);

                        etAnnee.setText(String.valueOf(e.annee));

                        etMoyenne.setText(String.valueOf(e.moyenne));

                    } else {

                        textInfo.setText("Aucun étudiant trouvé.");

                        etAnnee.setText("");
                        etMoyenne.setText("");
                    }
                })

                .addOnFailureListener(e -> {

                    if (getView() == null) return;

                    textInfo.setText("Échec : " + e.getMessage());
                });
    }

    // 2. Modifier un étudiant
    private void modifier() {

        if (matriculeCharge == null) {
            textInfo.setText("Chargez d'abord un étudiant.");
            return;
        }

        int annee;
        double moyenne;

        try {

            annee = Integer.parseInt(
                    etAnnee.getText().toString().trim()
            );

            moyenne = Double.parseDouble(
                    etMoyenne.getText().toString().trim()
            );

        } catch (NumberFormatException e) {

            textInfo.setText("Année ou moyenne invalide.");
            return;
        }

        if (annee <= 0) {
            textInfo.setText("Année invalide.");
            return;
        }

        if (moyenne < 0 || moyenne > 20) {
            textInfo.setText("La moyenne doit être entre 0 et 20.");
            return;
        }

        Map<String, Object> changements = new HashMap<>();

        changements.put("annee", annee);
        changements.put("moyenne", moyenne);

        String m = matriculeCharge;

        BaseDeDonnees.etudiants()
                .child(m)
                .updateChildren(changements)

                .addOnSuccessListener(r -> {

                    if (getView() == null) return;

                    textInfo.setText(m + " modifié avec succès.");

                })

                .addOnFailureListener(e -> {

                    if (getView() == null) return;

                    textInfo.setText("Échec : " + e.getMessage());
                });
    }

    // 3. Demander confirmation avant suppression
    private void demanderConfirmation() {

        if (matriculeCharge == null) {
            textInfo.setText("Chargez d'abord un étudiant.");
            return;
        }

        String m = matriculeCharge;

        new AlertDialog.Builder(requireContext())

                .setTitle("Supprimer " + m + " ?")

                .setMessage("Cette action est définitive.")

                .setPositiveButton("Supprimer",
                        (dialog, which) -> supprimer(m))

                .setNegativeButton("Annuler", null)

                .show();
    }

    // 4. Supprimer un étudiant
    private void supprimer(String matricule) {

        BaseDeDonnees.etudiants()
                .child(matricule)
                .removeValue()

                .addOnSuccessListener(r -> {

                    if (getView() == null) return;

                    textInfo.setText(matricule + " supprimé.");

                    matriculeCharge = null;

                    etMatricule.setText("");
                    etAnnee.setText("");
                    etMoyenne.setText("");

                })

                .addOnFailureListener(e -> {

                    if (getView() == null) return;

                    textInfo.setText("Échec : " + e.getMessage());
                });
    }
}