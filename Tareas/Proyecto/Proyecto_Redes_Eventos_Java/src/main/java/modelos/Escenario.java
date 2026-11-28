package modelos;

import java.util.ArrayList;
import java.util.List;

/**
 * Recinto modificable con el historial de los cambios aplicados.
 *
 * <p>Equivale a la dataclass {@code Escenario} de {@code modelos/escenario.py}.
 * Un escenario es una copia del recinto base más el registro de las
 * modificaciones; estas nunca alteran el recinto base.</p>
 */
public final class Escenario {

    /** Nombre del escenario. */
    private final String nombre;
    /** Copia del recinto sobre la que se aplican las modificaciones. */
    private final Recinto recinto;
    /** Descripciones textuales de las modificaciones aplicadas. */
    private final List<String> modificaciones;

    /**
     * Crea un escenario.
     *
     * @param nombre  nombre del escenario
     * @param recinto recinto (copia) a modificar
     */
    public Escenario(String nombre, Recinto recinto) {
        this.nombre = nombre;
        this.recinto = recinto;
        this.modificaciones = new ArrayList<>();
    }

    /** @return el nombre del escenario. */
    public String getNombre() {
        return nombre;
    }

    /** @return el recinto del escenario. */
    public Recinto getRecinto() {
        return recinto;
    }

    /** @return la lista de modificaciones aplicadas. */
    public List<String> getModificaciones() {
        return modificaciones;
    }
}
