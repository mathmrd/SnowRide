package controleur;

import modele.*;
import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * SnowRide - Gestion d'un domaine skiable
 * Projet Théorie des Graphes - ING2 - 2026/2027
 * Point d'entrée du programme : lance le menu utilisateur (borne interactive).
 */
public class Main {

    public static final String NOM_STATION = "SNOW RIDE";


    // taille de l'ecran en caracteres, 0 = on la detecte tout seul
    // (changer seulement si on veut forcer une taille)

    public static final int LARGEUR_ECRAN = 0;
    public static final int HAUTEUR_ECRAN = 0;

    /**
     * Charge le domaine puis lance le menu principal.
     * @param args pas utilise
     * @throws IOException si le fichier du domaine est introuvable
     */
    public static void main(String[] args) throws IOException{
        Domaine domaine = new Domaine("src/donnees/AURON.txt");
        new MenuUtilisateur(domaine).lancer();
    }
}



