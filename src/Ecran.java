import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.io.File;
import java.nio.file.Files;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Détection automatique de la taille de l'écran (en caractères).
 *
 * Dans l'ordre :
 *   1. valeurs forcées dans Main (LARGEUR_ECRAN / HAUTEUR_ECRAN différentes de 0) ;
 *   2. un vrai terminal (Terminal du Mac, Linux) : taille exacte via "stty size" ;
 *      sous Windows : taille exacte donnée par PowerShell (voir ConsoleWindows) ;
 *   3. variables d'environnement COLUMNS / LINES ;
 *   4. console d'IntelliJ : estimation à partir de la taille de l'écran et de la
 *      police de la console (lue dans les réglages d'IntelliJ), en supposant que la
 *      fenêtre Run est agrandie au maximum (Cmd+Shift+' sur Mac, Ctrl+Shift+' sur Windows) ;
 *   5. sinon 120 x 30.
 */
public class Ecran {

    // place prise par IntelliJ autour de la console (barres d'outils, marges...), en pixels
    private static final int MARGE_LARGEUR_PX = 120;
    private static final int MARGE_HAUTEUR_PX = 170;

    private static int[] estimationIntelliJ;   // calculée une seule fois

    /** Renvoie {largeur, hauteur} de l'écran en caractères. */
    public static int[] taille() {
        if (Main.LARGEUR_ECRAN > 0 && Main.HAUTEUR_ECRAN > 0) {
            return new int[]{Main.LARGEUR_ECRAN, Main.HAUTEUR_ECRAN};
        }
        int[] t = ConsoleWindows.estWindows() ? ConsoleWindows.taille() : tailleTerminal();
        if (t == null) t = tailleEnvironnement();
        if (t == null) t = tailleWindows();
        if (t == null) t = tailleIntelliJ();
        if (t == null) t = new int[]{120, 30};
        return t;
    }

    /** true si le programme tourne dans un vrai terminal (qui sait s'effacer). */
    public static boolean estUnTerminal() {
        if (terminal == null) {
            terminal = ConsoleWindows.estWindows() ? ConsoleWindows.actif() : tailleTerminal() != null;
        }
        return terminal;
    }

    private static Boolean terminal;   // calculé une seule fois

    // ------------------------------------------------------------------

    /** Vrai terminal : la commande "stty size" donne "lignes colonnes". */
    private static int[] tailleTerminal() {
        try {
            Process p = new ProcessBuilder("sh", "-c", "stty size < /dev/tty")
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            String sortie = new String(p.getInputStream().readAllBytes()).trim();
            p.waitFor();
            String[] m = sortie.split("\\s+");
            if (m.length == 2) {
                int lignes = Integer.parseInt(m[0]);
                int colonnes = Integer.parseInt(m[1]);
                if (lignes > 0 && colonnes > 0) return new int[]{colonnes, lignes};
            }
        } catch (Exception e) {
            // pas de terminal (IntelliJ, Windows...)
        }
        return null;
    }

    private static int[] tailleEnvironnement() {
        try {
            int c = Integer.parseInt(System.getenv("COLUMNS"));
            int l = Integer.parseInt(System.getenv("LINES"));
            if (c > 0 && l > 0) return new int[]{c, l};
        } catch (Exception e) {
            // variables absentes
        }
        return null;
    }

    /** Terminal Windows (PowerShell, cmd, Windows Terminal) : taille réelle de la fenêtre. */
    private static int[] tailleWindows() {
        try {
            if (!System.getProperty("os.name").toLowerCase().contains("win")) return null;
            java.io.Console c = System.console();
            if (c == null || !c.isTerminal()) return null;   // console IntelliJ : on ne passe pas ici
            Process p = new ProcessBuilder("powershell", "-NoProfile", "-Command",
                    "$s=$Host.UI.RawUI.WindowSize; \"$($s.Width) $($s.Height)\"")
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            String sortie = new String(p.getInputStream().readAllBytes()).trim();
            p.waitFor();
            String[] m = sortie.split("\\s+");
            if (m.length == 2) {
                int colonnes = Integer.parseInt(m[0]);
                int lignes = Integer.parseInt(m[1]);
                if (lignes > 0 && colonnes > 0) return new int[]{colonnes, lignes};
            }
        } catch (Throwable e) {
            // pas de terminal Windows
        }
        return null;
    }

    /** Estimation pour la console d'IntelliJ. */
    private static int[] tailleIntelliJ() {
        if (estimationIntelliJ != null) return estimationIntelliJ;
        try {
            System.setProperty("apple.awt.UIElement", "true");   // pas d'icône Java dans le Dock
            if (GraphicsEnvironment.isHeadless()) return null;
            Rectangle zone = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();

            double[] police = policeConsole();          // {taille, interligne}
            double largeurCar = police[0] * 0.6;        // JetBrains Mono : 0,6 em par caractère
            double hauteurLigne = police[0] * 1.32 * police[1];

            int colonnes = (int) ((zone.width - MARGE_LARGEUR_PX) / largeurCar);
            int lignes = (int) ((zone.height - MARGE_HAUTEUR_PX) / hauteurLigne);
            estimationIntelliJ = new int[]{colonnes, lignes};
            return estimationIntelliJ;
        } catch (Throwable e) {
            return null;
        }
    }

    /** Taille et interligne de la police de la console d'IntelliJ (13 et 1,2 par défaut). */
    private static double[] policeConsole() {
        double taille = 13, interligne = 1.2;
        File options = dossierOptionsIntelliJ();
        if (options != null) {
            // la police de la console, sinon celle de l'éditeur
            for (String nom : new String[]{"editor-font.xml", "console-font.xml"}) {
                try {
                    String xml = Files.readString(new File(options, nom).toPath());
                    Double t = valeur(xml, "FONT_SIZE_2D");
                    if (t == null) t = valeur(xml, "FONT_SIZE");
                    Double i = valeur(xml, "LINE_SPACING");
                    if (t != null) taille = t;
                    if (i != null) interligne = i;
                } catch (Exception e) {
                    // fichier absent : on garde les valeurs par défaut
                }
            }
        }
        return new double[]{taille, interligne};
    }

    private static Double valeur(String xml, String option) {
        Matcher m = Pattern.compile("name=\"" + option + "\"\\s+value=\"([0-9.]+)\"").matcher(xml);
        return m.find() ? Double.parseDouble(m.group(1)) : null;
    }

    /** Dossier des réglages de la version d'IntelliJ la plus récente (Mac, Windows ou Linux). */
    private static File dossierOptionsIntelliJ() {
        String maison = System.getProperty("user.home");
        String appdata = System.getenv("APPDATA");
        File[] racines = {
                new File(maison, "Library/Application Support/JetBrains"),
                appdata != null ? new File(appdata, "JetBrains") : null,
                new File(maison, ".config/JetBrains")
        };
        File meilleur = null;
        for (File racine : racines) {
            if (racine == null) continue;
            File[] versions = racine.listFiles((d, n) -> n.startsWith("IntelliJIdea") || n.startsWith("IdeaIC"));
            if (versions == null) continue;
            for (File v : versions) {
                File opt = new File(v, "options");
                if (opt.isDirectory() && (meilleur == null || opt.lastModified() > meilleur.lastModified())) {
                    meilleur = opt;
                }
            }
        }
        return meilleur;
    }
}
