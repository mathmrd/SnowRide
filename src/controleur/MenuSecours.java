package controleur;

import vue.*;
import modele.Domaine;

/** Menu des secours, on y accede en tapant "S" a la place du mot de passe admin. */
public class MenuSecours {
    private Domaine domaine;

    /** @param domaine le domaine ou on cherche les itineraires des secours */
    public MenuSecours(Domaine domaine) {
        this.domaine = domaine;
    }
    private static final String[][] OPTIONS = {
            {"1", "Trouver itinéraire"},
            {"0", "Quitter"}
    };

    private static final String[] DECOR = {
            "            __",
            "           | +|",
            "        ,,,|__|",
            "        $$$ , ,",
            "       $$C    >",
            "      $$$;  _<",
            "  _______/ /_        ___",
            " |  |__` \\~/o\\  _,]-]___]----->",
            " | /  \\(  )  )\\/.-//",
            "_( \\  )    / \\  |",
            " //| /   ,/   \\/",
            "   '/   o \\",
            "   /     o \\",
            "  /______/\\_\\",
            "  \\   ||   /",
            "   \\  ||  /",
            "    \\ || /",
            "    / )( \\",
            "    |/  \\|",
            "    :]  [:",
            "    o|  |o",
            "   /o|  |o\\",
            "   `-'  `-'"};

    private int selection = 0;   // ligne en surbrillance

    /** Affiche le menu secours et lance la recherche si on choisit "Trouver itineraire". */
    public void lancer() {
        String message = "";
        boolean continuer = true;
        while (continuer) {
            afficher(message.isEmpty() ? aide() : message);
            message = "";
            if (!Ecran.estUnTerminal()) Console.invite("Choix secours");   // dans IntelliJ on tape puis Entree

            int choix = -1;              // -1 = rien choisi pour l'instant
            switch (Clavier.lire()) {
                case HAUT:
                    if (selection == 0) {
                        selection = OPTIONS.length - 1;
                    } else {
                        selection = selection - 1;
                    }
                    break;
                case BAS:
                    if (selection == OPTIONS.length - 1) {
                        selection = 0;
                    } else {
                        selection = selection + 1;
                    }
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
            } else if (choix == 0) {
                new RechercheSecours(domaine).lancer();
                message = Console.info("Retour au menu secours");
            }
        }
    }

    /** @return le rappel des touches, affiche quand y a pas d'autre message */
    private String aide() {
        return Console.c(Console.BLANC, Ecran.estUnTerminal()
                ? "Fleches haut / bas pour choisir, Entree pour valider"
                : "z = monter, s = descendre, Entree = valider (ou tapez 1, 0)");
    }

    private void afficher(String message) {
        Console.dimensions();
        int largCadre = 46;
        int hautCadre = Console.hauteurCadre(OPTIONS.length);
        int hauteur = TitreBloc.HAUTEUR + 3 + Math.max(DECOR.length, hautCadre);
        Toile t = new Toile(Console.LARGEUR, hauteur);

        String titre = "SECOURS";
        TitreBloc.dessiner(t, (Console.LARGEUR - TitreBloc.largeur(titre)) / 2, 0, titre, TitreBloc.ROUGE);
        String sousTitre = "!!  Menu reserve aux urgences  !!";
        t.ecrire((Console.LARGEUR - sousTitre.length()) / 2, TitreBloc.HAUTEUR + 1, Console.ROUGE, sousTitre);

        // decor a gauche, menu a droite
        int largDecor = 0;
        for (String l : DECOR) largDecor = Math.max(largDecor, l.length());
        int largTotale = largDecor + 4 + largCadre;
        int x = (Console.LARGEUR - largTotale) / 2;
        int y = TitreBloc.HAUTEUR + 3;
        t.dessiner(x, y, Console.ROUGE, DECOR);
        Console.cadre(t, x + largDecor + 4, y, largCadre, Console.ROUGE,
                "MENU SECOURS", OPTIONS, selection);

        Console.ecran(t, message);
    }
}
