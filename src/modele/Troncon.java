package modele;

/**
 * Un troncon = un arc du graphe, il relie un sommet de depart a un sommet d'arrivee.
 * C'est abstrait car un troncon est soit une Piste soit une Remonte (heritage).
 * Un troncon peut etre ouvert ou ferme par l'admin.
 */
public abstract class Troncon {

    protected String nom;
    protected int id;
    protected Sommet depart;
    protected Sommet arriver;
    protected boolean ouvert;

    /**
     * Constructeur appele par Piste et Remonte (avec super). Par defaut le troncon est ouvert.
     * @param nom nom du troncon
     * @param id son numero
     * @param depart sommet de depart
     * @param arriver sommet d'arrivee
     */
    public Troncon(String nom, int id, Sommet depart, Sommet arriver){
        this.nom = nom;
        this.id = id;
        this.depart = depart;
        this.arriver = arriver;
        this.ouvert = true;
    }

    /** @return le numero du troncon */
    public int getId() {
        return id;
    }

    /** @return le nom du troncon */
    public String getNom() {
        return nom;
    }
    /** Inverse l'etat : si c'est ouvert ca ferme, si c'est ferme ca ouvre. */
    public void change_ouvert(){
        if(ouvert){
            ouvert = false;
        }
        else{ ouvert = true;}
    }
    /**
     * Met directement l'etat ouvert/ferme.
     * @param ouvert true = ouvert, false = ferme
     */
    public void setOuvert(boolean ouvert) {
        this.ouvert = ouvert;
    }
    /** @return true si le troncon est ouvert */
    public boolean is_ouvert(){
        return ouvert;
    }
    /** @return le sommet de depart */
    public Sommet getDepart() {
        return depart;
    }

    /** @return le sommet d'arrivee */
    public Sommet getArriver() {
        return arriver;
    }


}
