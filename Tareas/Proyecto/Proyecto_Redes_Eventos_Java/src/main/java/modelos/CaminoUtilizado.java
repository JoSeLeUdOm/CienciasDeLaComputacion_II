package modelos;

/**
 * Fila del listado de "caminos más utilizados": un camino con su flujo neto y
 * su capacidad.
 *
 * <p>Reemplaza a la tupla {@code (Camino, float, float)} que devuelve
 * {@code caminos_mas_utilizados} en {@code modelos/analisis.py}.</p>
 */
public final class CaminoUtilizado {

    /** Camino evaluado. */
    private final Camino camino;
    /** Flujo neto (en valor absoluto) que circula por el camino. */
    private final double flujo;
    /** Capacidad del camino. */
    private final double capacidad;

    /**
     * Crea una fila de camino utilizado.
     *
     * @param camino    camino evaluado
     * @param flujo     flujo neto absoluto
     * @param capacidad capacidad del camino
     */
    public CaminoUtilizado(Camino camino, double flujo, double capacidad) {
        this.camino = camino;
        this.flujo = flujo;
        this.capacidad = capacidad;
    }

    /** @return el camino evaluado. */
    public Camino getCamino() {
        return camino;
    }

    /** @return el flujo neto absoluto. */
    public double getFlujo() {
        return flujo;
    }

    /** @return la capacidad del camino. */
    public double getCapacidad() {
        return capacidad;
    }
}
