// Une ligne de la commande : un article et sa quantité
public class LigneCommande {
    private Article article;
    private int quantite;

    public LigneCommande(Article article, int quantite) {
        this.article = article;
        this.quantite = quantite;
    }

    public Article getArticle() {
        return article;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public double getPrix() {
        return article.getPrix() * quantite;
    }

    @Override
    public String toString() {
        // 1re ligne : quantité, nom, prix. Lignes suivantes : détails (personnalisations, contenu du menu)
        String[] lignes = article.getDescription().split("\n", 2);
        String texte = String.format("%-26s %7.2f €", quantite + " x " + lignes[0], getPrix());
        if (lignes.length > 1) {
            texte += "\n" + lignes[1];
        }
        return texte;
    }
}
