package controleur;

import modele.*;
import algo.*;
import vue.*;
import java.io.File;
import java.io.IOException;
import java.util.*;


/**
 * Menu des gestionnaires du domaine (il faut le mot de passe).
 * Ils peuvent voir les infos, ouvrir/fermer des pistes et remontees, et sauvegarder.
 */
public class MenuAdministrateur {

    Domaine domaine;

    /** @param domaine le domaine que l'admin gere */
    public MenuAdministrateur(Domaine domaine){
        this.domaine = domaine;
    }

    /**
     * @param couleur numero de la couleur (0 a 3)
     * @return la couleur en mot, ex "rouge"
     */
    private String nom_couleur(int couleur) {
        if (couleur == 0) return "Noire";
        if (couleur == 1) return "Rouge";
        if (couleur == 2) return "Bleue";
        return "Verte";
    }

    /**
     * @param type numero du type (0 a 2)
     * @return le type en mot, ex "telesiege"
     */
    private String nom_type(int type) {
        if (type == 0) return "Telepherique";
        if (type == 1) return "Telesiege";
        return "Tire-fesse";
    }

    /** Affiche les infos du domaine, une page pour les sommets, une pour les pistes, une pour les remontees. */
    private void afficher_infos() {
        String tab = "\t\t\t\t\t\t";

        // page 1 : station + sommets
        Console.effacer();
        for (int i = 0; i < 6; i++) {
            System.out.println();
        }
        System.out.println(tab + "\t=== STATION : " + domaine.getNomStation() + " ===\n");

        System.out.println(tab + "\t=== SOMMETS (" + domaine.getSommets().size() + ") ===\n");
        for (Sommet s : domaine.getSommets().values()) {
            System.out.printf(tab + "Sommet n°%-3d | %s%n", s.id, s.nom);
        }
        System.out.println();
        System.out.println(tab + "Appuyez sur une touche pour voir les pistes...");
        Clavier.lire();

        // page 2 : pistes
        Console.effacer();
        for (int i = 0; i < 6; i++) {
            System.out.println();
        }
        System.out.println(tab + "\t\t=== PISTES (" + domaine.getPistes().size() + ") ===\n");
        for (Piste p : domaine.getPistes()) {
            System.out.printf(tab + "Piste n°%-3d | %-22s | %-6s | %5d m%n",
                    p.getId(), p.getNom(), nom_couleur(p.getCouleur()), p.getLongueur());
        }
        System.out.println();
        System.out.println(tab + "Appuyez sur une touche pour voir les remontees...");
        Clavier.lire();

        // page 3 : remontees
        Console.effacer();
        for (int i = 0; i < 6; i++) {
            System.out.println();
        }
        System.out.println(tab + "\t\t=== REMONTEES (" + domaine.getRemontees().size() + ") ===\n");
        for (Remonte r : domaine.getRemontees()) {
            System.out.printf(tab + "Remontee n°%-3d | %-22s | %-12s | capacite %4d%n",
                    r.getId(), r.getNom(), nom_type(r.getType()), r.getCapacite());
        }
        System.out.println();
        System.out.println(tab + "Appuyez sur une touche pour revenir au menu...");
        Clavier.lire();
    }

    /** Liste des pistes, on en choisit une pour l'ouvrir ou la fermer. */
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
                if (sel == nb) {                       // ligne "Quitter"
                    continuer = false;
                } else {
                    Piste p = pistes.get(sel);
                    List<Troncon> avant = Accessibilite.inutilisables(domaine);   // ce qui etait inutile avant
                    p.change_ouvert();
                    List<Troncon> apres = Accessibilite.inutilisables(domaine);   // et apres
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

        // on calcule la liste qu'une fois, pas pour chaque ligne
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
/** Liste des remontees, on en choisit une pour l'ouvrir ou la fermer. */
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

            // ouvert mais on peut pas s'en servir
            if (apres.contains(t)) {
                return Console.info(type + " " + t.getNom() + " ouverte mais inutilisable (pas de chemin complet)");
            }

            // ceux qui etaient inutiles avant et qui remarchent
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
            {"1", "Informations du domaine"},
            {"2", "Ouverture / Fermeture piste"},
            {"3", "Ouverture / Fermeture remonté"},
            {"4", "Sauvegarde"},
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

    private int selection = 0;   // ligne en surbrillance

    /** Boucle du menu admin : infos, ouverture/fermeture, sauvegarde, quitter. */
    public void lancer() {
        String message = Console.succes("Acces autorise");
        boolean continuer = true;
        while (continuer) {
            afficher(message.isEmpty() ? aide() : message);
            message = "";
            if (!Ecran.estUnTerminal()) Console.invite("Choix admin");   // dans IntelliJ on tape puis Entree

            int choix = -1;              // -1 = rien choisi pour l'instant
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
                    choix = OPTIONS.length - 1;
                    break;
                default:
                    // on peut aussi taper directement le numero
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
                afficher_infos();
            }
            else if(choix == 1){
                gerer_piste();
            }
            else if(choix == 2){
                gerer_remonte();
            }
            else if (choix == 3) {
                try {
                    domaine.sauvegarde();
                    message = Console.succes("Sauvegarde effectuee");
                } catch (IOException e) {
                    message = Console.erreur("Erreur de sauvegarde : " + e.getMessage());
                }
            }
        }
    }

    /** @return le rappel des touches, affiche quand y a pas d'autre message */
    private String aide() {
        return Console.c(Console.BLANC, Ecran.estUnTerminal()
                ? "Fleches haut / bas pour choisir, Entree pour valider"
                : "z = monter, s = descendre, Entree = valider (ou tapez 1, 2, 3, 4, 0)");
    }

    private void afficher(String message) {
        Console.dimensions();
        int largCadre = 46;
        int hauteur = TitreBloc.HAUTEUR + 3 + CADENAS.length;
        Toile t = new Toile(Console.LARGEUR, hauteur);

        String titre = "ADMIN";
        TitreBloc.dessiner(t, (Console.LARGEUR - TitreBloc.largeur(titre)) / 2, 0, titre, TitreBloc.JAUNE);
        String sousTitre = "!!  Zone reservee aux gestionnaires du domaine  !!";
        t.ecrire((Console.LARGEUR - sousTitre.length()) / 2, TitreBloc.HAUTEUR + 1, Console.ROUGE, sousTitre);

        // cadenas a gauche, menu a droite
        int largTotale = CADENAS[0].length() + 4 + largCadre;
        int x = (Console.LARGEUR - largTotale) / 2;
        int y = TitreBloc.HAUTEUR + 3;
        t.dessiner(x, y, Console.JAUNE, CADENAS);
        Console.cadre(t, x + CADENAS[0].length() + 4, y + 1, largCadre, Console.JAUNE,
                "MENU ADMINISTRATEUR", OPTIONS, selection);

        Console.ecran(t, message);
    }

}
