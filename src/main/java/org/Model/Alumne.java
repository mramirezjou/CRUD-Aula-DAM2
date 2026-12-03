package org.Model;

import java.util.ArrayList;

public class Alumne {

    private int id;
    private String nom;
    private String cognom;

    // Direcció
    private String carrer;
    private int numero;
    private String cp;

    // Progenitors
    private ArrayList<String> progenitors;

    // Relació N-N amb mòduls professionals
    private ArrayList<ModulsProfessionals> moduls = new ArrayList<>();

    // Constructor per a altes (l'id el genera la BD)
    public Alumne(String nom, String cognom, String carrer,
                  int numero, String cp, ArrayList<String> progenitors) {
        this.nom = nom;
        this.cognom = cognom;
        this.carrer = carrer;
        this.numero = numero;
        this.cp = cp;
        this.progenitors = progenitors;
    }

    // Constructor per a lectures de la BD (amb id)
    public Alumne(int id, String nom, String cognom, String carrer, int numero, String cp, ArrayList<String> progenitors) {
        this(nom, cognom, carrer, numero, cp, progenitors);
        this.id = id;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getCognom() { return cognom; }
    public void setCognom(String cognom) { this.cognom = cognom; }

    public String getCarrer() { return carrer; }
    public void setCarrer(String carrer) { this.carrer = carrer; }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public String getCp() { return cp; }
    public void setCp(String cp) { this.cp = cp; }

    public ArrayList<String> getProgenitors() { return progenitors; }
    public void setProgenitors(ArrayList<String> progenitors) { this.progenitors = progenitors; }

    public ArrayList<ModulsProfessionals> getModuls() { return moduls; }
    public void setModuls(ArrayList<ModulsProfessionals> moduls) { this.moduls = moduls; }

    @Override
    public String toString() {
        return "Alumne{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", cognom='" + cognom + '\'' +
                ", carrer='" + carrer + '\'' +
                ", numero=" + numero +
                ", cp='" + cp + '\'' +
                ", progenitors=" + progenitors +
                ", moduls=" + moduls +
                '}';
    }
}