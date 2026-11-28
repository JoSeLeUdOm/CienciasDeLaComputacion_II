package interfaz;

import util.Par;

import java.util.List;

/**
 * Opciones que llenan los desplegables del diálogo de simulación.
 *
 * <p>Reemplaza al diccionario {@code opciones} que el controlador pasa al
 * diálogo en el proyecto en Python: listas de caminos, nodos, accesos y
 * propuestas, cada una como opción etiquetada con su valor.</p>
 */
public final class OpcionesSimulacion {

    /** Caminos disponibles: el valor es el par (origen, destino). */
    private final List<OpcionEtiquetada<Par<String, String>>> caminos;
    /** Nodos disponibles: el valor es el id del nodo. */
    private final List<OpcionEtiquetada<String>> nodos;
    /** Accesos disponibles: el valor es el id del acceso. */
    private final List<OpcionEtiquetada<String>> accesos;
    /** Propuestas disponibles: el valor es el id de la propuesta. */
    private final List<OpcionEtiquetada<String>> propuestas;

    /**
     * Crea el contenedor de opciones.
     *
     * @param caminos    caminos disponibles
     * @param nodos      nodos disponibles
     * @param accesos    accesos disponibles
     * @param propuestas propuestas disponibles
     */
    public OpcionesSimulacion(List<OpcionEtiquetada<Par<String, String>>> caminos,
                              List<OpcionEtiquetada<String>> nodos,
                              List<OpcionEtiquetada<String>> accesos,
                              List<OpcionEtiquetada<String>> propuestas) {
        this.caminos = caminos;
        this.nodos = nodos;
        this.accesos = accesos;
        this.propuestas = propuestas;
    }

    /** @return los caminos disponibles. */
    public List<OpcionEtiquetada<Par<String, String>>> getCaminos() {
        return caminos;
    }

    /** @return los nodos disponibles. */
    public List<OpcionEtiquetada<String>> getNodos() {
        return nodos;
    }

    /** @return los accesos disponibles. */
    public List<OpcionEtiquetada<String>> getAccesos() {
        return accesos;
    }

    /** @return las propuestas disponibles. */
    public List<OpcionEtiquetada<String>> getPropuestas() {
        return propuestas;
    }
}
