package vue;

import java.io.IOException;
import java.io.InputStream;

/**
 * Lecture des touches une par une (flèches, Entrée...) pour les sélecteurs.
 *
 * Dans un vrai terminal, on passe en mode "brut" avec stty : chaque touche
 * arrive immédiatement, sans attendre Entrée, et n'est pas affichée.
 *
 * Sous Windows, les touches arrivent par le script PowerShell de Console.
 *
 * La console d'IntelliJ ne transmet pas les flèches au programme : on y lit
 * donc une ligne à la fois ("z" = haut, "s" = bas, Entrée seule = valider).
 */
public class Clavier {

    public enum Touche { HAUT, BAS, ENTREE, RETOUR, AUTRE, FIN }

    /** Dernier caractère tapé (ex. 'A', '1', 'z'), 0 pour une flèche, Entrée... */
    public static char caractere;

    private static final InputStream ENTREE = System.in;

    static {
        // si on coupe le programme (Ctrl+C), le terminal revient à la normale
        Runtime.getRuntime().addShutdownHook(new Thread(() -> modeBrut(false)));

    }

    private static boolean brut = false;

    /** Active ou désactive le mode brut du terminal (Console.lire le désactive). */
    public static void modeBrut(boolean actif) {
        if (actif == brut || Console.estWindows() || !Ecran.estUnTerminal()) return;
        brut = actif;
        String reglage = actif ? "-icanon -echo min 1" : "icanon echo";
        try {
            new ProcessBuilder("sh", "-c", "stty " + reglage + " < /dev/tty")
                    .redirectErrorStream(true).start().waitFor();
        } catch (Exception e) {
            // tant pis : le terminal reste en mode normal
        }
    }

    /** Attend une touche et la renvoie. */
    public static Touche lire() {
        caractere = 0;
        if (!Ecran.estUnTerminal()) return lireLigne();
        if (Console.estWindows()) return lireWindows();
        modeBrut(true);      // reste actif jusqu'à la prochaine saisie de texte
        try {
            return lireBrut();
        } catch (IOException e) {
            return Touche.FIN;
        }
    }

    /** Mode brut : flèches = ESC [ A (haut) / ESC [ B (bas). */
    private static Touche lireBrut() throws IOException {
        int c = ENTREE.read();
        if (c == -1) return Touche.FIN;
        if (c == '\n' || c == '\r') return Touche.ENTREE;
        if (c == 127 || c == 8) return Touche.RETOUR;
        if (c == 27) {                       // début d'une séquence (flèche)
            int c2 = ENTREE.read();
            if (c2 == '[' || c2 == 'O') {
                int c3 = ENTREE.read();
                if (c3 == 'A') return Touche.HAUT;
                if (c3 == 'B') return Touche.BAS;
            }
            return Touche.AUTRE;
        }
        caractere = (char) c;
        if (c == 'z') return Touche.HAUT;
        if (c == 's') return Touche.BAS;
        return Touche.AUTRE;
    }

    /** Console Windows : la touche envoyée par le script PowerShell. */
    private static Touche lireWindows() {
        String t = Console.toucheWindows();
        if (t == null || t.equals("FIN")) return Touche.FIN;
        switch (t) {
            case "HAUT":   return Touche.HAUT;
            case "BAS":    return Touche.BAS;
            case "ENTREE": return Touche.ENTREE;
            case "RETOUR": return Touche.RETOUR;
        }
        try {
            caractere = (char) Integer.parseInt(t.substring(4));     // "CAR 65" -> 'A'
        } catch (Exception e) {
            return Touche.AUTRE;
        }
        if (caractere == 'z') return Touche.HAUT;
        if (caractere == 's') return Touche.BAS;
        if (caractere == 3) return Touche.FIN;                       // Ctrl+C
        return Touche.AUTRE;
    }

    /** Console d'IntelliJ : une ligne = une action. */
    private static Touche lireLigne() {
        String ligne = Console.lireLigne();
        if (ligne == null) return Touche.FIN;
        if (ligne.isEmpty()) return Touche.ENTREE;
        caractere = ligne.charAt(0);
        if (ligne.equals("z") || ligne.contains("[A")) return Touche.HAUT;
        if (ligne.equals("s") || ligne.contains("[B")) return Touche.BAS;
        if (ligne.length() > 1) caractere = 0;   // plusieurs caractères : rien de reconnu
        return Touche.AUTRE;
    }
}
