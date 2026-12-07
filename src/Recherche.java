import java.util.*;

/* algos de recherche, BFS moins d'étapes, dijkstra le plus court, DFS le plus long, parcours de
   glisse avec retour double dijsktra
 */
public class Recherche {

    private static final int INFINI = Integer.MAX_VALUE;

    private Domaine domaine;
    private List<Troncon> utilisables = new ArrayList<>();   // ouverts et utiles

    // pour le DFS (p   lus long chemin)
    private List<Troncon> meilleurChemin;
    private int meilleureDistance;

    public Recherche(Domaine domaine) {
        this.domaine = domaine;
        List<Troncon> inutiles = Accessibilite.inutilisables(domaine);
        for (Troncon t : domaine.getTroncons()) {
            if (t.is_ouvert() && !inutiles.contains(t)) {
                utilisables.add(t);
            }
        }
    }

    private int poids(Troncon t) {
        if (t instanceof Piste) {
            return ((Piste) t).getLongueur();
        }
        return 0;
    }




    public Chemin bfs(Sommet depart, Sommet arrivee) {
        int n = domaine.getSommets().size() + 1;
        boolean[] visite = new boolean[n];
        Troncon[] precedent = new Troncon[n];    // precedent[s] = le tronçon par lequel on arrive en s
        LinkedList<Integer> file = new LinkedList<>();

        visite[depart.id] = true;
        file.add(depart.id);

        while (!file.isEmpty()) {
            int courant = file.removeFirst();
            if (courant == arrivee.id) {
                break;
            }
            for (Troncon t : utilisables) {
                int suivant = t.getArriver().id;
                if (t.getDepart().id == courant && !visite[suivant]) {
                    visite[suivant] = true;
                    precedent[suivant] = t;
                    file.add(suivant);
                }
            }
        }
        return reconstruire(depart, arrivee, precedent);
    }





    public Chemin dijkstra(Sommet depart, Sommet arrivee, List<Troncon> interdits) {
        int n = domaine.getSommets().size() + 1;
        int[] dist = new int[n];
        boolean[] fixe = new boolean[n];
        Troncon[] precedent = new Troncon[n];
        for (int i = 0; i < n; i++) {
            dist[i] = INFINI;
        }
        dist[depart.id] = 0;

        while (true) {
            // on cherche le sommet pas encore fixé qui a la plus petite distance
            int courant = -1;
            for (int i = 1; i < n; i++) {
                if (!fixe[i] && dist[i] != INFINI && (courant == -1 || dist[i] < dist[courant])) {
                    courant = i;
                }
            }
            if (courant == -1 || courant == arrivee.id) {
                break;
            }
            fixe[courant] = true;

            // on met à jour les voisins
            for (Troncon t : utilisables) {
                if (t.getDepart().id != courant || interdits.contains(t)) {
                    continue;
                }
                int suivant = t.getArriver().id;
                int nouvelle = dist[courant] + poids(t);
                if (nouvelle < dist[suivant]) {
                    dist[suivant] = nouvelle;
                    precedent[suivant] = t;
                }
            }
        }
        return reconstruire(depart, arrivee, precedent);
    }





    public Chemin plusLong(Sommet depart, Sommet arrivee) {
        meilleurChemin = null;
        meilleureDistance = -1;

        boolean[] visite = new boolean[domaine.getSommets().size() + 1];
        visite[depart.id] = true;
        dfs(depart.id, arrivee.id, visite, new ArrayList<Troncon>(), 0);

        if (meilleurChemin == null) {
            return null;
        }
        return new Chemin(depart, meilleurChemin);
    }






    private void dfs(int courant, int arrivee, boolean[] visite, List<Troncon> chemin, int distance) {
        if (courant == arrivee) {
            if (distance > meilleureDistance) {
                meilleureDistance = distance;
                meilleurChemin = new ArrayList<>(chemin);    // on garde une copie
            }
            return;
        }
        for (Troncon t : utilisables) {
            int suivant = t.getArriver().id;
            if (t.getDepart().id == courant && !visite[suivant]) {
                visite[suivant] = true;
                chemin.add(t);
                dfs(suivant, arrivee, visite, chemin, distance + poids(t));
                chemin.remove(chemin.size() - 1);       // retour arrière
                visite[suivant] = false;
            }
        }
    }





    public Chemin[] boucle(Sommet haut, Sommet cible) {
        Chemin aller = dijkstra(haut, cible, new ArrayList<Troncon>());
        if (aller == null) {
            return null;
        }
        Chemin retour = dijkstra(cible, haut, aller.getTroncons());
        if (retour == null) {
            retour = dijkstra(cible, haut, new ArrayList<Troncon>());
        }
        if (retour == null) {
            return null;
        }
        return new Chemin[]{aller, retour};
    }


    private Chemin reconstruire(Sommet depart, Sommet arrivee, Troncon[] precedent) {
        if (depart.id != arrivee.id && precedent[arrivee.id] == null) {
            return null;
        }
        LinkedList<Troncon> liste = new LinkedList<>();
        int courant = arrivee.id;
        while (courant != depart.id) {
            Troncon t = precedent[courant];
            liste.addFirst(t);
            courant = t.getDepart().id;
        }
        return new Chemin(depart, liste);
    }
}
