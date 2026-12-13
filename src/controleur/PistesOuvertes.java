package controleur;

import modele.*;
import vue.*;
import java.util.*;

/**
 * Pistes et remontees ouvertes, cote skieur (option 3 de l'espace skieur).
 * Deux pages : les pistes (de la plus facile a la plus dure) puis les remontees.
 * Les troncons fermes par l'admin ne sont pas affiches.
 */
public class PistesOuvertes {

    private final Domaine domaine;

    /** @param domaine le domaine dont on affiche ce qui est ouvert */
    public PistesOuvertes(Domaine domaine) {
        this.domaine = domaine;
    }

    // une piste = nom (21) + espace + couleur (6) + espace + longueur (5) + " m"
    private static final int LARG_PISTE = 36;
    // une remontee = nom (21) + espace + type (12) + espace + "capacite " + nombre (4)
    private static final int LARG_REMONTEE = 48;

    private static final String NOIR = "\u001B[1;37;100m";   // la piste noire : badge gris fonce

    /** Affiche la page des pistes ouvertes, puis celle des remontees ouvertes. */
    public void lancer() {
        pagePistes();
        pageRemontees();
    }

    // ===== page 1 : les pistes =====

    /** Page 1 : les pistes ouvertes sur 2 colonnes, de la plus facile a la plus dure. */
    private void pagePistes() {
        List<Piste> ouvertes = new ArrayList<>();
        for (Piste p : domaine.getPistes()) {
            if (p.is_ouvert()) {
                ouvertes.add(p);
            }
        }
        // du plus facile (verte = 3) au plus dur (noire = 0), puis par nom
        ouvertes.sort(Comparator.comparingInt((Piste p) -> -p.getCouleur()).thenComparing(Piste::getNom));

        int nb = ouvertes.size();
        int total = domaine.getPistes().size();
        String sousTitre = "~~  " + nb + " piste" + (nb > 1 ? "s" : "") + " ouverte" + (nb > 1 ? "s" : "")
                + " sur " + total + " : choisissez votre descente  ~~";

        // les pistes sont rangees sur 2 colonnes pour que tout tienne a l'ecran
        int lignes = Math.max(1, (nb + 1) / 2);
        int largCadre = 4 + LARG_PISTE + 4 + LARG_PISTE + 4;

        Console.dimensions();
        Toile t = new Toile(Console.LARGEUR, TitreBloc.HAUTEUR + 3 + 6 + lignes);
        entete(t, "PISTES", sousTitre);
        int x = (Console.LARGEUR - largCadre) / 2;
        int y = TitreBloc.HAUTEUR + 3;
        cadre(t, x, y, largCadre, "PISTES OUVERTES", lignes);

        if (nb == 0) {
            t.ecrire(x + 4, y + 4, Console.GRAS + Console.ROUGE, "Aucune piste ouverte pour le moment");
        }
        for (int i = 0; i < nb; i++) {
            Piste p = ouvertes.get(i);
            int colonne = i / lignes;                    // 0 = gauche, 1 = droite
            int ligne = i % lignes;
            int cx = x + 4 + colonne * (LARG_PISTE + 4);
            int cy = y + 4 + ligne;
            t.ecrire(cx, cy, Console.BLANC, String.format("%-21s", p.getNom()));
            t.ecrire(cx + 22, cy, couleurPiste(p.getCouleur()), String.format("%-6s", nomCouleur(p.getCouleur())));
            t.ecrire(cx + 29, cy, Console.CYAN, String.format("%5d m", p.getLongueur()));
        }

        Console.ecran(t, Console.info("Entree : voir les remontees ouvertes"));
        Console.lire("Entree pour continuer");
    }

    // ===== page 2 : les remontees =====

