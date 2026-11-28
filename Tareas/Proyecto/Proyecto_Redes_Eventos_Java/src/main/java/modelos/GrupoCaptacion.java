package modelos;

import java.util.ArrayList;
import java.util.List;

/**
 * Conjunto de puntos cuya envolvente convexa define una zona de influencia.
 *
 * <p>Equivale a la dataclass {@code GrupoCaptacion} de {@code modelos/red.py}.
 * Los puntos se guardan como ids de nodos del recinto.</p>
 */
public final class GrupoCaptacion {

    /** Identificador del grupo. */
    private final String id;
    /** Nombre descriptivo del grupo. */
    private final String nombre;
    /** Ids de los nodos que forman el grupo. */
    private final List<String> puntos;

    /**
     * Crea un grupo de captación.
     *
     * @param id     identificador del grupo
     * @param nombre nombre descriptivo
     * @param puntos ids de los nodos que lo componen
     */
    public GrupoCaptacion(String id, String nombre, List<String> puntos) {
        this.id = id;
        this.nombre = nombre;
        this.puntos = new ArrayList<>(puntos);
    }

    /** @return el identificador del grupo. */
    public String getId() {
        return id;
    }

    /** @return el nombre descriptivo del grupo. */
    public String getNombre() {
        return nombre;
    }

    /** @return los ids de los nodos del grupo. */
    public List<String> getPuntos() {
        return puntos;
    }

    /**
     * Copia profunda del grupo (usada al copiar un recinto para un escenario).
     *
     * @return un grupo nuevo con los mismos valores
     */
    public GrupoCaptacion copiar() {
        return new GrupoCaptacion(id, nombre, new ArrayList<>(puntos));
    }
}
