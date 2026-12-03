import java.util.List;

// Un menu de la carte : un prix fixe et les choix autorisés pour chaque composant
public class Menu {
    private String nom;
    private double prix;
    private List<Plat> plats;
    private List<Accompagnement> accompagnements;
    private List<Boisson> boissons;
    private Taille tailleBoisson;
    private List<Dessert> desserts; // liste vide = menu sans dessert

    public Menu(String nom, double prix, List<Plat> plats, List<Accompagnement> accompagnements,
                List<Boisson> boissons, Taille tailleBoisson, List<Dessert> desserts) {
        this.nom = nom;
        this.prix = prix;
        this.plats = plats;
        this.accompagnements = accompagnements;
        this.boissons = boissons;
        this.tailleBoisson = tailleBoisson;
        this.desserts = desserts;
    }

    public String getNom() { return nom; }
    public double getPrix() { return prix; }
    public List<Plat> getPlats() { return plats; }
    public List<Accompagnement> getAccompagnements() { return accompagnements; }
    public List<Boisson> getBoissons() { return boissons; }
    public Taille getTailleBoisson() { return tailleBoisson; }
    public List<Dessert> getDesserts() { return desserts; }

    public boolean aUnDessert() {
        return !desserts.isEmpty();
        //regarder si le client à pris un deessert
    }

    // Exemple : "Plat au choix + Frites + boisson moyenne"
    public String getDescription() {
        String texte = "Plat au choix + ";
        if (accompagnements.size() == 1) {
            texte += accompagnements.get(0).getNom();
        } else {
            texte += "accompagnement au choix";
        }
        texte += " + boisson " + tailleBoisson.name().toLowerCase();
        if (aUnDessert()) {
            texte += " + dessert";
        }
        return texte;
    }

    @Override
    public String toString() {
        return nom + " - " + String.format("%.2f €", prix) + "  (plat + accompagnement + boisson "
                + tailleBoisson.name().toLowerCase() + (aUnDessert() ? " + dessert)" : ")");
    }
}
