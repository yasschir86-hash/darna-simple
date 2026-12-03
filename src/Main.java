import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Interface console façon "borne de commande" : elle ne fait qu'afficher et lire au clavier.
// Tous les calculs (prix, validation...) sont dans les classes du modèle.

Scanner sc = new Scanner(System.in);
Restaurant restaurant = new Restaurant();

// ce sont les codes "ANSI" : du simple texte que le terminal comprend, par exemple \u001B[91m signifie rouge.
final String RESET = "\u001B[0m";
final String GRAS = "\u001B[1m";
final String ROUGE = "\u001B[91m";
final String VERT = "\u001B[92m";
final String JAUNE = "\u001B[93m";
final String GRIS = "\u001B[90m";
final String FOND_ROUGE = "\u001B[41m\u001B[97m";

final int LARGEUR = 52;

void main() {
    while (true) {
        entete("Bienvenue !");
        System.out.println();
        option(1, "Commander");
        option(2, "Espace restaurant " + GRIS + "(personnel)" + RESET);
        option(0, "Quitter");
        int choix = lireEntier();
        switch (choix) {
            case 1 -> commander();
            case 2 -> espaceRestaurant();
            case 0 -> {
                effacer();
                System.out.println(JAUNE + "  Merci et à bientôt chez Darna Express !" + RESET);
                return;
            }
            default -> erreur("Choix invalide.");
        }
    }
}

// =====================================================================
//                         PARCOURS CLIENT
// =====================================================================

void commander() {
    entete("Bienvenue chez Darna !");
    System.out.print("\n  Votre prénom : " + JAUNE);
    String nom = sc.nextLine();
    System.out.print(RESET);
    if (nom.isBlank()) {
        nom = "Client";
    }

    int lieu = 0;
    while (lieu != 1 && lieu != 2) {
        entete("Sur place ou à emporter ?");
        System.out.println();
        option(1, "Sur place");
        option(2, "À emporter");
        lieu = lireEntier();
    }
    Commande commande = new Commande(nom, lieu == 1);

    while (true) {
        entete("Que désirez-vous, " + nom + " ?");
        System.out.println();
        option(1, String.format("%-26s%s", "Nos menus", GRIS + "dès 11,90 €" + RESET));
        option(2, "Plats");
        option(3, "Boissons");
        option(4, "Accompagnements");
        option(5, "Desserts");
        System.out.println(GRIS + "  " + "─".repeat(LARGEUR - 4) + RESET);
        option(6, "Mon panier");
        option(7, VERT + "Valider ma commande" + RESET);
        option(0, ROUGE + "Abandonner" + RESET);
        piedPanier(commande);
        int choix = lireEntier();
        switch (choix) {
            case 1 -> choisirMenu(commande);
            case 2 -> choisirProduit(commande, Categorie.PLAT, "NOS PLATS");
            case 3 -> choisirProduit(commande, Categorie.BOISSON, "NOS BOISSONS");
            case 4 -> choisirProduit(commande, Categorie.ACCOMPAGNEMENT, "NOS ACCOMPAGNEMENTS");
            case 5 -> choisirProduit(commande, Categorie.DESSERT, "NOS DESSERTS");
            case 6 -> panier(commande);
            case 7 -> {
                if (restaurant.enregistrer(commande)) {
                    afficherTicket(commande);
                    return;
                }
                erreur("Votre panier est vide !");
            }
            case 0 -> {
                erreur("Commande abandonnée.");
                return;
            }
            default -> erreur("Choix invalide.");
        }
    }
}

// Affiche les produits d'une catégorie et en ajoute un au panier
void choisirProduit(Commande commande, Categorie categorie, String titre) {
    // On garde seulement les produits de la catégorie demandée
    List<Produit> produits = new ArrayList<>();
    for (Produit p : restaurant.getCarte()) {
        if (p.getCategorie() == categorie) {
            produits.add(p);
        }
    }

    entete(titre);
    System.out.println();
    for (int i = 0; i < produits.size(); i++) {
        Produit p = produits.get(i);
        if (p instanceof Boisson b) {
            option(i + 1, String.format("%-22s %s", p.getNom(), JAUNE + String.format("%.2f / %.2f / %.2f €",
                    b.getPrix(Taille.PETITE), b.getPrix(Taille.MOYENNE), b.getPrix(Taille.GRANDE)) + RESET));
        } else {
            option(i + 1, String.format("%-30s %s", p.getNom(), JAUNE + String.format("%6.2f €", p.getPrix()) + RESET));
        }
        if (p instanceof Plat plat) {
            System.out.println(GRIS + "        " + plat.getCompositionTexte() + RESET);
        }
        System.out.println();
    }
    option(0, "Retour");
    piedPanier(commande);

    int index = lireEntier() - 1;
    if (index == -1) return;
    if (index < 0 || index >= produits.size()) {
        erreur("Ce produit n'existe pas.");
        return;
    }

    Produit produit = produits.get(index);
    Article article;
    if (produit instanceof Plat plat) {
        PlatCommande platCommande = new PlatCommande(plat);
        personnaliser(platCommande);
        article = platCommande;
    } else if (produit instanceof Boisson boisson) {
        article = new ProduitCommande(produit, choisirTaille(boisson));
    } else {
        article = new ProduitCommande(produit, null);
    }
    ajouterAuPanier(commande, article);
}

