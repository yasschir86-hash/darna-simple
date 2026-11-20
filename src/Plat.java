import java.util.LinkedHashMap;
import java.util.Map;

// Plat principal : il a une composition de référence (ingrédient -> quantité)
public class Plat extends Produit {
    private Map<Ingredient, Integer> composition = new LinkedHashMap<>();

    public Plat(String nom, double prix) {
        super(nom, prix);
    }

    public void ajouterIngredient(Ingredient ingredient, int quantite) {
        composition.put(ingredient, quantite);
    }

    // 0 si l'ingrédient n'est pas dans le plat
    public int getQuantite(Ingredient ingredient) {
        return composition.getOrDefault(ingredient, 0);
    }

    @Override
    public Categorie getCategorie() {
        return Categorie.PLAT;
    }

    // Exemple : "Pain, 2 Kefta, Oignon, Tomate, Harissa"
    public String getCompositionTexte() {
        String texte = "";
        for (Ingredient i : composition.keySet()) {
            if (composition.get(i) > 1) {
                texte += composition.get(i) + " ";
            }
            texte += i.getNom() + ", ";
        }
        return texte.substring(0, texte.length() - 2);
    }

    @Override
    public String toString() {
        return super.toString() + "  (" + getCompositionTexte() + ")";
    }
}
