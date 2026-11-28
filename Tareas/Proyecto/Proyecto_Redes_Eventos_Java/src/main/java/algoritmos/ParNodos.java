package algoritmos;

import java.util.Objects;

/**
 * Par ordenado de nodos {@code (origen, destino)}.
 *
 * <p>Reemplaza a la tupla {@code Tuple[Nodo, Nodo]} que el proyecto en Python
 * emplea como clave de los diccionarios de flujos y capacidades residuales.
 * Es inmutable y define igualdad y hash por valor, de modo que sirve como clave
 * de un {@link java.util.HashMap} igual que la tupla en un diccionario.</p>
 */
public final class ParNodos {

    /** Nodo de origen del par. */
    private final String origen;
    /** Nodo de destino del par. */
    private final String destino;

    /**
     * Crea el par ordenado de nodos.
     *
     * @param origen  nodo de origen
     * @param destino nodo de destino
     */
    public ParNodos(String origen, String destino) {
        this.origen = origen;
        this.destino = destino;
    }

    /** @return el nodo de origen. */
    public String getOrigen() {
        return origen;
    }

    /** @return el nodo de destino. */
    public String getDestino() {
        return destino;
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof ParNodos)) {
            return false;
        }
        ParNodos otro = (ParNodos) objeto;
        return Objects.equals(origen, otro.origen) && Objects.equals(destino, otro.destino);
    }

    @Override
    public int hashCode() {
        return Objects.hash(origen, destino);
    }

    @Override
    public String toString() {
        return "(" + origen + ", " + destino + ")";
    }
}
