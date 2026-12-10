package vue;

/**
 * Grand dessin de l'écran d'accueil : une piste avec un skieur et des sapins à gauche,
 * le titre et le menu au milieu, un chalet avec sa terrasse à droite.
 *
 * Le dessin s'adapte à la taille de l'écran, détectée automatiquement (voir Ecran).
 */
public class SceneAccueil {

    // taille du chalet (voir dessinerChalet)
    private static final int CHALET_LARGEUR = 36;
    private static final int CHALET_HAUTEUR = 20;

    // dimensions calculées à chaque affichage
    private static int W, H, SOL, hautPiste, finPiste;
    private static double pente;
    private static int chaletX, chaletY;
    private static int titreX1, titreX2, titreY2, cadreX1, cadreX2, cadreY1, cadreY2;
    private static int[] fondX, fondHaut;     // sommets des montagnes du fond

    /** Colonne où se trouve la piste à la ligne y. */
    private static int piste(int y) {
        return 2 + (int) Math.round((y - hautPiste) * pente);
    }

    /** Construit le dessin de l'accueil à la taille de l'écran (voir Console.dimensions). */
    public static Toile construire(String titre, String[][] options, int selection) {
        W = Console.LARGEUR;
        H = Console.HAUTEUR - 2;            // 1 ligne pour les messages, 1 pour la saisie
        SOL = H - 1;

        // le chalet est collé au bord droit, posé sur le sol
        chaletX = W - CHALET_LARGEUR - 1;
        chaletY = SOL - CHALET_HAUTEUR;

        // la piste part d'en haut à gauche et arrive au sol vers 55 % de la largeur,
        // en laissant ~30 colonnes pour la terrasse devant le chalet
        hautPiste = Math.max(6, H * 3 / 10);
        finPiste = Math.min(W * 55 / 100, chaletX + 3 - 30);
        pente = (double) (finPiste - 2) / (SOL - 1 - hautPiste);

        Toile t = new Toile(W, H);
        dessinerMontagnesDuFond(t);
        dessinerMontagne(t);
        dessinerSapins(t);
        dessinerSkieur(t, basDuMenu(options.length));
        dessinerTerrasse(t);
        dessinerChalet(t, chaletX, chaletY);   // après la terrasse : le mur passe devant
        dessinerTitreEtMenu(t, titre, options, selection);
        dessinerFlocons(t);
        for (int x = 0; x < W; x++) t.poser(x, SOL, '~', Console.BLANC);   // le sol
        return t;
    }

    // ------------------------------------------------------------------
    //  La montagne, les sapins, le skieur
    // ------------------------------------------------------------------

    /** Des montagnes plus loin, derrière la piste, avec de la neige sur les sommets. */
    private static void dessinerMontagnesDuFond(Toile t) {
        // deux sommets assez à gauche : leurs pentes disparaissent derrière la piste
        fondX = new int[]{finPiste * 7 / 100 + 1, finPiste * 21 / 100};
        fondHaut = new int[]{Math.max(1, hautPiste - 6), Math.max(1, hautPiste - 4)};
        for (int p = 0; p < fondX.length; p++) {           // de la plus lointaine à la plus proche
            int cx = fondX[p], haut = fondHaut[p];
            for (int y = haut; y < SOL; y++) {
                int d = y - haut;
                int gauche = cx - d, droite = cx + 1 + d;
                // on efface l'intérieur pour cacher les montagnes de derrière
                for (int x = gauche + 1; x < droite; x++) {
                    char neige = d == 0 ? ' ' : (d <= 2 ? ((x + y) % 2 == 0 ? ':' : '.') : ' ');
                    t.poser(x, y, neige, Console.BLANC);
                }
                if (d == 0) {
                    t.dessiner(cx, y, Console.BLANC + Console.GRAS, "/\\");
                } else {
                    t.poser(gauche, y, '/', Console.BLEU + Console.GRAS);
                    t.poser(droite, y, '\\', Console.BLEU + Console.GRAS);
                    if (d == 3) {                              // bas de la neige, en dents
                        for (int x = gauche + 1; x < droite; x++) t.poser(x, y, (x % 3 == 0) ? ' ' : '~', Console.BLANC);
                    }
                }
            }
        }
    }

    /** true si la case (x, y) est dans une montagne du fond. */
    private static boolean dansLeFond(int x, int y) {
        for (int p = 0; p < fondX.length; p++) {
            int d = y - fondHaut[p];
            if (d >= -1 && x >= fondX[p] - d - 1 && x <= fondX[p] + d + 2) return true;
        }
        return false;
    }

