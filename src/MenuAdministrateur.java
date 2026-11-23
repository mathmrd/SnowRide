/**
 * Menu des gestionnaires du domaine skiable (accès protégé par mot de passe).
 * "Quitter" ramène au menu utilisateur.
 */
public class MenuAdministrateur {

    private static final String[][] OPTIONS = {
            {"1", "Choix 1"},
            {"2", "Choix 2"},
            {"3", "Choix 3"},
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
            } else if (choix >= 0) {
                message = Console.info(OPTIONS[choix][1] + " : a venir...");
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
