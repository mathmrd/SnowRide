package algo;

import modele.*;
import java.util.*;

/**
 * Tous nos algos de recherche de chemin sur le domaine :
 * BFS (moins d'etapes), Dijkstra (plus court ou plus rapide), DFS (plus long, tous les chemins)
 * et la boucle (2 Dijkstra).
 * Seuls les troncons ouverts et utiles sont pris en compte (liste utilisables).
 */
public class Recherche {

    private static final int INFINI = Integer.MAX_VALUE;

    private Domaine domaine;
    private List<Troncon> utilisables = new ArrayList<>();   // troncons ouverts et qui servent a quelque chose
    private boolean parTemps = false;   // false = distance, true = temps
    private boolean pistesALEnvers = false;   // true = on peut remonter les pistes (secours)

    /**
     * Pour les secours : autorise a remonter les pistes (en motoneige).
     * @param pistesALEnvers true pour autoriser
     */
    public void setPistesALEnvers(boolean pistesALEnvers) {
        this.pistesALEnvers = pistesALEnvers;
    }
    /**
     * Choisit le poids de Dijkstra.
     * @param parTemps true = on minimise le temps, false = la distance
     */
    public void setParTemps(boolean parTemps) {
        this.parTemps = parTemps;
    }


    // pour les DFS (plus long chemin et tous les chemins)
    private List<Troncon> meilleurChemin;
    private int meilleureDistance;
    private List<List<Troncon>> cheminsTrouves;

    /**
     * Prepare la recherche : on garde que les troncons ouverts et pas inutilisables.
     * Comme on refait un new Recherche a chaque fois, les fermetures sont prises en compte direct.
     * @param domaine le domaine ou on cherche
     */
    public Recherche(Domaine domaine) {
        this.domaine = domaine;
        List<Troncon> inutiles = Accessibilite.inutilisables(domaine);
        for (Troncon t : domaine.getTroncons()) {
            if (t.is_ouvert() && !inutiles.contains(t)) {
                utilisables.add(t);

            }
        }
    }

    /**
     * Poids d'un troncon pour Dijkstra : le temps si parTemps, sinon la longueur (0 pour une remontee).
     * Dijkstra marche que sur un seul critere : pour avoir le plus rapide au lieu du plus court
     * on change juste le poids, l'algo reste le meme.
     * @param t le troncon
     * @return son poids
     */
    private int poids(Troncon t) {
        if (parTemps) {
            return Criteres.temps(t);
        }
        if (t instanceof Piste) {
            return ((Piste) t).getLongueur();
        }
        return 0;
    }

    

