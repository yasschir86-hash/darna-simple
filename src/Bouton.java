import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// Un bouton aux coins arrondis.
// Bouton EST UN JButton (héritage) : on redéfinit seulement la façon de le dessiner.
public class Bouton extends JButton {
    private Color fond;

    public Bouton(String texte, Color fond, Color couleurTexte) {
        super(texte);
        this.fond = fond;
        setForeground(couleurTexte);
        setFont(Couleurs.police(18));
        setContentAreaFilled(false); // on dessine le fond nous-mêmes
        setBorderPainted(false);
        setFocusPainted(false);
        setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public Bouton(String texte, Color fond) {
        this(texte, fond, Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color couleur = fond;
        if (!isEnabled()) {
            couleur = new Color(0xDDD5C8);
        } else if (getModel().isPressed()) {
            couleur = fond.darker();
        }
        g2.setColor(couleur);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);

        // Bordure dorée quand la souris passe dessus
        if (isEnabled() && getModel().isRollover()) {
            g2.setColor(Couleurs.OR);
            g2.setStroke(new BasicStroke(3));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 24, 24);
        }
        g2.dispose();
        super.paintComponent(g); // dessine le texte
    }
}
