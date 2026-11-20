// Boisson : le prix dépend de la taille
public class Boisson extends Produit {

    public Boisson(String nom, double prixPetite) {
        super(nom, prixPetite);
    }

    @Override
    public double getPrix(Taille taille) {
        return prix + taille.getSupplement();
    }

    @Override
    public Categorie getCategorie() {
        return Categorie.BOISSON;
    }

    @Override
    public String toString() {
        return nom + " - " + String.format("%.2f / %.2f / %.2f €",
                getPrix(Taille.PETITE), getPrix(Taille.MOYENNE), getPrix(Taille.GRANDE));
    }
}