    private static void dessinerMontagne(Toile t) {
        // la grande montagne passe devant celles du fond : on vide sa surface
        for (int y = hautPiste - 1; y < SOL; y++) {
            for (int x = 0; x <= piste(Math.max(y, hautPiste)) + 1; x++) t.poser(x, y, ' ', "");
        }
        t.dessiner(1, hautPiste - 1, Console.BLANC, " _");
        t.poser(1, hautPiste, '/', Console.BLANC);
        t.poser(0, hautPiste + 1, '/', Console.BLANC);
        for (int y = hautPiste; y < SOL; y++) {
            int bord = piste(y);
            // hachures de neige en zigzag sous la pente (une ligne sur deux)
            if (y % 2 == 0) {
                for (int x = 0; x < bord; x++) {
                    if (y == hautPiste && x < 2) continue;
                    int m = Math.floorMod(x + y, 4);
                    if (m == 0) t.poser(x, y, '\\', Console.BLEU);
                    else if (m == 2) t.poser(x, y, '/', Console.BLEU);
                }
            }
            // la ligne de la pente : un '\' puis des '_' jusqu'à la ligne suivante
            int suivant = Math.max(bord + 1, Math.min(piste(y + 1), finPiste + 2));
            t.poser(bord, y, '\\', Console.BLANC);
            for (int x = bord + 1; x < suivant; x++) t.poser(x, y, '_', Console.BLANC);
        }
    }

    /** Pose un sapin sous la pente, à la colonne x, le plus haut possible. */
    private static void sapinSousLaPente(Toile t, int x, int etages) {
        int haut = hautPiste + 1;
        while (piste(haut) < x + etages + 3) haut++;         // le sapin doit être sous la pente
        etages = Math.min(etages, SOL - 2 - haut);           // et ne pas dépasser le sol
        if (etages >= 2) dessinerSapin(t, x, haut, etages);
    }

    private static void dessinerSapins(Toile t) {
        int grand = Math.max(5, H / 6);
        sapinSousLaPente(t, Math.max(6, finPiste * 15 / 100), grand);
        sapinSousLaPente(t, finPiste * 40 / 100, grand);
        if (W >= 140) sapinSousLaPente(t, finPiste * 65 / 100, grand - 1);
    }

    private static void dessinerSapin(Toile t, int x, int haut, int etages) {
        String deco = "*o+*'o*+";
        t.poser(x, haut - 1, '*', Console.JAUNE + Console.GRAS);
        for (int i = 0; i < etages; i++) {
            StringBuilder sb = new StringBuilder("/");
            for (int k = 0; k < 2 * i; k++) sb.append(deco.charAt((k + i) % deco.length()));
            sb.append('\\');
            t.ecrire(x - i, haut + i, Console.VERT, sb.toString());
            // les boules en couleur
            for (int k = 0; k < 2 * i; k++) {
                char ch = sb.charAt(k + 1);
                if (ch == 'o') t.poser(x - i + 1 + k, haut + i, 'o', Console.ROUGE);
                if (ch == '+') t.poser(x - i + 1 + k, haut + i, '+', Console.JAUNE);
            }
        }
        t.ecrire(x - etages, haut + etages, Console.VERT, "/" + "_".repeat(2 * etages) + "\\");
        t.ecrire(x, haut + etages + 1, Console.JAUNE, "||");
    }

    private static void dessinerSkieur(Toile t, int basMenu) {
        // assez bas sur la pente, et toujours sous le cadre du menu pour ne pas être caché
        int y = Math.max(hautPiste + Math.max(6, (SOL - hautPiste) * 55 / 100), basMenu + 4);
        y = Math.min(y, SOL - 1);                                          // ligne des skis
        int x = piste(y);
        // un skieur en descente : penché en avant, genoux pliés, bâton vers l'arrière
        t.poser(x + 4, y - 3, 'o', Console.BLANC + Console.GRAS);              // tête
        t.dessiner(x, y - 2, Console.BLANC, " __");                            // bâton
        t.dessiner(x, y - 2, Console.ROUGE + Console.GRAS, "   /|\\");         // bras et veste
        t.dessiner(x, y - 1, Console.BLEU + Console.GRAS, "   / >");           // jambes pliées
        t.ecrire(x + 1, y, Console.JAUNE, "=====");                            // skis
    }

    // ------------------------------------------------------------------
    //  Le chalet et sa terrasse
    // ------------------------------------------------------------------

