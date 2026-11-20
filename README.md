# Darna Express — version simple

Projet ING3 POO & Java — ECE Lyon. Fast-food de street food marocaine (*darna* = « chez nous »).

## La carte

| Catégorie | Produits |
|---|---|
| Plats | Bocadillo Kefta 7,50 € · Batbout Poulet 8,00 € · Msemen Merguez 8,50 € |
| Boissons (petite / moyenne / grande) | Thé à la menthe 2,00/2,50/3,00 € · Jus d'orange 2,50/3,00/3,50 € · Coca-Cola 2,00/2,50/3,00 € |
| Accompagnements | Frites 2,50 € · Harira 3,00 € |
| Desserts | Chebakia 2,50 € · Cornes de gazelle 3,00 € |

**Personnalisation** : on peut retirer un ingrédient du plat (gratuit) ou ajouter un supplément :
Kefta 2,00 · Poulet 2,00 · Merguez 1,80 · Oeuf 1,00 · Fromage 0,80 · Olives 0,50 · Harissa 0,30.

**Menus** :
- **Menu Darna** 11,90 € : Bocadillo Kefta ou Batbout Poulet + Frites + boisson moyenne.
- **Menu Fès** 15,90 € : un plat + un accompagnement + une grande boisson + un dessert.

Prix d'un menu = prix du menu + suppléments du plat.

## Diagramme de classes

```mermaid
classDiagram
    class Produit {
        <<abstract>>
        #nom: String
        #prix: double
        +getPrix() double
        +getPrix(taille: Taille) double
        +getCategorie() Categorie*
    }
    class Plat {
        -composition: Map~Ingredient, Integer~
        +ajouterIngredient(i: Ingredient, quantite: int) void
        +getQuantite(i: Ingredient) int
    }
    class Boisson {
        +getPrix(taille: Taille) double
    }
    class Accompagnement
    class Dessert

    class Menu {
        -nom: String
        -prix: double
        -tailleBoisson: Taille
        +aUnDessert() boolean
    }

    class Article {
        <<interface>>
        +getPrix() double
        +getDescription() String
    }
    class ProduitCommande {
        -taille: Taille
    }
    class PlatCommande {
        -ajouts: Map~Ingredient, Integer~
        -retraits: Map~Ingredient, Integer~
        +ajouter(i: Ingredient, portions: int) boolean
        +retirer(i: Ingredient, portions: int) boolean
        +getSupplements() double
    }
    class MenuCommande {
        +estComplet() boolean
    }

    class LigneCommande {
        -quantite: int
        +getPrix() double
    }
    class Commande {
        -dernierNumero: int$
        -client: String
        -surPlace: boolean
        -numero: int
        -date: LocalDateTime
        +ajouter(a: Article, quantite: int) boolean
        +supprimer(index: int) boolean
        +modifierQuantite(index: int, quantite: int) boolean
        +getTotal() double
        +valider() boolean
        +getTicket(nomRestaurant: String) String
    }
    class Restaurant {
        -nom: String
        -fileAttente: Queue~Commande~
        -commandes: Map~Integer, Commande~
        +enregistrer(c: Commande) boolean
        +chercher(numero: int) Commande
        +servir() Commande
    }

    class Taille {
        <<enumeration>>
        PETITE
        MOYENNE
        GRANDE
        -supplement: double
    }
    class Categorie {
        <<enumeration>>
        PLAT
        BOISSON
        ACCOMPAGNEMENT
        DESSERT
    }
    class Ingredient {
        <<enumeration>>
        PAIN, KEFTA, POULET, FROMAGE...
        -nom: String
        -prix: double
        +estSupplement() boolean
    }

    Produit <|-- Plat
    Produit <|-- Boisson
    Produit <|-- Accompagnement
    Produit <|-- Dessert

    Article <|.. ProduitCommande
    Article <|.. PlatCommande
    Article <|.. MenuCommande

    Restaurant *-- "10..*" Produit : carte
    Restaurant *-- "2..*" Menu : menus
    Restaurant o-- "0..*" Commande : file d'attente

    Menu --> "1..*" Plat
    Menu --> "1..*" Accompagnement
    Menu --> "1..*" Boisson
    Menu --> "0..*" Dessert

    Commande *-- "0..*" LigneCommande
    LigneCommande --> "1" Article

    ProduitCommande --> "1" Produit
    PlatCommande --> "1" Plat
    MenuCommande --> "1" Menu
    MenuCommande *-- "1" PlatCommande
    MenuCommande --> "1" Accompagnement
    MenuCommande --> "1" Boisson
    MenuCommande --> "0..1" Dessert

    Plat --> Ingredient
    Produit ..> Taille
    Produit ..> Categorie

    %% ----- Interfaces utilisateur -----
    class Main {
        <<console>>
        -sc: Scanner
        +main() void
        -commander() void
        -espaceRestaurant() void
    }
    class Borne {
        -commande: Commande
        +main(args: String[]) void$
        -afficherAccueil() void
        -afficherEcranCommande() void
        -composerMenu(menu: Menu) void
        -mettreAJourPanier() void
        -afficherTicket() void
    }
    class DialoguePlat {
        -valide: boolean
        +personnaliser(parent: JFrame, plat: PlatCommande) boolean$
    }
    class Bouton {
        -fond: Color
        #paintComponent(g: Graphics) void
    }
    class Bandeau {
        #paintComponent(g: Graphics) void
    }
    class Couleurs {
        +ROUGE: Color$
        +VERT: Color$
        +OR: Color$
        +police(taille: int) Font$
    }

    JFrame <|-- Borne
    JDialog <|-- DialoguePlat
    JButton <|-- Bouton
    JPanel <|-- Bandeau

    Main --> "1" Restaurant
    Borne --> "1" Restaurant
    Borne --> "0..1" Commande
    Borne ..> DialoguePlat : ouvre
    Borne ..> Bouton
    Borne ..> Bandeau
    DialoguePlat --> "1" PlatCommande
```

