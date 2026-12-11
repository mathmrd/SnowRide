package controleur;

import algo.Recherche;
import modele.Chemin;
import modele.Domaine;
import modele.Sommet;
import modele.Troncon;
import vue.*;
import java.util.*;

/**
 * Itinéraire des secours en motoneige : depuis un poste de secours jusqu'au lieu d'un accident.
 * La motoneige ne prend pas les remontées mais peut remonter les pistes.
 * Même présentation que la recherche d'itinéraire des skieurs (gros titre, liste sur deux colonnes).
 */
public class RechercheSecours {
    // numéros des sommets où se trouvent les postes de secours
    private static final int POSTE_1 = 9;
    private static final int POSTE_2 = 14;
    // vitesse moyenne d'une motoneige sur piste : environ 30 km/h, soit 8 m/s
    private static final int VITESSE_MOTONEIGE = 8;

    private Domaine domaine;

    public RechercheSecours(Domaine domaine) {
        this.domaine = domaine;
    }

    public void lancer() {
        Sommet poste = demanderPoste();
        if (poste == null) {
            return;
        }
        Sommet accident = demanderAccident();
        if (accident == null) {
            return;
        }

        Recherche r = new Recherche(domaine);
        r.setPistesALEnvers(true);           // la motoneige peut remonter les pistes

        // la motoneige ne prend aucune remontée : elles sont toutes interdites
        List<Troncon> interdits = new ArrayList<Troncon>(domaine.getRemontees());

        Chemin chemin = r.dijkstra(poste, accident, interdits);
        afficher(poste, accident, chemin);
    }

    /** Gros titre SECOURS en rouge + sous-titre (à afficher après Console.effacer()). */
    private void entete(String sousTitre) {
        Console.dimensions();
        Toile t = new Toile(Console.LARGEUR, TitreBloc.HAUTEUR + 2);
        String titre = "SECOURS";
        TitreBloc.dessiner(t, (Console.LARGEUR - TitreBloc.largeur(titre)) / 2, 0, titre, TitreBloc.ROUGE);
        String texte = "!!  " + sousTitre + "  !!";
        t.ecrire((Console.LARGEUR - texte.length()) / 2, TitreBloc.HAUTEUR + 1, Console.ROUGE, texte);
        t.afficher();
        System.out.println();
    }

    /** Demande de quel poste partent les secours (null si on annule avec 0). */
    private Sommet demanderPoste() {
        String erreur = "";
        while (true) {
            Console.effacer();
            entete("De quel poste partent les secours ?");
            String marge = " ".repeat(Math.max(0, (Console.LARGEUR - 64) / 2));
            System.out.println(marge + cellule(POSTE_1));
            System.out.println(marge + cellule(POSTE_2));
            System.out.println(marge + Console.c(Console.GRAS + Console.ROUGE, "[ 0] ") + Console.c(Console.BLANC, "Annuler"));
            System.out.println();
            System.out.println(marge + erreur);

            String saisie = Console.lire("Numero du poste").trim();
            if (saisie.equals("0")) {
                return null;
            }
            if (saisie.equals("" + POSTE_1) || saisie.equals("" + POSTE_2)) {
                return domaine.getSommets().get(Integer.parseInt(saisie));
            }
            erreur = Console.erreur("Tapez " + POSTE_1 + " ou " + POSTE_2);
        }
    }

    /** Affiche les sommets sur deux colonnes et renvoie celui de l'accident (null si on annule avec 0). */
    private Sommet demanderAccident() {
        String erreur = "";
        while (true) {
            Console.effacer();
            entete("Ou a lieu l'accident ?");

            int n = domaine.getSommets().size();
            int moitie = (n + 1) / 2;
            String marge = " ".repeat(Math.max(0, (Console.LARGEUR - 64) / 2));
            for (int i = 1; i <= moitie; i++) {
                String ligne = marge + cellule(i);
                if (i + moitie <= n) {
                    ligne = ligne + cellule(i + moitie);
                }
                System.out.println(ligne);
            }
            System.out.println(marge + Console.c(Console.GRAS + Console.ROUGE, "[ 0] ") + Console.c(Console.BLANC, "Annuler"));
            System.out.println();
            System.out.println(marge + erreur);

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
                // l'usager n'a pas tapé un nombre : on retombe sur le message d'erreur
            }
            erreur = Console.erreur("Numero invalide");
        }
    }

    /** Une case de la liste : "[12] Sommet_12". */
    private String cellule(int numero) {
        String nom = domaine.getSommets().get(numero).nom;
        return Console.c(Console.GRAS + Console.JAUNE, String.format("[%2d] ", numero))
                + Console.c(Console.BLANC, String.format("%-26s", nom));
    }

    /** Affiche le trajet des secours, étape par étape, puis la distance et le temps. */
    private void afficher(Sommet poste, Sommet accident, Chemin chemin) {
        Console.effacer();
        entete("Itineraire des secours");
        System.out.println("   === " + poste.nom + " -> " + accident.nom + " ===");
        System.out.println();

        if (chemin == null) {
            System.out.println("   " + Console.erreur("Aucun chemin possible depuis ce poste !"));
        } else if (chemin.getTroncons().isEmpty()) {
            System.out.println("   L'accident est au poste de secours.");
        } else {
            Sommet position = poste;     // où sont les secours en ce moment
            int numero = 1;
            for (Troncon t : chemin.getTroncons()) {
                String sens;
                if (t.getDepart() == position) {
                    position = t.getArriver();
                    sens = "";                              // on descend la piste
                } else {
                    position = t.getDepart();
                    sens = "  (remontee en motoneige)";     // on la prend à l'envers
                }
                System.out.println("   " + numero + ". " + t.getNom() + " -> " + position.nom + sens);
                numero = numero + 1;
            }
            int distance = chemin.distanceSki();
            int secondes = distance / VITESSE_MOTONEIGE;
            System.out.println();
            System.out.println("   --> " + distance + " m, environ " + (secondes / 60) + " min " + (secondes % 60) + " s");
        }
        System.out.println();
        Console.lire("Appuyez sur Entree pour revenir");
    }
}
