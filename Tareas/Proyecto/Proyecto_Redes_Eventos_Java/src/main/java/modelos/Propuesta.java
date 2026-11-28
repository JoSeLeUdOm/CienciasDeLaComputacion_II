package modelos;

import java.util.List;

/**
 * Intervención automática dirigida al corte mínimo.
 *
 * <p>Equivale a la dataclass {@code Propuesta} de {@code modelos/escenario.py}.
 * Contiene una lista de cambios de ancho de caminos (los extremos y el ancho
 * objetivo).</p>
 */
public final class Propuesta {

    /** Identificador de la propuesta. */
    private final String id;
    /** Descripción legible de la intervención. */
    private final String descripcion;
    /** Cambios de ancho que componen la propuesta. */
    private final List<CambioAncho> cambios;

    /**
     * Crea una propuesta.
     *
     * @param id          identificador
     * @param descripcion descripción legible
     * @param cambios     cambios de ancho que la componen
     */
    public Propuesta(String id, String descripcion, List<CambioAncho> cambios) {
        this.id = id;
        this.descripcion = descripcion;
        this.cambios = cambios;
    }

    /** @return el identificador de la propuesta. */
    public String getId() {
        return id;
    }

    /** @return la descripción de la propuesta. */
    public String getDescripcion() {
        return descripcion;
    }

    /** @return los cambios de ancho que componen la propuesta. */
    public List<CambioAncho> getCambios() {
        return cambios;
    }
}