Le modèle (en haut) est **le même** pour la console (`Main`) et la borne (`Borne`) : seule l'interface change.

## Choix (avec les notions du cours)

| Notion du cours | Où on l'utilise |
|---|---|
| **Héritage + classe abstraite** (cours 4) | `Produit` est abstraite : `Plat`, `Boisson`, `Accompagnement`, `Dessert` en héritent. |
| **Redéfinition / polymorphisme** (cours 4-5) | `Boisson` redéfinit `getPrix(Taille)` : le prix dépend de la taille. Chaque produit redéfinit `getCategorie()`. |
| **Interface** (cours 5) | `Article` : un produit seul, un plat personnalisé ou un menu se mettent tous dans la commande de la même façon, sans dupliquer le code. |
| **Enum** (cours 6) | `Taille`, `Categorie`, `Ingredient` : des listes fermées de valeurs, avec attributs (prix). |
| **Composition** (cours 3) | La `Commande` crée ses `LigneCommande`. Le `Restaurant` crée sa carte. |
| **Association** (cours 3) | `PlatCommande` connaît le `Plat` de la carte, mais ne le modifie jamais : il garde ses ajouts/retraits à part. Donc deux clients peuvent personnaliser le même plat différemment. |
| **List** (cours 7) | Les lignes de la commande, la carte, les menus. |
| **Map** (cours 7) | Composition d'un plat (ingrédient → quantité), commandes par numéro. |
| **Queue** (cours 7) | File d'attente : la première commande validée est la première servie (`offer` / `poll`). |
| **static** (cours 2) | `Commande.dernierNumero` : numéros 1, 2, 3... partagés par toutes les commandes. Les couleurs de `Couleurs`. |
| **Héritage + @Override** pour la borne (cours 4) | `Bouton extends JButton`, `Bandeau extends JPanel`, `Borne extends JFrame` : on redéfinit `paintComponent` pour dessiner les coins arrondis et le motif zellige. |
| **Interface** pour la borne (cours 5) | `bouton.addActionListener(e -> ...)` : on fournit l'interface `ActionListener` de Java, écrite en version courte (« quand on clique, fais ça »). |

Le calcul des prix est dans les classes du modèle ; `Main` ne fait qu'afficher et lire au clavier.
Les méthodes qui modifient renvoient `true`/`false` : une saisie invalide n'arrête jamais le programme.

## Compiler et exécuter (Java 25)

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main     # application console (obligatoire)
java -cp out Borne    # borne de commande graphique (bonus)
```

Sous Windows : double-cliquer sur `lancer.bat` (console) ou `lancer-borne.bat` (borne).