    /** Page 2 : les remontees ouvertes, rangees par type. */
    private void pageRemontees() {
        List<Remonte> ouvertes = new ArrayList<>();
        for (Remonte r : domaine.getRemontees()) {
            if (r.is_ouvert()) {
                ouvertes.add(r);
            }
        }
        ouvertes.sort(Comparator.comparingInt(Remonte::getType).thenComparing(Remonte::getNom));

        int nb = ouvertes.size();
        int total = domaine.getRemontees().size();
        String sousTitre = "~~  " + nb + " remontee" + (nb > 1 ? "s" : "") + " ouverte" + (nb > 1 ? "s" : "")
                + " sur " + total + " : bonne montee !  ~~";

        int lignes = Math.max(1, nb);
        int largCadre = 4 + LARG_REMONTEE + 4;

        Console.dimensions();
        Toile t = new Toile(Console.LARGEUR, TitreBloc.HAUTEUR + 3 + 6 + lignes);
        entete(t, "REMONTEES", sousTitre);
        int x = (Console.LARGEUR - largCadre) / 2;
        int y = TitreBloc.HAUTEUR + 3;
        cadre(t, x, y, largCadre, "REMONTEES OUVERTES", lignes);

        if (nb == 0) {
            t.ecrire(x + 4, y + 4, Console.GRAS + Console.ROUGE, "Aucune remontee ouverte pour le moment");
        }
        for (int i = 0; i < nb; i++) {
            Remonte r = ouvertes.get(i);
            int cy = y + 4 + i;
            t.ecrire(x + 4, cy, Console.BLANC, String.format("%-21s", r.getNom()));
            t.ecrire(x + 4 + 22, cy, Console.JAUNE, String.format("%-12s", nomType(r.getType())));
            t.ecrire(x + 4 + 35, cy, Console.CYAN, String.format("capacite %4d", r.getCapacite()));
        }

        Console.ecran(t, Console.info("Entree : retour a l'espace skieur"));
        Console.lire("Entree pour revenir");
    }

    // ===== dessin =====

    /**
     * Le gros titre et son sous-titre, comme sur les autres ecrans.
     * @param t la toile
     * @param titre le gros titre
     * @param sousTitre la phrase en dessous
     */
    private void entete(Toile t, String titre, String sousTitre) {
        TitreBloc.dessiner(t, (Console.LARGEUR - TitreBloc.largeur(titre)) / 2, 0, titre, TitreBloc.CYAN);
        t.ecrire((Console.LARGEUR - sousTitre.length()) / 2, TitreBloc.HAUTEUR + 1, Console.CYAN, sousTitre);
    }

    /**
     * Cadre en # comme celui des menus (Console.cadre) mais avec des lignes vides a remplir.
     * Hauteur du cadre : 6 + lignes.
     * @param t la toile
     * @param x colonne du coin en haut a gauche
     * @param y ligne du coin en haut a gauche
     * @param largeur largeur du cadre
     * @param titre titre du cadre
     * @param lignes nombre de lignes vides a laisser
     */
    private void cadre(Toile t, int x, int y, int largeur, String titre, int lignes) {
        String couleur = Console.CYAN;
        String bord = "#".repeat(largeur);
        String vide = "#" + " ".repeat(largeur - 2) + "#";
        int l = y;
        t.ecrire(x, l++, couleur, bord);
        t.ecrire(x, l, couleur, vide);
        t.ecrire(x + (largeur - titre.length()) / 2, l++, Console.GRAS + Console.BLANC, titre);
        t.ecrire(x, l++, couleur, "#" + "-".repeat(largeur - 2) + "#");
        t.ecrire(x, l++, couleur, vide);
        for (int i = 0; i < lignes; i++) {
            t.ecrire(x, l++, couleur, vide);
        }
        t.ecrire(x, l++, couleur, vide);
        t.ecrire(x, l, couleur, bord);
    }

    // ===== petits outils =====

    /**
     * @param couleur numero de la couleur
     * @return la couleur d'affichage d'une piste (0 noire, 1 rouge, 2 bleue, 3 verte)
     */
    private String couleurPiste(int couleur) {
        if (couleur == 0) return NOIR;
        if (couleur == 1) return Console.GRAS + Console.ROUGE;
        if (couleur == 2) return Console.GRAS + Console.BLEU;
        return Console.GRAS + Console.VERT;
    }

    /**
     * @param couleur numero de la couleur (0 a 3)
     * @return la couleur en mot
     */
    private String nomCouleur(int couleur) {
        if (couleur == 0) return "Noire";
        if (couleur == 1) return "Rouge";
        if (couleur == 2) return "Bleue";
        return "Verte";
    }

    /**
     * @param type numero du type (0 a 2)
     * @return le type en mot
     */
    private String nomType(int type) {
        if (type == 0) return "Telepherique";
        if (type == 1) return "Telesiege";
        return "Tire-fesse";
    }
}