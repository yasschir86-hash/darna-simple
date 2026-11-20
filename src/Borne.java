import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Scanner;

// La borne de commande graphique (bonus).
// Elle utilise exactement le même modèle que la console : seule l'interface change.
public class Borne extends JFrame {
    private Restaurant restaurant = new Restaurant();
    private Commande commande;

    // Zones de l'écran de commande, mises à jour quand le client clique
    private JPanel zoneProduits = new JPanel(new GridLayout(0, 3, 18, 18));
    private JLabel titreCategorie = new JLabel();
    private JPanel zonePanier = new JPanel();
    private JLabel labelTotal = new JLabel();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Borne().setVisible(true));
    }

    public Borne() {
        super("Darna Express - Borne de commande");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setLocationRelativeTo(null); // au centre de l'écran
        afficherAccueil();
    }

    // Remplace tout le contenu de la fenêtre par un nouvel écran
    private void changerEcran(JPanel ecran) {
        setContentPane(ecran);
        revalidate();
        repaint();
    }

    private JLabel texte(String contenu, int taille, Color couleur) {
        JLabel label = new JLabel(contenu, JLabel.CENTER);
        label.setFont(Couleurs.police(taille));
        label.setForeground(couleur);
        return label;
    }

    // =================================================================
    //                       ÉCRAN 1 : ACCUEIL
    // =================================================================

    private void afficherAccueil() {
        JPanel ecran = new JPanel(new BorderLayout());
        ecran.setBackground(Couleurs.CREME);

        Bandeau bandeau = new Bandeau();
        bandeau.setLayout(new GridLayout(2, 1));
        bandeau.setPreferredSize(new Dimension(0, 280));
        JLabel logo = texte("DARNA EXPRESS", 72, Couleurs.OR);
        logo.setVerticalAlignment(JLabel.BOTTOM);
        JLabel slogan = texte("Street food marocaine - chez nous, c'est chez vous", 24, Couleurs.BLANC);
        slogan.setVerticalAlignment(JLabel.TOP);
        bandeau.add(logo);
        bandeau.add(slogan);
        ecran.add(bandeau, BorderLayout.NORTH);

        // Au centre : prénom + sur place / à emporter
        JPanel boite = new JPanel(new GridLayout(0, 1, 0, 18));
        boite.setOpaque(false);
        boite.setPreferredSize(new Dimension(600, 300));
        boite.add(texte("Bienvenue ! Quel est votre prénom ?", 28, Couleurs.TEXTE));
        JTextField champNom = new JTextField();
        champNom.setFont(new Font("Segoe UI", Font.PLAIN, 26));
        champNom.setHorizontalAlignment(JTextField.CENTER);
        boite.add(champNom);

        JPanel choix = new JPanel(new GridLayout(1, 2, 20, 0));
        choix.setOpaque(false);
        Bouton surPlace = new Bouton("Sur place", Couleurs.ROUGE);
        surPlace.setFont(Couleurs.police(26));
        surPlace.addActionListener(e -> commencer(champNom.getText(), true));
        Bouton emporter = new Bouton("À emporter", Couleurs.VERT);
        emporter.setFont(Couleurs.police(26));
        emporter.addActionListener(e -> commencer(champNom.getText(), false));
        choix.add(surPlace);
        choix.add(emporter);
        boite.add(choix);

        JPanel centre = new JPanel(new GridBagLayout()); // GridBagLayout centre la boîte
        centre.setOpaque(false);
        centre.add(boite);
        ecran.add(centre, BorderLayout.CENTER);

        // En bas à droite : accès du personnel
        Bouton personnel = new Bouton("Espace restaurant", Couleurs.GRIS);
        personnel.setFont(Couleurs.police(14));
        personnel.addActionListener(e -> ouvrirEspaceRestaurant());
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 16));
        bas.setOpaque(false);
        bas.add(personnel);
        ecran.add(bas, BorderLayout.SOUTH);

        changerEcran(ecran);
    }

    private void commencer(String nom, boolean surPlace) {
        if (nom.isBlank()) {
            nom = "Client";
        }
        commande = new Commande(nom, surPlace);
        afficherEcranCommande();
    }

    // =================================================================
    //                 ÉCRAN 2 : CARTE + PANIER
    // =================================================================

    private void afficherEcranCommande() {
        JPanel ecran = new JPanel(new BorderLayout());
        ecran.setBackground(Couleurs.CREME);

        // --- En haut : bandeau ---
        Bandeau haut = new Bandeau();
        haut.setLayout(new BorderLayout());
        haut.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));
        haut.add(texte("DARNA EXPRESS", 34, Couleurs.OR), BorderLayout.WEST);
        String lieu = commande.estSurPlace() ? "sur place" : "à emporter";
        haut.add(texte("Bonjour " + commande.getClient() + " (" + lieu + ")", 20, Couleurs.BLANC), BorderLayout.EAST);
        ecran.add(haut, BorderLayout.NORTH);

        // --- À gauche : les catégories ---
        JPanel categories = new JPanel(new GridLayout(0, 1, 0, 12));
        categories.setOpaque(false);
        Bouton menus = new Bouton("Nos menus", Couleurs.ROUGE);
        menus.addActionListener(e -> afficherMenus());
        categories.add(menus);
        ajouterBoutonCategorie(categories, "Plats", Categorie.PLAT);
        ajouterBoutonCategorie(categories, "Boissons", Categorie.BOISSON);
        ajouterBoutonCategorie(categories, "Accompagnements", Categorie.ACCOMPAGNEMENT);
        ajouterBoutonCategorie(categories, "Desserts", Categorie.DESSERT);
        JPanel gauche = new JPanel(new BorderLayout());
        gauche.setBackground(Couleurs.BLANC);
        gauche.setBorder(BorderFactory.createEmptyBorder(20, 16, 20, 16));
        gauche.setPreferredSize(new Dimension(260, 0));
        gauche.add(categories, BorderLayout.NORTH);
        ecran.add(gauche, BorderLayout.WEST);

        // --- Au centre : les produits ---
        JPanel centre = new JPanel(new BorderLayout(0, 16));
        centre.setOpaque(false);
        centre.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        titreCategorie.setFont(Couleurs.police(30));
        titreCategorie.setForeground(Couleurs.TEXTE);
        centre.add(titreCategorie, BorderLayout.NORTH);
        zoneProduits.setOpaque(false);
        JPanel conteneur = new JPanel(new BorderLayout());
        conteneur.setOpaque(false);
        conteneur.add(zoneProduits, BorderLayout.NORTH);
        centre.add(conteneur, BorderLayout.CENTER);
        ecran.add(centre, BorderLayout.CENTER);

        // --- À droite : le panier ---
        JPanel droite = new JPanel(new BorderLayout(0, 12));
        droite.setBackground(Couleurs.BLANC);
        droite.setBorder(BorderFactory.createEmptyBorder(20, 16, 20, 16));
        droite.setPreferredSize(new Dimension(360, 0));
        droite.add(texte("Mon panier", 26, Couleurs.TEXTE), BorderLayout.NORTH);
        zonePanier.setLayout(new BoxLayout(zonePanier, BoxLayout.Y_AXIS));
        zonePanier.setBackground(Couleurs.BLANC);
        JPanel conteneurPanier = new JPanel(new BorderLayout());
        conteneurPanier.setBackground(Couleurs.BLANC);
        conteneurPanier.add(zonePanier, BorderLayout.NORTH);
        JScrollPane defilementPanier = new JScrollPane(conteneurPanier);
        defilementPanier.setBorder(null);
        droite.add(defilementPanier, BorderLayout.CENTER);

        JPanel basPanier = new JPanel(new GridLayout(0, 1, 0, 10));
        basPanier.setOpaque(false);
        labelTotal.setFont(Couleurs.police(28));
        labelTotal.setForeground(Couleurs.ROUGE);
        labelTotal.setHorizontalAlignment(JLabel.CENTER);
        basPanier.add(labelTotal);
        Bouton valider = new Bouton("Valider ma commande", Couleurs.VERT);
        valider.addActionListener(e -> validerCommande());
        basPanier.add(valider);
        Bouton abandonner = new Bouton("Abandonner", Couleurs.GRIS);
        abandonner.addActionListener(e -> abandonnerCommande());
        basPanier.add(abandonner);
        droite.add(basPanier, BorderLayout.SOUTH);
        ecran.add(droite, BorderLayout.EAST);

        changerEcran(ecran);
        afficherMenus();
        mettreAJourPanier();
    }

    private void ajouterBoutonCategorie(JPanel panneau, String nom, Categorie categorie) {
        Bouton bouton = new Bouton(nom, Couleurs.VERT);
        bouton.addActionListener(e -> afficherCategorie(nom, categorie));
        panneau.add(bouton);
    }

    // Une "carte" cliquable : un gros bouton blanc avec nom, description et prix
    private Bouton carte(String nom, String description, String prix) {
        Bouton carte = new Bouton("<html><center>"
                + "<font size='6'><b>" + nom + "</b></font><br><br>"
                + "<font size='4' color='gray'>" + description + "</font><br><br>"
                + "<font size='6' color='#C1272D'><b>" + prix + "</b></font>"
                + "</center></html>", Couleurs.BLANC, Couleurs.TEXTE);
        carte.setPreferredSize(new Dimension(200, 230));
        return carte;
    }

    private void afficherCategorie(String titre, Categorie categorie) {
        titreCategorie.setText(titre);
        zoneProduits.removeAll();
        for (Produit p : restaurant.getCarte()) {
            if (p.getCategorie() == categorie) {
                String description = "";
                String prix = String.format("%.2f €", p.getPrix());
                if (p instanceof Plat plat) {
                    description = plat.getCompositionTexte();
                } else if (p instanceof Boisson) {
                    description = "Petite, moyenne ou grande";
                    prix = "dès " + prix;
                }
                Bouton carte = carte(p.getNom(), description, prix);
                carte.addActionListener(e -> cliquerProduit(p));
                zoneProduits.add(carte);
            }
        }
        zoneProduits.revalidate();
        zoneProduits.repaint();
    }

    private void afficherMenus() {
        titreCategorie.setText("Nos menus");
        zoneProduits.removeAll();
        for (Menu m : restaurant.getMenus()) {
            Bouton carte = carte(m.getNom(), m.getDescription(), String.format("%.2f €", m.getPrix()));
            carte.addActionListener(e -> composerMenu(m));
            zoneProduits.add(carte);
        }
        zoneProduits.revalidate();
        zoneProduits.repaint();
    }

    // =================================================================
    //                   AJOUTER AU PANIER
    // =================================================================

    private void cliquerProduit(Produit produit) {
        if (produit instanceof Plat plat) {
            PlatCommande platCommande = new PlatCommande(plat);
            if (DialoguePlat.personnaliser(this, platCommande)) {
                ajouterAuPanier(platCommande);
            }
        } else if (produit instanceof Boisson boisson) {
            String[] tailles = new String[Taille.values().length];
            for (int i = 0; i < tailles.length; i++) {
                Taille t = Taille.values()[i];
                tailles[i] = t.name() + String.format("  %.2f €", boisson.getPrix(t));
            }
            int index = choisir(boisson.getNom(), "Quelle taille ?", tailles);
            if (index != -1) {
                ajouterAuPanier(new ProduitCommande(boisson, Taille.values()[index]));
            }
        } else {
            ajouterAuPanier(new ProduitCommande(produit, null));
        }
    }

    private void composerMenu(Menu menu) {
        // Étape 1 : le plat
        List<Plat> plats = menu.getPlats();
        String[] noms = new String[plats.size()];
        for (int i = 0; i < noms.length; i++) {
            noms[i] = plats.get(i).getNom();
        }
        int index = choisir(menu.getNom(), "Étape 1 : choisissez votre plat", noms);
        if (index == -1) return;
        PlatCommande plat = new PlatCommande(plats.get(index));
        if (!DialoguePlat.personnaliser(this, plat)) return;

        // Étape 2 : l'accompagnement
        List<Accompagnement> accompagnements = menu.getAccompagnements();
        noms = new String[accompagnements.size()];
        for (int i = 0; i < noms.length; i++) {
            noms[i] = accompagnements.get(i).getNom();
        }
        index = choisir(menu.getNom(), "Étape 2 : choisissez votre accompagnement", noms);
        if (index == -1) return;
        Accompagnement accompagnement = accompagnements.get(index);

        // Étape 3 : la boisson
        List<Boisson> boissons = menu.getBoissons();
        noms = new String[boissons.size()];
        for (int i = 0; i < noms.length; i++) {
            noms[i] = boissons.get(i).getNom();
        }
        index = choisir(menu.getNom(), "Étape 3 : votre boisson " + menu.getTailleBoisson().name().toLowerCase(), noms);
        if (index == -1) return;
        Boisson boisson = boissons.get(index);

        // Étape 4 : le dessert, si le menu en a un
        Dessert dessert = null;
        if (menu.aUnDessert()) {
            List<Dessert> desserts = menu.getDesserts();
            noms = new String[desserts.size()];
            for (int i = 0; i < noms.length; i++) {
                noms[i] = desserts.get(i).getNom();
            }
            index = choisir(menu.getNom(), "Étape 4 : choisissez votre dessert", noms);
            if (index == -1) return;
            dessert = desserts.get(index);
        }

        MenuCommande menuCommande = new MenuCommande(menu, plat, accompagnement, boisson, dessert);
        if (menuCommande.estComplet()) {
            ajouterAuPanier(menuCommande);
        } else {
            JOptionPane.showMessageDialog(this, "Menu incomplet.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Petite fenêtre avec un bouton par choix. Renvoie l'indice choisi, ou -1 si on ferme la fenêtre.
    private int choisir(String titre, String question, String[] choix) {
        return JOptionPane.showOptionDialog(this, question, titre, JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, choix, choix[0]);
    }

    private void ajouterAuPanier(Article article) {
        commande.ajouter(article, 1);
        mettreAJourPanier();
    }

    // Redessine le panier à partir de la commande
    private void mettreAJourPanier() {
        zonePanier.removeAll();
        List<LigneCommande> lignes = commande.getLignes();
        if (lignes.isEmpty()) {
            JLabel vide = new JLabel("Votre panier est vide");
            vide.setFont(Couleurs.police(16));
            vide.setForeground(Couleurs.GRIS);
            zonePanier.add(vide);
        }
        for (int i = 0; i < lignes.size(); i++) {
            int index = i;
            LigneCommande ligne = lignes.get(i);

            // Description : 1re ligne en gras, détails en gris
            String[] details = ligne.getArticle().getDescription().split("\n");
            String html = "<html><b>" + details[0] + "</b>";
            for (int j = 1; j < details.length; j++) {
                html += "<br><font color='gray'>" + details[j].trim() + "</font>";
            }
            html += "</html>";
            JLabel description = new JLabel(html);
            description.setFont(Couleurs.police(15));
            JLabel prix = new JLabel(String.format("%.2f €", ligne.getPrix()));
            prix.setFont(Couleurs.police(16));
            prix.setForeground(Couleurs.ROUGE);

            Bouton moins = new Bouton("-", Couleurs.ROUGE);
            moins.addActionListener(e -> {
                if (ligne.getQuantite() > 1) {
                    commande.modifierQuantite(index, ligne.getQuantite() - 1);
                } else {
                    commande.supprimer(index);
                }
                mettreAJourPanier();
            });
            JLabel quantite = new JLabel("  " + ligne.getQuantite() + "  ");
            quantite.setFont(Couleurs.police(16));
            Bouton plus = new Bouton("+", Couleurs.VERT);
            plus.addActionListener(e -> {
                commande.modifierQuantite(index, ligne.getQuantite() + 1);
                mettreAJourPanier();
            });
            JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            boutons.setOpaque(false);
            boutons.add(moins);
            boutons.add(quantite);
            boutons.add(plus);

            JPanel bloc = new JPanel(new BorderLayout(8, 6));
            bloc.setBackground(Couleurs.CREME);
            bloc.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 8, 0, Couleurs.BLANC),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)));
            bloc.add(description, BorderLayout.CENTER);
            bloc.add(prix, BorderLayout.EAST);
            bloc.add(boutons, BorderLayout.SOUTH);
            zonePanier.add(bloc);
        }
        labelTotal.setText(String.format("Total : %.2f €", commande.getTotal()));
        zonePanier.revalidate();
        zonePanier.repaint();
    }

    private void validerCommande() {
        if (restaurant.enregistrer(commande)) {
            afficherTicket();
        } else {
            JOptionPane.showMessageDialog(this, "Votre panier est vide !", "Oups", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void abandonnerCommande() {
        int reponse = JOptionPane.showConfirmDialog(this, "Abandonner la commande ?", "Abandonner",
                JOptionPane.YES_NO_OPTION);
        if (reponse == JOptionPane.YES_OPTION) {
            afficherAccueil();
        }
    }

    // =================================================================
    //                      ÉCRAN 3 : TICKET
    // =================================================================

    private void afficherTicket() {
        JPanel ecran = new JPanel(new BorderLayout());
        ecran.setBackground(Couleurs.CREME);

        Bandeau haut = new Bandeau();
        haut.setLayout(new GridLayout(2, 1));
        haut.setPreferredSize(new Dimension(0, 200));
        haut.add(texte("Merci " + commande.getClient() + " !", 44, Couleurs.OR));
        haut.add(texte("Votre numéro de commande : " + commande.getNumero(), 34, Couleurs.BLANC));
        ecran.add(haut, BorderLayout.NORTH);

        JTextArea ticket = new JTextArea(commande.getTicket(restaurant.getNom()));
        ticket.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
        ticket.setEditable(false);
        ticket.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        JPanel centre = new JPanel(new GridBagLayout());
        centre.setOpaque(false);
        centre.add(new JScrollPane(ticket));
        ecran.add(centre, BorderLayout.CENTER);

        Bouton nouvelle = new Bouton("Nouvelle commande", Couleurs.VERT);
        nouvelle.setFont(Couleurs.police(22));
        nouvelle.addActionListener(e -> afficherAccueil());
        JPanel bas = new JPanel();
        bas.setOpaque(false);
        bas.setBorder(BorderFactory.createEmptyBorder(10, 0, 30, 0));
        bas.add(nouvelle);
        ecran.add(bas, BorderLayout.SOUTH);

        changerEcran(ecran);
    }

    // =================================================================
    //                    ESPACE RESTAURANT
    // =================================================================

    private void ouvrirEspaceRestaurant() {
        JDialog fenetre = new JDialog(this, "Espace restaurant", true);
        fenetre.setLayout(new BorderLayout());
        JTextArea zone = new JTextArea();
        zone.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        zone.setEditable(false);
        zone.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        afficherFile(zone);
        fenetre.add(new JScrollPane(zone), BorderLayout.CENTER);

        Bouton file = new Bouton("File d'attente", Couleurs.GRIS);
        file.addActionListener(e -> afficherFile(zone));

        Bouton chercher = new Bouton("Retrouver n°", Couleurs.OR, Couleurs.TEXTE);
        chercher.addActionListener(e -> {
            String saisie = JOptionPane.showInputDialog(fenetre, "Numéro de commande :");
            if (saisie == null) return;
            Scanner lecture = new Scanner(saisie);
            Commande c = null;
            if (lecture.hasNextInt()) {
                c = restaurant.chercher(lecture.nextInt());
            }
            if (c == null) {
                JOptionPane.showMessageDialog(fenetre, "Cette commande n'existe pas.");
            } else {
                zone.setText(c.getTicket(restaurant.getNom()));
            }
        });

        Bouton servir = new Bouton("Servir la suivante", Couleurs.VERT);
        servir.addActionListener(e -> {
            Commande c = restaurant.servir();
            if (c == null) {
                JOptionPane.showMessageDialog(fenetre, "Aucune commande à servir.");
            } else {
                JOptionPane.showMessageDialog(fenetre, "Commande n° " + c.getNumero() + " servie à " + c.getClient() + " !");
            }
            afficherFile(zone);
        });

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        boutons.add(file);
        boutons.add(chercher);
        boutons.add(servir);
        fenetre.add(boutons, BorderLayout.SOUTH);

        fenetre.setSize(620, 600);
        fenetre.setLocationRelativeTo(this);
        fenetre.setVisible(true);
    }

    private void afficherFile(JTextArea zone) {
        String texte = "FILE D'ATTENTE\n\n";
        if (restaurant.getFileAttente().isEmpty()) {
            texte += "Aucune commande en attente.";
        }
        for (Commande c : restaurant.getFileAttente()) {
            texte += String.format("n° %-4d %-20s %8.2f €%n", c.getNumero(), c.getClient(), c.getTotal());
        }
        zone.setText(texte);
    }
}
