package com.example.tp4navigation;

public class Etudiant {

    public String nom;
    public String prenom;
    public String filiere;
    public int annee;
    public double moyenne;

    // Constructeur vide OBLIGATOIRE pour Firebase
    public Etudiant() { }

    public Etudiant(String nom, String prenom, String filiere, int annee, double moyenne) {
        this.nom = nom;
        this.prenom = prenom;
        this.filiere = filiere;
        this.annee = annee;
        this.moyenne = moyenne;
    }

    @Override
    public String toString() {
        return prenom + " " + nom + ", " + annee + "e année, moyenne " + moyenne;
    }
}