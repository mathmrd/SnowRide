package modele;

import java.util.*;

/**
 * Un chemin = le resultat d'une recherche.
 * On garde le sommet de depart et la liste des troncons dans l'ordre.
 */
public class Chemin {

    private Sommet depart;
    private List<Troncon> troncons;

    /**
     * @param depart le sommet d'ou on part
     * @param troncons les troncons a prendre dans l'ordre
     */
    public Chemin(Sommet depart, List<Troncon> troncons) {
        this.depart = depart;
        this.troncons = troncons;
    }

    /** @return le sommet de depart */
    public Sommet getDepart() {
        return depart;
    }

    /** @return la liste des troncons du chemin */
    public List<Troncon> getTroncons() {
        return troncons;
    }

    /**
     * Distance skiee : on additionne la longueur des pistes, les remontees comptent pour 0.
     * @return la distance en metres
     */
    public int distanceSki() { //somme de toutes les pistes, j'ai mis pr remontée = 0
        int total = 0;
        for (Troncon t : troncons) {
            if (t instanceof Piste) {
                total = total + ((Piste) t).getLongueur();
            }
        }
        return total;
    }

    /** @return le nombre de pistes dans le chemin */
    public int nbPistes() {
        int nb = 0;
        for (Troncon t : troncons) {
            if (t instanceof Piste) {
                nb = nb + 1;
            }
        }
        return nb;
    }

    /** @return le nombre de remontees (tout ce qui n'est pas une piste) */
    public int nbRemontees() {
        return troncons.size() - nbPistes();
    }
}
