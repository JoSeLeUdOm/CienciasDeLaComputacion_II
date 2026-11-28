package algoritmos;

/**
 * Arista del corte mínimo: origen, destino y su capacidad.
 *
 * <p>Reemplaza a la tupla {@code (Nodo, Nodo, float)} que el proyecto en Python
 * devuelve para cada arista del corte mínimo.</p>
 */
public final class AristaCorte {

    /** Nodo de origen de la arista del corte. */
    private final String origen;
    /** Nodo de destino de la arista del corte. */
    private final String destino;
    /** Capacidad de la arista del corte. */
    private final double capacidad;

    /**
     * Crea una arista del corte mínimo.
     *
     * @param origen    nodo de origen
     * @param destino   nodo de destino
     * @param capacidad capacidad de la arista
     */
    public AristaCorte(String origen, String destino, double capacidad) {
        this.origen = origen;
        this.destino = destino;
        this.capacidad = capacidad;
    }

    /** @return el nodo de origen. */
    public String getOrigen() {
        return origen;
    }

    /** @return el nodo de destino. */
    public String getDestino() {
        return destino;
    }

    /** @return la capacidad de la arista. */
    public double getCapacidad() {
        return capacidad;
    }
}
