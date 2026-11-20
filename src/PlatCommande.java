import java.util.LinkedHashMap;
import java.util.Map;

// Un plat commandé, avec SES personnalisations.
// La composition de la carte (dans Plat) n'est jamais modifiée.
public class PlatCommande implements Article {
    private Plat plat;
    private Map<Ingredient, Integer> ajouts = new LinkedHashMap<>();
    private Map<Ingredient, Integer> retraits = new LinkedHashMap<>();

    public PlatCommande(Plat plat) {
        this.plat = plat;
    }

    public Plat getPlat() {
        return plat;
    }

    // Quantité actuelle = carte - retraits + ajouts
    public int getQuantite(Ingredient i) {
        return plat.getQuantite(i) - retraits.getOrDefault(i, 0) + ajouts.getOrDefault(i, 0);
    }

    public boolean ajouter(Ingredient i, int portions) {
        if (portions <= 0) {
            return false;
        }
        // On remet d'abord, gratuitement, ce qui avait été retiré
        int dejaRetire = retraits.getOrDefault(i, 0);
        int remis = Math.min(portions, dejaRetire);
        int reste = portions - remis;
        if (reste > 0 && !i.estSupplement()) {
            return false; // cet ingrédient n'est pas vendu en supplément
        }
        if (dejaRetire - remis == 0) {
            retraits.remove(i);
        } else {
            retraits.put(i, dejaRetire - remis);
        }
        if (reste > 0) {
            ajouts.put(i, ajouts.getOrDefault(i, 0) + reste);
        }
        return true;
    }

    public boolean retirer(Ingredient i, int portions) {
        if (portions <= 0 || portions > getQuantite(i)) {
            return false;
        }
        // On enlève d'abord les suppléments ajoutés (ils ne sont alors plus payés)
        int dejaAjoute = ajouts.getOrDefault(i, 0);
        int depuisAjouts = Math.min(portions, dejaAjoute);
        if (dejaAjoute - depuisAjouts == 0) {
            ajouts.remove(i);
        } else {
            ajouts.put(i, dejaAjoute - depuisAjouts);
        }
        int reste = portions - depuisAjouts;
        if (reste > 0) {
            retraits.put(i, retraits.getOrDefault(i, 0) + reste);
        }
        return true;
    }

    public double getSupplements() {
        double total = 0;
        for (Ingredient i : ajouts.keySet()) {
            total += ajouts.get(i) * i.getPrix();
        }
        return total;
    }

    @Override
    public double getPrix() {
        return plat.getPrix() + getSupplements();
    }

    @Override
    public String getDescription() {
        String texte = plat.getNom();
        for (Ingredient i : retraits.keySet()) {
            texte += "\n     - " + retraits.get(i) + " " + i.getNom();
        }
        for (Ingredient i : ajouts.keySet()) {
            texte += "\n     + " + ajouts.get(i) + " " + i.getNom()
                    + String.format(" (%.2f €)", ajouts.get(i) * i.getPrix());
        }
        return texte;
    }
}
