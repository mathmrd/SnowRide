    /**
 * SnowRide - Gestion d'un domaine skiable
 * Projet Théorie des Graphes - ING2 - 2026/2027
@ * Point d'entrée du programme : lance le menu utilisateur (borne interactive).
 */
public class Main {

    /** Nom dzszsdqzdqsdzqdqsdqzdqsdqzdqsde la station : remplace "TITRE" par le nom de ta station. */
    public static final String NOM_STATION = "SNOW RIDE";

    /**
     * Taille de l'écran (en caractères) : 0 = détection automatique.
     * Mets d'autres valeurs seulement si tu veux forcer une taille précise.
     */
    public static final int LARGEUR_ECRAN = 0;
    public static final int HAUTEUR_ECRAN = 0;

    public static void main(String[] args) {
        new MenuUtilisateur().lancer();
    }
}
