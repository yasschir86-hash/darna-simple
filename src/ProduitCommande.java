// Boisson, accompagnement ou dessert commandé à l'unité
public class ProduitCommande implements Article {
    private Produit produit;
    private Taille taille; // null si ce n'est pas une boisson

    public ProduitCommande(Produit produit, Taille taille) {
        this.produit = produit;
        this.taille = taille;
    }

    @Override
    public double getPrix() {
        return produit.getPrix(taille); // polymorphisme : Boisson tient compte de la taille
    }

    @Override
    public String getDescription() {
        if (taille == null) {
            return produit.getNom();
        }
        return produit.getNom() + " " + taille.name().toLowerCase();
    }
}
