// Un menu commandé avec les choix du client
public class MenuCommande implements Article {
    private Menu menu;
    private PlatCommande plat;
    private Accompagnement accompagnement;
    private Boisson boisson;
    private Dessert dessert; // null si le menu n'a pas de dessert

    public MenuCommande(Menu menu, PlatCommande plat, Accompagnement accompagnement,
                        Boisson boisson, Dessert dessert) {
        this.menu = menu;
        this.plat = plat;
        this.accompagnement = accompagnement;
        this.boisson = boisson;
        this.dessert = dessert;
    }

    // Vrai si le menu est complet et que chaque choix est autorisé
    public boolean estComplet() {
        if (plat == null || !menu.getPlats().contains(plat.getPlat())){
            return false;
        }
        if (!menu.getAccompagnements().contains(accompagnement)){
            return false;
        }    
        if (!menu.getBoissons().contains(boisson)){
            return false;
        }    
        if (menu.aUnDessert()) {
            return menu.getDesserts().contains(dessert);
        }
        return dessert == null;
    }

    // Prix du menu + suppléments du plat chaque produi est facturé une fois
    @Override
    public double getPrix() {
        return menu.getPrix() + plat.getSupplements();
    }

    @Override
    public String getDescription() {
        String texte = menu.getNom()
                + "\n     " + plat.getDescription().replace("\n", "\n  ")
                + "\n     " + accompagnement.getNom()
                + "\n     " + boisson.getNom() + " " + menu.getTailleBoisson().name().toLowerCase();
        if (dessert != null) {
            texte += "\n     " + dessert.getNom();
        }
        return texte;
    }
}
