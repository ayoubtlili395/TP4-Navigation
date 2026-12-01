package com.example.tp4navigation;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class AjoutFragment extends Fragment {
    private EditText etMatricule, etnom, etNom,etPrenom,etAnnee,etMoyenne;
    private TextView textStatut;
    public AjoutFragment(){
        super(R.layout.fragment_ajout);
    }
    @Override
    public void onViewCreated(@NonNull View view,@Nullable Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);
        etMatricule= view.findViewById(R.id.etMatricule);
        etnom= view.findViewById(R.id.etNom);
        etPrenom= view.findViewById(R.id.etPrenom);
        etAnnee= view.findViewById(R.id.etAnnee);
        etMoyenne=view.findViewById(R.id.etMoyenne);
        textStatut=view.findViewById(R.id.textStatut);
        view.findViewById(R.id.btnEnregistrer).setOnClickListener(v -> enregistrer());
    }
    private void enregistrer(){
        String matricule = etMatricule.getText().toString().trim();
        String nom = etNom.getText().toString().trim();
        String prenom = etPrenom.getText().toString().trim();
        String anneeTexte = etAnnee.getText().toString().trim();
        String moyenneTexte = etMoyenne.getText().toString().trim();

        if (matricule.isEmpty()|| nom.isEmpty()|| prenom.isEmpty()|| anneeTexte.isEmpty()||moyenneTexte.isEmpty())
        {textStatut.setText("remplissez tous les champs!!!");
            return;}
    }

}