

public class Piste extends Troncon{

    private int  longueur;
    private int couleur; //0 = NOIR | 1 = ROUGE | 2 = BLEU | 3 = VERT

    public Piste(int longueur, int couleur, String nom, int id, Sommet depart, Sommet arriver ){
        super(nom, id, depart, arriver);
        this.longueur = longueur;
        this.couleur = couleur;

    }

}