Taille choisirTaille(Boisson boisson) {
    Taille[] tailles = Taille.values();
    while (true) {
        entete(boisson.getNom() + " : quelle taille ?");
        System.out.println();
        for (int i = 0; i < tailles.length; i++) {
            option(i + 1, String.format("%-30s %s", tailles[i].name(),
                    JAUNE + String.format("%6.2f €", boisson.getPrix(tailles[i])) + RESET));
        }
        int index = lireEntier() - 1;
        if (index >= 0 && index < tailles.length) {
            return tailles[index];
        }
        erreur("Taille invalide.");
    }
}

void personnaliser(PlatCommande plat) {
    while (true) {
        entete("Personnalisez votre " + plat.getPlat().getNom());
        System.out.println("\n  " + GRAS + "Votre plat :" + RESET);
        System.out.println("  " + plat.getDescription().replace("\n", "\n  "));
        System.out.println("\n  Prix : " + JAUNE + GRAS + String.format("%.2f €", plat.getPrix()) + RESET + "\n");
        option(1, "Retirer un ingrédient");
        option(2, "Ajouter un supplément");
        option(0, VERT + "C'est parfait !" + RESET);
        int choix = lireEntier();
        if (choix == 0) {
            return;
        } else if (choix == 1) {
            retirerIngredient(plat);
        } else if (choix == 2) {
            ajouterSupplement(plat);
        } else {
            erreur("Choix invalide.");
        }
    }
}

void retirerIngredient(PlatCommande plat) {
    // On ne propose que les ingrédients présents dans le plat
    List<Ingredient> presents = new ArrayList<>();
    for (Ingredient i : Ingredient.values()) {
        if (plat.getQuantite(i) > 0) {
            presents.add(i);
        }
    }
    entete("Retirer un ingrédient");
    System.out.println();
    for (int i = 0; i < presents.size(); i++) {
        option(i + 1, presents.get(i).getNom() + GRIS + "  (x" + plat.getQuantite(presents.get(i)) + ")" + RESET);
    }
    option(0, "Retour");
    int index = lireEntier() - 1;
    if (index == -1) return;
    if (index < 0 || index >= presents.size()) {
        erreur("Cet ingrédient n'est pas dans le plat.");
        return;
    }
    int portions = 1;
    if (plat.getQuantite(presents.get(index)) > 1) {
        System.out.print("  Combien de portions ? ");
        portions = lireEntier();
    }
    if (plat.retirer(presents.get(index), portions)) {
        succes(presents.get(index).getNom() + " retiré(e).");
    } else {
        erreur("Impossible de retirer autant de portions.");
    }
}

void ajouterSupplement(PlatCommande plat) {
    // On ne propose que les ingrédients vendus en supplément
    List<Ingredient> supplements = new ArrayList<>();
    for (Ingredient i : Ingredient.values()) {
        if (i.estSupplement()) {
            supplements.add(i);
        }
    }
    entete("Ajouter un supplément");
    System.out.println();
    for (int i = 0; i < supplements.size(); i++) {
        Ingredient ing = supplements.get(i);
        option(i + 1, String.format("%-30s %s", ing.getNom(), JAUNE + String.format("+%.2f €", ing.getPrix()) + RESET));
    }
    option(0, "Retour");
    int index = lireEntier() - 1;
    if (index == -1) return;
    if (index < 0 || index >= supplements.size()) {
        erreur("Ce supplément n'existe pas.");
        return;
    }
    System.out.print("  Combien de portions ? ");
    int portions = lireEntier();
    if (plat.ajouter(supplements.get(index), portions)) {
        succes(supplements.get(index).getNom() + " ajouté(e) !");
    } else {
        erreur("Nombre de portions invalide.");
    }
}

