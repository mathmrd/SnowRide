package vue;

import java.io.IOException;
import java.io.InputStream;

/**
 * Lit les touches une par une (fleches, Entree...) pour les menus.
 * Dans un vrai terminal on passe en mode "brut" avec stty pour avoir les touches direct.
 * Sous Windows les touches viennent du script PowerShell (voir Console).
 * Dans IntelliJ les fleches marchent pas, donc on lit une ligne : z = haut, s = bas, Entree = valider.
 */
public class Clavier {

    public enum Touche { HAUT, BAS, ENTREE, RETOUR, AUTRE, FIN }

    /** Le dernier caractere tape (ex 'A', '1'), 0 si c'etait une fleche ou Entree. */
    public static char caractere;

    private static final InputStream ENTREE = System.in;

    static {
        // si on fait Ctrl+C, on remet le terminal normal
        Runtime.getRuntime().addShutdownHook(new Thread(() -> modeBrut(false)));

    }

    private static boolean brut = false;

    /**
     * Active ou enleve le mode brut du terminal.
     * @param actif true pour l'activer
     */
    public static void modeBrut(boolean actif) {
        if (actif == brut || Console.estWindows() || !Ecran.estUnTerminal()) return;
        brut = actif;
        String reglage = actif ? "-icanon -echo min 1" : "icanon echo";
        try {
            new ProcessBuilder("sh", "-c", "stty " + reglage + " < /dev/tty")
                    .redirectErrorStream(true).start().waitFor();
        } catch (Exception e) {
            // ca a pas marche, tant pis on reste en mode normal
        }
    }

    /**
     * Attend que l'utilisateur appuie sur une touche.
     * @return la touche
     */
    public static Touche lire() {
        caractere = 0;
        if (!Ecran.estUnTerminal()) return lireLigne();
        if (Console.estWindows()) return lireWindows();
        modeBrut(true);      // il reste actif jusqu'a la prochaine saisie de texte
        try {
            return lireBrut();
        } catch (IOException e) {
            return Touche.FIN;
        }
    }

    /** Lecture en mode brut, une fleche arrive en 3 caracteres : ESC [ A (haut) ou ESC [ B (bas). */
    private static Touche lireBrut() throws IOException {
        int c = ENTREE.read();
        if (c == -1) return Touche.FIN;
        if (c == '\n' || c == '\r') return Touche.ENTREE;
        if (c == 127 || c == 8) return Touche.RETOUR;
        if (c == 27) {                       // ESC = debut d'une fleche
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

    /** Lecture sous Windows : on recupere la touche envoyee par PowerShell. */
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

    /** Lecture dans IntelliJ : une ligne tapee = une action. */
    private static Touche lireLigne() {
        String ligne = Console.lireLigne();
        if (ligne == null) return Touche.FIN;
        if (ligne.isEmpty()) return Touche.ENTREE;
        caractere = ligne.charAt(0);
        if (ligne.equals("z") || ligne.contains("[A")) return Touche.HAUT;
        if (ligne.equals("s") || ligne.contains("[B")) return Touche.BAS;
        if (ligne.length() > 1) caractere = 0;   // plusieurs caracteres, on reconnait rien
        return Touche.AUTRE;
    }
}
