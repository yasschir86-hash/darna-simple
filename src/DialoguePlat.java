import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

// Fenêtre de personnalisation d'un plat : un bouton - et un bouton + par ingrédient.
// Elle ne calcule rien : elle appelle retirer() / ajouter() de PlatCommande.
public class DialoguePlat extends JDialog {
    private PlatCommande plat;
    private boolean valide = false;
    private JPanel lignes = new JPanel(new GridLayout(0, 1, 0, 8));
    private JLabel labelPrix = new JLabel();

    public DialoguePlat(JFrame parent, PlatCommande plat) {
        super(parent, "Personnalisez votre plat", true); // true = bloque la borne tant qu'elle est ouverte
        this.plat = plat;
        setLayout(new BorderLayout());

        // En haut : le nom du plat
        Bandeau haut = new Bandeau();
        JLabel titre = new JLabel(plat.getPlat().getNom(), JLabel.CENTER);
        titre.setFont(Couleurs.police(28));
        titre.setForeground(Couleurs.BLANC);
        titre.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        haut.add(titre);
        add(haut, BorderLayout.NORTH);

        // Au centre : les ingrédients
        lignes.setBackground(Couleurs.CREME);
        lignes.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JPanel conteneur = new JPanel(new BorderLayout());
        conteneur.setBackground(Couleurs.CREME);
        conteneur.add(lignes, BorderLayout.NORTH);
        add(new JScrollPane(conteneur), BorderLayout.CENTER);

        // En bas : le prix et les boutons
        JPanel bas = new JPanel(new BorderLayout());
        bas.setBackground(Couleurs.BLANC);
        bas.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        labelPrix.setFont(Couleurs.police(24));
        labelPrix.setForeground(Couleurs.ROUGE);
        bas.add(labelPrix, BorderLayout.WEST);

        Bouton annuler = new Bouton("Annuler", Couleurs.GRIS);
        annuler.addActionListener(e -> dispose());
        Bouton valider = new Bouton("Valider", Couleurs.VERT);
        valider.addActionListener(e -> {
            valide = true;
            dispose();
        });
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        boutons.setOpaque(false);
        boutons.add(annuler);
        boutons.add(valider);
        bas.add(boutons, BorderLayout.EAST);
        add(bas, BorderLayout.SOUTH);

        rafraichir();
        setSize(620, 680);
        setLocationRelativeTo(parent);
    }

    // Redessine la liste des ingrédients avec les quantités actuelles
    private void rafraichir() {
        lignes.removeAll();
        for (Ingredient i : Ingredient.values()) {
            int quantite = plat.getQuantite(i);
            boolean dansLePlat = plat.getPlat().getQuantite(i) > 0;
            if (!dansLePlat && !i.estSupplement()) {
                continue; // ni dans le plat, ni vendu en supplément : on ne le montre pas
            }

            JPanel ligne = new JPanel(new BorderLayout(10, 0));
            ligne.setBackground(Couleurs.BLANC);
            ligne.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 10));

            String info = i.estSupplement() ? String.format("+%.2f € la portion", i.getPrix()) : "inclus";
            JLabel nom = new JLabel("<html><b>" + i.getNom() + "</b> &nbsp;<font color='gray'>" + info + "</font></html>");
            nom.setFont(Couleurs.police(17));
            ligne.add(nom, BorderLayout.CENTER);

            Bouton moins = new Bouton("-", Couleurs.ROUGE);
            moins.setEnabled(quantite > 0);
            moins.addActionListener(e -> {
                plat.retirer(i, 1);
                rafraichir();
            });
            JLabel labelQuantite = new JLabel(String.valueOf(quantite), JLabel.CENTER);
            labelQuantite.setFont(Couleurs.police(20));
            labelQuantite.setPreferredSize(new Dimension(36, 36));
            Bouton plus = new Bouton("+", Couleurs.VERT);
            plus.setEnabled(i.estSupplement() || quantite < plat.getPlat().getQuantite(i));
            plus.addActionListener(e -> {
                plat.ajouter(i, 1);
                rafraichir();
            });

            JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            boutons.setOpaque(false);
            boutons.add(moins);
            boutons.add(labelQuantite);
            boutons.add(plus);
            ligne.add(boutons, BorderLayout.EAST);
            lignes.add(ligne);
        }
        labelPrix.setText(String.format("%.2f €", plat.getPrix()));
        lignes.revalidate();
        lignes.repaint();
    }

    // Ouvre la fenêtre et renvoie true si le client a cliqué sur "Valider"
    public static boolean personnaliser(JFrame parent, PlatCommande plat) {
        DialoguePlat dialogue = new DialoguePlat(parent, plat);
        dialogue.setVisible(true); // attend que la fenêtre soit fermée
        return dialogue.valide;
    }
}
