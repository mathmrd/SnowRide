import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Outils d'affichage pour la console : couleurs, centrage, écran unique
 * qui s'efface, cadres de menu et lecture du clavier.
 */
public class Console {

    /** Taille de l'écran en caractères (mise à jour par dimensions()). */
    public static int LARGEUR = 100;
    public static int HAUTEUR = 30;

    /** Mettre à false si la console n'affiche pas les couleurs (codes bizarres à l'écran). */
    public static boolean COULEURS = true;

    public static final String RESET  = "\u001B[0m";
    public static final String GRAS   = "\u001B[1m";
    public static final String ROUGE  = "\u001B[31m";
    public static final String VERT   = "\u001B[32m";
    public static final String JAUNE  = "\u001B[33m";
    public static final String BLEU   = "\u001B[34m";
    public static final String CYAN   = "\u001B[36m";
    public static final String BLANC  = "\u001B[37m";
    /** Texte noir sur fond cyan : la ligne sélectionnée d'un menu. */
    public static final String SURLIGNE = "\u001B[1;30;46m";

    // ------------------------------------------------------------------
    //  Couleurs et texte
    // ------------------------------------------------------------------

    public static String c(String couleur, String texte) {
        return COULEURS ? couleur + texte + RESET : texte;
    }

    /** Longueur visible d'un texte (sans compter les codes de couleur). */
    public static int longueur(String texte) {
        return texte.replaceAll("\u001B\\[[0-9;]*m", "").length();
    }

    /** Centre un texte sur la largeur de l'écran. */
    public static String centrer(String texte) {
        int marge = Math.max(0, (LARGEUR - longueur(texte)) / 2);
        return " ".repeat(marge) + texte;
    }

    // messages affichés en bas de l'écran
    public static String info(String texte)   { return c(CYAN, ">> " + texte + " <<"); }
    public static String succes(String texte) { return c(GRAS + VERT, "[OK] " + texte); }
    public static String erreur(String texte) { return c(GRAS + ROUGE, "[X] " + texte); }

    // ------------------------------------------------------------------
    //  Écran unique qui s'efface
    // ------------------------------------------------------------------

    /** Relit la taille de l'écran (à appeler avant de construire un dessin). */
    public static void dimensions() {
        int[] t = Ecran.taille();
        LARGEUR = Math.max(100, t[0]);
        HAUTEUR = Math.max(24, t[1]);
    }

    /**
     * Efface l'écran. Dans un vrai terminal on utilise le code d'effacement ;
     * la console d'IntelliJ ne le comprend pas, alors on pousse l'ancien
     * affichage vers le haut avec des lignes vides.
     */
    public static void effacer() {
        if (Ecran.estUnTerminal()) {
            System.out.print("\u001B[H\u001B[2J\u001B[3J");
        } else {
            System.out.print("\n".repeat(120));
        }
        System.out.flush();
    }

    /**
     * Affiche un écran complet : le dessin centré en hauteur, puis une ligne de
     * message. L'ensemble remplit exactement la fenêtre ; la dernière ligne
     * reste libre pour la saisie (voir lire).
     */
    public static void ecran(Toile dessin, String message) {
        effacer();
        int place = HAUTEUR - 2;
        int avant = Math.max(0, (place - dessin.getHauteur()) / 2);
        int apres = Math.max(0, place - avant - dessin.getHauteur());
        System.out.print("\n".repeat(avant));
        dessin.afficher();
        System.out.print("\n".repeat(apres));
        System.out.println(centrer(message == null ? "" : message));
    }

    /**
     * Dessine un cadre de menu sur la toile : un titre puis les options
     * ({touche, libellé}). Renvoie la hauteur du cadre.
     */
    public static int cadre(Toile t, int x, int y, int largeur, String couleur, String titre, String[][] options) {
        return cadre(t, x, y, largeur, couleur, titre, options, -1);
    }

