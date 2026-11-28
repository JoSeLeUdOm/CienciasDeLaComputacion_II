package modelos;

/**
 * Cambio de ancho de un camino propuesto: los dos extremos y el ancho nuevo.
 *
 * <p>Reemplaza a la tupla {@code (a, b, ancho nuevo en m)} que el proyecto en
 * Python usa dentro de las propuestas.</p>
 */
public final class CambioAncho {

    /** Un extremo del camino. */
    private final String a;
    /** El otro extremo del camino. */
    private final String b;
    /** Ancho nuevo en metros. */
    private final double ancho;

    /**
     * Crea un cambio de ancho.
     *
     * @param a     un extremo del camino
     * @param b     el otro extremo del camino
     * @param ancho ancho nuevo en metros
     */
    public CambioAncho(String a, String b, double ancho) {
        this.a = a;
        this.b = b;
        this.ancho = ancho;
    }

    /** @return un extremo del camino. */
    public String getA() {
        return a;
    }

    /** @return el otro extremo del camino. */
    public String getB() {
        return b;
    }

    /** @return el ancho nuevo en metros. */
    public double getAncho() {
        return ancho;
    }
}
