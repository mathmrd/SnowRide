package modele;

import java.util.ArrayList;

public class Sommet {
    public int id;
    public String nom;
    ArrayList<Troncon> l_troncon = new ArrayList<Troncon>();  //pas sur que ce soit utile


    //constructeur
    public Sommet(int id, String nom){
        this.id = id;
        this.nom = nom;
    }

    @Override
    public String toString() {
        return "Sommet #" + id + " : " + nom;
    }
}
