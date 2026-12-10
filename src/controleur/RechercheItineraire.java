package controleur;

import modele.*;
import algo.*;
import vue.*;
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
            System.out.println("   5. Avec mes criteres (niveau, remontees, temps)");
            System.out.println("   0. Retour");
            System.out.println();
            System.out.println("   " + message);
            message = "";

            String choix = Console.lire("Votre choix").trim();
            if (choix.equals("0")) {
                continuer = false;
            } else if (choix.equals("1") || choix.equals("2") || choix.equals("3") || choix.equals("4")|| choix.equals("5")) {
                rechercher(Integer.parseInt(choix));
            }else {
                message = "Choix invalide";
            }
        }
    }

    /** Pose les questions à l'usager et remplit ses critères. */
    private Criteres demanderCriteres() {
        Criteres c = new Criteres();

        String niveau = Console.lire("Piste la plus dure acceptee (0 noire, 1 rouge, 2 bleue, 3 verte)").trim();
        if (niveau.equals("1") || niveau.equals("2") || niveau.equals("3")) {
            c.couleurMax = Integer.parseInt(niveau);
        }

        c.remonteeRefusee[0] = Console.lire("Eviter les telepheriques ? (o/n)").trim().equals("o");
        c.remonteeRefusee[1] = Console.lire("Eviter les telesieges ? (o/n)").trim().equals("o");
        c.remonteeRefusee[2] = Console.lire("Eviter les tire-fesses ? (o/n)").trim().equals("o");

        c.plusRapide = Console.lire("Le plus rapide (r) ou le plus court (c) ?").trim().equals("r");
        return c;
    }

    /** Demande le départ et l'arrivée, lance l'algorithme et affiche le résultat. */
    private void rechercher(int choix) {
        Sommet depart;
        Sommet passage = null;      // seulement pour la boucle
        Sommet arrivee;
        Criteres criteres = null;
        if (choix == 5) {
            criteres = demanderCriteres();
        }
        if (choix == 4) {
            depart = demanderSommet("Point de depart");
            if (depart == null) return;
            passage = demanderSommet("Point de passage (demi-tour)");
            if (passage == null) return;
            arrivee = demanderSommet("Arrivee (meme sommet que le depart = boucle fermee)");
        } else {
            depart = demanderSommet("Depart");
            if (depart == null) return;
            arrivee = demanderSommet("Arrivee");
        }
        if (arrivee == null) return;

        Console.effacer();
        System.out.println();
        if (choix != 4 && depart.id == arrivee.id) {      // pour la boucle, c'est permis
            System.out.println("   Le depart et l'arrivee sont identiques.");
            pause();
            return;
        }

        if (choix == 4 && (passage.id == depart.id || passage.id == arrivee.id)) {
            System.out.println("   Le point de passage doit etre different du depart et de l'arrivee.");
            pause();
            return;
        }

        Recherche recherche = new Recherche(domaine);   // tient compte des pistes/remontees fermees

        if (choix == 4) {
            Chemin[] boucle = recherche.boucle(depart, passage, arrivee);
            if (boucle == null) {
                System.out.println("   Aucune boucle possible (pistes ou remontees fermees ?)");
            } else {
                System.out.println("   === BOUCLE : " + depart.nom + " -> " + passage.nom + " -> " + arrivee.nom + " ===");
                System.out.println();
                System.out.println("   ALLER (" + depart.nom + " -> " + passage.nom + ") :");
                afficherChemin(boucle[0]);
                System.out.println();
                System.out.println("   RETOUR (" + passage.nom + " -> " + arrivee.nom + ") :");
                afficherChemin(boucle[1]);
                if (recherche.retourReprendAller(boucle[0], boucle[1])) {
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
            } else if (choix == 5) {
                recherche.setParTemps(criteres.plusRapide);
                chemin = recherche.dijkstra(depart, arrivee, criteres.interdits(domaine.getTroncons()));
                titre = criteres.plusRapide ? "LE PLUS RAPIDE" : "LE PLUS COURT";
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
        int total = 0;
        for (Troncon t : chemin.getTroncons()) {
            total += Criteres.temps(t);
        }
        System.out.println("   --> " + chemin.getTroncons().size() + " etape(s) : "
                + chemin.nbPistes() + " piste(s), " + chemin.nbRemontees() + " remontee(s), "
                + chemin.distanceSki() + " m de ski, environ " + (total / 60) + " min");

    }


    /**
     * Parcours decouverte : on choisit un depart et une arrivee, et on affiche
     * tous les parcours possibles, un par ligne (sommets traverses + distance).
     */
    public void lancerDecouverte() {
        Sommet depart = demanderSommet("Parcours decouverte : depart");
        if (depart == null) return;
        Sommet arrivee = demanderSommet("Parcours decouverte : arrivee");
        if (arrivee == null) return;

        Console.effacer();
        System.out.println();
        if (depart.id == arrivee.id) {
            System.out.println("   Le depart et l'arrivee sont identiques.");
            pause();
            return;
        }

        Recherche recherche = new Recherche(domaine);   // tient compte des pistes/remontees fermees
        List<Chemin> chemins = recherche.tousLesChemins(depart, arrivee);

        System.out.println("   === PARCOURS POSSIBLES : " + depart.nom + " -> " + arrivee.nom + " ===");
        System.out.println();
        if (chemins.isEmpty()) {
            System.out.println("   Aucun parcours (pistes ou remontees fermees ?)");
        } else {
            System.out.println("   " + chemins.size() + " parcours, du plus court au plus long (distance de ski) :");
            System.out.println();
            int numero = 1;
            for (Chemin c : chemins) {
                System.out.println("   " + numero + ". " + ligneSommets(c));
                System.out.println("      " + c.distanceSki() + " m de ski, "
                        + c.nbRemontees() + " remontee(s)");
                numero = numero + 1;
            }
        }
        pause();
    }

    /**
     * Les sommets traverses sur une ligne, avec la longueur de chaque piste sur la fleche :
     * A -200m-> B -remontee-> C ...
     * (il peut y avoir 2 pistes entre les memes sommets : la longueur permet de les distinguer)
     */
    private String ligneSommets(Chemin chemin) {
        String ligne = chemin.getDepart().nom;
        for (Troncon t : chemin.getTroncons()) {
            if (t instanceof Piste) {
                ligne = ligne + " -" + ((Piste) t).getLongueur() + "m-> " + t.getArriver().nom;
            } else {
                ligne = ligne + " -remontee-> " + t.getArriver().nom;
            }
        }
        return ligne;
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
