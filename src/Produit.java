package src ;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;

public class Produit implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String nom;
    private HashMap<String, Boolean> competencesRequises;

    public Produit(int id) {
        this.id = id;
        this.nom = "";
        this.competencesRequises = new HashMap<>();
    }

    public Produit() {
        this.id = 0; // Valeur par défaut
        this.nom = "";
        this.competencesRequises = new HashMap<>();
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public HashMap<String, Boolean> getCompetencesRequises() {
        return competencesRequises;
    }

    public void setCompetencesRequises(HashMap<String, Boolean> competences) {
        this.competencesRequises = competences;
    }

    public void setCompetencesRequises(List<String> competences) {
        this.competencesRequises = new HashMap<>();
        for (String competence : competences) {
            this.competencesRequises.put(competence, false); // Toutes les compétences sont non terminées par défaut
        }
    }

    public boolean isCompetenceTerminee(String competence) {
        return competencesRequises.getOrDefault(competence, false);
    }

    public void ajouterCompetence(String competence) {
        competencesRequises.put(competence, false);
    }

    public void terminerCompetence(String competence) {
        competencesRequises.put(competence, true);
    }

    public boolean estTermine() {
        return !competencesRequises.containsValue(false);
    }
}
