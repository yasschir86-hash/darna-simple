public class Accompagnement extends Produit {

    public Accompagnement(String nom, double prix) {
        super(nom, prix);
    }

    @Override
    public Categorie getCategorie() {
        return Categorie.ACCOMPAGNEMENT;
    }
}