    /** Chalet de 36 x 20 caractères ; (x, y) = coin en haut à gauche (fumée comprise). */
    private static void dessinerChalet(Toile t, int x, int y) {
        // fumée
        t.dessiner(x, y + 0, Console.BLANC,
                "                         (   )",
                "                        (  )");
        // cheminée
        t.dessiner(x, y + 2, Console.ROUGE,
                "                       ___",
                "                       | |",
                "                       | |",
                "                         |");
        // toit enneigé
        t.dessiner(x, y + 3, Console.BLANC + Console.GRAS,
                "                 /\\",
                "              _/    \\_",
                "            _/        \\_",
                "          _/            \\_",
                "        _/                \\_",
                "      _/                    \\_",
                "    _/                        \\_",
                "  _/                            \\_",
                " /________________________________\\");
        // bois : planches du pignon, balcon, murs
        t.dessiner(x, y + 8, Console.JAUNE,
                "         | | | |    | | | |",
                "      |=|=|=|=|=|==|=|=|=|=|=|",
                "",
                "",
                "   |                            |",
                "   |                            |",
                "   |                            |",
                "   |                            |",
                "   |                            |",
                "   |                            |",
                "   |                            |",
                "   |___________|____|___________|");
        // fenêtres
        t.dessiner(x, y + 6, Console.CYAN,
                "                (())",
                "",
                "",
                "",
                "",
                "",
                "",
                "      ______            ______",
                "      |_||_|            |_||_|",
                "      |_||_|            |_||_|");
        // neige sur le rebord des fenêtres
        t.dessiner(x, y + 16, Console.BLANC + Console.GRAS,
                "      ~~~~~~            ~~~~~~");
        // porte
        t.dessiner(x, y + 13, Console.ROUGE,
                "               .----.",
                "               |    |",
                "               |    |",
                "               |   o|",
                "               |    |",
                "               |    |");
        // enseigne
        t.dessiner(x, y + 12, Console.JAUNE + Console.GRAS,
                "            [  CHALET  ]");
    }

    /** Un bonhomme de neige et deux cadeaux de Noël devant le chalet. */
    private static void dessinerTerrasse(Toile t) {
        int mur = chaletX + 3;                       // mur gauche du chalet
        int x = Math.max(finPiste + 2, mur - 26);    // le tout fait 23 colonnes de large
        int y = SOL - 5;

        // les cadeaux à gauche (paquet rouge et paquet vert, ruban jaune)
        t.dessiner(x, y + 3, Console.ROUGE + Console.GRAS, "|_  _|", "|_  _|");
        t.dessiner(x + 7, y + 4, Console.VERT + Console.GRAS, "|_  _|");
        t.dessiner(x + 1, y + 2, Console.JAUNE + Console.GRAS, "_\\/_");
        t.dessiner(x + 2, y + 3, Console.JAUNE + Console.GRAS, "||", "||");
        t.dessiner(x + 8, y + 3, Console.JAUNE + Console.GRAS, "_\\/_");
        t.dessiner(x + 9, y + 4, Console.JAUNE + Console.GRAS, "||");

        // le bonhomme de neige à droite
        int b = x + 14;
        t.dessiner(b, y, Console.BLEU + Console.GRAS, "  _|=|_");          // chapeau
        t.dessiner(b, y + 1, Console.BLANC + Console.GRAS,
                "  (o o)",
                "",
                "  (   )",
                " (     )");
        t.poser(b + 4, y + 1, '>', Console.JAUNE + Console.GRAS);           // nez en carotte
        t.dessiner(b, y + 2, Console.JAUNE, "\\_/   \\_/");                // bras en branches
        t.dessiner(b, y + 2, Console.ROUGE + Console.GRAS, "   ~~~");        // écharpe
        t.poser(b + 4, y + 3, '*', Console.ROUGE);                          // boutons
        t.poser(b + 4, y + 4, '*', Console.ROUGE);
    }

    // ------------------------------------------------------------------
    //  Titre, menu, flocons
    // ------------------------------------------------------------------

    /** Hauteur du cadre du menu (une ligne vide entre les options). */
    private static int hauteurMenu(int nbOptions) {
        return 2 * nbOptions + 3;
    }

    /** Ligne du haut du titre. */
    private static int hautDuTitre(int nbOptions) {
        int hautBloc = TitreBloc.HAUTEUR + 2 + hauteurMenu(nbOptions);   // titre + soulignement + cadre
        return Math.max(1, Math.min((hautPiste + 4 - hautBloc) / 2 + 1, SOL - 2 - hautBloc));
    }

    /** Dernière ligne du cadre du menu. */
    private static int basDuMenu(int nbOptions) {
        return hautDuTitre(nbOptions) + TitreBloc.HAUTEUR + 2 + hauteurMenu(nbOptions) - 1;
    }

