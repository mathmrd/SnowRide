package vue;

/**
 * Grand titre en "blocs" ombrés (style affiche) : chaque lettre est un petit dessin
 * de 7 lignes ; les bords en haut à gauche sont éclairés (cyan clair), le reste
 * est en cyan foncé, avec une ombre sur les bords en bas à droite.
 */
public class TitreBloc {

    public static final int HAUTEUR = 7;

    private static final char PLEIN = '█';   // █
    private static final char OMBRE = '▓';   // ▓
    private static final char TRAME = '▒';   // ▒

    /** Largeur (en caractères) du texte une fois dessiné. */
    public static int largeur(String texte) {
        return grille(texte)[0].length;
    }

    // couleurs disponibles : {clair, foncé}
    public static final String[] CYAN  = {"\u001B[96m", "\u001B[36m"};
    public static final String[] JAUNE = {"\u001B[93m", "\u001B[33m"};
    public static final String[] ROUGE = {"\u001B[91m", "\u001B[31m"};

    /** Dessine le texte en cyan sur la toile, coin en haut à gauche en (x, y). */
    public static void dessiner(Toile t, int x, int y, String texte) {
        dessiner(t, x, y, texte, CYAN);
    }

    /** Dessine le texte sur la toile avec une couleur {clair, foncé}. */
    public static void dessiner(Toile t, int x, int y, String texte, String[] couleur) {
        String clair = couleur[0], fonce = couleur[1];
        boolean[][] g = grille(texte);
        for (int i = 0; i < g.length; i++) {
            for (int j = 0; j < g[i].length; j++) {
                if (!g[i][j]) continue;
                boolean videHaut = !plein(g, i - 1, j);
                boolean videGauche = !plein(g, i, j - 1);
                if (videHaut) {
                    t.poser(x + j, y + i, PLEIN, clair + Console.GRAS);     // lumière (haut)
                } else if (videGauche && i <= HAUTEUR / 2) {
                    t.poser(x + j, y + i, OMBRE, clair);                    // lumière (côté, en haut)
                } else if (videGauche) {
                    t.poser(x + j, y + i, OMBRE, fonce);                    // côté dans l'ombre
                } else if (!plein(g, i - 2, j)) {
                    t.poser(x + j, y + i, TRAME, clair);                    // dégradé
                } else {
                    t.poser(x + j, y + i, PLEIN, fonce);                    // corps
                }
            }
        }
    }

    private static boolean plein(boolean[][] g, int i, int j) {
        return i >= 0 && i < g.length && j >= 0 && j < g[i].length && g[i][j];
    }

