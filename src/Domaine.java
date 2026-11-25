import java.io.File;
import java.io.IOException;
import java.util.*;

public class Domaine {
    private String nomStation;
    private HashMap<Integer, Sommet> l_sommets;
    private List<Troncon> l_troncons; // contient les piste et les remonte

    public Domaine(String ficName) throws IOException {
        l_sommets = new HashMap<>();
        l_troncons = new ArrayList<>();

        File fichier = new File(ficName);
        Scanner scanner = new Scanner(fichier);

        // nom de la station
        this.nomStation = scanner.nextLine();

        // lecture des sommets
        int nbSommets = Integer.parseInt(scanner.nextLine());
        for (int i = 0; i < nbSommets; i++) {
            String[] parties = scanner.nextLine().split(";");
            int idSommet = Integer.parseInt(parties[0]);
            String nomSommet = parties[1];

            Sommet s = new Sommet(idSommet, nomSommet);
            l_sommets.put(idSommet, s);
        }

        // lecture des piste
        int nbPistes = Integer.parseInt(scanner.nextLine());
        for (int i = 0; i < nbPistes; i++) {
            String[] parties = scanner.nextLine().split(";");
            int idDep = Integer.parseInt(parties[0]);
            int idArr = Integer.parseInt(parties[1]);
            int idTroncon = Integer.parseInt(parties[2]);
            String nomPiste = parties[3];
            int couleur = Integer.parseInt(parties[4]);
            int longueur = Integer.parseInt(parties[5]);

            Sommet depart = l_sommets.get(idDep);
            Sommet arriver = l_sommets.get(idArr);

            Piste p = new Piste(longueur, couleur, nomPiste, idTroncon, depart, arriver);
            l_troncons.add(p);
        }

        // lecture des remontee
        int nbRemontees = Integer.parseInt(scanner.nextLine());
        for (int i = 0; i < nbRemontees; i++) {
            String[] parties = scanner.nextLine().split(";");
            int idDep = Integer.parseInt(parties[0]);
            int idArr = Integer.parseInt(parties[1]);
            int idTroncon = Integer.parseInt(parties[2]);
            String nomRemonte = parties[3];
            int type = Integer.parseInt(parties[4]);
            int capacite = Integer.parseInt(parties[5]);

            Sommet depart = l_sommets.get(idDep);
            Sommet arriver = l_sommets.get(idArr);

            Remonte r = new Remonte(capacite, type, nomRemonte, idTroncon, depart, arriver);
            l_troncons.add(r);
        }

        scanner.close();
    }
}