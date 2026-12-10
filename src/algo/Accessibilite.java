package algo;

import modele.*;
import java.util.*;

/*
    ici permet de savoir quand on ferme une piste
    les repercutions que ca peut avoir dans le domaine
 */
public class Accessibilite {

    private static final int BASE = 1;     // le sommet 1 (ESF) est la base

    /**
     parcours en largeur (BFS) depuis la base(sommet 1)(ESF)
     aller = true (on suit les  fleches)
     aller = false (on suit les fleches a l envers)
     */
    private static boolean[] parcours(Domaine domaine, boolean aller) {
        boolean[] visite = new boolean[domaine.getSommets().size() + 1];
        LinkedList<Integer> file = new LinkedList<>();

        visite[BASE] = true;
        file.add(BASE);

        while (!file.isEmpty()) {
            int courant = file.removeFirst();

            for (Troncon t : domaine.getTroncons()) {
                if (!t.is_ouvert()) {
                    continue;                      // un troncon ferme on passe
                }

                int origine, cible;
                if (aller) {
                    origine = t.getDepart().id;
                    cible = t.getArriver().id;
                } else {
                    origine = t.getArriver().id;   // a l envers
                    cible = t.getDepart().id;
                }

                if (origine == courant && !visite[cible]) {
                    visite[cible] = true;
                    file.add(cible);
                }
            }
        }
        return visite;
    }


     //renvoie les troncons qui sont ouvert mais qui ne serve plus a rien

    public static List<Troncon> inutilisables(Domaine domaine) {
        boolean[] aller = parcours(domaine, true);
        boolean[] retour = parcours(domaine, false);

        List<Troncon> resultat = new ArrayList<>();
        for (Troncon t : domaine.getTroncons()) {
            if (t.is_ouvert()) {
                boolean departAtteignable = aller[t.getDepart().id];
                boolean arriveePeutRentrer = retour[t.getArriver().id];
                if (!departAtteignable || !arriveePeutRentrer) {
                    resultat.add(t);
                }
            }
        }
        return resultat;
    }
}
