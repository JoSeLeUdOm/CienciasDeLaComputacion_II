package algoritmos;

/**
 * Segmento de recta entre dos puntos {@code a} y {@code b}.
 *
 * <p>Reemplaza a la tupla {@code (Punto, Punto)} que el proyecto en Python usa
 * para representar los lados de un polígono (la envolvente convexa).</p>
 */
public final class Segmento {

    /** Punto inicial del segmento. */
    private final Punto a;
    /** Punto final del segmento. */
    private final Punto b;

    /**
     * Crea el segmento que une los puntos dados.
     *
     * @param a punto inicial
     * @param b punto final
     */
    public Segmento(Punto a, Punto b) {
        this.a = a;
        this.b = b;
    }

    /** @return el punto inicial del segmento. */
    public Punto getA() {
        return a;
    }

    /** @return el punto final del segmento. */
    public Punto getB() {
        return b;
    }

    @Override
    public String toString() {
        return a + " - " + b;
    }
}