    private static void dessinerTitreEtMenu(Toile t, String titre, String[][] options, int selection) {
        // centré entre la piste et le chalet, sans toucher le chalet ni sortir de l'écran
        int larg = TitreBloc.largeur(titre);
        int centre = (finPiste / 2 + chaletX) / 2 + 4;
        centre = Math.min(centre, chaletX - larg / 2 - 3);
        centre = Math.max(centre, larg / 2 + 1);
        int haut = TitreBloc.HAUTEUR;

        int largCadre = 40;
        int hautCadre = hauteurMenu(options.length);
        int y0 = hautDuTitre(options.length);

        int x0 = centre - larg / 2;
        for (int yy = y0 - 1; yy <= y0 + haut; yy++) {          // le titre passe devant le décor
            for (int xx = x0 - 2; xx < x0 + larg + 2; xx++) t.poser(xx, yy, ' ', "");
        }
        TitreBloc.dessiner(t, x0, y0, titre);
        t.ecrire(x0 - 2, y0 + haut, Console.CYAN, "~".repeat(larg + 4));

        // le cadre est centré sur l'écran, sans toucher le chalet
        int y = y0 + haut + 2;
        int droite = chaletX - 2;
        int xc = Math.max(0, Math.min((W - largCadre) / 2, droite - largCadre));
        String bord = "+" + "=".repeat(largCadre - 2) + "+";
        String vide = "|" + " ".repeat(largCadre - 2) + "|";
        t.ecrire(xc, y, Console.CYAN + Console.GRAS, bord);
        t.ecrire(xc, ++y, Console.CYAN + Console.GRAS, vide);
        for (int i = 0; i < options.length; i++) {
            String[] opt = options[i];
            t.ecrire(xc, ++y, Console.CYAN + Console.GRAS, vide);
            if (i == selection) {
                // la ligne choisie est surlignée sur toute la largeur du cadre
                String texte = ">  " + opt[0] + ".  " + opt[1] + "  <";
                int m = (largCadre - 2 - texte.length()) / 2;
                String ligne = " ".repeat(m) + texte + " ".repeat(largCadre - 2 - m - texte.length());
                t.ecrire(xc + 1, y, Console.SURLIGNE, ligne);
            } else {
                String texte = opt[0] + ".  " + opt[1];
                int xt = xc + 1 + (largCadre - 2 - texte.length()) / 2;
                String coul = i == options.length - 1 ? Console.ROUGE : Console.JAUNE;
                t.ecrire(xt, y, coul + Console.GRAS, opt[0] + ".");
                t.ecrire(xt + opt[0].length() + 3, y, Console.BLANC + Console.GRAS, opt[1]);
            }
            t.ecrire(xc, ++y, Console.CYAN + Console.GRAS, vide);
        }
        t.ecrire(xc, ++y, Console.CYAN + Console.GRAS, bord);
        y--;
        titreX1 = x0 - 3;
        titreX2 = x0 + larg + 3;
        titreY2 = y0 + haut + 1;
        cadreX1 = xc - 3;
        cadreX2 = xc + largCadre + 2;
        cadreY1 = y0 + haut + 1;
        cadreY2 = y + 2;
    }

    /** true si la case (x, y) est dans le ciel, loin des dessins. */
    private static boolean dansLeCiel(int x, int y) {
        if (y >= hautPiste - 1 && x < piste(y) + 4) return false;      // montagne
        if (dansLeFond(x, y)) return false;                             // montagnes du fond
        if (x >= chaletX && y >= chaletY + 2                              // chalet : sous le toit
                && y >= chaletY + 2 + (int) (Math.abs(x - (chaletX + 17.5)) / 2)) return false;
        if (x >= chaletX + 21 && x <= chaletX + 31 && y <= chaletY + 3
                && y >= chaletY - 1) return false;                        // fumée et cheminée
        if (x >= titreX1 && x <= titreX2 && y <= titreY2) return false;                 // titre
        if (x >= cadreX1 && x <= cadreX2 && y >= cadreY1 && y <= cadreY2) return false; // menu
        return y < SOL - 1;
    }

    private static void dessinerFlocons(Toile t) {
        // flocons placés "au hasard" mais toujours au même endroit (graine fixe)
        java.util.Random hasard = new java.util.Random(2026);
        int nombre = W * H / 6;                   // beaucoup de flocons
        for (int i = 0; i < nombre; i++) {
            int x = hasard.nextInt(W);
            int y = hasard.nextInt(H);
            if (dansLeCiel(x, y) && t.estVide(x, y) && t.estVide(x - 1, y) && t.estVide(x + 1, y)
                    && t.estVide(x, y - 1) && t.estVide(x, y + 1)) {
                t.poser(x, y, "*.+.*.".charAt(i % 6), Console.BLANC);
            }
        }
    }
}
