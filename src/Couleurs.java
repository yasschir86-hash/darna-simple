import java.awt.Color;
import java.awt.Font;

// Couleurs et polices de la borne (inspirées du drapeau marocain).
// Constantes static final : partagées par toute l'application (cours 2)
public class Couleurs {
    public static final Color ROUGE = new Color(0xC1272D);
    public static final Color VERT = new Color(0x006233);
    public static final Color OR = new Color(0xD4A017);
    public static final Color CREME = new Color(0xFBF5EA);
    public static final Color BLANC = Color.WHITE;
    public static final Color GRIS = new Color(0x6B6B6B);
    public static final Color TEXTE = new Color(0x2B2B2B);

    public static Font police(int taille) {
        return new Font("Segoe UI", Font.BOLD, taille);
    }
}