    /** Pareil, avec la ligne numéro "selection" surlignée (-1 = aucune). */
    public static int cadre(Toile t, int x, int y, int largeur, String couleur, String titre,
                            String[][] options, int selection) {
        String bord = "#".repeat(largeur);
        String vide = "#" + " ".repeat(largeur - 2) + "#";
        int l = y;
        t.ecrire(x, l++, couleur, bord);
        t.ecrire(x, l, couleur, vide);
        t.ecrire(x + (largeur - titre.length()) / 2, l++, GRAS + BLANC, titre);
        t.ecrire(x, l++, couleur, "#" + "-".repeat(largeur - 2) + "#");
        t.ecrire(x, l++, couleur, vide);
        for (int i = 0; i < options.length; i++) {
            String[] opt = options[i];
            t.ecrire(x, l, couleur, vide);
            String touche = "[ " + opt[0] + " ]";
            if (i == selection) {
                String ligne = " > " + touche + "  " + opt[1];
                ligne += " ".repeat(Math.max(0, largeur - 2 - ligne.length()));
                t.ecrire(x + 1, l++, SURLIGNE, ligne);
            } else {
                t.ecrire(x + 4, l, GRAS + (opt[0].equals("0") ? ROUGE : JAUNE), touche);
                t.ecrire(x + 6 + touche.length(), l++, BLANC, opt[1]);
            }
        }
        t.ecrire(x, l++, couleur, vide);
        t.ecrire(x, l++, couleur, bord);
        return l - y;
    }

    /** Hauteur d'un cadre pour un nombre d'options donné. */
    public static int hauteurCadre(int nbOptions) {
        return 6 + nbOptions;
    }

    // ------------------------------------------------------------------
    //  Lecture clavier
    // ------------------------------------------------------------------

    /** Demande une saisie sur la dernière ligne de l'écran et renvoie le texte tapé. */
    public static String lire(String invite) {
        Clavier.modeBrut(false);   // on veut voir ce qu'on tape
        invite(invite);
        String ligne = lireLigne();
        return ligne == null ? "0" : ligne;   // fin de l'entrée : on quitte proprement
    }

    /**
     * Saisie cachée : dans un vrai terminal, les caractères tapés ne s'affichent
     * pas (une étoile à la place). La console d'IntelliJ ne permet pas de cacher
     * la saisie : on y lit une ligne normale.
     */
    public static String lireMotDePasse(String invite) {
        if (!Ecran.estUnTerminal()) return lire(invite);
        Clavier.modeBrut(true);             // plus d'écho : on gère l'affichage nous-mêmes
        invite(invite);
        StringBuilder mdp = new StringBuilder();
        try {
            int c;
            while ((c = System.in.read()) != -1 && c != '\n' && c != '\r') {
                if (c == 127 || c == 8) {                 // retour arrière
                    if (mdp.length() > 0) {
                        mdp.setLength(mdp.length() - 1);
                        System.out.print("\b \b");
                    }
                } else if (c == 27) {                     // flèche : on l'ignore
                    if (System.in.read() == '[') System.in.read();
                } else if (c >= ' ') {
                    mdp.append((char) c);
                    System.out.print('*');
                }
                System.out.flush();
            }
        } catch (IOException e) {
            // fin de la saisie
        }
        Clavier.modeBrut(false);
        return mdp.toString();
    }

    /** Affiche l'invite de saisie sur la dernière ligne, sans rien lire. */
    public static void invite(String invite) {
        System.out.print(" ".repeat(Math.max(0, LARGEUR / 2 - 15)) + c(GRAS + BLANC, invite + " > "));
        System.out.flush();
    }

    /**
     * Lit une ligne tapée au clavier (null à la fin de l'entrée).
     * On lit octet par octet, sans tampon, pour pouvoir mélanger avec la
     * lecture touche par touche de la classe Clavier.
     */
    public static String lireLigne() {
        ByteArrayOutputStream octets = new ByteArrayOutputStream();
        try {
            int c;
            while ((c = System.in.read()) != -1 && c != '\n') {
                if (c != '\r') octets.write(c);
            }
            if (c == -1 && octets.size() == 0) return null;
        } catch (IOException e) {
            return null;
        }
        return octets.toString(StandardCharsets.UTF_8).trim();
    }
}
