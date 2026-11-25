public class Remonte extends Troncon {

    private int capacite;
    private int type; // 0 = télépherique | 1 = télésiege | 2 = tirefesse

    public Remonte(int capacite, int type, String nom, int id, Sommet depart, Sommet arriver) {
        super(nom, id, depart, arriver);
        this.capacite = capacite;
        this.type = type;
    }
}