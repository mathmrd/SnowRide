package algo;

import modele.*;
import java.util.*;

/* algos de recherche, BFS moins d'étapes, dijkstra le plus court, DFS le plus long, parcours de
   glisse avec retour double dijsktra
 */
public class Recherche {

    private static final int INFINI = Integer.MAX_VALUE;

    private Domaine domaine;
    private List<Troncon> utilisables = new ArrayList<>();   // ouverts et utiles
    private boolean parTemps = false;   // false = distance, true = t   emps
    private boolean pistesALEnvers = false;   // true = les secours peuvent remonter les pistes

    public void setPistesALEnvers(boolean pistesALEnvers) {
        this.pistesALEnvers = pistesALEnvers;
    }
    public void setParTemps(boolean parTemps) {
        this.parTemps = parTemps;
    }


    // pour le DFS (p   lus long chemin)
    private List<Troncon> meilleurChemin;
    private int meilleureDistance;
    private List<List<Troncon>> cheminsTrouves;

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
        if (parTemps) {
            return Criteres.temps(t);
        }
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
                if (interdits.contains(t)) {
                    continue;
                }
                int suivant;
                if (t.getDepart().id == courant) {
                    suivant = t.getArriver().id;          // sens normal
                } else if (pistesALEnvers && t instanceof Piste && t.getArriver().id == courant) {
                    suivant = t.getDepart().id;           // on remonte la piste
                } else {
                    continue;                             // ce tronçon ne part pas d'ici
                }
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

    /**
     * Double Dijkstra : 1er Dijkstra de depart jusqu'au point de passage (l'aller),
     * 2e Dijkstra du point de passage jusqu'a l'arrivee (le retour), sans reprendre
     * les troncons de l'aller. S'il n'y a pas d'autre chemin, on autorise a les reprendre.
     * Si arrivee = depart, c'est une vraie boucle ; sinon l'arrivee est ailleurs.
     *
     * @return {aller, retour}, ou null s'il n'y a pas d'aller ou pas de retour
     */
    public Chemin[] boucle(Sommet depart, Sommet passage, Sommet arrivee) {
        Chemin aller = dijkstra(depart, passage, new ArrayList<Troncon>());
        if (aller == null) {
            return null;
        }
        Chemin retour = dijkstra(passage, arrivee, aller.getTroncons());
        if (retour == null) {
            retour = dijkstra(passage, arrivee, new ArrayList<Troncon>());
        }
        if (retour == null) {
            return null;
        }
        return new Chemin[]{aller, retour};
    }


    /** true si le retour utilise au moins un troncon de l'aller. */
    public boolean retourReprendAller(Chemin aller, Chemin retour) {
        for (Troncon t : retour.getTroncons()) {
            if (aller.getTroncons().contains(t)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Tous les chemins possibles de depart a arrivee, sans repasser deux fois par le meme
     * sommet (meme DFS que plusLong, mais on garde tous les chemins).
     * La liste est triee du plus court au plus long (distance de ski).
     */
    public List<Chemin> tousLesChemins(Sommet depart, Sommet arrivee) {
        cheminsTrouves = new ArrayList<>();
        boolean[] visite = new boolean[domaine.getSommets().size() + 1];
        visite[depart.id] = true;
        dfsTous(depart.id, arrivee.id, visite, new ArrayList<Troncon>());

        List<Chemin> resultat = new ArrayList<>();
        for (List<Troncon> troncons : cheminsTrouves) {
            resultat.add(new Chemin(depart, troncons));
        }
        // tri : on compare les distances de ski deux a deux
        resultat.sort((c1, c2) -> c1.distanceSki() - c2.distanceSki());
        return resultat;
    }

    private void dfsTous(int courant, int arrivee, boolean[] visite, List<Troncon> chemin) {
        if (courant == arrivee) {
            cheminsTrouves.add(new ArrayList<>(chemin));    // on garde une copie
            return;
        }
        for (Troncon t : utilisables) {
            int suivant = t.getArriver().id;
            if (t.getDepart().id == courant && !visite[suivant]) {
                visite[suivant] = true;
                chemin.add(t);
                dfsTous(suivant, arrivee, visite, chemin);
                chemin.remove(chemin.size() - 1);       // retour arriere
                visite[suivant] = false;
            }
        }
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
            // on revient à l'autre bout du tronçon (marche aussi pour une piste prise à l'envers)
            if (t.getArriver().id == courant) {
                courant = t.getDepart().id;
            } else {
                courant = t.getArriver().id;
            }
        }
        return new Chemin(depart, liste);
    }
}
