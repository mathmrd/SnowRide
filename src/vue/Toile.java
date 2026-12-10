package vue;

/**
 * Une "toile" de caractères : on y pose des dessins ASCII à des positions (x, y),
 * chacun avec sa couleur, puis on affiche le tout d'un coup.
 * Les espaces d'un dessin sont transparents (ils n'effacent pas ce qui est dessous).
 */
public class Toile {

    private final int largeur;
    private final int hauteur;
    private final char[][] cases;
    private final String[][] couleurs;

    public Toile(int largeur, int hauteur) {
        this.largeur = largeur;
        this.hauteur = hauteur;
        cases = new char[hauteur][largeur];
        couleurs = new String[hauteur][largeur];
        for (int y = 0; y < hauteur; y++) {
            for (int x = 0; x < largeur; x++) {
                cases[y][x] = ' ';
                couleurs[y][x] = "";
            }
        }
    }

    public int getLargeur() { return largeur; }
    public int getHauteur() { return hauteur; }

    /** Pose un caractère (ignoré s'il sort de la toile). */
    public void poser(int x, int y, char ch, String couleur) {
        if (x >= 0 && x < largeur && y >= 0 && y < hauteur) {
            cases[y][x] = ch;
            couleurs[y][x] = couleur;
        }
    }

    /** Pose un dessin de plusieurs lignes ; les espaces sont transparents. */
    public void dessiner(int x, int y, String couleur, String... lignes) {
        for (int i = 0; i < lignes.length; i++) {
            for (int j = 0; j < lignes[i].length(); j++) {
                char ch = lignes[i].charAt(j);
                if (ch != ' ') poser(x + j, y + i, ch, couleur);
            }
        }
    }

    /** Pose un texte en remplaçant aussi ce qui est dessous (les espaces effacent). */
    public void ecrire(int x, int y, String couleur, String texte) {
        for (int j = 0; j < texte.length(); j++) {
            poser(x + j, y, texte.charAt(j), couleur);
        }
    }

    /** true si la case est encore vide. */
    public boolean estVide(int x, int y) {
        return x >= 0 && x < largeur && y >= 0 && y < hauteur && cases[y][x] == ' ';
    }

    /** Affiche la toile dans la console. */
    public void afficher() {
        for (int y = 0; y < hauteur; y++) {
            StringBuilder sb = new StringBuilder();
            String courante = "";
            for (int x = 0; x < largeur; x++) {
                // un espace n'a pas de couleur, sauf s'il est surligné (fond coloré)
                String coul = cases[y][x] == ' ' && !Console.SURLIGNE.equals(couleurs[y][x])
                        ? "" : couleurs[y][x];
                if (Console.COULEURS && !coul.equals(courante)) {
                    sb.append(Console.RESET).append(coul);
                    courante = coul;
                }
                sb.append(cases[y][x]);
            }
            if (Console.COULEURS) sb.append(Console.RESET);
            System.out.println(sb.toString().stripTrailing());
        }
    }
}
