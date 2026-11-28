package modelos;

/**
 * Arista del corte mínimo que limita la circulación (cuello de botella).
 *
 * <p>Equivale a la dataclass {@code Cuello} de {@code modelos/analisis.py}.
 * El campo {@code tipo} distingue un paso físico ("camino") de una puerta
 * saturada ("acceso").</p>
 */
public final class Cuello {

    /** Nodo de origen de la arista. */
    private final String origen;
    /** Nodo de destino de la arista. */
    private final String destino;
    /** Capacidad de la arista. */
    private final double capacidad;
    /** Flujo que circula por la arista. */
    private final double flujo;
    /** "camino" (paso físico) o "acceso" (puerta saturada). */
    private final String tipo;
    /** Id del acceso, o "A-B" del camino. */
    private final String elemento;

    /**
     * Crea un cuello de botella.
     *
     * @param origen    nodo de origen
     * @param destino   nodo de destino
     * @param capacidad capacidad de la arista
     * @param flujo     flujo que circula por la arista
     * @param tipo      "camino" o "acceso"
     * @param elemento  id del acceso o "A-B" del camino
     */
    public Cuello(String origen, String destino, double capacidad, double flujo,
                  String tipo, String elemento) {
        this.origen = origen;
        this.destino = destino;
        this.capacidad = capacidad;
        this.flujo = flujo;
        this.tipo = tipo;
        this.elemento = elemento;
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

    /** @return el flujo que circula por la arista. */
    public double getFlujo() {
        return flujo;
    }

    /** @return el tipo del cuello ("camino" o "acceso"). */
    public String getTipo() {
        return tipo;
    }

    /** @return el elemento identificador del cuello. */
    public String getElemento() {
        return elemento;
    }

    /**
     * Utilización de la arista: flujo dividido entre su capacidad.
     *
     * @return la utilización, o 0 si la capacidad es 0
     */
    public double utilizacion() {
        return capacidad != 0 ? flujo / capacidad : 0.0;
    }
}
