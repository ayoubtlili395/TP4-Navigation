package com.example.tp4navigation;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class FirebaseFragment extends Fragment {

    private static final String TAG = "TP5";

    private TextView textConnexion, textMessage, textResultat;
    private EditText etMatricule;
    private ValueEventListener ecouteurConnexion, ecouteurMessage;

    public FirebaseFragment() {
        super(R.layout.fragment_firebase);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        textConnexion = view.findViewById(R.id.textConnexion);
        textMessage = view.findViewById(R.id.textMessage);
        textResultat = view.findViewById(R.id.textResultat);
        etMatricule = view.findViewById(R.id.etMatricule);

        // Étapes automatiques
        testerConnexion();
        ecrireMessage();
        ecouterMessage();

        // Boutons du TP
        view.findViewById(R.id.boutonEcrire).setOnClickListener(v -> ecrireEtudiants());
        view.findViewById(R.id.boutonLire).setOnClickListener(v -> lireEtudiants());
        view.findViewById(R.id.boutonMatricule).setOnClickListener(
                v -> rechercherParMatricule("E2026003"));
        view.findViewById(R.id.boutonNom).setOnClickListener(v -> rechercherParNom("Trabelsi"));
        view.findViewById(R.id.boutonMoyenne).setOnClickListener(v -> filtrerParMoyenne(14));
        view.findViewById(R.id.boutonModifier).setOnClickListener(
                v -> modifierMoyenne("E2026003", 12.5));
        view.findViewById(R.id.boutonSupprimer).setOnClickListener(
                v -> supprimerEtudiant("E2026004"));

        // Exercices
        view.findViewById(R.id.boutonTop3).setOnClickListener(v -> top3());                    // ex. 3
        view.findViewById(R.id.boutonPush).setOnClickListener(v -> ajouterAvecPush());         // ex. 4
        view.findViewById(R.id.boutonSupprimer2).setOnClickListener(v -> supprimerDeuxieme()); // ex. 5
        view.findViewById(R.id.boutonChercherSaisie).setOnClickListener(v -> chercherSaisie()); // ex. 6
    }

    // On retire les écouteurs quand l'écran disparaît
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (ecouteurConnexion != null)
            BaseDeDonnees.connexion().removeEventListener(ecouteurConnexion);
        if (ecouteurMessage != null)
            BaseDeDonnees.racine().child("message").removeEventListener(ecouteurMessage);
        textConnexion = null;
        textMessage = null;
        textResultat = null;
        etMatricule = null;
    }

    // 1. Tester la connexion
    private void testerConnexion() {
        ecouteurConnexion = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (textConnexion == null) return;
                if (Boolean.TRUE.equals(snapshot.getValue(Boolean.class))) {
                    textConnexion.setText("Connexion : établie ✔");
                    textConnexion.setTextColor(Color.parseColor("#15803D"));
                } else {
                    textConnexion.setText("Connexion : en attente…");
                    textConnexion.setTextColor(Color.parseColor("#B91C1C"));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Test de connexion annulé : " + error.getMessage());
            }
        };
        BaseDeDonnees.connexion().addValueEventListener(ecouteurConnexion);
    }

    // 2. Écrire le message au lancement
    private void ecrireMessage() {
        BaseDeDonnees.racine().child("message")
                .setValue("Bonjour Firebase ! Première écriture du TP 5")
                .addOnSuccessListener(r -> Log.d(TAG, "Message écrit"))
                .addOnFailureListener(this::echec);
    }

    // 3. Lire le message en temps réel (modifier dans la console : l'écran suit)
    private void ecouterMessage() {
        ecouteurMessage = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (textMessage != null)
                    textMessage.setText("Message : " + snapshot.getValue(String.class));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (textMessage != null)
                    textMessage.setText("Lecture refusée : " + error.getMessage());
            }
        };
        BaseDeDonnees.racine().child("message").addValueEventListener(ecouteurMessage);
    }

    // 4. Écrire les cinq étudiants (avec email : exercice 2)
    private void ecrireEtudiants() {
        String f = "Business Computing";
        Map<String, Object> lot = new HashMap<>();
        lot.put("E2026001", new Etudiant("Ben Ali", "Amine", f, 3, 14.5, "amine@isae.tn"));
        lot.put("E2026002", new Etudiant("Trabelsi", "Yasmine", f, 3, 16.25, "yasmine@isae.tn"));
        lot.put("E2026003", new Etudiant("Gharbi", "Mehdi", f, 3, 11.75, "mehdi@isae.tn"));
        lot.put("E2026004", new Etudiant("Trabelsi", "Sami", f, 2, 9.5, "sami@isae.tn"));
        lot.put("E2026005", new Etudiant("Jlassi", "Ines", f, 2, 13.0, "ines@isae.tn"));

        BaseDeDonnees.etudiants().updateChildren(lot)
                .addOnSuccessListener(r -> afficher(lot.size() + " étudiants écrits"))
                .addOnFailureListener(this::echec);
    }

    // 5. Lire tous les étudiants
    private void lireEtudiants() {
        BaseDeDonnees.etudiants().get()
                .addOnSuccessListener(p -> afficherListe("Tous les étudiants", p, false))
                .addOnFailureListener(this::echec);
    }

    // 6a. Recherche par clé
    private void rechercherParMatricule(String matricule) {
        BaseDeDonnees.etudiants().child(matricule).get()
                .addOnSuccessListener(p -> {
                    if (p.exists()) {
                        afficher("Trouvé " + matricule + " : " + p.getValue(Etudiant.class));
                    } else {
                        afficher("Aucun étudiant avec le matricule " + matricule);
                    }
                })
                .addOnFailureListener(this::echec);
    }

    // 6b. Recherche par valeur (attendu : 2 étudiants)
    private void rechercherParNom(String nom) {
        Query q = BaseDeDonnees.etudiants().orderByChild("nom").equalTo(nom);
        q.get().addOnSuccessListener(p -> afficherListe("Nom = " + nom, p, false))
                .addOnFailureListener(this::echec);
    }

    // 6c. Filtre par intervalle (attendu : 2 étudiants)
    private void filtrerParMoyenne(double minimum) {
        Query q = BaseDeDonnees.etudiants().orderByChild("moyenne").startAt(minimum);
        q.get().addOnSuccessListener(p -> afficherListe("Moyenne ≥ " + minimum, p, false))
                .addOnFailureListener(this::echec);
    }

    // 7. Modifier
    private void modifierMoyenne(String matricule, double nouvelle) {
        BaseDeDonnees.etudiants().child(matricule).child("moyenne").setValue(nouvelle)
                .addOnSuccessListener(r -> afficher(matricule + " : moyenne modifiée"))
                .addOnFailureListener(this::echec);
    }

    // 8. Supprimer
    private void supprimerEtudiant(String matricule) {
        BaseDeDonnees.etudiants().child(matricule).removeValue()
                .addOnSuccessListener(r -> afficher(matricule + " supprimé"))
                .addOnFailureListener(this::echec);
    }

    // Exercice 3 : Top 3, du meilleur au moins bon
    private void top3() {
        Query q = BaseDeDonnees.etudiants().orderByChild("moyenne").limitToLast(3);
        q.get().addOnSuccessListener(p -> afficherListe("Top 3", p, true))
                .addOnFailureListener(this::echec);
    }

    // Exercice 4 : clé générée par push()
    private void ajouterAvecPush() {
        DatabaseReference ref = BaseDeDonnees.etudiants().push();
        String cle = ref.getKey();
        Etudiant e = new Etudiant("Mansour", "Rania", "Business Computing", 1, 15.0,
                "rania@isae.tn");
        ref.setValue(e)
                .addOnSuccessListener(r -> afficher("Étudiant ajouté avec la clé générée :\n"
                        + cle + "\n\nLa recherche par matricule ne peut pas le trouver : "
                        + "la clé est générée par Firebase, ce n'est pas un matricule."))
                .addOnFailureListener(this::echec);
    }

    // Exercice 5 : suppression par critère (annee = 2)
    private void supprimerDeuxieme() {
        BaseDeDonnees.etudiants().orderByChild("annee").equalTo(2).get()
                .addOnSuccessListener(photo -> {
                    long nombre = photo.getChildrenCount();
                    for (DataSnapshot enfant : photo.getChildren()) {
                        enfant.getRef().removeValue();
                    }
                    afficher(nombre + " étudiant(s) de 2e année supprimé(s)");
                })
                .addOnFailureListener(this::echec);
    }

    // Exercice 6 : recherche du matricule saisi
    private void chercherSaisie() {
        String matricule = etMatricule.getText().toString().trim();
        if (matricule.isEmpty() || !matricule.matches("[A-Za-z0-9_-]+")) {
            afficher("Saisissez un matricule valide.");
            return;
        }
        rechercherParMatricule(matricule);
    }

    // Affichage d'une liste ; inverser = vrai pour le Top 3
    private void afficherListe(String titre, DataSnapshot photo, boolean inverser) {
        java.util.List<String> lignes = new java.util.ArrayList<>();
        for (DataSnapshot enfant : photo.getChildren()) {
            lignes.add("• " + enfant.getKey() + " : " + enfant.getValue(Etudiant.class));
        }
        if (inverser) java.util.Collections.reverse(lignes);
        StringBuilder texte = new StringBuilder(
                titre + " (" + photo.getChildrenCount() + ") :\n");
        for (String ligne : lignes) texte.append(ligne).append("\n");
        afficher(texte.toString());
    }

    private void echec(Exception e) {
        afficher("Opération refusée : " + e.getMessage());
    }

    private void afficher(String texte) {
        if (textResultat != null) textResultat.setText(texte);
        Log.d(TAG, texte);
    }
}