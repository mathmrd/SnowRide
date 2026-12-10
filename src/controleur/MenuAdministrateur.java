package controleur;

import modele.*;
import algo.*;
import vue.*;
import java.io.File;
import java.io.IOException;
import java.util.*;


/**
 * Menu des gestionnaires du domaine skiable (accès protégé par mot de passe).
 * "Quitter" ramène au menu utilisateur.
 */
public class MenuAdministrateur {

    Domaine domaine;

    public MenuAdministrateur(Domaine domaine){
        this.domaine = domaine;
    }

    //affichage pour l'ouverture et fermeture des pistes

    public void gerer_piste() {
        List<Piste> pistes = domaine.getPistes();
        int nb = pistes.size();
        int sel = 0;
        String message = "";
        boolean continuer = true;

        while (continuer) {
            afficher_piste(pistes, sel, message);
            message = "";

            Clavier.Touche touche = Clavier.lire();

            if (touche == Clavier.Touche.HAUT && sel > 0) {
                sel = sel - 1;
            }
            if (touche == Clavier.Touche.BAS && sel < nb) {
                sel = sel + 1;
            }
            if (touche == Clavier.Touche.ENTREE) {
                if (sel == nb) {                       // ligne a changer pour vour le changement
                    continuer = false;
                } else {
                    Piste p = pistes.get(sel);
                    List<Troncon> avant = Accessibilite.inutilisables(domaine);   // avant le changement
                    p.change_ouvert();
                    List<Troncon> apres = Accessibilite.inutilisables(domaine);   // après le changement
                    message = message_changement("Piste", p, avant, apres);
                }
            }
            if (Clavier.caractere == '0' || touche == Clavier.Touche.FIN) {
                continuer = false;
            }
        }
    }

    private void afficher_piste(List<Piste> pistes, int sel, String message) {
        Console.effacer();

        String tab = "\t\t\t\t\t\t\t";

        for (int i = 0; i < 6; i++) {
            System.out.println();
        }

        System.out.println(tab + "=== OUVERTURE / FERMETURE DES PISTES ===");
        System.out.println();

        // on calcule UNE seule fois la liste des troncons ouverts mais inutilisables
        List<Troncon> inutilisables = Accessibilite.inutilisables(domaine);

        for (int i = 0; i < pistes.size(); i++) {
            Piste p = pistes.get(i);
            String curseur = (i == sel) ? ">" : " ";

            String etat;
            if (!p.is_ouvert()) {
                etat = Console.c(Console.ROUGE, "(fermee)");
            } else if (inutilisables.contains(p)) {
                etat = Console.c(Console.JAUNE, "(inutilisable)");
            } else {
                etat = Console.c(Console.VERT, "(ouverte)");
            }

            System.out.printf(tab + " %s %2d | %s %s%n", curseur, i + 1, p.getNom(), etat);
        }

        if (sel == pistes.size()) {
            System.out.println(tab + " > " + (pistes.size() + 1) + " | Quitter");
        } else {
            System.out.println(tab + "   " + (pistes.size() + 1) + " | Quitter");
        }

        System.out.println();
        System.out.println(tab + message);
    }
//###################################################################################
public void gerer_remonte() {
    List<Remonte> remontes = domaine.getRemontees();
    int nb = remontes.size();
    int sel = 0;
    String message = "";
    boolean continuer = true;

    while (continuer) {
        afficher_remontee(remontes, sel, message);
        message = "";

        Clavier.Touche touche = Clavier.lire();

        if (touche == Clavier.Touche.HAUT && sel > 0) {
            sel = sel - 1;
        }
        if (touche == Clavier.Touche.BAS && sel < nb) {
            sel = sel + 1;
        }
        if (touche == Clavier.Touche.ENTREE) {
            if (sel == nb) {                       // ligne "Quitter"
                continuer = false;
            } else {
                Remonte r = remontes.get(sel);
                List<Troncon> avant = Accessibilite.inutilisables(domaine);   // avant le changement
                r.change_ouvert();
                List<Troncon> apres = Accessibilite.inutilisables(domaine);   // après le changement
                message = message_changement("Remontee", r, avant, apres);
            }
        }
        if (Clavier.caractere == '0' || touche == Clavier.Touche.FIN) {
            continuer = false;
        }
    }
}


    private String message_changement(String type, Troncon t, List<Troncon> avant, List<Troncon> apres) {
        if (t.is_ouvert()) {

            // il est ouvert mais on ne peut pas l'utiliser pour l'instant
            if (apres.contains(t)) {
                return Console.info(type + " " + t.getNom() + " ouverte mais inutilisable (pas de chemin complet)");
            }

            // ceux qui été inutilisable avant et qui ne le sont plus
            String retablis = "";
            int nb = 0;
            for (Troncon autre : avant) {
                if (!apres.contains(autre)) {
                    retablis = retablis + " n°" + autre.getId();
                    nb = nb + 1;
                }
            }

            if (nb == 0) {
                return Console.succes(type + " " + t.getNom() + " ouverte");
            }
            return Console.succes(type + " " + t.getNom() + " ouverte - " + nb + " redevenu(s) utilisable(s) :" + retablis);
        }

        String consequences = "";
        int nb = 0;
        for (Troncon autre : apres) {
            if (!avant.contains(autre)) {
                consequences = consequences + " n°" + autre.getId();
                autre.setOuvert(false);
                nb = nb + 1;
            }
        }

        if (nb == 0) {
            return Console.succes(type + " " + t.getNom() + " fermee");
        }
        return Console.info(type + " " + t.getNom() + " fermee - " + nb + " inutilisable(s) :" + consequences);
    }

