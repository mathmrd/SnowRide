package modele;

public abstract class Troncon {

    protected String nom;
    protected int id;
    protected Sommet depart;
    protected Sommet arriver;
    protected boolean ouvert;

    public Troncon(String nom, int id, Sommet depart, Sommet arriver){
        this.nom = nom;
        this.id = id;
        this.depart = depart;
        this.arriver = arriver;
        this.ouvert = true;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }
    public void change_ouvert(){
        if(ouvert){
            ouvert = false;
        }
        else{ ouvert = true;}
    }
    public void setOuvert(boolean ouvert) {
        this.ouvert = ouvert;
    }
    public boolean is_ouvert(){
        return ouvert;
    }
    public Sommet getDepart() {
        return depart;
    }

    public Sommet getArriver() {
        return arriver;
    }


}
