package controleur;

import modele.*;
import vue.*;
/**
 * Espace des skieurs (accessible depuis le menu principal, option "Utilisateur").
 * "Retour" ramène au menu principal.
 *
 * Pour l'instant seule l'interface existe : les choix "Recherche itineraire"
 * et "Parcours decouverte" affichent juste un message "a venir".
 */
public class EspaceUtilisateur {

    private final Domaine domaine;

    public EspaceUtilisateur(Domaine domaine) {
        this.domaine = domaine;
    }

    private static final String[][] OPTIONS = {
            {"1", "Recherche itineraire"},
            {"2", "Parcours decouverte"},
            {"0", "Retour"}
    };

    private static final String[] DECOR = {
            "o       \\",
            "      o                     `.   o",
            " o            o            o  \\                      `",
            "-. .-.-. .---. .-.,-.,-. ..-. /",
            "  )| |  `'____\\' o _____\\||  `",
            "  `' |  |-._--.|  |----.| |        o",
            "     |o ||-.| ||,-.    || |   o",
            "o    |  ||_|| |/ oo\\   || |",
            "     |  || || C   ._)o || | o",
            "    o|  || ||o|\\`-/    || |      ,. o",
            "     |  ||_|| ,'\\,\\    || |   _\\('')",
            "     |  ||o||/\\ \\ .:  o|| |    (;  .)",
            "     |  || |(  \\_\\||___|| | _,.(|___)-.",
            "     | o||_|||`-`,\\)----' |   o",
            "   o |  |   ||..|.|  o _  |-.       _.-.",
            " `.-.|._|_.-:|__|_|-.-' `-'.__    o",
            "          o   '--`-`    o        -  SSt"};

    private int selection = 0;   // ligne surlignée

    public void lancer() {
        String message = "";
        boolean continuer = true;
        while (continuer) {
            afficher(message.isEmpty() ? aide() : message);
            message = "";
            if (!Ecran.estUnTerminal()) Console.invite("Choix");   // IntelliJ : on tape puis Entree

            int choix = -1;              // l'option validée, -1 = aucune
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
                    choix = OPTIONS.length - 1;          // pour le retour
                    break;
                default:
                    // raccourci : la touche affichée devant l'option (1, 2, 0)
                    for (int i = 0; i < OPTIONS.length; i++) {
                        if (OPTIONS[i][0].charAt(0) == Clavier.caractere) {
                            selection = i;
                            choix = i;
                        }
                    }
                    if (choix == -1) message = Console.erreur("Touche inconnue");
            }

            if (choix == OPTIONS.length - 1) {
                continuer = false;                       // Retour
            } else if (choix == 0) {
                new RechercheItineraire(domaine).lancer();     // Recherche itineraire
            } else if (choix == 1) {
                new RechercheItineraire(domaine).lancerDecouverte();     // Parcours decouverte
            } else if (choix >= 0) {
                message = Console.info(OPTIONS[choix][1] + " : a venir...");
            }
        }
    }

    private String aide() {
        return Console.c(Console.BLANC, Ecran.estUnTerminal()
                ? "Fleches haut / bas pour choisir, Entree pour valider"
                : "z = monter, s = descendre, Entree = valider (ou tapez 1, 2, 0)");
    }

    private void afficher(String message) {
        Console.dimensions();
        int largCadre = 46;
        int hautCadre = Console.hauteurCadre(OPTIONS.length);
        int hauteur = TitreBloc.HAUTEUR + 3 + Math.max(DECOR.length, hautCadre);
        Toile t = new Toile(Console.LARGEUR, hauteur);

        // le titre et le sous-titre
        String titre = "SKIEUR";
        TitreBloc.dessiner(t, (Console.LARGEUR - TitreBloc.largeur(titre)) / 2, 0, titre, TitreBloc.CYAN);
        String sousTitre = "~~  Bienvenue sur " + Main.NOM_STATION + " : bonne glisse !  ~~";
        t.ecrire((Console.LARGEUR - sousTitre.length()) / 2, TitreBloc.HAUTEUR + 1, Console.CYAN, sousTitre);

        // le décor à gauche et le menu à droite, côte à côte
        int largDecor = 0;
        for (String l : DECOR) largDecor = Math.max(largDecor, l.length());
        int largTotale = largDecor + 4 + largCadre;
        int x = (Console.LARGEUR - largTotale) / 2;
        int y = TitreBloc.HAUTEUR + 3;
        t.dessiner(x, y, Console.CYAN, DECOR);
        Console.cadre(t, x + largDecor + 4, y, largCadre, Console.CYAN,
                "ESPACE SKIEUR", OPTIONS, selection);

        Console.ecran(t, message);
    }
}