void choisirMenu(Commande commande) {
    // --- Choix du menu ---
    List<Menu> menus = restaurant.getMenus();
    entete("NOS MENUS");
    System.out.println();
    for (int i = 0; i < menus.size(); i++) {
        Menu m = menus.get(i);
        option(i + 1, GRAS + String.format("%-30s", m.getNom()) + RESET + " "
                + JAUNE + String.format("%6.2f €", m.getPrix()) + RESET);
        System.out.println(GRIS + "        " + m.getDescription() + RESET + "\n");
    }
    option(0, "Retour");
    int index = lireEntier() - 1;
    if (index == -1) return;
    if (index < 0 || index >= menus.size()) {
        erreur("Ce menu n'existe pas.");
        return;
    }
    Menu menu = menus.get(index);
    int etapes = menu.aUnDessert() ? 4 : 3;

    // --- Étape 1 : le plat ---
    List<Plat> plats = menu.getPlats();
    entete(menu.getNom() + " - étape 1/" + etapes + " : votre plat");
    System.out.println();
    for (int i = 0; i < plats.size(); i++) {
        option(i + 1, plats.get(i).getNom());
        System.out.println(GRIS + "        " + plats.get(i).getCompositionTexte() + RESET);
    }
    index = lireEntier() - 1;
    if (index < 0 || index >= plats.size()) {
        erreur("Choix invalide : menu annulé.");
        return;
    }
    PlatCommande platCommande = new PlatCommande(plats.get(index));
    personnaliser(platCommande);

    // --- Étape 2 : l'accompagnement ---
    List<Accompagnement> accompagnements = menu.getAccompagnements();
    entete(menu.getNom() + " - étape 2/" + etapes + " : accompagnement");
    System.out.println();
    for (int i = 0; i < accompagnements.size(); i++) {
        option(i + 1, accompagnements.get(i).getNom());
    }
    index = lireEntier() - 1;
    if (index < 0 || index >= accompagnements.size()) {
        erreur("Choix invalide : menu annulé.");
        return;
    }
    Accompagnement accompagnement = accompagnements.get(index);

    // --- Étape 3 : la boisson (taille imposée par le menu) ---
    List<Boisson> boissons = menu.getBoissons();
    entete(menu.getNom() + " - étape 3/" + etapes + " : boisson " + menu.getTailleBoisson().name().toLowerCase());
    System.out.println();
    for (int i = 0; i < boissons.size(); i++) {
        option(i + 1, boissons.get(i).getNom());
    }
    index = lireEntier() - 1;
    if (index < 0 || index >= boissons.size()) {
        erreur("Choix invalide : menu annulé.");
        return;
    }
    Boisson boisson = boissons.get(index);

    // --- Étape 4 : le dessert (si le menu en a un) ---
    Dessert dessert = null;
    if (menu.aUnDessert()) {
        List<Dessert> desserts = menu.getDesserts();
        entete(menu.getNom() + " - étape 4/4 : dessert");
        System.out.println();
        for (int i = 0; i < desserts.size(); i++) {
            option(i + 1, desserts.get(i).getNom());
        }
        index = lireEntier() - 1;
        if (index < 0 || index >= desserts.size()) {
            erreur("Choix invalide : menu annulé.");
            return;
        }
        dessert = desserts.get(index);
    }

    MenuCommande menuCommande = new MenuCommande(menu, platCommande, accompagnement, boisson, dessert);
    if (!menuCommande.estComplet()) {
        erreur("Menu incomplet : il n'a pas été ajouté.");
        return;
    }
    ajouterAuPanier(commande, menuCommande);
}

void ajouterAuPanier(Commande commande, Article article) {
    System.out.print("\n  Combien en voulez-vous ? ");
    int quantite = lireEntier();
    if (commande.ajouter(article, quantite)) {
        succes(quantite + " x " + article.getDescription().split("\n")[0] + " ajouté au panier !");
    } else {
        erreur("Quantité invalide : rien n'a été ajouté.");
    }
}

void panier(Commande commande) {
    while (true) {
        entete("MON PANIER");
        System.out.println();
        if (commande.getNombreLignes() == 0) {
            System.out.println(GRIS + "  Votre panier est vide." + RESET);
            pause();
            return;
        }
        System.out.println("  " + commande.getContenu().replace("\n", "\n  "));
        System.out.println();
        option(1, "Changer une quantité");
        option(2, "Retirer un article");
        option(0, "Retour");
        int choix = lireEntier();
        if (choix == 0) {
            return;
        } else if (choix == 1) {
            System.out.print("  Numéro de l'article : ");
            int ligne = lireEntier() - 1;
            System.out.print("  Nouvelle quantité : ");
            int quantite = lireEntier();
            if (commande.modifierQuantite(ligne, quantite)) {
                succes("Quantité modifiée.");
            } else {
                erreur("Article ou quantité invalide.");
            }
        } else if (choix == 2) {
            System.out.print("  Numéro de l'article : ");
            if (commande.supprimer(lireEntier() - 1)) {
                succes("Article retiré du panier.");
            } else {
                erreur("Cet article n'existe pas.");
            }
        } else {
            erreur("Choix invalide.");
        }
    }
}

