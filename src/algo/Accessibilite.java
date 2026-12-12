package algo;

import modele.*;
import java.util.*;

/**
 * Sert a voir ce que ca change quand on ferme une piste ou une remontee :
 * quels troncons deviennent inutiles pour le reste du domaine.
 */
public class Accessibilite {

    private static final int BASE = 1;     // le sommet 1 (l'ESF), c'est la base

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
                    continue;                      // ferme, on le saute
                }

                int origine, cible;
                if (aller) {
                    origine = t.getDepart().id;
                    cible = t.getArriver().id;
                } else {
                    origine = t.getArriver().id;   // on prend la fleche a l'envers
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



    /**
     * Cherche les troncons ouverts qui servent plus a rien a cause des fermetures :
     * soit on peut plus y aller depuis la base, soit apres on peut plus revenir a la base.
     * On fait 2 BFS : un dans le sens des fleches et un a l'envers.
     * @param domaine le domaine
     * @return la liste des troncons inutilisables
     */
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
