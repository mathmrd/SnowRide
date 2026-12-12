package algo;

import modele.*;
import java.util.*;

/**
 * Les preferences de l'usager pour sa recherche :
 * couleur max acceptee, types de remontees refuses, et plus court ou plus rapide.
 * On s'en sert pour faire la liste des troncons interdits qu'on donne a Dijkstra.
 */
public class Criteres {
    /** La couleur la plus dure acceptee (0 noire ... 3 verte). Une piste passe si sa couleur est >= couleurMax. */
    public int couleurMax = 0;

    // remontees refusees : [0] telepherique, [1] telesiege, [2] tire-fesse
    public boolean[] remonteeRefusee = new boolean[3];

    // true = plus rapide (temps), false = plus court (distance)
    public boolean plusRapide = false;

    /**
     * @param p la piste
     * @return true si la piste est pas trop dure pour l'usager
     */
    public boolean pisteAcceptee(Piste p) {
        return p.getCouleur() >= couleurMax;
    }
    /**
     * @param r la remontee
     * @return true si l'usager veut bien prendre ce type de remontee
     */
    public boolean remonteeAcceptee(Remonte r) {
        return !remonteeRefusee[r.getType()];
    }

    /**
     * Fait la liste des troncons que l'usager veut pas prendre (pour Dijkstra).
     * @param troncons tous les troncons du domaine
     * @return les troncons interdits
     */
    public List<Troncon> interdits(List<Troncon> troncons) {
        List<Troncon> liste = new ArrayList<>();
        for (Troncon t : troncons) {
            if (t instanceof Piste && !pisteAcceptee((Piste) t)) {
                liste.add(t);
            }
            if (t instanceof Remonte && !remonteeAcceptee((Remonte) t)) {
                liste.add(t);
            }
        }
        return liste;
    }

    /**
     * Temps estime pour un troncon. Les vitesses c'est nous qui les avons choisies (voir le rapport).
     * @param t le troncon
     * @return le temps en secondes
     */
    public static int temps(Troncon t) {
        if (t instanceof Piste) {
            return ((Piste) t).getLongueur() / 5;   // on dit qu'un skieur fait 5 m/s
        }
        int type = ((Remonte) t).getType();
        if (type == 0) return 360;   // telepherique 6 min
        if (type == 1) return 480;   // telesiege 8 min
        return 300;                  // tire-fesse 5 min
    }

}
