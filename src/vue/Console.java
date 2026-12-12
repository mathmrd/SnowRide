package vue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Tout ce qui sert a afficher dans la console (Mac, Linux et Windows) :
 * les couleurs, effacer l'ecran, dessiner les cadres des menus, lire le clavier,
 * et une partie speciale pour Windows.
 */
public class Console {

    /** Taille de l'ecran en caracteres (mise a jour par dimensions()). */
    public static int LARGEUR = 100;
    public static int HAUTEUR = 30;

    /** Mettre false si la console affiche des codes bizarres a la place des couleurs. */
    public static boolean COULEURS = true;

    public static final String RESET  = "\u001B[0m";
    public static final String GRAS   = "\u001B[1m";
    public static final String ROUGE  = "\u001B[31m";
    public static final String VERT   = "\u001B[32m";
    public static final String JAUNE  = "\u001B[33m";
    public static final String BLEU   = "\u001B[34m";
    public static final String CYAN   = "\u001B[36m";
    public static final String BLANC  = "\u001B[37m";
    /** Noir sur fond cyan, pour la ligne choisie dans un menu. */
    public static final String SURLIGNE = "\u001B[1;30;46m";

    // ===== couleurs et texte =====

    /**
     * Met un texte en couleur.
     * @param couleur code couleur (ex Console.ROUGE)
     * @param texte le texte
     * @return le texte avec les codes de couleur
     */
    public static String c(String couleur, String texte) {
        return COULEURS ? couleur + texte + RESET : texte;
    }

    /**
     * @param texte un texte qui peut avoir des couleurs
     * @return sa longueur a l'ecran, sans compter les codes de couleur
     */
    public static int longueur(String texte) {
        return texte.replaceAll("\u001B\\[[0-9;]*m", "").length();
    }

    /**
     * @param texte le texte a centrer
     * @return le texte avec des espaces devant pour qu'il soit au milieu de l'ecran
     */
    public static String centrer(String texte) {
        int marge = Math.max(0, (LARGEUR - longueur(texte)) / 2);
        return " ".repeat(marge) + texte;
    }

    // les 3 sortes de messages affiches en bas de l'ecran
    public static String info(String texte)   { return c(CYAN, ">> " + texte + " <<"); }
    public static String succes(String texte) { return c(GRAS + VERT, "[OK] " + texte); }
    public static String erreur(String texte) { return c(GRAS + ROUGE, "[X] " + texte); }

    // ===== effacer et afficher l'ecran =====

    /** Relit la taille de l'ecran (a faire avant de dessiner). */
    public static void dimensions() {
        int[] t = Ecran.taille();
        LARGEUR = Math.max(100, t[0]);
        HAUTEUR = Math.max(24, t[1]);
    }

    /**
     * Efface l'ecran. Dans un terminal on envoie le code pour effacer,
     * mais IntelliJ le comprend pas donc on met plein de lignes vides.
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
     * Affiche tout un ecran : le dessin centre en hauteur puis la ligne de message.
     * La derniere ligne reste libre pour taper.
     * @param dessin la toile a afficher
     * @param message le message en bas (peut etre vide)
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
     * Dessine le cadre d'un menu sur la toile : un titre puis les options.
     * @param t la toile
     * @param x colonne du coin en haut a gauche
     * @param y ligne du coin en haut a gauche
     * @param largeur largeur du cadre
     * @param couleur couleur du cadre
     * @param titre titre du menu
     * @param options les options, chacune {touche, texte}
     * @return la hauteur du cadre
     */
    public static int cadre(Toile t, int x, int y, int largeur, String couleur, String titre, String[][] options) {
        return cadre(t, x, y, largeur, couleur, titre, options, -1);
    }

    /** Pareil mais avec la ligne "selection" en surbrillance (-1 = aucune). */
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

    /**
     * @param nbOptions nombre d'options du menu
     * @return la hauteur du cadre
     */
    public static int hauteurCadre(int nbOptions) {
        return 6 + nbOptions;
    }

    // ===== lecture du clavier =====

    /**
     * Demande a l'utilisateur de taper quelque chose sur la derniere ligne.
     * @param invite le texte affiche avant (ex "Choix")
     * @return ce qu'il a tape
     */
    public static String lire(String invite) {
        Clavier.modeBrut(false);   // la on veut voir ce qu'on tape
        invite(invite);
        String ligne = lireLigne();
        return ligne == null ? "0" : ligne;   // plus rien a lire, on fait comme si on quittait
    }

    /**
     * Saisie cachee pour le mot de passe : on affiche des etoiles a la place.
     * Dans IntelliJ on peut pas cacher donc on lit une ligne normale.
     * @param invite le texte affiche avant
     * @return le mot de passe tape
     */
    public static String lireMotDePasse(String invite) {
        if (!Ecran.estUnTerminal()) return lire(invite);
        invite(invite);
        StringBuilder mdp = new StringBuilder();
        while (true) {
            Clavier.Touche t = Clavier.lire();         // touche par touche, sans l'afficher
            if (t == Clavier.Touche.ENTREE || t == Clavier.Touche.FIN) break;
            if (t == Clavier.Touche.RETOUR) {
                if (mdp.length() > 0) {
                    mdp.setLength(mdp.length() - 1);
                    System.out.print("\b \b");
                }
            } else if (Clavier.caractere >= ' ') {     // une vraie lettre, pas une fleche
                mdp.append(Clavier.caractere);
                System.out.print('*');
            }
            System.out.flush();
        }
        Clavier.modeBrut(false);
        return mdp.toString();
    }

