package modele;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * Une piste de ski, c'est un troncon qu'on descend.
 * Elle a une longueur en metres et une couleur (0 noire, 1 rouge, 2 bleue, 3 verte).
 */
public class Piste extends Troncon{

    private int  longueur;
    private int couleur; //0 = NOIR | 1 = ROUGE | 2 = BLEU | 3 = VERT

    /**
     * Cree une piste.
     * @param longueur longueur en metres
     * @param couleur 0 = noire, 1 = rouge, 2 = bleue, 3 = verte
     * @param nom nom de la piste
     * @param id numero du troncon
     * @param depart sommet en haut de la piste
     * @param arriver sommet en bas de la piste
     */
    public Piste(int longueur, int couleur, String nom, int id, Sommet depart, Sommet arriver ){
        super(nom, id, depart, arriver);
        this.longueur = longueur;
        this.couleur = couleur;

    }
    /** @return la longueur en metres */
    public int getLongueur() {
        return longueur;
    }

    /** @return la couleur (0 noire ... 3 verte) */
    public int getCouleur() {
        return couleur;
    }

    @Override
    public String toString() {
        return "Piste #" + getId() + " (" + getNom() + ") - couleur=" + couleur + ", longueur=" + longueur + "m";
    }


}