    private void afficher_remontee(List<Remonte> remontes, int sel, String message) {
        Console.effacer();

        String tab = "\t\t\t\t\t\t\t";

        for (int i = 0; i < 6; i++) {
            System.out.println();
        }

        System.out.println(tab + "=== OUVERTURE / FERMETURE DES REMONTEES ===");
        System.out.println();

        // on calcule UNE seule fois la liste des troncons ouverts mais inutilisables
        List<Troncon> inutilisables = Accessibilite.inutilisables(domaine);

        for (int i = 0; i < remontes.size(); i++) {
            Remonte r = remontes.get(i);
            String curseur = (i == sel) ? ">" : " ";

            String etat;
            if (!r.is_ouvert()) {
                etat = Console.c(Console.ROUGE, "(fermee)");
            } else if (inutilisables.contains(r)) {
                etat = Console.c(Console.JAUNE, "(inutilisable)");
            } else {
                etat = Console.c(Console.VERT, "(ouverte)");
            }

            System.out.printf(tab + " %s %2d | %s %s%n", curseur, i + 1, r.getNom(), etat);
        }

        if (sel == remontes.size()) {
            System.out.println(tab + " > " + (remontes.size() + 1) + " | Quitter");
        } else {
            System.out.println(tab + "   " + (remontes.size() + 1) + " | Quitter");
        }

        System.out.println();
        System.out.println(tab + message);
    }

    private static final String[][] OPTIONS = {
            {"1", "Ouverture / Fermeture piste"},
            {"2", "Ouverture / Fermeture remonté"},
            {"3", "Sauvegarde"},
            {"0", "Quitter (retour menu principal)"}
    };

    private static final String[] CADENAS = {
            "     .--------.     ",
            "    /  .----.  \\    ",
            "   /  /      \\  \\   ",
            "   |  |      |  |   ",
            "###|##|######|##|###",
            "#                  #",
            "#      .----.      #",
            "#      | () |      #",
            "#      '-..-'      #",
            "#        ||        #",
            "#        ''        #",
            "####################"};

    private int selection = 0;   // ligne surlignée

    public void lancer() {
        String message = Console.succes("Acces autorise");
        boolean continuer = true;
        while (continuer) {
            afficher(message.isEmpty() ? aide() : message);
            message = "";
            if (!Ecran.estUnTerminal()) Console.invite("Choix admin");   // IntelliJ : on tape puis Entree

            int choix = -1;              // l'option validée, -1 = aucune
            switch (Clavier.lire()) {
                case HAUT:
                    selection = (selection + OPTIONS.length - 1) % OPTIONS.length;
                    break;
                case BAS:
                    selection = (selection + 1) % OPTIONS.length;
                    break;
                case ENTREE:
                    choix = selection;
                    break;
                case FIN:
                    choix = OPTIONS.length - 1;          // Quitter
                    break;
                default:
                    // raccourci : la touche affichée devant l'option (1, 2, 3, 0)
                    for (int i = 0; i < OPTIONS.length; i++) {
                        if (OPTIONS[i][0].charAt(0) == Clavier.caractere) {
                            selection = i;
                            choix = i;
                        }
                    }
                    if (choix == -1) message = Console.erreur("Touche inconnue");
            }

            if (choix == OPTIONS.length - 1) {
                continuer = false;
            }
            else if(choix == 0){
                gerer_piste();
            }
            else if(choix == 1){
                gerer_remonte();
            }
            else if (choix == 2) {
                try {
                    domaine.sauvegarde();
                    message = Console.succes("Sauvegarde effectuee");
                } catch (IOException e) {
                    message = Console.erreur("Erreur de sauvegarde : " + e.getMessage());
                }
            }
        }
    }

    /** Rappel des touches, affiché quand il n'y a pas d'autre message. */
    private String aide() {
        return Console.c(Console.BLANC, Ecran.estUnTerminal()
                ? "Fleches haut / bas pour choisir, Entree pour valider"
                : "z = monter, s = descendre, Entree = valider (ou tapez 1, 2, 3, 0)");
    }

    private void afficher(String message) {
        Console.dimensions();
        int largCadre = 46;
        int hauteur = TitreBloc.HAUTEUR + 3 + CADENAS.length;
        Toile t = new Toile(Console.LARGEUR, hauteur);

        // le titre et le sous-titre
        String titre = "ADMIN";
        TitreBloc.dessiner(t, (Console.LARGEUR - TitreBloc.largeur(titre)) / 2, 0, titre, TitreBloc.JAUNE);
        String sousTitre = "!!  Zone reservee aux gestionnaires du domaine  !!";
        t.ecrire((Console.LARGEUR - sousTitre.length()) / 2, TitreBloc.HAUTEUR + 1, Console.ROUGE, sousTitre);

        // le cadenas à gauche et le menu à droite, côte à côte
        int largTotale = CADENAS[0].length() + 4 + largCadre;
        int x = (Console.LARGEUR - largTotale) / 2;
        int y = TitreBloc.HAUTEUR + 3;
        t.dessiner(x, y, Console.JAUNE, CADENAS);
        Console.cadre(t, x + CADENAS[0].length() + 4, y + 1, largCadre, Console.JAUNE,
                "MENU ADMINISTRATEUR", OPTIONS, selection);

        Console.ecran(t, message);
    }

}
