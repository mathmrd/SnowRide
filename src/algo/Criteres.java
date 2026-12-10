package algo;

import modele.*;
import java.util.*;

public class Criteres {
    public int couleurMax = 0;

    // types de remontées refusés : [0] téléphérique, [1] télésiège, [2] tire-fesse
    public boolean[] remonteeRefusee = new boolean[3];

    // true = on cherche le plus rapide (temps), false = le plus court (distance)
    public boolean plusRapide = false;

    /** true si la piste n'est pas trop dure pour l'usager. */
    public boolean pisteAcceptee(Piste p) {
        return p.getCouleur() >= couleurMax;
    }
    /** true si l'usager accepte ce type de remontée. */
    public boolean remonteeAcceptee(Remonte r) {
        return !remonteeRefusee[r.getType()];
    }

    /** Renvoie les tronçons que l'usager ne veut pas emprunter. */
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

    /** Temps estimé pour emprunter un tronçon, en secondes. */
    public static int temps(Troncon t) {
        if (t instanceof Piste) {
            return ((Piste) t).getLongueur() / 5;   // on skie à 5 m/s (300 m/min)
        }
        int type = ((Remonte) t).getType();
        if (type == 0) return 360;   // téléphérique : 6 min
        if (type == 1) return 480;   // télésiège : 8 min
        return 300;                  // tire-fesse : 5 min
    }

}
