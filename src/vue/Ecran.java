package vue;

import controleur.*;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.io.File;
import java.nio.file.Files;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Trouve la taille de l'ecran en caracteres. On essaie dans cet ordre :
 * 1. les valeurs mises dans Main (si c'est pas 0)
 * 2. un vrai terminal avec "stty size" (ou PowerShell sous Windows)
 * 3. les variables COLUMNS / LINES
 * 4. dans IntelliJ on estime avec la taille de l'ecran et la police de la console
 *    (en supposant que la fenetre Run est agrandie au max)
 * 5. sinon 120 x 30
 */
public class Ecran {

    // place que prend IntelliJ autour de la console (barres, marges), en pixels
    private static final int MARGE_LARGEUR_PX = 120;
    private static final int MARGE_HAUTEUR_PX = 170;

    private static int[] estimationIntelliJ;   // on la calcule qu'une fois

    /** @return {largeur, hauteur} de l'ecran en caracteres */
    public static int[] taille() {
        if (Main.LARGEUR_ECRAN > 0 && Main.HAUTEUR_ECRAN > 0) {
            return new int[]{Main.LARGEUR_ECRAN, Main.HAUTEUR_ECRAN};
        }
        int[] t = Console.estWindows() ? Console.tailleWindows() : tailleTerminal();
        if (t == null) t = tailleEnvironnement();
        if (t == null) t = tailleIntelliJ();
        if (t == null) t = new int[]{120, 30};
        return t;
    }

    /** @return true si on est dans un vrai terminal (qui sait s'effacer) */
    public static boolean estUnTerminal() {
        if (terminal == null) {
            terminal = Console.estWindows() ? Console.windowsActif() : tailleTerminal() != null;
        }
        return terminal;
    }

    private static Boolean terminal;   // on le calcule qu'une fois


    /** @return la taille donnee par "stty size" (qui renvoie "lignes colonnes"), ou null */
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
            // pas de terminal (IntelliJ, Windows)
        }
        return null;
    }

    private static int[] tailleEnvironnement() {
        try {
            int c = Integer.parseInt(System.getenv("COLUMNS"));
            int l = Integer.parseInt(System.getenv("LINES"));
            if (c > 0 && l > 0) return new int[]{c, l};
        } catch (Exception e) {
            // les variables existent pas
        }
        return null;
    }

    /** @return la taille estimee pour la console d'IntelliJ */
    private static int[] tailleIntelliJ() {
        if (estimationIntelliJ != null) return estimationIntelliJ;
        try {
            System.setProperty("apple.awt.UIElement", "true");   // pour pas avoir l'icone Java dans le Dock
            if (GraphicsEnvironment.isHeadless()) return null;
            Rectangle zone = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();

            double[] police = policeConsole();          // {taille, interligne}
            double largeurCar = police[0] * 0.6;        // avec JetBrains Mono un caractere fait 0,6 fois la taille
            double hauteurLigne = police[0] * 1.32 * police[1];

            int colonnes = (int) ((zone.width - MARGE_LARGEUR_PX) / largeurCar);
            int lignes = (int) ((zone.height - MARGE_HAUTEUR_PX) / hauteurLigne);
            estimationIntelliJ = new int[]{colonnes, lignes};
            return estimationIntelliJ;
        } catch (Throwable e) {
            return null;
        }
    }

    /** @return {taille, interligne} de la police de la console d'IntelliJ (13 et 1,2 par defaut) */
    private static double[] policeConsole() {
        double taille = 13, interligne = 1.2;
        File options = dossierOptionsIntelliJ();
        if (options != null) {
            // police de la console, sinon celle de l'editeur
            for (String nom : new String[]{"editor-font.xml", "console-font.xml"}) {
                try {
                    String xml = Files.readString(new File(options, nom).toPath());
                    Double t = valeur(xml, "FONT_SIZE_2D");
                    if (t == null) t = valeur(xml, "FONT_SIZE");
                    Double i = valeur(xml, "LINE_SPACING");
                    if (t != null) taille = t;
                    if (i != null) interligne = i;
                } catch (Exception e) {
                    // pas de fichier, on garde les valeurs par defaut
                }
            }
        }
        return new double[]{taille, interligne};
    }

    private static Double valeur(String xml, String option) {
        Matcher m = Pattern.compile("name=\"" + option + "\"\\s+value=\"([0-9.]+)\"").matcher(xml);
        return m.find() ? Double.parseDouble(m.group(1)) : null;
    }

    /** @return le dossier des reglages du IntelliJ le plus recent (Mac, Windows ou Linux) */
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
