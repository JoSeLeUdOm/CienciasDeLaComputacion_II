package modelos;

import algoritmos.Punto;

/**
 * Punto del plano del recinto: un acceso (entrada/salida), una zona interna o
 * una intersección (nodo de camino).
 *
 * <p>Equivale a la dataclass {@code Nodo} de {@code modelos/red.py}. Algunos
 * campos solo tienen sentido según el tipo: {@code funcion} y {@code modalidad}
 * en los accesos, {@code aforo} en las zonas internas.</p>
 */
public final class Nodo {

    /** Identificador único del nodo. */
    private final String id;
    /** Coordenada horizontal (m). Mutable porque un acceso puede moverse. */
    private double x;
    /** Coordenada vertical (m). Mutable porque un acceso puede moverse. */
    private double y;
    /** Tipo del nodo: "acceso", "zona" o "camino". */
    private final String tipo;
    /** Nombre descriptivo del nodo (puede estar vacío). */
    private final String nombre;
    /** Solo accesos: "entrada", "salida" o "mixta". */
    private final String funcion;
    /** Solo accesos: "peatonal", "vehicular" o "mixta". */
    private final String modalidad;
    /** Solo zonas internas: aforo máximo. */
    private final int aforo;

    /**
     * Crea un nodo con todos sus atributos.
     *
     * @param id        identificador único
     * @param x         coordenada horizontal
     * @param y         coordenada vertical
     * @param tipo      tipo del nodo ("acceso", "zona" o "camino")
     * @param nombre    nombre descriptivo (puede ser "")
     * @param funcion   función del acceso ("" si no aplica)
     * @param modalidad modalidad del acceso ("" si no aplica)
     * @param aforo     aforo de la zona interna (0 si no aplica)
     */
    public Nodo(String id, double x, double y, String tipo, String nombre,
                String funcion, String modalidad, int aforo) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.tipo = tipo;
        this.nombre = nombre;
        this.funcion = funcion;
        this.modalidad = modalidad;
        this.aforo = aforo;
    }

    /** @return el identificador del nodo. */
    public String getId() {
        return id;
    }

    /** @return la coordenada horizontal. */
    public double getX() {
        return x;
    }

    /**
     * Fija la coordenada horizontal (usado al mover un acceso).
     *
     * @param x nueva coordenada horizontal
     */
    public void setX(double x) {
        this.x = x;
    }

    /** @return la coordenada vertical. */
    public double getY() {
        return y;
    }

    /**
     * Fija la coordenada vertical (usado al mover un acceso).
     *
     * @param y nueva coordenada vertical
     */
    public void setY(double y) {
        this.y = y;
    }

    /** @return el tipo del nodo. */
    public String getTipo() {
        return tipo;
    }

    /** @return el nombre descriptivo del nodo. */
    public String getNombre() {
        return nombre;
    }

    /** @return la función del acceso. */
    public String getFuncion() {
        return funcion;
    }

    /** @return la modalidad del acceso. */
    public String getModalidad() {
        return modalidad;
    }

    /** @return el aforo de la zona interna. */
    public int getAforo() {
        return aforo;
    }

    /**
     * Coordenadas del nodo como punto del plano. Equivale a la propiedad
     * {@code coordenadas}.
     *
     * @return el punto (x, y) del nodo
     */
    public Punto coordenadas() {
        return new Punto(x, y);
    }

    /**
     * Etiqueta legible: el nombre si lo tiene, o el id en su defecto. Equivale a
     * la propiedad {@code etiqueta}.
     *
     * @return nombre o id del nodo
     */
    public String etiqueta() {
        return (nombre != null && !nombre.isEmpty()) ? nombre : id;
    }

    /**
     * Copia profunda del nodo (usada al copiar un recinto para un escenario).
     *
     * @return un nodo nuevo con los mismos valores
     */
    public Nodo copiar() {
        return new Nodo(id, x, y, tipo, nombre, funcion, modalidad, aforo);
    }
}
