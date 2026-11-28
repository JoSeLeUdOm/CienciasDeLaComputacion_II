package algoritmos;

/**
 * Arista de la red residual usada por el algoritmo de flujo máximo.
 *
 * <p>Cada arista guarda su capacidad y su flujo; la capacidad residual es
 * {@code capacidad - flujo}. Cada arista tiene una inversa (de capacidad 0)
 * cuyo flujo es el negativo del de la directa, lo que permite "deshacer" flujo.
 * El campo {@code original} indica si es una arista real del grafo
 * ({@code true}) o su inversa ({@code false}).</p>
 *
 * <p>Equivale a la clase {@code Arista} de {@code algoritmos/flujo_maximo.py}.</p>
 */
public final class Arista {

    /** Nodo de destino de la arista. */
    private final String destino;
    /** Capacidad máxima de la arista. */
    private final double capacidad;
    /** Flujo actual que circula por la arista. */
    private double flujo;
    /** Posición de la arista inversa dentro de la lista de adyacencia del destino. */
    private final int inversa;
    /** {@code true} si es una arista original; {@code false} si es la inversa. */
    private final boolean original;

    /**
     * Crea una arista de la red residual.
     *
     * @param destino   nodo de destino
     * @param capacidad capacidad de la arista (0 para las inversas)
     * @param inversa   índice de la arista inversa en la adyacencia del destino
     * @param original  {@code true} si es la arista directa (real)
     */
    public Arista(String destino, double capacidad, int inversa, boolean original) {
        this.destino = destino;
        this.capacidad = capacidad;
        this.flujo = 0.0;
        this.inversa = inversa;
        this.original = original;
    }

    /** @return el nodo de destino. */
    public String getDestino() {
        return destino;
    }

    /** @return la capacidad de la arista. */
    public double getCapacidad() {
        return capacidad;
    }

    /** @return el flujo actual de la arista. */
    public double getFlujo() {
        return flujo;
    }

    /**
     * Fija el flujo de la arista.
     *
     * @param flujo nuevo valor de flujo
     */
    public void setFlujo(double flujo) {
        this.flujo = flujo;
    }

    /** @return el índice de la arista inversa en la adyacencia del destino. */
    public int getInversa() {
        return inversa;
    }

    /** @return {@code true} si es una arista original (no la inversa). */
    public boolean isOriginal() {
        return original;
    }

    /**
     * Capacidad residual de la arista: cuánto flujo más admite todavía.
     * Equivale a la propiedad {@code residual} del original.
     *
     * @return {@code capacidad - flujo}
     */
    public double residual() {
        return capacidad - flujo;
    }
}
