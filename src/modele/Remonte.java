package modele;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class Remonte extends Troncon {

    private int capacite;
    private int type; // 0 = télépherique | 1 = télésiege | 2 = tirefesse

    public Remonte(int capacite, int type, String nom, int id, Sommet depart, Sommet arriver) {
        super(nom, id, depart, arriver);
        this.capacite = capacite;
        this.type = type;
    }


    public int getCapacite() {
        return capacite;
    }

    public int getType() {
        return type;
    }

    @Override
    public String toString() {
        return "Remonte #" + getId() + " (" + getNom() + ") - type=" + type + ", capacite=" + capacite;
    }

}