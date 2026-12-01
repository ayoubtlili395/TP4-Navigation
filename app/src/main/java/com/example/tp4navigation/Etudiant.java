package com.example.tp4navigation;

public class Etudiant {

    public String nom;
    public String prenom;
    public String filiere;
    public int annee;
    public double moyenne;
    public String email;   // Exercice 2 : nouveau champ (null pour les anciens étudiants)

    // Constructeur vide OBLIGATOIRE pour Firebase
    public Etudiant() { }

    // Ancien constructeur : gardé pour que Ajouter / Liste / Gestion compilent sans changement
    public Etudiant(String nom, String prenom, String filiere, int annee, double moyenne) {
        this(nom, prenom, filiere, annee, moyenne, null);
    }

    public Etudiant(String nom, String prenom, String filiere, int annee, double moyenne,
                    String email) {
        this.nom = nom;
        this.prenom = prenom;
        this.filiere = filiere;
        this.annee = annee;
        this.moyenne = moyenne;
        this.email = email;
    }

    @Override
    public String toString() {
        String texte = prenom + " " + nom + ", " + annee + "e année, moyenne " + moyenne;
        if (email != null) texte += ", " + email;
        return texte;
    }
}