package vue;

/**
 * Une toile de caracteres : on pose des dessins ASCII en (x, y) avec une couleur,
 * puis on affiche tout d'un coup.
 * Les espaces d'un dessin sont transparents (ils effacent pas ce qu'il y a dessous).
 */
public class Toile {

    private final int largeur;
    private final int hauteur;
    private final char[][] cases;
    private final String[][] couleurs;

    /**
     * Cree une toile vide.
     * @param largeur nb de colonnes
     * @param hauteur nb de lignes
     */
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

    /** Pose un caractere en (x, y) avec sa couleur (rien si ca sort de la toile). */
    public void poser(int x, int y, char ch, String couleur) {
        if (x >= 0 && x < largeur && y >= 0 && y < hauteur) {
            cases[y][x] = ch;
            couleurs[y][x] = couleur;
        }
    }

    /** Pose un dessin de plusieurs lignes, les espaces sont transparents. */
    public void dessiner(int x, int y, String couleur, String... lignes) {
        for (int i = 0; i < lignes.length; i++) {
            for (int j = 0; j < lignes[i].length(); j++) {
                char ch = lignes[i].charAt(j);
                if (ch != ' ') poser(x + j, y + i, ch, couleur);
            }
        }
    }

    /** Ecrit un texte en effacant ce qu'il y a dessous (meme les espaces). */
    public void ecrire(int x, int y, String couleur, String texte) {
        for (int j = 0; j < texte.length(); j++) {
            poser(x + j, y, texte.charAt(j), couleur);
        }
    }

    /** @return true si la case (x, y) est encore vide */
    public boolean estVide(int x, int y) {
        return x >= 0 && x < largeur && y >= 0 && y < hauteur && cases[y][x] == ' ';
    }

    /** Affiche toute la toile dans la console. */
    public void afficher() {
        for (int y = 0; y < hauteur; y++) {
            StringBuilder sb = new StringBuilder();
            String courante = "";
            for (int x = 0; x < largeur; x++) {
                // un espace a pas de couleur sauf s'il est en surbrillance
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
