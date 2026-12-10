package vue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Outils d'affichage pour la console, sur Mac, Linux et Windows :
 *   1. couleurs et texte ;
 *   2. écran unique qui s'efface ;
 *   3. cadres de menu ;
 *   4. lecture du clavier ;
 *   5. partie spéciale Windows (taille de la fenêtre et touches).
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
        invite(invite);
        StringBuilder mdp = new StringBuilder();
        while (true) {
            Clavier.Touche t = Clavier.lire();         // touche par touche, sans écho
            if (t == Clavier.Touche.ENTREE || t == Clavier.Touche.FIN) break;
            if (t == Clavier.Touche.RETOUR) {
                if (mdp.length() > 0) {
                    mdp.setLength(mdp.length() - 1);
                    System.out.print("\b \b");
                }
            } else if (Clavier.caractere >= ' ') {     // une lettre ou un chiffre (pas une flèche)
                mdp.append(Clavier.caractere);
                System.out.print('*');
            }
            System.out.flush();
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

    // ------------------------------------------------------------------
    //  5. Partie spéciale Windows
    // ------------------------------------------------------------------
    //
    //  Sous Windows, Java ne sait pas lire une touche seule ni connaître
    //  la taille de la fenêtre. On lance donc un petit script PowerShell
    //  qui tourne en arrière-plan dans la même fenêtre et nous envoie
    //  une ligne de texte à chaque événement :
    //      "TAILLE 120 30"   la fenêtre fait 120 colonnes et 30 lignes
    //      "HAUT" / "BAS"    une flèche
    //      "ENTREE" / "RETOUR"
    //      "CAR 65"          un caractère (65 = 'A')

    private static final String SCRIPT_POWERSHELL = String.join("\n",
            "$ErrorActionPreference = 'Stop'",
            "try {",
            "  $avant = ''",
            "  while ($true) {",
            "    $s = $Host.UI.RawUI.WindowSize",                      // taille de la fenêtre
            "    $taille = \"TAILLE $($s.Width) $($s.Height)\"",
            "    if ($taille -ne $avant) { [Console]::Out.WriteLine($taille); $avant = $taille }",
            "    while ([Console]::KeyAvailable) {",                    // une touche a été tapée
            "      $k = [Console]::ReadKey($true)",
            "      if     ($k.Key -eq 'UpArrow')   { [Console]::Out.WriteLine('HAUT') }",
            "      elseif ($k.Key -eq 'DownArrow') { [Console]::Out.WriteLine('BAS') }",
            "      elseif ($k.Key -eq 'Enter')     { [Console]::Out.WriteLine('ENTREE') }",
            "      elseif ($k.Key -eq 'Backspace') { [Console]::Out.WriteLine('RETOUR') }",
            "      elseif ([int]$k.KeyChar -ne 0)  { [Console]::Out.WriteLine('CAR ' + [int]$k.KeyChar) }",
            "    }",
            "    Start-Sleep -Milliseconds 30",
            "  }",
            "} catch { [Console]::Out.WriteLine('ERREUR') }");

    private static boolean windowsDemarre = false;          // on n'essaie qu'une fois
    private static volatile boolean windowsActif = false;   // le script répond
    private static volatile int[] tailleWindows;            // {largeur, hauteur}
    private static final LinkedBlockingQueue<String> touchesWindows = new LinkedBlockingQueue<>();

    /** true si le programme tourne sous Windows. */
    public static boolean estWindows() {
        return System.getProperty("os.name").toLowerCase().startsWith("windows");
    }

    /** true si le script PowerShell fonctionne (il est lancé au premier appel). */
    public static synchronized boolean windowsActif() {
        if (!windowsDemarre) {
            windowsDemarre = true;
            demarrerPowerShell();
        }
        return windowsActif;
    }

    /** Taille de la fenêtre Windows {largeur, hauteur}, ou null si inconnue. */
    public static int[] tailleWindows() {
        return windowsActif() ? tailleWindows : null;
    }

    /** Attend la prochaine touche envoyée par PowerShell (null si le script s'arrête). */
    public static String toucheWindows() {
        try {
            return touchesWindows.take();
        } catch (InterruptedException e) {
            return null;
        }
    }

    private static void demarrerPowerShell() {
        // Dans IntelliJ il n'y a pas de vraie fenêtre de console :
        // PowerShell ouvrirait une nouvelle fenêtre noire, donc on ne le lance pas.
        if (!estWindows() || !vraieConsole()) return;
        try {
            // le script est passé encodé en Base64 (ce que demande PowerShell)
            String code = Base64.getEncoder().encodeToString(SCRIPT_POWERSHELL.getBytes(StandardCharsets.UTF_16LE));
            Process ps = new ProcessBuilder("powershell", "-NoProfile", "-EncodedCommand", code)
                    .redirectInput(ProcessBuilder.Redirect.INHERIT)    // il lit notre clavier
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            Runtime.getRuntime().addShutdownHook(new Thread(ps::destroy));   // arrêté avec le jeu

            BufferedReader sortie = new BufferedReader(new InputStreamReader(ps.getInputStream()));
            String premiere = sortie.readLine();                    // doit être "TAILLE ..."
            if (premiere == null || !premiere.startsWith("TAILLE")) {
                ps.destroy();
                return;
            }
            lireTailleWindows(premiere);
            windowsActif = true;

            // un fil d'exécution à part lit les lignes du script pendant tout le jeu
            Thread lecteur = new Thread(() -> {
                try {
                    String ligne;
                    while ((ligne = sortie.readLine()) != null) {
                        if (ligne.startsWith("TAILLE")) lireTailleWindows(ligne);
                        else touchesWindows.add(ligne);
                    }
                } catch (IOException e) {
                    // le script s'est arrêté
                }
                windowsActif = false;
                touchesWindows.add("FIN");
            });
            lecteur.setDaemon(true);      // ne bloque pas la fermeture du programme
            lecteur.start();
        } catch (IOException e) {
            windowsActif = false;         // PowerShell introuvable
        }
    }

    /** "TAILLE 120 30" -> tailleWindows = {120, 30} */
    private static void lireTailleWindows(String ligne) {
        String[] morceaux = ligne.split(" ");
        tailleWindows = new int[]{Integer.parseInt(morceaux[1]), Integer.parseInt(morceaux[2])};
    }

    /** true si le programme a une vraie fenêtre de console (et pas la console d'IntelliJ). */
    private static boolean vraieConsole() {
        java.io.Console console = System.console();
        if (console == null) return false;
        try {   // depuis Java 22, il faut en plus demander isTerminal()
            return (Boolean) java.io.Console.class.getMethod("isTerminal").invoke(console);
        } catch (Exception e) {
            return true;  // Java plus ancien : console != null suffit
        }
    }
}
