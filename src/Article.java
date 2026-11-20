// Tout ce qu'on peut mettre dans une commande : produit seul, plat personnalisé ou menu.
// Interface = contrat commun -> la commande les manipule tous pareil (cours 5)
public interface Article {
    double getPrix();

    String getDescription();
}
