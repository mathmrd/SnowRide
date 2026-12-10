package controleur;

import modele.*;
import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * SnowRide - Gestion d'un domaine skiable
 * Projet Théorie des Graphes - ING2 - 2026/2027
@ * Point d'entrée du programme : lance le menu utilisateur (borne interactive).
 */
public class Main {

    // ne pas effacer le code suivant merci !!!!!!!!!!!!!!!!
    //!!!!!!!!!!!!!!!!!!!
/*
    public static void main(String[] args) throws IOException {
        Domaine domaine = new Domaine("src/AURON.txt");

        System.out.println("=== STATION : " + domaine.getNomStation() + " ===");

        System.out.println("\n=== SOMMETS (" + domaine.getSommets().size() + ") ===");
        for (Sommet s : domaine.getSommets().values()) {
            System.out.println(s);
        }

        System.out.println("\n=== PISTES (" + domaine.getPistes().size() + ") ===");
        for (Piste p : domaine.getPistes()) {
            System.out.println(p);
        }

        System.out.println("\n=== REMONTEES (" + domaine.getRemontees().size() + ") ===");
        for (Remonte r : domaine.getRemontees()) {
            System.out.println(r);
        }
    }

    //!!!!!!!!!!!!!!! si vous voulez remettre le code , enlever juste les // et mettre en  le code au dessus

            */

    //Nom AURON la station : remplace "TITRE" par le nom de ta station.

    public static final String NOM_STATION = "SNOW RIDE";


    // * Taille de l'écran (en caractères) : 0 = détection automatique.
    // * Mets d'autres valeurs seulement si tu veux forcer une taille précise.

    public static final int LARGEUR_ECRAN = 0;
    public static final int HAUTEUR_ECRAN = 0;

    public static void main(String[] args) throws IOException{
        Domaine domaine = new Domaine("src/AURON.txt");
        new MenuUtilisateur(domaine).lancer();
    }
}
    //######################################



