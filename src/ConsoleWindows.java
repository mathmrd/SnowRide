import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Support de la console Windows (PowerShell, Invite de commandes, Windows Terminal).
 *
 * Java ne sait pas lire une touche seule sous Windows ni connaître la taille de
 * la fenêtre. On lance donc en arrière-plan un petit script PowerShell qui
 * partage notre console et nous envoie, une ligne à la fois :
 *   - "TAILLE largeur hauteur" quand la fenêtre change de taille ;
 *   - "HAUT", "BAS", "ENTREE", "RETOUR" ou "CAR code" à chaque touche.
 *
 * Si ce n'est pas possible (pas de vraie console, par exemple dans IntelliJ),
 * actif() renvoie false et le programme garde le mode "une ligne à la fois".
 */
public class ConsoleWindows {

    private static final String SCRIPT = String.join("\n",
            "$ErrorActionPreference = 'Stop'",
            "try {",
            "  $null = [Console]::KeyAvailable",
            "  $ancien = ''",
            "  while ($true) {",
            "    $s = $Host.UI.RawUI.WindowSize",
            "    $t = \"TAILLE $($s.Width) $($s.Height)\"",
            "    if ($t -ne $ancien) { [Console]::Out.WriteLine($t); $ancien = $t }",
            "    while ([Console]::KeyAvailable) {",
            "      $k = [Console]::ReadKey($true)",
            "      switch ($k.Key) {",
            "        'UpArrow'   { [Console]::Out.WriteLine('HAUT') }",
            "        'DownArrow' { [Console]::Out.WriteLine('BAS') }",
            "        'Enter'     { [Console]::Out.WriteLine('ENTREE') }",
            "        'Backspace' { [Console]::Out.WriteLine('RETOUR') }",
            "        default     { if ([int]$k.KeyChar -ne 0) { [Console]::Out.WriteLine('CAR ' + [int]$k.KeyChar) } }",
            "      }",
            "    }",
            "    Start-Sleep -Milliseconds 30",
            "  }",
            "} catch { [Console]::Out.WriteLine('ERREUR') }");

    private static boolean essaye = false;
    private static volatile boolean actif = false;
    private static volatile int[] taille;
    private static final BlockingQueue<String> TOUCHES = new LinkedBlockingQueue<>();
    private static Process process;

    public static boolean estWindows() {
        return System.getProperty("os.name", "").toLowerCase().startsWith("windows");
    }

    /** true si le script PowerShell tourne et répond (lancé au premier appel). */
    public static synchronized boolean actif() {
        if (!essaye) {
            essaye = true;
            demarrer();
        }
        return actif;
    }

    /** Taille de la fenêtre {largeur, hauteur}, ou null si inconnue. */
    public static int[] taille() {
        return actif() ? taille : null;
    }

    /** Attend la prochaine touche : "HAUT", "BAS", "ENTREE", "RETOUR", "CAR code" ou null (fin). */
    public static String touche() {
        try {
            while (actif) {
                String t = TOUCHES.poll(200, TimeUnit.MILLISECONDS);
                if (t != null) return t;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return null;
    }

    private static void demarrer() {
        if (!estWindows() || !consoleInteractive()) return;
        try {
            String encode = Base64.getEncoder().encodeToString(SCRIPT.getBytes(StandardCharsets.UTF_16LE));
            process = new ProcessBuilder("powershell", "-NoProfile", "-NonInteractive",
                    "-ExecutionPolicy", "Bypass", "-EncodedCommand", encode)
                    .redirectInput(ProcessBuilder.Redirect.INHERIT)    // il lit le clavier de notre console
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            Runtime.getRuntime().addShutdownHook(new Thread(() -> process.destroy()));

            BufferedReader sortie = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.US_ASCII));
            String premiere = sortie.readLine();               // la taille, ou ERREUR
            if (premiere == null || !premiere.startsWith("TAILLE")) {
                process.destroy();
                return;
            }
            lireTaille(premiere);
            actif = true;

            Thread lecteur = new Thread(() -> {
                try {
                    String ligne;
                    while ((ligne = sortie.readLine()) != null) {
                        if (ligne.startsWith("TAILLE")) lireTaille(ligne);
                        else if (!ligne.equals("ERREUR")) TOUCHES.add(ligne);
                    }
                } catch (Exception e) {
                    // le script s'est arrêté
                }
                actif = false;
            });
            lecteur.setDaemon(true);
            lecteur.start();
        } catch (Exception e) {
            actif = false;     // PowerShell introuvable : mode "une ligne à la fois"
        }
    }

    private static void lireTaille(String ligne) {
        String[] m = ligne.split(" ");
        try {
            int l = Integer.parseInt(m[1]), h = Integer.parseInt(m[2]);
            if (l > 0 && h > 0) taille = new int[]{l, h};
        } catch (Exception e) {
            // ligne mal formée : on garde l'ancienne taille
        }
    }

    /**
     * true si le programme est lancé depuis une vraie console (pas IntelliJ).
     * Sans cela, PowerShell ouvrirait une nouvelle fenêtre noire.
     */
    private static boolean consoleInteractive() {
        java.io.Console c = System.console();
        if (c == null) return false;
        try {   // Java 22 et plus : System.console() existe toujours, il faut demander isTerminal()
            return (Boolean) java.io.Console.class.getMethod("isTerminal").invoke(c);
        } catch (NoSuchMethodException e) {
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
