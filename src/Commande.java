import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Commande {
    private static int dernierNumero = 0; // partagé par toutes les commandes (static)

    private String client;
    private boolean surPlace;
    private List<LigneCommande> lignes = new ArrayList<>(); // composition
    private int numero = 0; // 0 = pas encore validée
    private LocalDateTime date;

    public Commande(String client, boolean surPlace) {
        this.client = client;
        this.surPlace = surPlace;
    }

    public int getNumero() { return numero; }
    public String getClient() { return client; }
    public boolean estSurPlace() { return surPlace; }
    public int getNombreLignes() { return lignes.size(); }

    // On donne une liste non modifiable : pour changer la commande, il faut passer par ses méthodes
    public List<LigneCommande> getLignes() {
        return Collections.unmodifiableList(lignes);
    }

    public boolean estValidee() {
        return numero != 0;
    }

    public boolean ajouter(Article article, int quantite) {
        if (estValidee() || quantite <= 0) {
            return false;
        }
        lignes.add(new LigneCommande(article, quantite));
        return true;
    }

    public boolean supprimer(int index) {
        if (estValidee() || index < 0 || index >= lignes.size()) {
            return false;
        }
        lignes.remove(index);
        return true;
    }

    public boolean modifierQuantite(int index, int quantite) {
        if (estValidee() || quantite <= 0 || index < 0 || index >= lignes.size()) {
            return false;
        }
        lignes.get(index).setQuantite(quantite);
        return true;
    }

    public double getTotal() {
        double total = 0;
        for (LigneCommande l : lignes) {
            total += l.getPrix();
        }
        return total;
    }

    public boolean valider() {
        if (estValidee() || lignes.isEmpty()) {
            return false;
        }
        dernierNumero++;
        numero = dernierNumero;
        date = LocalDateTime.now();
        return true;
    }

    // Contenu numéroté (pour choisir une ligne à modifier)
    public String getContenu() {
        String texte = "";
        for (int i = 0; i < lignes.size(); i++) {
            texte += (i + 1) + ". " + lignes.get(i) + "\n";
        }
        return texte + String.format("TOTAL : %.2f €", getTotal());
    }

    public String getTicket(String nomRestaurant) {
        String barre = "==================================\n";
        String tirets = "----------------------------------\n";
        String texte = barre + "          " + nomRestaurant + "\n" + barre;
        texte += "Commande n° " + numero + "\n";
        texte += "Date : " + date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm")) + "\n";
        texte += "Client : " + client + (surPlace ? " (sur place)" : " (à emporter)") + "\n";
        texte += tirets;
        for (LigneCommande l : lignes) {
            texte += l + "\n";
        }
        texte += tirets;
        texte += String.format("%-26s %7.2f €%n", "TOTAL", getTotal());
        texte += barre + "       Merci et à bientôt !\n";
        return texte;
    }
}