    /**
     * Affiche juste le texte de saisie en bas, sans rien lire.
     * @param invite le texte a afficher
     */
    public static void invite(String invite) {
        System.out.print(" ".repeat(Math.max(0, LARGEUR / 2 - 15)) + c(GRAS + BLANC, invite + " > "));
        System.out.flush();
    }

    /**
     * Lit une ligne au clavier. On lit octet par octet sans tampon
     * pour pas se melanger avec la lecture touche par touche de Clavier.
     * @return la ligne, ou null s'il y a plus rien a lire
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

    // ===== partie Windows =====
    // Sous Windows, Java sait pas lire une touche toute seule ni la taille de la fenetre.
    // Donc on lance un petit script PowerShell en fond qui nous envoie une ligne a chaque fois :
    //   "TAILLE 120 30" -> la fenetre fait 120 x 30
    //   "HAUT" / "BAS"  -> une fleche
    //   "ENTREE" / "RETOUR"
    //   "CAR 65"        -> un caractere (65 = 'A')

    private static final String SCRIPT_POWERSHELL = String.join("\n",
            "$ErrorActionPreference = 'Stop'",
            "try {",
            "  $avant = ''",
            "  while ($true) {",
            "    $s = $Host.UI.RawUI.WindowSize",                      // taille de la fenetre
            "    $taille = \"TAILLE $($s.Width) $($s.Height)\"",
            "    if ($taille -ne $avant) { [Console]::Out.WriteLine($taille); $avant = $taille }",
            "    while ([Console]::KeyAvailable) {",                    // une touche a ete tapee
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

    private static boolean windowsDemarre = false;          // on essaie qu'une seule fois
    private static volatile boolean windowsActif = false;   // true si le script repond
    private static volatile int[] tailleWindows;            // {largeur, hauteur}
    private static final LinkedBlockingQueue<String> touchesWindows = new LinkedBlockingQueue<>();

    /** @return true si on est sous Windows */
    public static boolean estWindows() {
        return System.getProperty("os.name").toLowerCase().startsWith("windows");
    }

    /** @return true si le script PowerShell marche (on le lance au premier appel) */
    public static synchronized boolean windowsActif() {
        if (!windowsDemarre) {
            windowsDemarre = true;
            demarrerPowerShell();
        }
        return windowsActif;
    }

    /** @return la taille de la fenetre {largeur, hauteur}, ou null si on sait pas */
    public static int[] tailleWindows() {
        return windowsActif() ? tailleWindows : null;
    }

    /** @return la prochaine touche envoyee par PowerShell (null si le script s'arrete) */
    public static String toucheWindows() {
        try {
            return touchesWindows.take();
        } catch (InterruptedException e) {
            return null;
        }
    }

    private static void demarrerPowerShell() {
        // dans IntelliJ y a pas de vraie console, PowerShell ouvrirait une fenetre noire en plus
        // donc on le lance pas
        if (!estWindows() || !vraieConsole()) return;
        try {
            // PowerShell veut le script encode en Base64
            String code = Base64.getEncoder().encodeToString(SCRIPT_POWERSHELL.getBytes(StandardCharsets.UTF_16LE));
            Process ps = new ProcessBuilder("powershell", "-NoProfile", "-EncodedCommand", code)
                    .redirectInput(ProcessBuilder.Redirect.INHERIT)    // il lit le meme clavier que nous
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            Runtime.getRuntime().addShutdownHook(new Thread(ps::destroy));   // on l'arrete quand le programme se ferme

            BufferedReader sortie = new BufferedReader(new InputStreamReader(ps.getInputStream()));
            String premiere = sortie.readLine();                    // la premiere ligne doit etre "TAILLE ..."
            if (premiere == null || !premiere.startsWith("TAILLE")) {
                ps.destroy();
                return;
            }
            lireTailleWindows(premiere);
            windowsActif = true;

            // un thread a part lit ce que le script envoie
            Thread lecteur = new Thread(() -> {
                try {
                    String ligne;
                    while ((ligne = sortie.readLine()) != null) {
                        if (ligne.startsWith("TAILLE")) lireTailleWindows(ligne);
                        else touchesWindows.add(ligne);
                    }
                } catch (IOException e) {
                    // le script s'est arrete
                }
                windowsActif = false;
                touchesWindows.add("FIN");
            });
            lecteur.setDaemon(true);      // pour pas empecher le programme de se fermer
            lecteur.start();
        } catch (IOException e) {
            windowsActif = false;         // PowerShell marche pas
        }
    }

    /**
     * Lit une ligne "TAILLE 120 30" et met {120, 30} dans tailleWindows.
     * @param ligne la ligne envoyee par le script
     */
    private static void lireTailleWindows(String ligne) {
        String[] morceaux = ligne.split(" ");
        tailleWindows = new int[]{Integer.parseInt(morceaux[1]), Integer.parseInt(morceaux[2])};
    }

    /** @return true si on est dans une vraie console (pas celle d'IntelliJ) */
    private static boolean vraieConsole() {
        java.io.Console console = System.console();
        if (console == null) return false;
        try {   // a partir de Java 22 il faut aussi verifier isTerminal()
            return (Boolean) java.io.Console.class.getMethod("isTerminal").invoke(console);
        } catch (Exception e) {
            return true;  // vieux Java : console != null ca suffit
        }
    }
}
