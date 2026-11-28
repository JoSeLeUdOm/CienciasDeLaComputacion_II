package modelos;

import java.util.HashSet;
import java.util.Set;

/**
 * Conexión física bidireccional entre dos nodos del recinto.
 *
 * <p>Equivale a la dataclass {@code Camino} de {@code modelos/red.py}. Los
 * extremos ({@code origen}, {@code destino}) y el ancho son mutables porque las
 * simulaciones pueden reconectar o ensanchar caminos.</p>
 */
public final class Camino {

    /** Nodo de origen del camino. */
    private String origen;
    /** Nodo de destino del camino. */
    private String destino;
    /** Ancho útil del camino en metros. */
    private double anchoM;
    /** Nota descriptiva opcional. */
    private String nota;

    /**
     * Crea un camino entre dos nodos con un ancho útil.
     *
     * @param origen  nodo de origen
     * @param destino nodo de destino
     * @param anchoM  ancho útil en metros
     * @param nota    nota descriptiva (puede ser "")
     */
    public Camino(String origen, String destino, double anchoM, String nota) {
        this.origen = origen;
        this.destino = destino;
        this.anchoM = anchoM;
        this.nota = nota;
    }

    /** @return el nodo de origen. */
    public String getOrigen() {
        return origen;
    }

    /**
     * Fija el nodo de origen (usado al reconectar un acceso).
     *
     * @param origen nuevo nodo de origen
     */
    public void setOrigen(String origen) {
        this.origen = origen;
    }

    /** @return el nodo de destino. */
    public String getDestino() {
        return destino;
    }

    /**
     * Fija el nodo de destino (usado al reconectar un acceso).
     *
     * @param destino nuevo nodo de destino
     */
    public void setDestino(String destino) {
        this.destino = destino;
    }

    /** @return el ancho útil en metros. */
    public double getAnchoM() {
        return anchoM;
    }

    /**
     * Fija el ancho útil del camino (su capacidad se recalcula con C = A x D).
     *
     * @param anchoM nuevo ancho útil en metros
     */
    public void setAnchoM(double anchoM) {
        this.anchoM = anchoM;
    }

    /** @return la nota descriptiva del camino. */
    public String getNota() {
        return nota;
    }

    /**
     * Fija la nota descriptiva del camino.
     *
     * @param nota nueva nota
     */
    public void setNota(String nota) {
        this.nota = nota;
    }

    /**
     * Clave no dirigida del camino: el conjunto de sus dos extremos. Reemplaza
     * al {@code frozenset((origen, destino))} de Python, de modo que
     * {@code A-B} y {@code B-A} tengan la misma clave.
     *
     * @return el conjunto {origen, destino}
     */
    public Set<String> clave() {
        Set<String> conjunto = new HashSet<>();
        conjunto.add(origen);
        conjunto.add(destino);
        return conjunto;
    }

    /**
     * Copia profunda del camino (usada al copiar un recinto para un escenario).
     *
     * @return un camino nuevo con los mismos valores
     */
    public Camino copiar() {
        return new Camino(origen, destino, anchoM, nota);
    }
}
