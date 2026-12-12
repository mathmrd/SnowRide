package modele;

import java.util.ArrayList;

/**
 * Un sommet du graphe = un point du domaine (bas d'une piste, haut d'un telesiege, l'ESF...).
 * On l'identifie avec son numero id qui sert aussi d'indice dans nos tableaux.
 */
public class Sommet {
    public int id;
    public String nom;
    ArrayList<Troncon> l_troncon = new ArrayList<Troncon>();  //pas sur que ce soit utile


    /**
     * Cree un sommet.
     * @param id le numero du sommet (celui du fichier)
     * @param nom son nom, ex "Sommet_2"
     */
    public Sommet(int id, String nom){
        this.id = id;
        this.nom = nom;
    }

    @Override
    public String toString() {
        return "Sommet #" + id + " : " + nom;
    }
}
