// Un produit de la carte. Abstrait : un "produit" tout court n'existe pas (cours 4)
public abstract class Produit {
    protected String nom;
    protected double prix;

    public Produit(String nom, double prix) {
        this.nom = nom;
        this.prix = prix;
    }

    public String getNom() {
        return nom;
    }

    public double getPrix() {
        return prix;
    }

    // Prix selon la taille. Par défaut la taille ne change rien (redéfini dans Boisson)
    public double getPrix(Taille taille) {
        return prix;
    }

    public abstract Categorie getCategorie();

    @Override
    public String toString() {
        return nom + " - " + String.format("%.2f €", prix);
    }
}
