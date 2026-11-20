public class Dessert extends Produit {

    public Dessert(String nom, double prix) {
        super(nom, prix);
    }

    @Override
    public Categorie getCategorie() {
        return Categorie.DESSERT;
    }
}
