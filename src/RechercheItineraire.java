import java.util.*;

//partie juste pour l'affichage et appel des différents algos pour l'interface utilisateur

public class RechercheItineraire {

    private Domaine domaine;

    public RechercheItineraire(Domaine domaine) {
        this.domaine = domaine;
    }

    public void lancer() {
        String message = "";
        boolean continuer = true;
        while (continuer) {
            Console.effacer();
            System.out.println();
            System.out.println("   === RECHERCHE D'ITINERAIRE ===");
            System.out.println();
            System.out.println("   1. Le plus court (distance de ski)      - Dijkstra");
            System.out.println("   2. Le moins d'etapes                    - BFS");
            System.out.println("   3. Le plus long (distance de ski)       - DFS");
            System.out.println("   4. Boucle de glisse (aller et retour)   - double Dijkstra");
            System.out.println("   0. Retour");
            System.out.println();
            System.out.println("   " + message);
            message = "";

            String choix = Console.lire("Votre choix").trim();
            if (choix.equals("0")) {
                continuer = false;
            } else if (choix.equals("1") || choix.equals("2") || choix.equals("3") || choix.equals("4")) {
                rechercher(Integer.parseInt(choix));
            } else {
                message = "Choix invalide";
            }
        }
    }

    /** Demande le départ et l'arrivée, lance l'algorithme et affiche le résultat. */
    private void rechercher(int choix) {
        Sommet depart;
        Sommet arrivee;
        if (choix == 4) {
            depart = demanderSommet("Point de depart ET de retour (en haut)");
            if (depart == null) return;
            arrivee = demanderSommet("Point a atteindre (fin de l'aller)");
        } else {
            depart = demanderSommet("Depart");
            if (depart == null) return;
            arrivee = demanderSommet("Arrivee");
        }
        if (arrivee == null) return;

        Console.effacer();
        System.out.println();
        if (depart.id == arrivee.id) {
            System.out.println("   Le depart et l'arrivee sont identiques.");
            pause();
            return;
        }

        Recherche recherche = new Recherche(domaine);   // tient compte des pistes/remontees fermees

        if (choix == 4) {
            Chemin[] boucle = recherche.boucle(depart, arrivee);
            if (boucle == null) {
                System.out.println("   Aucune boucle possible (pistes ou remontees fermees ?)");
            } else {
                System.out.println("   === BOUCLE : " + depart.nom + " -> " + arrivee.nom + " -> " + depart.nom + " ===");
                System.out.println();
                System.out.println("   ALLER :");
                afficherChemin(boucle[0]);
                System.out.println();
                System.out.println("   RETOUR :");
                afficherChemin(boucle[1]);
                if (retourReprendAller(boucle[0], boucle[1])) {
                    System.out.println("   (aucun autre retour possible : certains troncons sont repris)");
                }
                System.out.println();
                System.out.println("   Total de la boucle : " + (boucle[0].distanceSki() + boucle[1].distanceSki()) + " m de ski");
            }
        } else {
            Chemin chemin;
            String titre;
            if (choix == 1) {
                chemin = recherche.dijkstra(depart, arrivee, new ArrayList<Troncon>());
                titre = "LE PLUS COURT";
            } else if (choix == 2) {
                chemin = recherche.bfs(depart, arrivee);
                titre = "LE MOINS D'ETAPES";
            } else {
                chemin = recherche.plusLong(depart, arrivee);
                titre = "LE PLUS LONG";
            }
            System.out.println("   === " + titre + " : " + depart.nom + " -> " + arrivee.nom + " ===");
            System.out.println();
            if (chemin == null) {
                System.out.println("   Aucun itineraire (pistes ou remontees fermees ?)");
            } else {
                afficherChemin(chemin);
            }
        }
        pause();
    }

    /** Affiche les étapes une par une, puis le résumé. */
    private void afficherChemin(Chemin chemin) {
        int numero = 1;
        for (Troncon t : chemin.getTroncons()) {
            String type;
            String detail;
            if (t instanceof Piste) {
                type = "Piste    ";
                detail = " (" + ((Piste) t).getLongueur() + " m)";
            } else {
                type = "Remontee ";
                detail = "";
            }
            System.out.println("   " + numero + ". " + type + t.getNom() + " : "
                    + t.getDepart().nom + " -> " + t.getArriver().nom + detail);
            numero = numero + 1;
        }
        System.out.println("   --> " + chemin.getTroncons().size() + " etape(s) : "
                + chemin.nbPistes() + " piste(s), " + chemin.nbRemontees() + " remontee(s), "
                + chemin.distanceSki() + " m de ski");
    }

    /** true si le retour utilise au moins un tronçon de l'aller. */
    private boolean retourReprendAller(Chemin aller, Chemin retour) {
        for (Troncon t : retour.getTroncons()) {
            if (aller.getTroncons().contains(t)) {
                return true;
            }
        }
        return false;
    }

    /** Affiche la liste des sommets et renvoie celui choisi (null si on annule avec 0). */
    private Sommet demanderSommet(String question) {
        String erreur = "";
        while (true) {
            Console.effacer();
            System.out.println();
            System.out.println("   === " + question + " ===");
            System.out.println();
            for (int i = 1; i <= domaine.getSommets().size(); i++) {
                System.out.println("   " + i + ". " + domaine.getSommets().get(i).nom);
            }
            System.out.println("   0. Annuler");
            System.out.println();
            System.out.println("   " + erreur);

            String saisie = Console.lire("Numero du sommet").trim();
            try {
                int numero = Integer.parseInt(saisie);
                if (numero == 0) {
                    return null;
                }
                Sommet s = domaine.getSommets().get(numero);
                if (s != null) {
                    return s;
                }
            } catch (NumberFormatException e) {
                // on retombe sur le message d'erreur
            }
            erreur = "Numero invalide";
        }
    }

    private void pause() {
        System.out.println();
        Console.lire("Appuyez sur Entree pour revenir");
    }
}