void afficherTicket(Commande commande) {
    effacer();
    System.out.println();
    System.out.println(VERT + GRAS + centrer("✔  COMMANDE VALIDÉE", LARGEUR) + RESET);
    System.out.println();
    System.out.println(FOND_ROUGE + GRAS + centrer("", LARGEUR) + RESET);
    System.out.println(FOND_ROUGE + GRAS + centrer("VOTRE NUMÉRO : " + commande.getNumero(), LARGEUR) + RESET);
    System.out.println(FOND_ROUGE + GRAS + centrer("", LARGEUR) + RESET);
    System.out.println();
    System.out.println(commande.getTicket(restaurant.getNom()));
    System.out.println(GRIS + "  Gardez votre numéro : nous vous appelons dès que c'est prêt !" + RESET);
    pause();
}

// =====================================================================
//                        ESPACE RESTAURANT
// =====================================================================

void espaceRestaurant() {
    while (true) {
        entete("ESPACE RESTAURANT");
        System.out.println();
        System.out.println("  Commandes en attente : " + JAUNE + GRAS + restaurant.getFileAttente().size() + RESET + "\n");
        option(1, "Voir la file d'attente");
        option(2, "Retrouver une commande");
        option(3, "Servir la prochaine commande");
        option(0, "Retour");
        int choix = lireEntier();
        switch (choix) {
            case 1 -> {
                entete("FILE D'ATTENTE");
                System.out.println();
                if (restaurant.getFileAttente().isEmpty()) {
                    System.out.println(GRIS + "  Aucune commande en attente." + RESET);
                }
                for (Commande c : restaurant.getFileAttente()) {
                    System.out.println("  " + JAUNE + "n° " + c.getNumero() + RESET + "  " + c.getClient()
                            + GRIS + String.format("  (%.2f €)", c.getTotal()) + RESET);
                }
                pause();
            }
            case 2 -> {
                System.out.print("  Numéro de commande : ");
                Commande c = restaurant.chercher(lireEntier());
                if (c == null) {
                    erreur("Cette commande n'existe pas.");
                } else {
                    System.out.println();
                    System.out.println(c.getTicket(restaurant.getNom()));
                    pause();
                }
            }
            case 3 -> {
                Commande c = restaurant.servir();
                if (c == null) {
                    erreur("Aucune commande à servir.");
                } else {
                    succes("Commande n° " + c.getNumero() + " servie à " + c.getClient() + " !");
                }
            }
            case 0 -> {
                return;
            }
            default -> erreur("Choix invalide.");
        }
    }
}

// =====================================================================
//                        OUTILS D'AFFICHAGE
// =====================================================================

void effacer() {
    System.out.print("\u001B[H\u001B[2J");
    System.out.flush();
}

// Efface l'écran et affiche le logo + un titre
void entete(String titre) {
    effacer();
    System.out.println(ROUGE + "╔" + "═".repeat(LARGEUR - 2) + "╗");
    System.out.println("║" + JAUNE + GRAS + centrer("D A R N A   E X P R E S S", LARGEUR - 2) + RESET + ROUGE + "║");
    System.out.println("║" + GRIS + centrer("street food marocaine", LARGEUR - 2) + ROUGE + "║");
    System.out.println("╚" + "═".repeat(LARGEUR - 2) + "╝" + RESET);
    System.out.println(GRAS + centrer(titre, LARGEUR) + RESET);
}

// Une option numérotée : "  [1]  Plats"
void option(int numero, String texte) {
    System.out.println("  " + JAUNE + GRAS + "[" + numero + "]" + RESET + "  " + texte);
}

// Le panier, toujours visible en bas de l'écran
void piedPanier(Commande commande) {
    System.out.println(GRIS + "\n  " + "─".repeat(LARGEUR - 4) + RESET);
    System.out.println("  PANIER : " + commande.getNombreLignes() + " article(s)"
            + "     TOTAL : " + JAUNE + GRAS + String.format("%.2f €", commande.getTotal()) + RESET);
}

String centrer(String texte, int largeur) {
    int gauche = (largeur - texte.length()) / 2;
    if (gauche < 0) {
        return texte;
    }
    return " ".repeat(gauche) + texte + " ".repeat(largeur - texte.length() - gauche);
}

void succes(String message) {
    System.out.println("\n  " + VERT + GRAS + "✔ " + message + RESET);
    pause();
}

void erreur(String message) {
    System.out.println("\n  " + ROUGE + GRAS + "✖ " + message + RESET);
    pause();
}

void pause() {
    System.out.print(GRIS + "\n  Appuyez sur Entrée pour continuer..." + RESET);
    sc.nextLine();
}

// Lit un entier ; redemande tant que la saisie n'est pas un nombre
int lireEntier() {
    System.out.print(JAUNE + "\n  > " + RESET);
    while (!sc.hasNextInt()) {
        sc.nextLine();
        System.out.print(ROUGE + "  Tapez un numéro : " + RESET);
    }
    int n = sc.nextInt();
    sc.nextLine();
    return n;
}
