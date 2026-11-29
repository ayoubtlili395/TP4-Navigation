package com.example.tp4navigation;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public final class BaseDeDonnees {

    // Copi el URL mel fichier google-services.json (ligne "firebase_url")
    private static final String URL =
            "https://final-projet-tp5-default-rtdb.europe-west1.firebasedatabase.app";

    private BaseDeDonnees() { }

    public static DatabaseReference racine() {
        return FirebaseDatabase.getInstance(URL).getReference();
    }

    public static DatabaseReference etudiants() {
        return racine().child("etudiants");
    }

    public static DatabaseReference connexion() {
        return FirebaseDatabase.getInstance(URL).getReference(".info/connected");
    }
}