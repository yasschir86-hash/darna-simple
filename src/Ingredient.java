// Ingrédients des plats. prix = prix d'une portion en supplément (0 = pas vendu en supplément)
public enum Ingredient {
    PAIN("Pain", 0),
    BATBOUT("Batbout", 0),
    MSEMEN("Msemen", 0),
    KEFTA("Kefta", 2.00),
    POULET("Poulet", 2.00),
    MERGUEZ("Merguez", 1.80),
    FROMAGE("Fromage", 0.80),
    OEUF("Oeuf", 1.00),
    OLIVES("Olives", 0.50),
    HARISSA("Harissa", 0.30),
    OIGNON("Oignon", 0),
    TOMATE("Tomate", 0),
    SALADE("Salade", 0);

    private final String nom;
    private final double prix;

    Ingredient(String nom, double prix) {
        this.nom = nom;
        this.prix = prix;
    }

    public String getNom() {
        return nom;
    }

    public double getPrix() {
        return prix;
    }

    public boolean estSupplement() {
        return prix > 0;
    }
}
