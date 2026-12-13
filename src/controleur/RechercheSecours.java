package controleur;

import algo.Recherche;
import modele.Chemin;
import modele.Domaine;
import modele.Sommet;
import modele.Troncon;
import vue.*;
import java.util.*;

/**
 * Itineraire des secours en motoneige, d'un poste de secours jusqu'a l'accident.
 * La motoneige prend pas les remontees mais elle peut remonter les pistes.
 */
public class RechercheSecours {
    // les 2 sommets ou il y a un poste de secours
    private static final int POSTE_1 = 9;
    private static final int POSTE_2 = 14;
    // une motoneige roule a environ 30 km/h donc ~8 m/s
    private static final int VITESSE_MOTONEIGE = 8;

    private Domaine domaine;

    /** @param domaine le domaine ou se trouve l'accident */
    public RechercheSecours(Domaine domaine) {
        this.domaine = domaine;
    }

    /**
     * Demande le poste et le lieu de l'accident puis lance Dijkstra :
     * pas de remontees (toutes interdites) et pistes remontables a l'envers.
     */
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
        r.setPistesALEnvers(true);           // elle peut remonter les pistes

        // et elle prend aucune remontee donc on les interdit toutes
        List<Troncon> interdits = new ArrayList<Troncon>(domaine.getRemontees());

        // la motoneige va toujours a la meme vitesse et prend pas de remontee,
        // donc le plus court c'est aussi le plus rapide : un Dijkstra sur la distance suffit
        Chemin chemin = r.dijkstra(poste, accident, interdits);
        afficher(poste, accident, chemin);
    }

    /**
     * Gros titre SECOURS en rouge + un sous-titre (apres Console.effacer()).
     * @param sousTitre le texte sous le titre
     */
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

    /**
     * Demande de quel poste partent les secours.
     * @return le poste, ou null si on tape 0
     */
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

    /**
     * Affiche les sommets sur 2 colonnes et demande ou est l'accident.
     * @return le sommet de l'accident, ou null si on tape 0
     */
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
                // c'est pas un nombre, on redemande
            }
            erreur = Console.erreur("Numero invalide");
        }
    }

    /**
     * @param numero numero du sommet
     * @return la case de la liste, ex "[12] Sommet_12"
     */
    private String cellule(int numero) {
        String nom = domaine.getSommets().get(numero).nom;
        return Console.c(Console.GRAS + Console.JAUNE, String.format("[%2d] ", numero))
                + Console.c(Console.BLANC, String.format("%-26s", nom));
    }

    /**
     * Affiche le trajet des secours etape par etape, puis la distance et le temps.
     * @param poste le poste de depart
     * @param accident le lieu de l'accident
     * @param chemin le chemin trouve (null si y en a pas)
     */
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
            Sommet position = poste;     // ou sont les secours a cette etape
            int numero = 1;
            for (Troncon t : chemin.getTroncons()) {
                String sens;
                if (t.getDepart() == position) {
                    position = t.getArriver();
                    sens = "";                              // sens normal
                } else {
                    position = t.getDepart();
                    sens = "  (remontee en motoneige)";     // piste prise a l'envers
                }
                System.out.println("   " + numero + ". " + t.getNom() + " -> " + position.nom + sens);
                numero = numero + 1;
            }
            int distance = chemin.distanceSki();
            int secondes = distance / VITESSE_MOTONEIGE;   // temps = distance / vitesse
            System.out.println();
            System.out.println("   --> " + distance + " m, environ " + (secondes / 60) + " min " + (secondes % 60) + " s");
        }
        System.out.println();
        Console.lire("Appuyez sur Entree pour revenir");
    }
}