    /**
     * Parcours en largeur : trouve le chemin avec le moins de troncons.
     * @param depart sommet de depart
     * @param arrivee sommet d'arrivee
     * @return le chemin, ou null si on peut pas y aller
     */
    public Chemin bfs(Sommet depart, Sommet arrivee) {
        int n = domaine.getSommets().size() + 1;
        boolean[] visite = new boolean[n];
        Troncon[] precedent = new Troncon[n];    // precedent[s] = troncon par lequel on arrive en s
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





    /**
     * Dijkstra : chemin le plus court (ou le plus rapide si parTemps).
     * A chaque tour on fixe le sommet non fixe avec la plus petite distance et on met a jour ses voisins.
     * Complexite ici O(n*(n+m)) car on parcourt tous les troncons a chaque tour.
     * @param depart sommet de depart
     * @param arrivee sommet d'arrivee
     * @param interdits troncons qu'on a pas le droit de prendre (criteres, retour de boucle...)
     * @return le chemin, ou null si y en a pas
     */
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
            // on prend le sommet pas encore fixe le plus proche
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

            for (Troncon t : utilisables) {
                if (interdits.contains(t)) {
                    continue;
                }
                int suivant;
                if (t.getDepart().id == courant) {
                    suivant = t.getArriver().id;          // dans le sens de la fleche
                } else if (pistesALEnvers && t instanceof Piste && t.getArriver().id == courant) {
                    suivant = t.getDepart().id;           // piste remontee (secours)
                } else {
                    continue;                             // ce troncon part pas d'ici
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





    /**
     * Le chemin le plus long sans repasser par le meme sommet (on teste tout avec un DFS).
     * @param depart sommet de depart
     * @param arrivee sommet d'arrivee
     * @return le plus long chemin, ou null si aucun
     */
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






    /**
     * DFS recursif avec retour arriere, garde le meilleur chemin dans meilleurChemin.
     * @param courant sommet ou on est
     * @param arrivee sommet a atteindre
     * @param visite sommets deja dans le chemin
     * @param chemin troncons pris jusque la
     * @param distance distance faite jusque la
     */
    private void dfs(int courant, int arrivee, boolean[] visite, List<Troncon> chemin, int distance) {
        if (courant == arrivee) {
            if (distance > meilleureDistance) {
                meilleureDistance = distance;
                meilleurChemin = new ArrayList<>(chemin);    // on copie sinon la liste change apres
            }
            return;
        }
        for (Troncon t : utilisables) {
            int suivant = t.getArriver().id;
            if (t.getDepart().id == courant && !visite[suivant]) {
                visite[suivant] = true;
                chemin.add(t);
                dfs(suivant, arrivee, visite, chemin, distance + poids(t));
                chemin.remove(chemin.size() - 1);       // on revient en arriere
                visite[suivant] = false;
            }
        }
    }

    /**
     * Double Dijkstra : 1er Dijkstra de depart jusqu'au point de passage (l'aller),
     * 2e Dijkstra du point de passage jusqu'a l'arrivee (le retour), sans reprendre
     * les troncons de l'aller. S'il n'y a pas d'autre chemin, on autorise a les reprendre.
     * Si arrivee = depart c'est une vraie boucle.
     * @param depart sommet de depart
     * @param passage le point ou on veut passer
     * @param arrivee sommet d'arrivee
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


    /**
     * @param aller le chemin aller
     * @param retour le chemin retour
     * @return true si le retour reprend au moins un troncon de l'aller
     */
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
     * La liste est triee du plus court au plus long.
     * @param depart sommet de depart
     * @param arrivee sommet d'arrivee
     * @return tous les chemins tries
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
        // tri par distance de ski
        resultat.sort((c1, c2) -> c1.distanceSki() - c2.distanceSki());
        return resultat;
    }

    /**
     * Meme DFS que dfs() mais on garde tous les chemins trouves.
     * @param courant sommet ou on est
     * @param arrivee sommet a atteindre
     * @param visite sommets deja dans le chemin
     * @param chemin troncons pris jusque la
     */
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
                chemin.remove(chemin.size() - 1);       // on revient en arriere
                visite[suivant] = false;
            }
        }
    }


    /**
     * Refait le chemin a l'envers grace au tableau precedent, de l'arrivee jusqu'au depart.
     * @param depart sommet de depart
     * @param arrivee sommet d'arrivee
     * @param precedent precedent[s] = troncon par lequel on est arrive en s
     * @return le chemin, ou null si l'arrivee a jamais ete atteinte
     */
    private Chemin reconstruire(Sommet depart, Sommet arrivee, Troncon[] precedent) {
        if (depart.id != arrivee.id && precedent[arrivee.id] == null) {
            return null;
        }
        LinkedList<Troncon> liste = new LinkedList<>();
        int courant = arrivee.id;
        while (courant != depart.id) {
            Troncon t = precedent[courant];
            liste.addFirst(t);
            // on passe a l'autre bout du troncon (ca marche aussi si la piste a ete remontee)
            if (t.getArriver().id == courant) {
                courant = t.getDepart().id;
            } else {
                courant = t.getArriver().id;
            }
        }
        return new Chemin(depart, liste);
    }
}