    /** Assemble les lettres en une grille de pixels (true = plein). */
    private static boolean[][] grille(String texte) {
        String propre = java.text.Normalizer.normalize(texte, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toUpperCase();
        StringBuilder[] lignes = new StringBuilder[HAUTEUR];
        for (int i = 0; i < HAUTEUR; i++) lignes[i] = new StringBuilder();
        for (int k = 0; k < propre.length(); k++) {
            String[] m = motif(propre.charAt(k));
            int larg = 0;
            for (String l : m) larg = Math.max(larg, l.length());
            for (int i = 0; i < HAUTEUR; i++) {
                String l = i < m.length ? m[i] : "";
                lignes[i].append(l).append(" ".repeat(larg - l.length()));
                if (k < propre.length() - 1) lignes[i].append(" ");    // espace entre lettres
            }
        }
        int larg = lignes[0].length();
        boolean[][] g = new boolean[HAUTEUR][larg];
        for (int i = 0; i < HAUTEUR; i++) {
            for (int j = 0; j < larg; j++) g[i][j] = lignes[i].charAt(j) == '#';
        }
        return g;
    }

    private static String[] motif(char c) {
        switch (c) {
            case 'A': return new String[]{"  ####  ", " ##  ## ", "##    ##", "##    ##", "########", "##    ##", "###  ###"};
            case 'B': return new String[]{"####### ", " ##   ##", " ##   ##", " ###### ", " ##   ##", " ##   ##", "####### "};
            case 'C': return new String[]{" ###### ", "##    ##", "##      ", "##      ", "##      ", "##    ##", " ###### "};
            case 'D': return new String[]{"######  ", " ##  ## ", " ##   ##", " ##   ##", " ##   ##", " ##  ## ", "######  "};
            case 'E': return new String[]{"########", " ##    #", " ##  #  ", " #####  ", " ##  #  ", " ##    #", "########"};
            case 'F': return new String[]{"########", " ##    #", " ##  #  ", " #####  ", " ##  #  ", " ##     ", "####    "};
            case 'G': return new String[]{" ###### ", "##    ##", "##      ", "##  ####", "##    ##", "##    ##", " ###### "};
            case 'H': return new String[]{"###  ###", " ##  ## ", " ##  ## ", " ###### ", " ##  ## ", " ##  ## ", "###  ###"};
            case 'I': return new String[]{"######", "  ##  ", "  ##  ", "  ##  ", "  ##  ", "  ##  ", "######"};
            case 'J': return new String[]{"  ######", "    ##  ", "    ##  ", "    ##  ", "##  ##  ", "##  ##  ", " ####   "};
            case 'K': return new String[]{"###  ###", " ##  ## ", " ## ##  ", " ####   ", " ## ##  ", " ##  ## ", "###  ###"};
            case 'L': return new String[]{"####    ", " ##     ", " ##     ", " ##     ", " ##    #", " ##   ##", "########"};
            case 'M': return new String[]{"###   ###", "####  ###", "## ## ###", "##  #####", "##   ####", "##    ###", "###   ###"};
            case 'N': return new String[]{"###   ###", " ###   # ", " ####  # ", " ## ## # ", " ##  ### ", " ##   ## ", "###   ###"};
            case 'O': return new String[]{" ###### ", "##    ##", "##    ##", "##    ##", "##    ##", "##    ##", " ###### "};
            case 'P': return new String[]{"####### ", " ##   ##", " ##   ##", " ###### ", " ##     ", " ##     ", "####    "};
            case 'Q': return new String[]{" ###### ", "##    ##", "##    ##", "##    ##", "##  # ##", "##   ## ", " #### ##"};
            case 'R': return new String[]{"####### ", " ##   ##", " ##   ##", " ###### ", " ## ##  ", " ##  ## ", "###  ###"};
            case 'S': return new String[]{" ###### ", "##    ##", "###     ", " ###### ", "     ###", "##    ##", " ###### "};
            case 'T': return new String[]{"########", "#  ##  #", "   ##   ", "   ##   ", "   ##   ", "   ##   ", "  ####  "};
            case 'U': return new String[]{"###  ###", " ##  ## ", " ##  ## ", " ##  ## ", " ##  ## ", " ##  ## ", "  ####  "};
            case 'V': return new String[]{"###  ###", " ##  ## ", " ##  ## ", " ##  ## ", "  ####  ", "  ####  ", "   ##   "};
            case 'W': return new String[]{"###   ###", " ##   ## ", " ##   ## ", " ## # ## ", " ## # ## ", " ####### ", "  ## ##  "};
            case 'X': return new String[]{"###  ###", " ##  ## ", "  ####  ", "   ##   ", "  ####  ", " ##  ## ", "###  ###"};
            case 'Y': return new String[]{"###  ###", " ##  ## ", "  ####  ", "   ##   ", "   ##   ", "   ##   ", "  ####  "};
            case 'Z': return new String[]{"########", "#    ## ", "    ##  ", "   ##   ", "  ##    ", " ##    #", "########"};
            case '-': return new String[]{"    ", "    ", "    ", "####", "    ", "    ", "    "};
            case '\'': return new String[]{"##", "##", "  ", "  ", "  ", "  ", "  "};
            default:  return new String[]{"  ", "  ", "  ", "  ", "  ", "  ", "  "};
        }
    }
}
