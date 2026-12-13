package modele;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.io.FileWriter;
import java.io.PrintWriter;


/**
 * Le domaine skiable = notre graphe.
 * Il contient les sommets (dans une HashMap, cle = id) et tous les troncons (pistes + remontees).
 * Il est charge depuis un fichier texte (voir le constructeur pour le format).
 */
public class Domaine {
    private String nomStation;
    private String fichier;   // le fichier d'ou vient le domaine, pour sauvegarder dedans
    private HashMap<Integer, Sommet> l_sommets;
    private List<Troncon> l_troncons; // contient les pistes et les remontées

    /**
     * Lit le fichier du domaine. Format :
     * ligne 1 le nom de la station, puis le nb de sommets et une ligne "id;nom" par sommet,
     * puis le nb de pistes et "depart;arrivee;id;nom;couleur;longueur;ouvert",
     * puis le nb de remontees et "depart;arrivee;id;nom;type;capacite;ouvert".
     * La colonne ouvert (1 ou 0) est pas obligatoire.
     * @param ficName chemin du fichier, ex "src/donnees/AURON.txt"
     * @throws IOException si on arrive pas a lire le fichier
     */
    public Domaine(String ficName) throws IOException {
        l_sommets = new HashMap<>();
        l_troncons = new ArrayList<>();
        this.fichier = ficName;

        File fichier = new File(ficName);
        Scanner scanner = new Scanner(fichier);

        // nom de la station
        this.nomStation = scanner.nextLine().trim();

        // lecture des sommets
        int nbSommets = Integer.parseInt(scanner.nextLine().trim());
        for (int i = 0; i < nbSommets; i++) {
            String[] parties = scanner.nextLine().split(";");
            int idSommet = Integer.parseInt(parties[0].trim());
            String nomSommet = parties[1].trim();

            Sommet s = new Sommet(idSommet, nomSommet);
            l_sommets.put(idSommet, s);
        }

        // lecture des pistes
        int nbPistes = Integer.parseInt(scanner.nextLine().trim());
        for (int i = 0; i < nbPistes; i++) {
            String[] parties = scanner.nextLine().split(";");
            int idDep = Integer.parseInt(parties[0].trim());
            int idArr = Integer.parseInt(parties[1].trim());
            int idTroncon = Integer.parseInt(parties[2].trim());
            String nomPiste = parties[3].trim();
            int couleur = Integer.parseInt(parties[4].trim());
            int longueur = Integer.parseInt(parties[5].trim());

            Sommet depart = l_sommets.get(idDep);
            Sommet arriver = l_sommets.get(idArr);

            Piste p = new Piste(longueur, couleur, nomPiste, idTroncon, depart, arriver);
            // 7e colonne facultative : 0 = fermee, 1 = ouverte
            if (parties.length > 6 && parties[6].trim().equals("0")) {
                p.change_ouvert();
            }
            l_troncons.add(p);
        }

        // lecture des remontées
        int nbRemontees = Integer.parseInt(scanner.nextLine().trim());
        for (int i = 0; i < nbRemontees; i++) {
            String[] parties = scanner.nextLine().split(";");
            int idDep = Integer.parseInt(parties[0].trim());
            int idArr = Integer.parseInt(parties[1].trim());
            int idTroncon = Integer.parseInt(parties[2].trim());
            String nomRemonte = parties[3].trim();
            int type = Integer.parseInt(parties[4].trim());
            int capacite = Integer.parseInt(parties[5].trim());

            Sommet depart = l_sommets.get(idDep);
            Sommet arriver = l_sommets.get(idArr);

            Remonte r = new Remonte(capacite, type, nomRemonte, idTroncon, depart, arriver);
            // 7e colonne facultative : 0 = fermee, 1 = ouverte
            if (parties.length > 6 && parties[6].trim().equals("0")) {
                r.change_ouvert();
            }
            l_troncons.add(r);
        }

        scanner.close();
    }

    /** @return le nom de la station */
    public String getNomStation() {
        return nomStation;
    }

    /** @return les sommets, rangés par leur id */
    public HashMap<Integer, Sommet> getSommets() {
        return l_sommets;
    }

    /** @return seulement les pistes du domaine */
    public List<Piste> getPistes() {
        List<Piste> pistes = new ArrayList<>();
        for (Troncon t : l_troncons) {
            if (t instanceof Piste) {
                pistes.add((Piste) t);
            }
        }
        return pistes;
    }

    /** Toutes les pistes et remontées ensemble. */
    public List<Troncon> getTroncons() {
        return l_troncons;
    }

    /** @return seulement les remontees du domaine */
    public List<Remonte> getRemontees() {
        List<Remonte> remontees = new ArrayList<>();
        for (Troncon t : l_troncons) {
            if (t instanceof Remonte) {
                remontees.add((Remonte) t);
            }
        }
        return remontees;
    }

    /**
     * Reecrit le fichier d'ou on a charge le domaine, avec l'etat actuel
     * (pour garder les ouvertures/fermetures meme apres avoir quitte).
     * @throws IOException si l'ecriture rate
     */
    public void sauvegarde() throws IOException {

        PrintWriter ecrivain = new PrintWriter(new FileWriter(fichier));

        // nom de la station
        ecrivain.println(nomStation);

        // sommets : id;nom
        ecrivain.println(l_sommets.size());
        for (Sommet s : l_sommets.values()) {
            ecrivain.printf("%d;%s%n", s.id, s.nom);
        }

        // pistes : depart;arrivee;id;nom;couleur;longueur;ouvert(1/0)
        List<Piste> pistes = getPistes();
        ecrivain.println(pistes.size());
        for (Piste p : pistes) {
            int ouvert = p.is_ouvert() ? 1 : 0;
            ecrivain.printf("%d;%d;%d;%s;%d;%d;%d%n",
                    p.getDepart().id, p.getArriver().id, p.getId(),
                    p.getNom(), p.getCouleur(), p.getLongueur(), ouvert);
        }

        // remontees : depart;arrivee;id;nom;type;capacite;ouvert(1/0)
        List<Remonte> remontees = getRemontees();
        ecrivain.println(remontees.size());
        for (Remonte r : remontees) {
            int ouvert = r.is_ouvert() ? 1 : 0;
            ecrivain.printf("%d;%d;%d;%s;%d;%d;%d%n",
                    r.getDepart().id, r.getArriver().id, r.getId(),
                    r.getNom(), r.getType(), r.getCapacite(), ouvert);
        }

        ecrivain.close();
    }


}