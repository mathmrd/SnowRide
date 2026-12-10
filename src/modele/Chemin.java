package modele;

import java.util.*;

public class Chemin {

    private Sommet depart;
    private List<Troncon> troncons;

    public Chemin(Sommet depart, List<Troncon> troncons) {
        this.depart = depart;
        this.troncons = troncons;
    }

    public Sommet getDepart() {
        return depart;
    }

    public List<Troncon> getTroncons() {
        return troncons;
    }

    public int distanceSki() { //somme de toutes les pistes, j'ai mis pr remontée = 0
        int total = 0;
        for (Troncon t : troncons) {
            if (t instanceof Piste) {
                total = total + ((Piste) t).getLongueur();
            }
        }
        return total;
    }

    public int nbPistes() {
        int nb = 0;
        for (Troncon t : troncons) {
            if (t instanceof Piste) {
                nb = nb + 1;
            }
        }
        return nb;
    }

    public int nbRemontees() {
        return troncons.size() - nbPistes();
    }
}
