package modele;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * Une remontee mecanique (troncon qui monte).
 * type : 0 = telepherique, 1 = telesiege, 2 = tire-fesse.
 */
public class Remonte extends Troncon {

    private int capacite;
    private int type; // 0 = télépherique | 1 = télésiege | 2 = tirefesse

    /**
     * Cree une remontee.
     * @param capacite nombre de personnes par heure
     * @param type 0 telepherique, 1 telesiege, 2 tire-fesse
     * @param nom nom de la remontee
     * @param id numero du troncon
     * @param depart sommet du bas
     * @param arriver sommet du haut
     */
    public Remonte(int capacite, int type, String nom, int id, Sommet depart, Sommet arriver) {
        super(nom, id, depart, arriver);
        this.capacite = capacite;
        this.type = type;
    }


    /** @return la capacite de la remontee */
    public int getCapacite() {
        return capacite;
    }

    /** @return le type (0 telepherique, 1 telesiege, 2 tire-fesse) */
    public int getType() {
        return type;
    }

    @Override
    public String toString() {
        return "Remonte #" + getId() + " (" + getNom() + ") - type=" + type + ", capacite=" + capacite;
    }

}