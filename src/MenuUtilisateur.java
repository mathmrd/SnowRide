import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * Menu principal : celui des usagers de la station (borne interactive).
 *
 * Sélecteur : flèches haut / bas (ou z / s dans IntelliJ) puis Entrée.
 *   - Utilisateur
 *   - Administrateur (mot de passe 1234, aussi accessible avec "A")
 *   - Quitter
 *
 * Tout se passe dans un seul écran qui est redessiné à chaque fois ;
 * les messages s'affichent sur la ligne juste au-dessus de la saisie.
 */
public class MenuUtilisateur {


    Domaine domaine;

    public MenuUtilisateur(Domaine domaine) {
        this.domaine = domaine;
    }




    private static final String MDP_ADMIN = "1234";

    private static final String[][] OPTIONS = {
            {"1", "Utilisateur"},
            {"2", "Administrateur"},
            {"3", "Quitter"}
    };

    private static final int UTILISATEUR = 0, ADMIN = 1, QUITTER = 2;

    private int selection = 0;   // ligne surlignée

    public void lancer() {
        String message = "";
        boolean continuer = true;
        while (continuer) {
            afficher(message.isEmpty() ? aide() : message);
            message = "";
            if (!Ecran.estUnTerminal()) Console.invite("Votre choix");   // IntelliJ : on tape puis Entree

            Clavier.Touche touche = Clavier.lire();
            int choix = -1;                  // l'option validée, -1 = aucune
            switch (touche) {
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
                    choix = QUITTER;
                    break;
                default:
                    char c = Clavier.caractere;
                    if (c >= '1' && c <= '0' + OPTIONS.length) {      // raccourci : 1, 2, 3
                        selection = c - '1';
                        choix = selection;
                    } else if (c == 'A') {                           // passage secret : admin
                        choix = ADMIN;
                    } else {
                        message = Console.erreur("Touche inconnue");
                    }
            }

            if (choix == UTILISATEUR) {
                new EspaceUtilisateur(domaine).lancer();
                message = Console.info("Retour au menu principal");

            } else if (choix == ADMIN) {
                String saisie = demanderMotDePasse("Acces administrateur");
                if (saisie.equals(MDP_ADMIN)) {
                    new MenuAdministrateur(domaine).lancer();
                    message = Console.info("Retour au menu principal");
                } else if (saisie.equalsIgnoreCase("S")) {          // "S" = menu secours
                    new MenuSecours().lancer();
                    message = Console.info("Retour au menu principal");
                } else {
                    message = Console.erreur("Mot de passe incorrect - acces refuse");
                }
            } else if (choix == QUITTER) {
                continuer = false;
            }
        }
        Console.effacer();   // on quitte en laissant un écran propre
    }

    /** Rappel des touches, affiché quand il n'y a pas d'autre message. */
    private String aide() {
        return Console.c(Console.BLANC, Ecran.estUnTerminal()
                ? "Fleches haut / bas pour choisir, Entree pour valider"
                : "z = monter, s = descendre, Entree = valider (ou tapez 1, 2, 3)");
    }

    /** Redessine l'écran en demandant le mot de passe ; renvoie ce qui a été tapé. */
    private String demanderMotDePasse(String quoi) {
        afficher(Console.info(quoi + " : entrez le mot de passe"));
        return Console.lireMotDePasse("Mot de passe");
    }

    private void afficher(String message) {
        Console.dimensions();
        Console.ecran(SceneAccueil.construire(Main.NOM_STATION, OPTIONS, selection), message);
    }
}
