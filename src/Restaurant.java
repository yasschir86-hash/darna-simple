import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class Restaurant {
    private String nom = "DARNA EXPRESS";
    private List<Produit> carte = new ArrayList<>();
    private List<Menu> menus = new ArrayList<>();
    private Queue<Commande> fileAttente = new ArrayDeque<>();   // premier validé, premier servi
    private Map<Integer, Commande> commandes = new HashMap<>(); // numéro -> commande

    public Restaurant() {
        Plat kefta = new Plat("Bocadillo Kefta", 7.50);
        kefta.ajouterIngredient(Ingredient.PAIN, 1);
        kefta.ajouterIngredient(Ingredient.KEFTA, 2);
        kefta.ajouterIngredient(Ingredient.OIGNON, 1);
        kefta.ajouterIngredient(Ingredient.TOMATE, 1);
        kefta.ajouterIngredient(Ingredient.HARISSA, 1);

        Plat poulet = new Plat("Batbout Poulet", 8.00);
        poulet.ajouterIngredient(Ingredient.BATBOUT, 1);
        poulet.ajouterIngredient(Ingredient.POULET, 1);
        poulet.ajouterIngredient(Ingredient.SALADE, 1);
        poulet.ajouterIngredient(Ingredient.TOMATE, 1);

        Plat merguez = new Plat("Msemen Merguez", 8.50);
        merguez.ajouterIngredient(Ingredient.MSEMEN, 1);
        merguez.ajouterIngredient(Ingredient.MERGUEZ, 2);
        merguez.ajouterIngredient(Ingredient.FROMAGE, 1);
        merguez.ajouterIngredient(Ingredient.OIGNON, 1);

        Boisson the = new Boisson("Thé à la menthe", 2.00);
        Boisson orange = new Boisson("Jus d'orange", 2.50);
        Boisson coca = new Boisson("Coca-Cola", 2.00);

        Accompagnement frites = new Accompagnement("Frites", 2.50);
        Accompagnement harira = new Accompagnement("Harira", 3.00);

        Dessert chebakia = new Dessert("Chebakia", 2.50);
        Dessert cornes = new Dessert("Cornes de gazelle", 3.00);

        carte.add(kefta);
        carte.add(poulet);
        carte.add(merguez);
        carte.add(the);
        carte.add(orange);
        carte.add(coca);
        carte.add(frites);
        carte.add(harira);
        carte.add(chebakia);
        carte.add(cornes);

        menus.add(new Menu("Menu Darna", 11.90, List.of(kefta, poulet), List.of(frites),
                List.of(the, orange, coca), Taille.MOYENNE, List.of()));
        menus.add(new Menu("Menu Fès", 15.90, List.of(kefta, poulet, merguez), List.of(frites, harira),
                List.of(the, orange, coca), Taille.GRANDE, List.of(chebakia, cornes)));
    }

    public String getNom() { return nom; }
    public List<Produit> getCarte() { return carte; }
    public List<Menu> getMenus() { return menus; }
    public Queue<Commande> getFileAttente() { return fileAttente; }

    // Valide la commande puis la met dans la file d'attente
    public boolean enregistrer(Commande commande) {
        if (!commande.valider()) {
            return false;
        }
        fileAttente.offer(commande);
        commandes.put(commande.getNumero(), commande);
        return true;
    }

    public Commande chercher(int numero) {
        return commandes.get(numero); // null si elle n'existe pas
    }

    public Commande servir() {
        return fileAttente.poll(); // null si la file est vide
    }
}
