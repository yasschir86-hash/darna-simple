import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// Bandeau rouge décoré d'étoiles à 8 branches, comme les zelliges marocains.
// Héritage de JPanel + redéfinition de paintComponent (cours 4)
public class Bandeau extends JPanel {

    public Bandeau() {
        setBackground(Couleurs.ROUGE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // dessine le fond rouge
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(212, 160, 23, 80)); // or transparent

        for (int x = 20; x < getWidth(); x += 40) {
            for (int y = 20; y < getHeight(); y += 40) {
                // une étoile = un carré + le même carré tourné de 45°
                g2.drawRect(x - 10, y - 10, 20, 20);
                g2.rotate(Math.PI / 4, x, y);
                g2.drawRect(x - 10, y - 10, 20, 20);
                g2.rotate(-Math.PI / 4, x, y);
            }
        }
        g2.dispose();
    }
}
