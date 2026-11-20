// Tailles des boissons : liste fermée de valeurs -> enum (cours 6)
public enum Taille {
    PETITE(0.0),
    MOYENNE(0.5),
    GRANDE(1.0);

    private final double supplement; // prix en plus par rapport à la petite

    Taille(double supplement) {
        this.supplement = supplement;
    }

    public double getSupplement() {
        return supplement;
    }
}
